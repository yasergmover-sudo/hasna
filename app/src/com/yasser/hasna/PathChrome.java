package com.yasser.hasna;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;

/** خلفية كارت العنوان: تدرّج + بلاطة الزخرفة، بحواف مدوّرة. */
class OrnamentBg extends Drawable {
    Bitmap tile;
    int cTop, cBot, cStroke;
    float radius, strokeW;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path clip = new Path();
    final RectF r = new RectF();

    OrnamentBg(int top, int bot, int stroke, float radius, float strokeW, Bitmap tile) {
        cTop = top;
        cBot = bot;
        cStroke = stroke;
        this.radius = radius;
        this.strokeW = strokeW;
        this.tile = tile;
    }

    @Override public void draw(Canvas cv) {
        Rect b = getBounds();
        r.set(b.left, b.top, b.right, b.bottom);
        clip.reset();
        clip.addRoundRect(r, radius, radius, Path.Direction.CW);
        cv.save();
        cv.clipPath(clip);
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, b.top, 0, b.bottom, cTop, cBot, Shader.TileMode.CLAMP));
        cv.drawRect(r, p);
        p.setShader(new RadialGradient(b.centerX(), b.top + b.height() * 0.34f, b.width() * 0.62f,
                new int[]{0x16FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
        cv.drawRect(r, p);
        p.setShader(null);
        if (tile != null && tile.getWidth() > 0 && tile.getHeight() > 0) {
            int tw = tile.getWidth(), th = tile.getHeight();
            for (float y = b.top; y < b.bottom; y += th) {
                for (float x = b.left; x < b.right; x += tw) {
                    cv.drawBitmap(tile, x, y, p);
                }
            }
        }
        cv.restore();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(strokeW);
        p.setColor(cStroke);
        cv.drawRoundRect(r, radius, radius, p);
        p.setStyle(Paint.Style.FILL);
    }

    @Override public void setAlpha(int a) { }
    @Override public void setColorFilter(ColorFilter cf) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

/** شريط التقدّم: مسار رمادي + تعبئة ذهبية + نقطة مضيئة في الآخر. */
class PathBar extends View {
    float frac;
    boolean night;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    PathBar(Context c, boolean night) {
        super(c);
        this.night = night;
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    void setFrac(float f) {
        frac = Math.max(0f, Math.min(1f, f));
        invalidate();
    }

    @Override protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        if (w == 0) return;
        float cy = h / 2f;
        float rh = Core.dp(getContext(), 2f);
        float rad = rh;
        p.setShader(null);
        p.setColor(night ? 0xFF22334A : 0xFF3A5B60);
        cv.drawRoundRect(new RectF(0, cy - rh, w, cy + rh), rad, rad, p);
        float kx = Math.max(rh * 2f, frac * w);
        p.setShader(new LinearGradient(0, cy, kx, cy, new int[]{0xFFF7DC8A, 0xFFD9A83A}, null, Shader.TileMode.CLAMP));
        cv.drawRoundRect(new RectF(0, cy - rh, kx, cy + rh), rad, rad, p);
        p.setShader(null);
        float kr = Core.dp(getContext(), 7f);
        p.setShader(new RadialGradient(kx, cy, kr * 2.1f,
                new int[]{0x99FFF3C4, 0x33FFE9A8, 0x00FFE9A8}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        cv.drawCircle(kx, cy, kr * 2.1f, p);
        p.setShader(null);
        p.setColor(0xFFFFF7DA);
        cv.drawCircle(kx, cy, kr, p);
        p.setColor(0xFFE9C05A);
        cv.drawCircle(kx, cy, kr * 0.45f, p);
    }
}

/** زر التسبيح الدائري: قرص + حلقة ذهبية مزدوجة + الكلمة جوّه. */
class TapBtn extends View {
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);   // كلمة الذكر
    final Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);   // «اضغط»
    boolean night;
    boolean pressed;
    String word;
    PathArt art;

    TapBtn(Context c, boolean night, PathArt art, String word) {
        super(c);
        this.night = night;
        this.art = art;
        this.word = word;
        float d = c.getResources().getDisplayMetrics().scaledDensity;
        tp.setTypeface(Core.Q);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setTextSize(24f * d);
        tp.setColor(0xFFFFFDF6);
        tp.setSubpixelText(true);
        lp.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        lp.setTextAlign(Paint.Align.CENTER);
        lp.setTextSize(12.5f * d);
        lp.setColor(0xFFE9E2CE);
        lp.setSubpixelText(true);
        setClickable(true);
    }

    void setWord(String s) { word = s; invalidate(); }
    void setNight(boolean n) { night = n; invalidate(); }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN) {
            pressed = true;
            setScaleX(0.965f); setScaleY(0.965f);
            setTranslationY(Core.dp(getContext(), 5));
            invalidate();
        } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
            pressed = false;
            animate().scaleX(1f).scaleY(1f).translationY(0).setDuration(140).start();
            invalidate();
        }
        return super.onTouchEvent(e);
    }

    @Override protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float R = Math.min(w, h) / 2f - Core.dp(getContext(), 4f);
        float drop = Core.dp(getContext(), pressed ? 2f : 9f);

        // ظل ناعم واحد متدرّج: البطّة قاعدة على المشهد
        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(cx, cy + drop, R * 1.28f,
                new int[]{0x48000000, 0x22000000, 0x00000000}, new float[]{0.62f, 0.80f, 1f}, Shader.TileMode.CLAMP));
        cv.drawCircle(cx, cy + drop, R * 1.28f, p);
        p.setShader(null);

        // الحافة الذهبية
        p.setShader(null);
        p.setColor(0xFFB8912F);
        cv.drawCircle(cx, cy, R, p);

        // جسم الزر: تدرّج من فوق فاتح لتحت غامق = شكل كابّة بارزة
        float capR = R - Core.dp(getContext(), 3.2f);
        p.setShader(new RadialGradient(cx, cy - capR * 0.35f, capR * 1.45f,
                night ? (pressed ? new int[]{0xFF2B4A6E, 0xFF101F33} : new int[]{0xFF31567E, 0xFF14263C})
                      : (pressed ? new int[]{0xFF1F8A81, 0xFF0C4E4B} : new int[]{0xFF2FA79B, 0xFF10625E}),
                null, Shader.TileMode.CLAMP));
        cv.drawCircle(cx, cy, capR, p);
        p.setShader(null);

        // لمعة خفيفة أعلى الكابّة (تدرّج، مش دايرة مسطحة)
        p.setShader(new RadialGradient(cx, cy - capR * 0.44f, capR * 0.66f,
                new int[]{0x1FFFFFFF, 0x08FFFFFF, 0x00FFFFFF}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        cv.drawCircle(cx, cy - capR * 0.44f, capR * 0.66f, p);
        p.setShader(null);

        // النص: «اضغط» وبس، كبير وواضح
        float d = getResources().getDisplayMetrics().scaledDensity;
        float size = capR * 0.52f;
        if (size > 27f * d) size = 27f * d;
        lp.setTextSize(size);
        Paint.FontMetrics lm = lp.getFontMetrics();
        float maxW = capR * 1.5f;
        while (lp.measureText("اضغط") > maxW && size > 12f * d) { size -= 0.5f * d; lp.setTextSize(size); }
        lm = lp.getFontMetrics();
        cv.drawText("اضغط", cx, cy - (lm.ascent + lm.descent) / 2f, lp);
    }
}

