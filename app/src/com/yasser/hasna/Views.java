package com.yasser.hasna;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.View;

class Ring extends View {
    int count = 0, target = 33;
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    Ring(Context c) { super(c); }

    void set(int c, int t) { count = c; target = t; invalidate(); }

    @Override protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) / 2f - Core.dp(getContext(), 8);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(Core.dp(getContext(), 10));
        p.setColor(Core.LINE);
        cv.drawCircle(cx, cy, r, p);
        float frac = target > 0 ? Math.min(1f, (float) count / (float) target) : 0f;
        p.setColor(Core.ACCENT);
        cv.drawArc(new RectF(cx - r, cy - r, cx + r, cy + r), -90f, 360f * frac, false, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Core.FB);
        p.setColor(Core.INK);
        p.setTextSize(Core.dp(getContext(), 54));
        cv.drawText(Data.ar(count), cx, cy + Core.dp(getContext(), 18), p);
        p.setTypeface(Core.F);
        p.setTextSize(Core.dp(getContext(), 11));
        p.setColor(Core.SUB);
        cv.drawText("من " + Data.ar(target), cx, cy + Core.dp(getContext(), 40), p);
    }
}

class QiblaView extends View implements SensorEventListener {
    double qibla;
    float heading = 0f;
    SensorManager sm;
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    QiblaView(Context c, double q) {
        super(c);
        qibla = q;
        sm = (SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        try {
            Sensor rot = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
            if (rot != null) sm.registerListener(this, rot, SensorManager.SENSOR_DELAY_UI);
            else sm.registerListener(this, sm.getDefaultSensor(Sensor.TYPE_ORIENTATION), SensorManager.SENSOR_DELAY_UI);
        } catch (Exception e) { }
    }

    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        try { sm.unregisterListener(this); } catch (Exception e) { }
    }

    public void onSensorChanged(SensorEvent e) {
        if (e.sensor.getType() == Sensor.TYPE_ROTATION_VECTOR) {
            float[] m = new float[9], o = new float[3];
            SensorManager.getRotationMatrixFromVector(m, e.values);
            SensorManager.getOrientation(m, o);
            heading = (float) ((Math.toDegrees(o[0]) + 360) % 360);
        } else {
            heading = (e.values[0] + 360) % 360;
        }
        invalidate();
    }

    public void onAccuracyChanged(Sensor s, int a) { }

    @Override protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) / 2f - Core.dp(getContext(), 6);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Core.dp(getContext(), 1));
        p.setColor(Core.LINE);
        cv.drawCircle(cx, cy, r, p);
        for (int d = 0; d < 360; d += 15) {
            double a = Math.toRadians(d);
            float x1 = cx + (float) (Math.cos(a) * (r - Core.dp(getContext(), 10)));
            float y1 = cy + (float) (Math.sin(a) * (r - Core.dp(getContext(), 10)));
            float x2 = cx + (float) (Math.cos(a) * r);
            float y2 = cy + (float) (Math.sin(a) * r);
            p.setStrokeWidth(d % 45 == 0 ? Core.dp(getContext(), 2) : Core.dp(getContext(), 1));
            p.setColor(d % 45 == 0 ? Core.SUB : Core.LINE);
            cv.drawLine(x1, y1, x2, y2, p);
        }
        double rel = Math.toRadians(qibla - heading - 90);
        float nx = cx + (float) (Math.cos(rel) * (r - Core.dp(getContext(), 24)));
        float ny = cy + (float) (Math.sin(rel) * (r - Core.dp(getContext(), 24)));
        p.setColor(Core.ACCENT);
        p.setStrokeWidth(Core.dp(getContext(), 3));
        p.setStrokeCap(Paint.Cap.ROUND);
        cv.drawLine(cx, cy, nx, ny, p);
        p.setStyle(Paint.Style.FILL);
        cv.drawCircle(nx, ny, Core.dp(getContext(), 6), p);
        p.setColor(Core.INK);
        cv.drawCircle(cx, cy, Core.dp(getContext(), 4), p);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Core.FB);
        p.setTextSize(Core.dp(getContext(), 15));
        p.setColor(Core.ACCENT);
        cv.drawText(Data.ar((int) Math.round(qibla)) + "°", cx, cy + Core.dp(getContext(), 30), p);
    }
}
