package com.yasser.hasna;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * مشهد الطريق: بيجمّع طبقات الفن (خلفية + سحاب + مسار) ويحرّكها مع كل خطوة.
 * مفيش رسم مشهد بالإيد هنا — الرسم كله من طبقات assets/path.
 */
public class PathView extends View {

    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    final RectF dst = new RectF();
    final RectF roadDst = new RectF();
    final float[] pt = new float[2];
    PathArt art;
    float shown;              // 0..1 جوه المرحلة
    int stepsInStage;
    ValueAnimator anim;
    long t0 = SystemClock.uptimeMillis();
    boolean animateScene;

    // السحاب: مكانه على المسار، حجمه، سرعة انزلاقه، مداه
    static final float[] CLOUD_T = {0.10f, 0.24f, 0.38f, 0.52f, 0.64f, 0.78f, 0.90f};
    static final float[] CLOUD_S = {1.00f, 0.86f, 0.70f, 0.56f, 0.44f, 0.36f, 0.30f};
    static final float[] CLOUD_SPEED = {0.009f, 0.012f, 0.016f, 0.021f, 0.027f, 0.011f, 0.014f};
    static final float[] CLOUD_AMP = {0.016f, 0.014f, 0.012f, 0.010f, 0.008f, 0.015f, 0.013f};
    static final float[] CLOUD_PH = {0.00f, 0.35f, 0.68f, 0.16f, 0.82f, 0.51f, 0.24f};
    static final float[] CLOUD_DX = {0f, 0.04f, -0.05f, 0.06f, -0.07f, 0.09f, -0.10f};

    public PathView(Context c) {
        super(c);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void setSteps(int steps, boolean animate) {
        stepsInStage = Math.max(0, Math.min(99, steps));
        float target = stepsInStage / 100f;
        if (!animate) {
            shown = target;
            invalidate();
            return;
        }
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(shown, target);
        anim.setDuration(280);
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(a -> {
            shown = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        animateScene = art != null && art.hasClouds();
        if (animateScene) postInvalidateOnAnimation();
    }

    @Override protected void onDetachedFromWindow() {
        animateScene = false;
        if (anim != null) anim.cancel();
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        if (w == 0 || h == 0) return;
        boolean night = Core.dark;
        if (art == null) art = PathArt.get(getContext());

        Bitmap bg = art == null ? null : art.bg(night);
        if (bg == null) {
            // مفيش طبقات لسه: خلفية مسطحة بس، من غير أي رسم مشهد
            p.setShader(null);
            p.setColor(night ? 0xFF04191C : 0xFF0A272F);
            cv.drawRect(0, 0, w, h, p);
            return;
        }

        // الخلفية بتتغطّى بالكامل وبزيد ٦٪ لسماح البارالاكس، وبتنزل شويّة مع الطلوع
        float sc = Math.max(w / (float) bg.getWidth(), h / (float) bg.getHeight()) * 1.06f;
        float dw = bg.getWidth() * sc, dh = bg.getHeight() * sc;
        float dx = (w - dw) / 2f;
        float dy = (h - dh) / 2f + shown * h * 0.05f;
        dst.set(dx, dy, dx + dw, dy + dh);
        p.setShader(null);
        p.setAlpha(255);
        cv.drawBitmap(bg, null, dst, p);

        // المسار بنفس مقياس الخلفية ومتثبّت على نفس خط الأرض
        Bitmap road = art.road(night);
        if (road != null) {
            float rw = road.getWidth() * sc, rh = road.getHeight() * sc;
            roadDst.set(dst.centerX() - rw / 2f, dst.bottom - rh, dst.centerX() + rw / 2f, dst.bottom);
            cv.drawBitmap(road, null, roadDst, p);
        } else {
            roadDst.set(dst);
        }

        // السحاب
        if (art.hasClouds()) {
            float time = (SystemClock.uptimeMillis() - t0) / 1000f;
            for (int i = 0; i < CLOUD_T.length; i++) {
                Bitmap cl = art.clouds[i % 4];
                if (cl == null) continue;
                if (!art.pos(CLOUD_T[i], roadDst, pt)) break;
                float drift = (float) Math.sin(2 * Math.PI * (time * CLOUD_SPEED[i] + CLOUD_PH[i])) * CLOUD_AMP[i] * w;
                float cw = cl.getWidth() * sc * CLOUD_S[i];   // بمقاس المصمم نفسه
                float ch = cl.getHeight() * sc * CLOUD_S[i];
                float cx = pt[0] + drift + CLOUD_DX[i] * w;
                float cy = pt[1];
                p.setAlpha(255);
                cv.drawBitmap(cl, null, new RectF(cx - cw / 2f, cy - ch / 2f, cx + cw / 2f, cy + ch / 2f), p);
            }
            p.setAlpha(255);
        }

        // علامة السالك على المسار
        // العلامة بتتحرك في الجزء الظاهر من المسار (فوق الزرار وتحت الكارت)
        if (art.pos(0.42f + shown * 0.58f, roadDst, pt)) {
            float r = h * 0.045f;
            p.setShader(new RadialGradient(pt[0], pt[1], r,
                    new int[]{0x77C9A227, 0x33C9A227, 0x00C9A227}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            cv.drawCircle(pt[0], pt[1], r, p);
            p.setShader(null);
            p.setColor(0xFF9A7418);
            cv.drawCircle(pt[0], pt[1], r * 0.34f, p);
            p.setColor(0xFFD9A83A);
            cv.drawCircle(pt[0], pt[1], r * 0.27f, p);
            p.setColor(0xFFFFFDF4);
            cv.drawCircle(pt[0], pt[1], r * 0.13f, p);
        }

        if (animateScene && isAttachedToWindow()) postInvalidateOnAnimation();
    }
}
