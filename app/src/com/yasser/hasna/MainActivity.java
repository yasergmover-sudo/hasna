package com.yasser.hasna;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayDeque;

public class MainActivity extends Activity {
    public static MainActivity current;
    public interface S { View build(); }

    FrameLayout content;
    LinearLayout navRow;
    final ArrayDeque<S> stack = new ArrayDeque<>();
    int tab = 0;
    final String[] NAV = {"القرآن", "الأذكار", "المواقيت", "السبحة", "المزيد"};

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        current = this;
        Core.init(this);
        LinearLayout root = Core.col(this);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(Core.BG);
        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        navRow = Core.row(this);
        navRow.setBackgroundColor(Core.BG);
        navRow.setPadding(0, Core.dp(this, 6), 0, Core.dp(this, 10));
        root.addView(navRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        Notify.channel(this);
        Notify.scheduleAll(this);
        if (Build.VERSION.SDK_INT >= 33) {
            try { requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1); } catch (Exception e) { }
        }
        setTab(0);
    }

    public S rootScreen(int i) {
        switch (i) {
            case 1: return () -> Screens.adhkarList(this);
            case 2: return () -> Screens.prayer(this);
            case 3: return () -> Screens.tasbih(this);
            case 4: return () -> Screens.more(this);
            default: return () -> Screens.quran(this);
        }
    }

    public void setTab(int i) {
        tab = i;
        stack.clear();
        stack.push(rootScreen(i));
        render();
    }

    public void open(S s) { stack.push(s); render(); }

    public void back() { if (stack.size() > 1) { stack.pop(); render(); } }

    public void rebuild() { if (!stack.isEmpty()) render(); }

    public void openReader(int s, int a) { open(() -> Screens.reader(this, s, a)); }

    public void openDhikr(int c, int i) { open(() -> Screens.dhikr(this, c, i)); }

    public void toggleTheme() {
        boolean next = !Core.dark;
        Core.p.edit().putString("theme", next ? "dark" : "light").apply();
        Core.setDark(next);
        render();
    }

    public void onDataReady() {
        if (!stack.isEmpty()) render();
    }

    void navUpdate() {
        navRow.removeAllViews();
        for (int i = 0; i < NAV.length; i++) {
            final int idx = i;
            TextView t = Core.tv(this, NAV[i], 10.5f, i == tab ? Core.ACCENT : Core.SUB, i == tab ? 700 : 400);
            t.setGravity(android.view.Gravity.CENTER);
            t.setPadding(0, Core.dp(this, 8), 0, Core.dp(this, 8));
            t.setOnClickListener(v -> setTab(idx));
            navRow.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
    }

    void render() {
        navUpdate();
        Window w = getWindow();
        w.setStatusBarColor(Core.BG);
        w.setNavigationBarColor(Core.BG);
        View dv = w.getDecorView();
        if (Build.VERSION.SDK_INT >= 23) {
            int flags = dv.getSystemUiVisibility();
            if (!Core.dark) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            dv.setSystemUiVisibility(flags);
        }
        content.removeAllViews();
        if (!Data.ready) {
            LinearLayout l = Core.col(this);
            l.setPadding(Core.dp(this, 24), Core.dp(this, 120), Core.dp(this, 24), 0);
            l.setBackgroundColor(Core.BG);
            TextView t = Core.tv(this, Data.failed ? "حصلت مشكلة في تحميل البيانات" : "جارٍ التحميل…", 16f, Core.SUB, 400);
            t.setGravity(android.view.Gravity.CENTER);
            l.addView(t);
            if (Data.failed) {
                TextView r = Core.button(this, "حاول تاني", true);
                r.setOnClickListener(v -> { Data.failed = false; Data.loadAsync(this); render(); });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Core.dp(this, 160), ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
                lp.topMargin = Core.dp(this, 16);
                l.addView(r, lp);
            }
            content.addView(l);
            return;
        }
        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Core.BG);
        sc.setFillViewport(true);
        View v;
        try {
            v = stack.peek().build();
        } catch (Throwable t) {
            LinearLayout e = Core.col(this);
            e.setPadding(Core.dp(this, 22), Core.dp(this, 60), Core.dp(this, 22), 0);
            e.setBackgroundColor(Core.BG);
            e.addView(Core.tv(this, "حصلت مشكلة في الشاشة دي", 16f, Core.INK, 700));
            TextView d = Core.tv(this, String.valueOf(t), 11f, Core.SUB, 400);
            Core.margin(d, 0, Core.dp(this, 8), 0, 0);
            e.addView(d);
            TextView b = Core.button(this, "رجوع", true);
            b.setOnClickListener(x -> back());
            Core.margin(b, 0, Core.dp(this, 16), 0, 0);
            e.addView(b);
            v = e;
        }
        sc.addView(v);
        content.addView(sc);
    }

    @Override public void onBackPressed() {
        if (stack.size() > 1) { back(); return; }
        if (tab != 0) { setTab(0); return; }
        super.onBackPressed();
    }

    public void toast(String s) {
        try { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); } catch (Exception e) { }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (current == this) current = null;
    }
}
