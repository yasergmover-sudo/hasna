package com.yasser.hasna;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.RectF;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;

/**
 * طبقات فن شاشة الطريق. الملفات بتتحمّل من assets/path/ والأسماء ثابتة:
 *   bg_day.png  bg_night.png            خلفية كاملة بدون سحاب وبدون مسار
 *   road_day.png  road_night.png        المسار لوحده، شفاف
 *   cloud_1.png .. cloud_4.png          أربع سُحُب بالشفافية
 *   ring.png                            حلقة الزر الذهبية
 *   ornament.png                        بلاطة زخرفة كارت العنوان
 * اللي مش موجود بيتخطّى، والشاشة بتفضل شغالة.
 */
public class PathArt {

    public Bitmap bgDay, bgNight, roadDay, roadNight, ring, ornament;
    public final Bitmap[] clouds = new Bitmap[4];

    /** خط منتصف المسار: t من 0 (أسفل) لـ1 (الأفق)، وx نسبة من عرض الطبقة. */
    public float[] lineT = new float[0];
    public float[] lineX = new float[0];
    /** نقاط المسار الرسمية من المصمم، نسبة من عرض/طول اللوحة. */
    public float[] ptX, ptY;

    static PathArt cached;

    public static PathArt get(Context c) {
        if (cached != null) return cached;
        PathArt a = new PathArt();
        try {
            a.loadAssets(c.getAssets(), "path");
        } catch (Throwable t) {
            System.out.println("PathArt: " + t);
        }
        cached = a;
        return a;
    }

    /** للاختبار: تحميل من مجلد على القرص. */
    public static PathArt fromDir(String dir) {
        PathArt a = new PathArt();
        a.bgDay = png(new File(dir, "bg_day.png"));
        a.bgNight = png(new File(dir, "bg_night.png"));
        a.roadDay = png(new File(dir, "road_day.png"));
        a.roadNight = png(new File(dir, "road_night.png"));
        a.ring = png(new File(dir, "ring.png"));
        a.ornament = png(new File(dir, "ornament.png"));
        for (int i = 0; i < 4; i++) a.clouds[i] = fadeEdges(png(new File(dir, "cloud_" + (i + 1) + ".png")));
        a.loadPoints(new File(dir, "path_points.json"));
        a.buildLine();
        cached = a;
        return a;
    }

    void loadAssets(AssetManager am, String base) {
        bgDay = asset(am, base + "/bg_day.png");
        bgNight = asset(am, base + "/bg_night.png");
        roadDay = asset(am, base + "/road_day.png");
        roadNight = asset(am, base + "/road_night.png");
        ring = asset(am, base + "/ring.png");
        ornament = asset(am, base + "/ornament.png");
        for (int i = 0; i < 4; i++) clouds[i] = fadeEdges(asset(am, base + "/cloud_" + (i + 1) + ".png"));
        loadPointsFrom(am, base + "/path_points.json");
        buildLine();
    }

    static Bitmap asset(AssetManager am, String path) {
        InputStream in = null;
        try {
            in = am.open(path);
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inScaled = false;
            Bitmap b = BitmapFactory.decodeStream(in, null, o);
            return b;
        } catch (Throwable t) {
            return null;
        } finally {
            try { if (in != null) in.close(); } catch (Throwable t) { }
        }
    }

    static Bitmap png(File f) {
        FileInputStream in = null;
        try {
            in = new FileInputStream(f);
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inScaled = false;
            return BitmapFactory.decodeStream(in, null, o);
        } catch (Throwable t) {
            return null;
        } finally {
            try { if (in != null) in.close(); } catch (Throwable t) { }
        }
    }

    /** يذوّب طرفَي شريط السحاب (~٨٪ من كل ناحية) عشان الحد المستطيل ميبانش. */
    static Bitmap fadeEdges(Bitmap src) {
        if (src == null) return null;
        try {
            int w = src.getWidth(), h = src.getHeight();
            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas c = new android.graphics.Canvas(out);
            c.drawBitmap(src, 0, 0, null);
            android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            float e = 0.08f;
            p.setShader(new android.graphics.LinearGradient(0, 0, w, 0,
                    new int[]{0x00FFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF},
                    new float[]{0f, e, 1f - e, 1f}, android.graphics.Shader.TileMode.CLAMP));
            p.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
            c.drawRect(0, 0, w, h, p);
            float ev = 0.06f;
            p.setShader(new android.graphics.LinearGradient(0, 0, 0, h,
                    new int[]{0x00FFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF},
                    new float[]{0f, ev, 1f - ev, 1f}, android.graphics.Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, p);
            return out;
        } catch (Throwable t) {
            return src;
        }
    }

    void loadPoints(File f) {
        try {
            String t = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            parsePoints(t);
        } catch (Throwable t) { }
    }

    void loadPointsFrom(AssetManager am, String path) {
        InputStream in = null;
        try {
            in = am.open(path);
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) bo.write(b, 0, n);
            parsePoints(new String(bo.toByteArray(), "UTF-8"));
        } catch (Throwable t) {
        } finally {
            try { if (in != null) in.close(); } catch (Throwable t) { }
        }
    }