class IconBtn extends View {
    static final int GEAR = 0, CLOSE = 1;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF r = new RectF();
    int kind;
    boolean night;

    IconBtn(Context c, int kind, boolean night) {
        super(c);
        this.kind = kind;
        this.night = night;
    }

    @Override protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        float rad = Core.dp(getContext(), 13f);
        r.set(0, 0, w, h);
        p.setStyle(Paint.Style.FILL);
        p.setColor(night ? 0xFF22343B : 0xFF32505A);
        cv.drawRoundRect(r, rad, rad, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Core.dp(getContext(), 0.9f));
        p.setColor(night ? 0x55A9BCBF : 0x66B9C9CB);
        cv.drawRoundRect(new RectF(0.5f, 0.5f, w - 0.5f, h - 0.5f), rad, rad, p);
        p.setStyle(Paint.Style.FILL);

        float cx = w / 2f, cy = h / 2f;
        p.setColor(0xFFEFF2EE);
        p.setStrokeCap(Paint.Cap.ROUND);
        if (kind == CLOSE) {
            float d = Core.dp(getContext(), 6.5f);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Core.dp(getContext(), 1.8f));
            cv.drawLine(cx - d, cy - d, cx + d, cy + d, p);
            cv.drawLine(cx + d, cy - d, cx - d, cy + d, p);
            p.setStyle(Paint.Style.FILL);
        } else {
            float ro = Core.dp(getContext(), 6.4f);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Core.dp(getContext(), 1.7f));
            cv.drawCircle(cx, cy, ro, p);
            p.setStrokeWidth(Core.dp(getContext(), 2.2f));
            for (int i = 0; i < 8; i++) {
                double a = Math.toRadians(i * 45);
                float x1 = cx + (float) (Math.cos(a) * (ro - Core.dp(getContext(), 0.5f)));
                float y1 = cy + (float) (Math.sin(a) * (ro - Core.dp(getContext(), 0.5f)));
                float x2 = cx + (float) (Math.cos(a) * (ro + Core.dp(getContext(), 1.9f)));
                float y2 = cy + (float) (Math.sin(a) * (ro + Core.dp(getContext(), 1.9f)));
                cv.drawLine(x1, y1, x2, y2, p);
            }
            p.setStyle(Paint.Style.FILL);
            cv.drawCircle(cx, cy, Core.dp(getContext(), 1.9f), p);
        }
    }
}

