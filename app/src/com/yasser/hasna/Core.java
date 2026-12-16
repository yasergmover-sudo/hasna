package com.yasser.hasna;

import android.content.Context;
import android.os.Build;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Core {
    public static SharedPreferences p;
    public static boolean dark;
    public static int BG, INK, SUB, LINE, ACCENT, CHIP, SOFT, ONACCENT;
    public static Typeface F, FM, FB, Q;

    public static void init(Context c) {
        p = c.getSharedPreferences("hasna", Context.MODE_PRIVATE);
        F = Typeface.createFromAsset(c.getAssets(), "fonts/plex_regular.ttf");
        FM = Typeface.createFromAsset(c.getAssets(), "fonts/plex_medium.ttf");
        FB = Typeface.createFromAsset(c.getAssets(), "fonts/plex_bold.ttf");
        Q = Typeface.createFromAsset(c.getAssets(), "fonts/amiri_quran.ttf");
        applyTheme(c);
    }

    public static void applyTheme(Context c) {
        String t = p.getString("theme", "auto");
        boolean night;
        if (t.equals("dark")) night = true;
        else if (t.equals("light")) night = false;
        else night = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        setDark(night);
    }

    public static void setDark(boolean d) {
        dark = d;
        if (d) {
            BG = 0xFF0D1420; INK = 0xFFF3EFE6; SUB = 0xFF8E97A6; LINE = 0xFF1F2B3E;
            ACCENT = 0xFFD2AC5C; CHIP = 0xFF16233A; SOFT = 0xFF9FA8B6; ONACCENT = 0xFF1A1408;
        } else {
            BG = 0xFFFDFCF8; INK = 0xFF16233A; SUB = 0xFF77808F; LINE = 0xFFE8E3D6;
            ACCENT = 0xFFB8912F; CHIP = 0xFFF4F1E8; SOFT = 0xFF6A7280; ONACCENT = 0xFFFFFFFF;
        }
    }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static TextView tv(Context c, String s, float sp, int color, int weight) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(weight == 700 ? FB : (weight == 500 ? FM : F));
        // مساحة للنازل من الحروف والتشكيل، ومتنصغّرش النص بدل ما يتقص
        t.setIncludeFontPadding(true);
        t.setPadding(0, dp(c, 1f), 0, dp(c, 2f));
        if (s != null && s.length() <= 40 && sp >= 11f && Build.VERSION.SDK_INT >= 26) {
            t.setAutoSizeTextTypeUniformWithConfiguration(9, Math.max(10, (int) sp), 1,
                    android.util.TypedValue.COMPLEX_UNIT_SP);
        }
        return t;
    }

    public static TextView qtv(Context c, String s, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(Q);
        return t;
    }

    public static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static View spacer(Context c, int h) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, h)));
        return v;
    }

    public static View div(Context c) {
        View v = new View(c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.8f)));
        v.setLayoutParams(lp);
        v.setBackgroundColor(LINE);
        return v;
    }

    public static GradientDrawable bg(int color, int strokeColor, int radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        if (strokeColor != 0) g.setStroke(Math.max(1, dp(c, 0.8f)), strokeColor);
        return g;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = col(c);
        l.setBackground(bg(BG, LINE, 16, c));
        int pv = dp(c, 14);
        l.setPadding(pv, pv, pv, pv);
        return l;
    }

    public static TextView pill(Context c, String s, boolean accent) {
        TextView t = tv(c, s, 11f, accent ? ACCENT : SUB, accent ? 700 : 400);
        t.setBackground(bg(accent ? CHIP : 0x00000000, accent ? ACCENT : LINE, 999, c));
        int ph = dp(c, 10), pv = dp(c, 5);
        t.setPadding(ph, pv, ph, pv);
        return t;
    }

    public static TextView button(Context c, String s, boolean primary) {
        TextView t = tv(c, s, 14f, primary ? ONACCENT : INK, 700);
        t.setBackground(primary ? bg(ACCENT, 0, 14, c) : bg(0x00000000, LINE, 14, c));
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 16), dp(c, 13), dp(c, 16), dp(c, 13));
        return t;
    }

    public static TextView kicker(Context c, String s) {
        TextView t = tv(c, s, 10.5f, SUB, 400);
        t.setLetterSpacing(0.08f);
        return t;
    }

    public static void margin(View v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams p2 = (LinearLayout.LayoutParams) lp;
            p2.setMargins(l, t, r, b);
            v.setLayoutParams(p2);
        }
    }
}