    void parsePoints(String json) {
        try {
            org.json.JSONObject o = new org.json.JSONObject(json);
            org.json.JSONArray c = o.optJSONArray("canvas");
            float cw = c != null ? (float) c.getDouble(0) : 1080f;
            float ch = c != null ? (float) c.getDouble(1) : 2340f;
            org.json.JSONArray sp = o.optJSONArray("step_points");
            if (sp == null || sp.length() < 2) return;
            float[] xs = new float[sp.length()];
            float[] ys = new float[sp.length()];
            for (int i = 0; i < sp.length(); i++) {
                org.json.JSONArray p = sp.getJSONArray(i);
                xs[i] = (float) (p.getDouble(0) / cw);
                ys[i] = (float) (p.getDouble(1) / ch);
            }
            ptX = xs;
            ptY = ys;
        } catch (Throwable t) { }
    }

    public Bitmap bg(boolean night) {
        Bitmap b = night ? bgNight : bgDay;
        if (b == null) b = night ? bgDay : bgNight;
        return b;
    }

    public Bitmap road(boolean night) {
        Bitmap b = night ? roadNight : roadDay;
        if (b == null) b = night ? roadDay : roadNight;
        return b;
    }

    public boolean hasClouds() {
        for (Bitmap b : clouds) if (b != null) return true;
        return false;
    }

    void buildLine() {
        Bitmap road = roadDay != null ? roadDay : roadNight;
        if (road == null) return;
        int w = road.getWidth(), h = road.getHeight();
        if (w < 8 || h < 8) return;
        int step = Math.max(2, h / 240);
        int minCount = Math.max(2, w / 120);
        ArrayList<Float> ts = new ArrayList<Float>();
        ArrayList<Float> xs = new ArrayList<Float>();
        int[] row = new int[w];
        for (int y = h - 1; y >= 0; y -= step) {
            try {
                road.getPixels(row, 0, w, 0, y, w, 1);
            } catch (Throwable t) {
                break;
            }
            long sum = 0;
            int n = 0;
            for (int x = 0; x < w; x++) {
                if ((row[x] >>> 24) > 70) { sum += x; n++; }
            }
            if (n >= minCount) {
                ts.add((h - 1 - y) / (float) (h - 1));
                xs.add((sum / (float) n) / (float) w);
            }
        }
        if (ts.size() < 3) return;
        lineT = new float[ts.size()];
        lineX = new float[ts.size()];
        for (int i = 0; i < ts.size(); i++) {
            lineT[i] = ts.get(i);
            lineX[i] = xs.get(i);
        }
    }

    public boolean hasLine() {
        return lineT.length > 1;
    }

    /** موضع نقطة على المسار: t=0 أسفل الشاشة، t=1 عند الأفق. */
    public boolean pos(float t, RectF dst, float[] out) {
        if (ptX != null && ptX.length > 1) {
            if (t < 0f) t = 0f;
            if (t > 1f) t = 1f;
            float f = t * (ptX.length - 1);
            int i = (int) f;
            int j = Math.min(ptX.length - 1, i + 1);
            float k = f - i;
            float nx = ptX[i] + (ptX[j] - ptX[i]) * k;
            float ny = ptY[i] + (ptY[j] - ptY[i]) * k;
            out[0] = dst.left + nx * dst.width();
            out[1] = dst.top + ny * dst.height();
            return true;
        }
        int n = lineT.length;
        if (n < 2) return false;
        if (t < 0f) t = 0f;
        if (t > 1f) t = 1f;
        int i = 0;
        while (i < n - 1 && lineT[i + 1] < t) i++;
        int j = Math.min(n - 1, i + 1);
        float span = lineT[j] - lineT[i];
        float f = span <= 0f ? 0f : (t - lineT[i]) / span;
        float nx = lineX[i] + (lineX[j] - lineX[i]) * f;
        out[0] = dst.left + nx * dst.width();
        out[1] = dst.bottom - t * dst.height();
        return true;
    }
}
