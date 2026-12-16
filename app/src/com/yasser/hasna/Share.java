package com.yasser.hasna;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class Share {

    static void toast(Context c, String s) {
        try { Toast.makeText(c, s, Toast.LENGTH_SHORT).show(); } catch (Exception e) { }
    }

    public static void copy(Context c, int s, int ay) {
        try {
            ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("حسنة", textOf(s, ay)));
            toast(c, "اتنسخت");
        } catch (Exception e) { toast(c, "مقدرتش أنسخ"); }
    }

    static String textOf(int s, int ay) {
        return Data.ayah(s, ay) + "\n\n﴿سورة " + Data.surahName(s) + " · الآية " + Data.ar(ay) + "﴾";
    }

    public static void asText(Context c, int s, int ay) {
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, textOf(s, ay));
            c.startActivity(Intent.createChooser(i, "مشاركة الآية"));
        } catch (Exception e) { toast(c, "مقدرتش أشارك"); }
    }

    public static void asImage(Context c, int s, int ay) {
        try {
            Bitmap bm = render(s, ay);
            File f = new File(c.getCacheDir(), "ayah_" + s + "_" + ay + ".png");
            FileOutputStream o = new FileOutputStream(f);
            bm.compress(Bitmap.CompressFormat.PNG, 100, o);
            o.close();
            Uri u = Uri.parse("content://" + ImageProvider.AUTH + "/" + f.getName());
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM, u);
            i.putExtra(Intent.EXTRA_TEXT, "﴿سورة " + Data.surahName(s) + " · الآية " + Data.ar(ay) + "﴾");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            c.startActivity(Intent.createChooser(i, "مشاركة الآية كصورة"));
        } catch (Exception e) { toast(c, "مقدرتش أعمل الصورة"); }
    }

    static Bitmap render(int s, int ay) {
        boolean dark = Core.dark;
        int W = 1080, pad = 84;
        int bg = dark ? 0xFF0B0F14 : 0xFFFFFFFF;
        int ink = dark ? 0xFFF1F5F9 : 0xFF0C1015;

        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setTypeface(Core.FB);
        tp.setTextSize(52);
        tp.setColor(ink);
        tp.setTextAlign(Paint.Align.RIGHT);

        String body = Data.ayah(s, ay) + "  ﴿" + Data.ar(ay) + "﴾";
        List<String> lines = wrap(body, tp, W - pad * 2);
        int lineH = 84;
        int H = pad + 40 + 50 + lines.size() * lineH + 70 + 40 + pad;

        Bitmap bm = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bm);
        c.drawColor(bg);

        Paint ap = new Paint();
        ap.setColor(Core.ACCENT);
        c.drawRect(W - 14, 0, W, H, ap);

        Paint hp = new Paint(Paint.ANTI_ALIAS_FLAG);
        hp.setTypeface(Core.F);
        hp.setTextSize(32);
        hp.setColor(Core.SUB);
        hp.setTextAlign(Paint.Align.RIGHT);
        c.drawText("سورة " + Data.surahName(s) + " · الآية " + Data.ar(ay), W - pad, pad + 30, hp);

        Paint rule = new Paint();
        rule.setColor(Core.ACCENT);
        c.drawRect(W - pad - 60, pad + 52, W - pad, pad + 56, rule);

        float y = pad + 40 + 50 + 50;
        for (int i = 0; i < lines.size(); i++) {
            c.drawText(lines.get(i), W - pad, y, tp);
            y += lineH;
        }

        Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
        fp.setTypeface(Core.F);
        fp.setTextSize(26);
        fp.setColor(Core.SUB);
        fp.setTextAlign(Paint.Align.RIGHT);
        c.drawText("حسنة · المصحف والأذكار", W - pad, H - pad + 6, fp);
        return bm;
    }

    static List<String> wrap(String t, Paint p, int maxW) {
        List<String> out = new ArrayList<String>();
        String rest = t.trim();
        int guard = 0;
        while (rest.length() > 0 && guard++ < 200) {
            int n = p.breakText(rest, true, maxW, null);
            if (n <= 0) break;
            int cut = n;
            if (cut < rest.length()) {
                int sp = rest.lastIndexOf(' ', cut);
                if (sp > 0 && sp > cut - 24) cut = sp;
            }
            out.add(rest.substring(0, cut).trim());
            rest = rest.substring(cut).trim();
        }
        return out;
    }

    // ---------------- المواعظ والحكم ----------------
    static String mz(JSONObject it, String k) {
        try { return it.optString(k, ""); } catch (Throwable t) { return ""; }
    }

    static String mawaizText(JSONObject it) {
        String kind = mz(it, "kind");
        String line = mz(it, "ref");
        if (kind.equals("hadith")) {
            String g = mz(it, "grade");
            if (g.length() > 0) line = line + " · " + g;
        }
        return mz(it, "text") + "\n\n" + line;
    }

    public static void mawaizCopy(Context c, JSONObject it) {
        try {
            ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("حسنة", mawaizText(it)));
            toast(c, "اتنسخت");
        } catch (Exception e) { toast(c, "مقدرتش أنسخ"); }
    }

    public static void mawaizImage(Context c, JSONObject it) {
        try {
            Bitmap bm = renderMawaiz(it);
            File f = new File(c.getCacheDir(), "mawiza_" + mz(it, "id") + ".png");
            FileOutputStream o = new FileOutputStream(f);
            bm.compress(Bitmap.CompressFormat.PNG, 100, o);
            o.close();
            Uri u = Uri.parse("content://" + ImageProvider.AUTH + "/" + f.getName());
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM, u);
            i.putExtra(Intent.EXTRA_TEXT, mz(it, "ref"));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            c.startActivity(Intent.createChooser(i, "مشاركة كصورة"));
        } catch (Exception e) { toast(c, "مقدرتش أعمل الصورة"); }
    }

    static Bitmap renderMawaiz(JSONObject it) {
        boolean dark = Core.dark;
        int W = 1080, pad = 84;
        int bg = dark ? 0xFF0B0F14 : 0xFFFFFFFF;
        int ink = dark ? 0xFFF1F5F9 : 0xFF0C1015;

        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setTypeface(Core.Q);
        tp.setTextSize(54);
        tp.setColor(ink);
        tp.setTextAlign(Paint.Align.RIGHT);

        List<String> lines = wrap(mz(it, "text"), tp, W - pad * 2);
        int lineH = 96;
        String ref = mz(it, "ref");
        String grade = mz(it, "grade");
        String sub = mz(it, "kind").equals("hadith") ? (grade.length() > 0 ? "حديث · " + grade : "حديث") : "قرآن كريم";
        int H = pad + 40 + 50 + lines.size() * lineH + 96 + 40 + pad;

        Bitmap bm = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bm);
        c.drawColor(bg);

        Paint ap = new Paint();
        ap.setColor(Core.ACCENT);
        c.drawRect(W - 14, 0, W, H, ap);

        Paint hp = new Paint(Paint.ANTI_ALIAS_FLAG);
        hp.setTypeface(Core.F);
        hp.setTextSize(32);
        hp.setColor(Core.SUB);
        hp.setTextAlign(Paint.Align.RIGHT);
        c.drawText(sub + " · " + ref, W - pad, pad + 30, hp);

        Paint rule = new Paint();
        rule.setColor(Core.ACCENT);
        c.drawRect(W - pad - 60, pad + 52, W - pad, pad + 56, rule);

        float y = pad + 40 + 50 + 60;
        for (int i = 0; i < lines.size(); i++) {
            c.drawText(lines.get(i), W - pad, y, tp);
            y += lineH;
        }

        Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
        fp.setTypeface(Core.F);
        fp.setTextSize(26);
        fp.setColor(Core.SUB);
        fp.setTextAlign(Paint.Align.RIGHT);
        c.drawText("حسنة · مواعظ وحكم", W - pad, H - pad + 6, fp);
        return bm;
    }

}