/** سطر نص واحد بالخط القرآني، مرسوم في النص بموضع رأسي مظبوط. */
class SceneText extends View {
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    String text = "";

    SceneText(Context c, float sp, int color, float shadowDp, int shadowColor) {
        super(c);
        p.setTypeface(Core.Q);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(sp * c.getResources().getDisplayMetrics().scaledDensity);
        p.setColor(color);
        if (shadowDp > 0f) p.setShadowLayer(Core.dp(c, shadowDp), 0, Core.dp(c, 1), shadowColor);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    void setText(String s) {
        text = s;
        invalidate();
    }

    @Override protected void onDraw(Canvas cv) {
        Paint.FontMetrics fm = p.getFontMetrics();
        float need = fm.descent - fm.ascent;
        float room = getHeight() - Core.dp(getContext(), 4);
        if (need > room) p.setTextSize(p.getTextSize() * room / need);
        fm = p.getFontMetrics();
        float base = getHeight() / 2f - (fm.ascent + fm.descent) / 2f + Core.dp(getContext(), 1.5f);
        cv.drawText(text, getWidth() / 2f, base, p);
    }
}

/** العدّاد: الرقم بالذهبي و«من ١٠٠» على شماله، والمجموع في النص. */
class PathCount extends View {
    final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    String value = "٠";
    String label = "من ١٠٠";

    PathCount(Context c) {
        super(c);
        float d = c.getResources().getDisplayMetrics().scaledDensity;
        big.setTypeface(Core.Q);
        big.setTextAlign(Paint.Align.RIGHT);
        big.setTextSize(30f * d);
        big.setColor(0xFFF3CE6A);
        big.setShadowLayer(Core.dp(c, 10), 0, 0, 0x55F3CE6A);
        small.setTypeface(Core.Q);
        small.setTextAlign(Paint.Align.LEFT);
        small.setTextSize(11.5f * d);
        small.setColor(0xFFCBD4CE);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    void setValue(String s) {
        value = s;
        invalidate();
    }

    @Override protected void onDraw(Canvas cv) {
        float cy = getHeight() / 2f;
        float gap = Core.dp(getContext(), 7f);
        float bw = big.measureText(value);
        float sw = small.measureText(label);
        float x0 = (getWidth() - (bw + gap + sw)) / 2f;
        Paint.FontMetrics fb = big.getFontMetrics();
        Paint.FontMetrics fs = small.getFontMetrics();
        float baseBig = cy - (fb.ascent + fb.descent) / 2f + Core.dp(getContext(), 1f);
        float baseSmall = cy - (fs.ascent + fs.descent) / 2f + Core.dp(getContext(), 4f);
        cv.drawText(value, x0 + bw, baseBig, big);
        cv.drawText(label, x0 + bw + gap, baseSmall, small);
    }
}
