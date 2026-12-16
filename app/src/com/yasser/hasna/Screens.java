package com.yasser.hasna;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Date;
import java.util.List;
import java.util.LinkedHashMap;

public class Screens {

    public static boolean JUSTIFY = false;

    static int P(Context c) { return Core.dp(c, 22); }

    public static LinearLayout page(Context c) {
        LinearLayout l = Core.col(c);
        l.setPadding(P(c), Core.dp(c, 14), P(c), Core.dp(c, 34));
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }

    static View header(MainActivity a, String kicker, String title, boolean back) {
        LinearLayout h = Core.col(a);
        LinearLayout top = Core.row(a);
        if (back) {
            TextView b = Core.tv(a, "رجوع", 12f, Core.SUB, 400);
            b.setOnClickListener(v -> a.back());
            top.addView(b);
        }
        TextView t = Core.tv(a, "حسنة", 10.5f, Core.SUB, 400);
        t.setLetterSpacing(0.1f);
        if (!back) top.addView(t);
        View flex = new View(a);
        top.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));
        TextView th = Core.tv(a, Core.dark ? "فاتح" : "داكن", 11.5f, Core.ACCENT, 700);
        th.setBackground(Core.bg(0x00000000, Core.LINE, 999, a));
        th.setPadding(Core.dp(a, 12), Core.dp(a, 6), Core.dp(a, 12), Core.dp(a, 6));
        th.setOnClickListener(v -> a.toggleTheme());
        top.addView(th);
        h.addView(top);
        if (kicker != null && kicker.length() > 0) {
            TextView k = Core.kicker(a, kicker);
            Core.margin(k, 0, Core.dp(a, 12), 0, 0);
            h.addView(k);
        }
        TextView ti = Core.tv(a, title, 26f, Core.INK, 700);
        ti.setLetterSpacing(-0.02f);
        Core.margin(ti, 0, Core.dp(a, 3), 0, 0);
        h.addView(ti);
        return h;
    }

    static TextView chip(Context c, String s, boolean on) {
        TextView t = Core.tv(c, s, 12f, on ? Core.ACCENT : Core.SUB, on ? 700 : 400);
        t.setBackground(Core.bg(0x00000000, on ? Core.ACCENT : Core.LINE, 999, c));
        t.setPadding(Core.dp(c, 13), Core.dp(c, 6), Core.dp(c, 13), Core.dp(c, 6));
        return t;
    }

    static void rowDivider(LinearLayout parent, Context c) {
        parent.addView(Core.div(c));
    }

    static LinearLayout listRow(Context c, String num, String title, String meta, String right) {
        LinearLayout r = Core.row(c);
        r.setPadding(0, Core.dp(c, 13), 0, Core.dp(c, 13));
        if (num != null) {
            TextView n = Core.tv(c, num, 13f, Core.SUB, 400);
            n.setWidth(Core.dp(c, 26));
            n.setGravity(Gravity.CENTER);
            r.addView(n);
            Core.margin(n, Core.dp(c, 4), 0, Core.dp(c, 8), 0);
        }
        LinearLayout m = Core.col(c);
        TextView t = Core.tv(c, title, 16.5f, Core.INK, 500);
        m.addView(t);
        if (meta != null) {
            TextView d = Core.tv(c, meta, 10.5f, Core.SUB, 400);
            Core.margin(d, 0, Core.dp(c, 2), 0, 0);
            m.addView(d);
        }
        r.addView(m, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (right != null) {
            TextView rt = Core.tv(c, right, 10.5f, Core.ACCENT, 700);
            r.addView(rt);
        }
        return r;
    }

    // ---------------- القرآن ----------------
    static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, weight);
        return p;
    }

    public static View quran(final MainActivity a) {
        final LinearLayout root = page(a);

        // شريط علوي
        LinearLayout top = Core.row(a);
        LinearLayout brand = Core.col(a);
        brand.addView(Core.tv(a, "حسنة", 13.5f, Core.INK, 700));
        TextView hj = Core.tv(a, hijri(), 10f, Core.SUB, 400);
        Core.margin(hj, 0, Core.dp(a, 2), 0, 0);
        brand.addView(hj);
        top.addView(brand);
        top.addView(new View(a), lp(0, 1, 1f));
        TextView th = Core.tv(a, Core.dark ? "فاتح" : "داكن", 11f, Core.ACCENT, 700);
        th.setBackground(Core.bg(0x00000000, Core.LINE, 999, a));
        th.setPadding(Core.dp(a, 13), Core.dp(a, 6), Core.dp(a, 13), Core.dp(a, 6));
        th.setOnClickListener(v -> a.toggleTheme());
        top.addView(th);
        root.addView(top);

        // متابعة القراءة
        final int ls = Core.p.getInt("last_s", 1), la = Core.p.getInt("last_a", 1);
        LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 18), 0, 0);
        LinearLayout r1 = Core.row(a);
        LinearLayout col1 = Core.col(a);
        col1.addView(Core.kicker(a, "متابعة القراءة"));
        TextView nm = Core.tv(a, Data.surahName(ls), 20f, Core.INK, 700);
        Core.margin(nm, 0, Core.dp(a, 4), 0, 0);
        col1.addView(nm);
        TextView meta = Core.tv(a, "الآية " + Data.ar(la) + " من " + Data.ar(Data.ayahCount(ls)), 11f, Core.SUB, 400);
        Core.margin(meta, 0, Core.dp(a, 3), 0, 0);
        col1.addView(meta);
        r1.addView(col1);
        r1.addView(new View(a), lp(0, 1, 1f));
        TextView go = Core.tv(a, "كمّل", 12.5f, Core.ONACCENT, 700);
        go.setBackground(Core.bg(Core.ACCENT, 0, 999, a));
        go.setPadding(Core.dp(a, 18), Core.dp(a, 9), Core.dp(a, 18), Core.dp(a, 9));
        go.setOnClickListener(v -> a.openReader(Core.p.getInt("last_s", 1), Core.p.getInt("last_a", 1)));
        r1.addView(go);
        card.addView(r1);
        LinearLayout bar = Core.row(a);
        bar.setBackground(Core.bg(Core.LINE, 0, 999, a));
        Core.margin(bar, 0, Core.dp(a, 14), 0, 0);
        float frac = Math.max(0.02f, Math.min(1f, la / (float) Math.max(1, Data.ayahCount(ls))));
        View fill = new View(a);
        fill.setBackground(Core.bg(Core.ACCENT, 0, 999, a));
        bar.addView(fill, lp(0, Core.dp(a, 5), frac));
        bar.addView(new View(a), lp(0, Core.dp(a, 5), 1f - frac));
        card.addView(bar);
        root.addView(card);

        // بحث
        LinearLayout sf = Core.row(a);
        sf.setBackground(Core.bg(Core.BG, Core.LINE, 14, a));
        sf.setPadding(Core.dp(a, 14), Core.dp(a, 2), Core.dp(a, 14), Core.dp(a, 2));
        Core.margin(sf, 0, Core.dp(a, 14), 0, 0);
        TextView mag = Core.tv(a, "⌕", 17f, Core.ACCENT, 700);
        Core.margin(mag, 0, 0, Core.dp(a, 10), 0);
        sf.addView(mag);
        final EditText et = new EditText(a);
        et.setHint("ابحث في القرآن كله");
        et.setTypeface(Core.F);
        et.setTextSize(13.5f);
        et.setHintTextColor(Core.SUB);
        et.setTextColor(Core.INK);
        et.setBackground(null);
        et.setPadding(0, Core.dp(a, 9), 0, Core.dp(a, 9));
        sf.addView(et, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(sf);

        final LinearLayout results = Core.col(a);
        final LinearLayout list = Core.col(a);
        Core.margin(list, 0, Core.dp(a, 6), 0, 0);
        final LinearLayout res = results;
        root.addView(res);

        LinearLayout secHead = Core.row(a);
        Core.margin(secHead, 0, Core.dp(a, 22), 0, 0);
        secHead.addView(Core.tv(a, "السور", 13f, Core.INK, 700));
        secHead.addView(new View(a), lp(0, 1, 1f));
        secHead.addView(Core.tv(a, "١١٤ سورة", 10.5f, Core.SUB, 400));
        root.addView(secHead);
        Core.margin(list, 0, Core.dp(a, 2), 0, 0);
        root.addView(list);

        fillSurahs(a, list, results, null);
        et.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
            public void onTextChanged(CharSequence s, int x, int y, int z) { }
            public void afterTextChanged(Editable s) {
                String q = s.toString().trim();
                if (q.length() < 2) { fillSurahs(a, list, res, null); return; }
                list.removeAllViews();
                res.removeAllViews();
                List<int[]> hits = Data.searchQuran(q);
                if (hits.isEmpty()) {
                    TextView t = Core.tv(a, "مفيش نتايج — جرّب كلمة أقصر", 13f, Core.SUB, 400);
                    Core.margin(t, 0, Core.dp(a, 20), 0, 0);
                    res.addView(t);
                    return;
                }
                for (int i = 0; i < hits.size(); i++) {
                    final int s2 = hits.get(i)[0], a2 = hits.get(i)[1];
                    String txt = Data.ayah(s2, a2);
                    if (txt.length() > 90) txt = txt.substring(0, 90) + "…";
                    LinearLayout r = listRow(a, Data.ar(s2), "سورة " + Data.surahName(s2), "الآية " + Data.ar(a2) + " · " + txt, "فتح");
                    r.setOnClickListener(v -> a.openReader(s2, a2));
                    res.addView(r);
                    res.addView(Core.div(a));
                }
            }
        });
        return root;
    }

    static void fillSurahs(final MainActivity a, LinearLayout list, LinearLayout res, String filter) {
        list.removeAllViews();
        res.removeAllViews();
        int last = Core.p.getInt("last_s", 1);
        for (int i = 1; i <= 114; i++) {
            final int s = i;
            LinearLayout r = Core.row(a);
            r.setPadding(0, Core.dp(a, 11), 0, Core.dp(a, 11));
            TextView n = Core.tv(a, Data.ar(i), 11.5f, i == last ? Core.ACCENT : Core.SUB, 700);
            n.setGravity(Gravity.CENTER);
            n.setBackground(Core.bg(i == last ? 0x00000000 : Core.CHIP, i == last ? Core.ACCENT : 0, 999, a));
            int sz = Core.dp(a, 30);
            n.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
            r.addView(n);
            LinearLayout m = Core.col(a);
            Core.margin(m, Core.dp(a, 12), 0, 0, 0);
            m.addView(Core.tv(a, Data.surahName(i), 15.5f, Core.INK, 500));
            TextView mm = Core.tv(a, Data.surahType(i) + " · " + Data.ayahCountText(Data.ayahCount(i)), 10.5f, Core.SUB, 400);
            Core.margin(mm, 0, Core.dp(a, 2), 0, 0);
            m.addView(mm);
            r.addView(m);
            r.addView(new View(a), lp(0, 1, 1f));
            r.addView(Core.tv(a, "›", 17f, Core.SUB, 400)); // › mirrors to a left chevron in RTL
            r.setOnClickListener(v -> a.openReader(s, 1));
            list.addView(r);
            list.addView(Core.div(a));
        }
    }

    // ---------------- القراءة ----------------
    public static View reader(final MainActivity a, final int s, final int startAyah) {
        final LinearLayout root = page(a);
        LinearLayout top = Core.row(a);
        TextView back = Core.tv(a, "رجوع", 12f, Core.SUB, 400);
        back.setOnClickListener(v -> a.back());
        top.addView(back);
        View f1 = new View(a);
        top.addView(f1, new LinearLayout.LayoutParams(0, 1, 1f));
        top.addView(Core.tv(a, Data.surahName(s), 13.5f, Core.INK, 700));
        View f2 = new View(a);
        top.addView(f2, new LinearLayout.LayoutParams(0, 1, 1f));
        top.addView(Core.tv(a, "الآية " + Data.ar(startAyah) + " من " + Data.ar(Data.ayahCount(s)), 11.5f, Core.SUB, 400));
        root.addView(top);

        final LinearLayout tabs = Core.row(a);
        Core.margin(tabs, 0, Core.dp(a, 14), 0, 0);
        final TextView tRead = chip(a, "قراءة", true), tTaf = chip(a, "تفسير", false);
        tabs.addView(tRead);
        Core.margin(tRead, 0, 0, Core.dp(a, 8), 0);
        tabs.addView(tTaf);
        View flex = new View(a);
        tabs.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));
        final TextView dl = Core.tv(a, Audio.downloaded(a, s) >= Data.ayahCount(s) ? "محمّلة" : "تحميل", 11.5f, Core.ACCENT, 700);
        Core.margin(dl, 0, 0, Core.dp(a, 12), 0);
        tabs.addView(dl);
        final TextView fs = Core.tv(a, "أ−  أ+", 12f, Core.ACCENT, 700);
        tabs.addView(fs);
        TextView playAll = Core.tv(a, "▶ تلاوة", 11.5f, Core.ACCENT, 700);
        Core.margin(playAll, 0, 0, Core.dp(a, 12), 0);
        playAll.setOnClickListener(v -> a.open(() -> Screens.player(a, s)));
        tabs.addView(playAll);
        root.addView(tabs);

        final LinearLayout body = Core.col(a);
        Core.margin(body, 0, Core.dp(a, 14), 0, 0);
        root.addView(body);

        final float[] size = {Core.p.getInt("font", 23)};
        final int[] cur = {startAyah};
        final Runnable[] render = new Runnable[1];
        final boolean[] tafsirMode = {false};
        render[0] = () -> {
            body.removeAllViews();
            Core.p.edit().putInt("last_s", s).putInt("last_a", startAyah).putInt("page", Data.pageOf(s, startAyah)).apply();
            if (tafsirMode[0]) {
                String t = Data.tafsirOf(s, a);
                LinearLayout card = Core.card(a);
                card.addView(Core.kicker(a, "التفسير الميسر"));
                TextView tx = Core.tv(a, t.length() > 0 ? t : "التفسير مش متاح للسورة دي", 14f, Core.INK, 400);
                tx.setLineSpacing(Core.dp(a, 6), 1f);
                Core.margin(tx, 0, Core.dp(a, 8), 0, 0);
                card.addView(tx);
                TextView src = Core.tv(a, "المصدر: التفسير الميسر — مجمع الملك فهد", 10f, Core.SUB, 400);
                Core.margin(src, 0, Core.dp(a, 10), 0, 0);
                card.addView(src);
                body.addView(card);
                return;
            }
            int n = Data.ayahCount(s);
            for (int i = 1; i <= n; i++) {
                final int idx = i;
                LinearLayout line = Core.row(a);
                line.setPadding(0, Core.dp(a, 8), 0, Core.dp(a, 10));
                String ayahText = Data.ayah(s, i);
                String mark = "\u00A0\u2066\uFD3F" + Data.ar(i) + "\uFD3E\u2069";
                android.text.SpannableString span = new android.text.SpannableString(ayahText + mark);
                int st0 = ayahText.length();
                span.setSpan(new android.text.style.RelativeSizeSpan(0.62f), st0, span.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                span.setSpan(new android.text.style.ForegroundColorSpan(Core.ACCENT), st0, span.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                span.setSpan(new android.text.style.SuperscriptSpan(), st0, span.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                TextView t = Core.qtv(a, "", size[0], Core.INK);
                t.setText(span);
                t.setLineSpacing(0, 1.45f);
                t.setTextDirection(View.TEXT_DIRECTION_RTL);
                t.setGravity(Gravity.RIGHT);
                t.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY);
                if (JUSTIFY) {
                    try { t.setJustificationMode(android.text.Layout.JUSTIFICATION_MODE_INTER_WORD); } catch (Throwable th) { }
                }
                t.setOnClickListener(v -> {
                    cur[0] = idx;
                    if (Audio.available(a)) {
                        PlaybackService.play(a, s, idx);
                        a.toast("بيتشغّل: " + Data.surahName(s) + " · " + Data.ar(idx));
                    } else {
                        PlaybackService.playSurah(a, s);
                        a.toast("القارئ ده مالوش تلاوة آية-آية — بنشغّل السورة كاملة");
                    }
                });
                final TextView[] stRef = new TextView[1];
                t.setOnLongClickListener(v -> {
                    String[] opts = {"تفسير الآية", "نسخ الآية", "مشاركة كنص", "مشاركة كصورة", "المفضلة"};
                    new AlertDialog.Builder(a).setTitle("سورة " + Data.surahName(s) + " · " + Data.ar(idx))
                            .setItems(opts, (d, w) -> {
                                if (w == 0) a.open(() -> Screens.ayahTafsir(a, s, idx));
                                else if (w == 1) Share.copy(a, s, idx);
                                else if (w == 2) Share.asText(a, s, idx);
                                else if (w == 3) Share.asImage(a, s, idx);
                                else {
                                    java.util.Set<String> set = new java.util.HashSet<String>(Core.p.getStringSet("fav", new java.util.HashSet<String>()));
                                    String key = s + ":" + idx;
                                    boolean on;
                                    if (set.contains(key)) { set.remove(key); on = false; } else { set.add(key); on = true; }
                                    Core.p.edit().putStringSet("fav", set).apply();
                                    if (stRef[0] != null) stRef[0].setText(on ? "★" : "☆");
                                }
                            }).show();
                    return true;
                });
                line.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                final boolean fav = Core.p.getStringSet("fav", new java.util.HashSet<String>()).contains(s + ":" + idx);
                final TextView star = Core.tv(a, fav ? "★" : "☆", 15f, Core.ACCENT, 400);
                stRef[0] = star;
                star.setPadding(Core.dp(a, 8), Core.dp(a, 4), Core.dp(a, 4), Core.dp(a, 4));
                star.setOnClickListener(v -> {
                    java.util.Set<String> set = new java.util.HashSet<String>(Core.p.getStringSet("fav", new java.util.HashSet<String>()));
                    String key = s + ":" + idx;
                    boolean on;
                    if (set.contains(key)) { set.remove(key); on = false; } else { set.add(key); on = true; }
                    Core.p.edit().putStringSet("fav", set).apply();
                    star.setText(on ? "★" : "☆");
                });
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                slp.gravity = Gravity.TOP;
                star.setLayoutParams(slp);
                line.addView(star);
                body.addView(line);
                body.addView(Core.div(a));
            }
            LinearLayout foot = Core.row(a);
            Core.margin(foot, 0, Core.dp(a, 12), 0, 0);
            foot.addView(Core.tv(a, "نهاية السورة", 11.5f, Core.SUB, 400));
            View f3 = new View(a);
            foot.addView(f3, new LinearLayout.LayoutParams(0, 1, 1f));
            if (s < 114) {
                TextView nx = Core.tv(a, "التالي: " + Data.surahName(s + 1) + " ›", 11.5f, Core.ACCENT, 700);
                nx.setOnClickListener(v -> a.openReader(s + 1, 1));
                foot.addView(nx);
            }
            body.addView(foot);
        };
        render[0].run();

        tRead.setOnClickListener(v -> {
            tafsirMode[0] = false;
            tRead.setBackground(Core.bg(0x00000000, Core.ACCENT, 999, a));
            tRead.setTextColor(Core.ACCENT);
            tTaf.setBackground(Core.bg(0x00000000, Core.LINE, 999, a));
            tTaf.setTextColor(Core.SUB);
            render[0].run();
        });
        tTaf.setOnClickListener(v -> {
            tafsirMode[0] = true;
            tTaf.setBackground(Core.bg(0x00000000, Core.ACCENT, 999, a));
            tTaf.setTextColor(Core.ACCENT);
            tRead.setBackground(Core.bg(0x00000000, Core.LINE, 999, a));
            tRead.setTextColor(Core.SUB);
            render[0].run();
        });
        fs.setOnClickListener(v -> {
            size[0] = size[0] >= 30 ? 18 : size[0] + 3;
            Core.p.edit().putInt("font", (int) size[0]).apply();
            render[0].run();
        });
        dl.setOnClickListener(v -> {
            if (!Audio.available(a)) {
                a.toast("التحميل متاح للقرّاء اللي عليهم «آية آية» بس — القارئ ده تلاوة كاملة");
                return;
            }
            a.toast("بينزّل تلاوة السورة…");
            Audio.downloadSurah(a, s, () -> a.runOnUiThread(() -> {
                a.toast("خلص التحميل — التلاوة شغالة أوفلاين");
                dl.setText("محمّلة");
            }));
        });
        return root;
    }

    // ---------------- الأذكار ----------------
    public static View adhkarList(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "حصن المسلم", "الأذكار", false));
        TextView sub = Core.tv(a, Data.ar(Data.adhkarCats.length()) + " باباً · مع الفائدة والدليل", 12f, Core.SUB, 400);
        LinearLayout pathCard = Core.card(a);
        Core.margin(pathCard, 0, Core.dp(a, 12), 0, 0);
        pathCard.addView(Core.kicker(a, "تسبيح بمشي"));
        pathCard.addView(Core.tv(a, "الطريق · ١٠ مراحل", 15f, Core.INK, 700));
        pathCard.setOnClickListener(v -> a.open(() -> Screens.path(a)));
        root.addView(pathCard);
        Core.margin(sub, 0, Core.dp(a, 7), 0, 0);
        root.addView(sub);
        try {
            for (int i = 0; i < Data.adhkarCats.length(); i++) {
                JSONObject cat = Data.adhkarCats.getJSONObject(i);
                final int idx = i;
                int n = cat.getJSONArray("i").length();
                String meta = Data.dhikrCount(n) + " · بالفائدة والدليل";
                LinearLayout r = listRow(a, Data.ar(i + 1), cat.getString("n"), meta, null);
                r.setOnClickListener(v -> a.openDhikr(idx, 0));
                Core.margin(r, 0, Core.dp(a, i < 2 ? 10 : 0), 0, 0);
                root.addView(r);
                root.addView(Core.div(a));
            }
        } catch (Exception e) { }
        return root;
    }

    public static View dhikr(final MainActivity a, final int catIdx, final int itemIdx) {
        final LinearLayout root = page(a);
        try {
            JSONObject cat = Data.adhkarCats.getJSONObject(catIdx);
            final JSONArray items = cat.getJSONArray("i");
            final JSONObject it = items.getJSONObject(itemIdx);
            LinearLayout top = Core.row(a);
            TextView back = Core.tv(a, "رجوع", 12f, Core.SUB, 400);
            back.setOnClickListener(v -> a.back());
            top.addView(back);
            View f = new View(a);
            top.addView(f, new LinearLayout.LayoutParams(0, 1, 1f));
            top.addView(Core.tv(a, Data.ar(itemIdx + 1) + " من " + Data.ar(items.length()), 11.5f, Core.SUB, 400));
            root.addView(top);
            TextView k = Core.kicker(a, cat.getString("n"));
            Core.margin(k, 0, Core.dp(a, 14), 0, 0);
            root.addView(k);
            LinearLayout body = Core.card(a);
            Core.margin(body, 0, Core.dp(a, 12), 0, 0);
            TextView t = Core.qtv(a, it.getString("t"), 19f, Core.INK);
            t.setLineSpacing(0, 1.4f);
            t.setSingleLine(false);
            t.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY);
            t.setPadding(Core.dp(a, 2), 0, Core.dp(a, 2), 0);
            t.setTextDirection(View.TEXT_DIRECTION_RTL);
            body.addView(t);
            if (it.has("f")) block(a, body, "الفائدة", it.getString("f"));
            if (it.has("h")) block(a, body, "شرح المفردات", it.getString("h"));
            if (it.has("d")) block(a, body, "الدليل", it.getString("d"));
            if (!it.has("f") && !it.has("d")) {
                TextView note = Core.tv(a, "الذكر ده مش من أذكار الصباح والمساء اللي عندنا فائدتها ودليلها موثّقين — بنعرض النص بس.", 10.5f, Core.SUB, 400);
                Core.margin(note, 0, Core.dp(a, 10), 0, 0);
                body.addView(note);
            }
            root.addView(body);
            LinearLayout acts = Core.row(a);
            Core.margin(acts, 0, Core.dp(a, 14), 0, 0);
            TextView cpy = Core.pill(a, "نسخ", false);
            cpy.setOnClickListener(v -> {
                try {
                    android.content.ClipboardManager cm = (android.content.ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("حسنة", it.getString("t")));
                    a.toast("اتنسخ");
                } catch (Exception e) { }
            });
            acts.addView(cpy);
            TextView shr = Core.pill(a, "مشاركة", true);
            Core.margin(shr, Core.dp(a, 8), 0, 0, 0);
            shr.setOnClickListener(v -> {
                try {
                    android.content.Intent i2 = new android.content.Intent(android.content.Intent.ACTION_SEND);
                    i2.setType("text/plain");
                    i2.putExtra(android.content.Intent.EXTRA_TEXT, it.getString("t"));
                    a.startActivity(android.content.Intent.createChooser(i2, "مشاركة الذكر"));
                } catch (Exception e) { }
            });
            acts.addView(shr);
            root.addView(acts);
            final int target = it.optInt("c", 1);
            final int[] count = {Core.p.getInt("dh_" + catIdx + "_" + itemIdx, 0)};
            LinearLayout cnt = Core.col(a);
            Core.margin(cnt, 0, Core.dp(a, 20), 0, 0);
            final TextView num = Core.tv(a, "من " + Data.ar(target), 12f, Core.SUB, 500);
            num.setGravity(Gravity.CENTER);
            noAuto(num);
            final TextView big = Core.tv(a, Data.ar(count[0]), 40f, Core.ACCENT, 700);
            big.setGravity(Gravity.CENTER);
            noAuto(big);
            LinearLayout tap = Core.col(a);
            tap.setBackground(Core.bg(0x00000000, Core.ACCENT, 999, a));
            tap.setPadding(0, Core.dp(a, 12), 0, Core.dp(a, 12));
            int ring = Core.dp(a, 150);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ring, ring);
            rlp.gravity = Gravity.CENTER_HORIZONTAL;
            Core.margin(tap, 0, Core.dp(a, 10), 0, 0);
            tap.setLayoutParams(rlp);
            tap.setGravity(Gravity.CENTER);
            tap.addView(big);
            tap.addView(num);
            final TextView hint = Core.tv(a, count[0] == 0 ? "لم تسبّح بعد" : "اضغط للتسبيح", 10.5f, Core.SUB, 400);
            hint.setGravity(Gravity.CENTER);
            noAuto(hint);
            Core.margin(hint, 0, Core.dp(a, 6), 0, 0);
            tap.addView(hint);
            root.addView(tap);
            LinearLayout btns = Core.row(a);
            Core.margin(btns, 0, Core.dp(a, 12), 0, 0);
            final TextView go = Core.button(a, count[0] >= target ? "التالي" : "سبّحت", true);
            btns.addView(go, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            root.addView(btns);
            tap.setOnClickListener(v -> go.performClick());
            go.setOnClickListener(v -> {
                if (count[0] >= target) {
                    if (itemIdx + 1 < items.length()) a.openDhikr(catIdx, itemIdx + 1);
                    else a.toast("خلصت الباب ده");
                    return;
                }
                count[0]++;
                Core.p.edit().putInt("dh_" + catIdx + "_" + itemIdx, count[0]).apply();
                big.setText(Data.ar(count[0]));
                hint.setText("اضغط للتسبيح");
                if (count[0] >= target) {
                    go.setText("التالي");
                    a.toast("تم");
                }
            });
            TextView reset = Core.tv(a, "تصفير العدّاد", 11f, Core.SUB, 400);
            Core.margin(reset, 0, Core.dp(a, 12), 0, 0);
            reset.setOnClickListener(v -> {
                count[0] = 0;
                Core.p.edit().putInt("dh_" + catIdx + "_" + itemIdx, 0).apply();
                big.setText(Data.ar(0));
                go.setText("عدّ");
            });
            root.addView(reset);
        } catch (Exception e) { }
        return root;
    }

    /** الأرقام الكبيرة جوّه صندوق بارتفاع ثابت: لازم نقفل الـauto-size عشان ماياكلش ارتفاع العناصر التانية. */
    static void noAuto(TextView t) {
        if (android.os.Build.VERSION.SDK_INT >= 26) t.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE);
    }

    static void block(Context c, LinearLayout parent, String label, String text) {
        TextView l = Core.tv(c, label, 10f, Core.ACCENT, 700);
        l.setLetterSpacing(0.14f);
        Core.margin(l, 0, Core.dp(c, 14), 0, 0);
        parent.addView(l);
        TextView t = Core.tv(c, text, 13f, Core.SOFT, 400);
        t.setLineSpacing(Core.dp(c, 5), 1f);
        Core.margin(t, 0, Core.dp(c, 5), 0, 0);
        parent.addView(t);
    }
    // ---------------- السبحة ----------------
    public static View tasbih(final MainActivity a) {
        final LinearLayout root = page(a);
        root.addView(header(a, "بدون اهتزاز", "السبحة", false));
        final int target0 = Core.p.getInt("tasbih_target", 33);
        final int[] count = {Core.p.getInt("tasbih_count", 0)};
        final Ring ring = new Ring(a);
        LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(Core.dp(a, 250), Core.dp(a, 250));
        rl.gravity = Gravity.CENTER_HORIZONTAL;
        ring.setLayoutParams(rl);
        Core.margin(ring, 0, Core.dp(a, 24), 0, 0);
        ring.set(count[0], target0);
        root.addView(ring);
        final TextView meta = Core.tv(a, "الهدف: " + Data.ar(target0) + " · إجمالي اليوم: " + Data.ar(Core.p.getInt("tasbih_today", 0)), 11.5f, Core.SUB, 400);
        meta.setGravity(Gravity.CENTER);
        Core.margin(meta, 0, Core.dp(a, 12), 0, 0);
        root.addView(meta);
        LinearLayout taps = Core.row(a);
        taps.setGravity(Gravity.CENTER);
        Core.margin(taps, 0, Core.dp(a, 16), 0, 0);
        TextView minus = Core.button(a, "−", false);
        minus.setTextSize(20f);
        minus.setWidth(Core.dp(a, 54));
        TextView plus = Core.button(a, "اضغط للتسبيح", true);
        Core.margin(plus, Core.dp(a, 10), 0, Core.dp(a, 10), 0);
        TextView reset = Core.button(a, "تصفير", false);
        reset.setWidth(Core.dp(a, 54));
        taps.addView(minus); taps.addView(plus); taps.addView(reset);
        root.addView(taps);
        plus.setOnClickListener(v -> {
            count[0]++;
            Core.p.edit().putInt("tasbih_count", count[0]).putInt("tasbih_today", Core.p.getInt("tasbih_today", 0) + 1).apply();
            ring.set(count[0], Core.p.getInt("tasbih_target", 33));
            meta.setText("الهدف: " + Data.ar(Core.p.getInt("tasbih_target", 33)) + " · إجمالي اليوم: " + Data.ar(Core.p.getInt("tasbih_today", 0)));
        });
        minus.setOnClickListener(v -> {
            if (count[0] > 0) count[0]--;
            Core.p.edit().putInt("tasbih_count", count[0]).apply();
            ring.set(count[0], Core.p.getInt("tasbih_target", 33));
        });
        reset.setOnClickListener(v -> {
            count[0] = 0;
            Core.p.edit().putInt("tasbih_count", 0).apply();
            ring.set(0, Core.p.getInt("tasbih_target", 33));
        });
        LinearLayout targets = Core.row(a);
        targets.setGravity(Gravity.CENTER);
        Core.margin(targets, 0, Core.dp(a, 20), 0, 0);
        int[] vals = {33, 99, 100};
        for (int i = 0; i < vals.length; i++) {
            final int val = vals[i];
            TextView t = chip(a, Data.ar(val), Core.p.getInt("tasbih_target", 33) == val);
            Core.margin(t, Core.dp(a, 4), 0, Core.dp(a, 4), 0);
            t.setOnClickListener(v -> {
                Core.p.edit().putInt("tasbih_target", val).apply();
                a.rebuild();
            });
            targets.addView(t);
        }
        root.addView(targets);
        TextView note = Core.tv(a, "اهتزاز السبحة: مغلق — مفيش اهتزاز في التطبيق كله", 11f, Core.SUB, 400);
        note.setGravity(Gravity.CENTER);
        Core.margin(note, 0, Core.dp(a, 18), 0, 0);
        root.addView(note);
        return root;
    }

    // ---------------- المواقيت ----------------
    public static View prayer(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "", "المواقيت", false));
        LinearLayout chips = Core.row(a);
        Core.margin(chips, 0, Core.dp(a, 12), 0, 0);
        chips.addView(chip(a, Prayers.cityName(a), true));
        TextView c2 = chip(a, "الهيئة المصرية", false);
        Core.margin(c2, Core.dp(a, 8), 0, 0, 0);
        chips.addView(c2);
        root.addView(chips);
        Date[] t = Prayers.times(a, new Date());
        int nx = Prayers.nextIndex(t);
        LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 13), 0, 0);
        card.addView(Core.kicker(a, "الصلاة القادمة"));
        TextView nm = Core.tv(a, nx >= 0 ? Prayers.NAMES[nx] : "—", 26f, Core.ACCENT, 700);
        Core.margin(nm, 0, Core.dp(a, 6), 0, 0);
        card.addView(nm);
        if (nx >= 0) {
            LinearLayout nmt = Core.row(a);
            nmt.addView(Core.tv(a, Prayers.hm(t[nx]), 15f, Core.INK, 500));
            TextView s2 = Core.tv(a, " " + Prayers.suffix(t[nx]), 10.5f, Core.SUB, 400);
            nmt.addView(s2);
            Core.margin(s2, Core.dp(a, 7), Core.dp(a, 3), 0, 0);
            Core.margin(nmt, 0, Core.dp(a, 2), 0, 0);
            card.addView(nmt);
        }
        if (nx >= 0) {
            long ms = t[nx].getTime() - System.currentTimeMillis();
            LinearLayout cd2 = Core.row(a);
            cd2.addView(Core.tv(a, "بعد ", 12f, Core.SOFT, 400));
            TextView cd2n = Core.tv(a, Prayers.dur(ms), 13f, Core.INK, 700);
            cd2.addView(cd2n);
            Core.margin(cd2n, Core.dp(a, 7), 0, 0, 0);
            Core.margin(cd2, 0, Core.dp(a, 6), 0, 0);
            card.addView(cd2);
        }
        root.addView(card);
        final String pday = dayKey(0);
        int pdone = 0, week = 0;
        for (int i = 0; i < t.length; i++) if (i != 1 && Core.p.getBoolean("p:" + pday + ":" + i, false)) pdone++;
        for (int d = 0; d < 7; d++) {
            String dk = dayKey(d);
            for (int i = 0; i < t.length; i++) if (i != 1 && Core.p.getBoolean("p:" + dk + ":" + i, false)) week++;
        }
        TextView pcount = Core.tv(a, "صلّيت النهاردة: " + Data.ar(pdone) + " من ٥", 12f, Core.INK, 500);
        Core.margin(pcount, 0, Core.dp(a, 14), 0, 0);
        root.addView(pcount);
        TextView pweek = Core.tv(a, "آخر ٧ أيام: " + Data.ar(week) + " من ٣٥ صلاة", 10.5f, Core.SUB, 400);
        Core.margin(pweek, 0, Core.dp(a, 3), 0, 0);
        root.addView(pweek);

        LinearLayout qrow = Core.row(a);
        Core.margin(qrow, 0, Core.dp(a, 10), 0, 0);
        qrow.addView(Core.tv(a, "فوائت مسجّلة: " + Data.ar(Core.p.getInt("qada", 0)), 12f, Core.INK, 500));
        qrow.addView(new View(a), lp(0, 1, 1f));
        TextView qm = Core.pill(a, "−", false);
        qm.setOnClickListener(v -> {
            int q = Math.max(0, Core.p.getInt("qada", 0) - 1);
            Core.p.edit().putInt("qada", q).apply();
            a.rebuild();
        });
        qrow.addView(qm);
        TextView qp = Core.pill(a, "+ فايتة", true);
        Core.margin(qp, Core.dp(a, 8), 0, 0, 0);
        qp.setOnClickListener(v -> {
            Core.p.edit().putInt("qada", Core.p.getInt("qada", 0) + 1).apply();
            a.rebuild();
        });
        qrow.addView(qp);
        root.addView(qrow);
        for (int i = 0; i < t.length; i++) {
            final int pi = i;
            LinearLayout r = Core.row(a);
            r.setPadding(0, Core.dp(a, 14), 0, Core.dp(a, 14));
            if (i != 1) {
                final boolean pon = Core.p.getBoolean("p:" + pday + ":" + i, false);
                final TextView pbox = Core.tv(a, pon ? "✓" : "", 10.5f, Core.ONACCENT, 700);
                pbox.setGravity(Gravity.CENTER);
                pbox.setBackground(pon ? Core.bg(Core.ACCENT, 0, 999, a) : Core.bg(0x00000000, Core.LINE, 999, a));
                int psz = Core.dp(a, 22);
                pbox.setLayoutParams(new LinearLayout.LayoutParams(psz, psz));
                Core.margin(pbox, 0, 0, Core.dp(a, 10), 0);
                pbox.setOnClickListener(v -> {
                    boolean now = !Core.p.getBoolean("p:" + pday + ":" + pi, false);
                    Core.p.edit().putBoolean("p:" + pday + ":" + pi, now).apply();
                    a.rebuild();
                });
                r.addView(pbox);
            }
            r.addView(Core.tv(a, Prayers.NAMES[i], 15f, i == nx ? Core.ACCENT : Core.INK, i == nx ? 700 : 500));
            View f = new View(a);
            r.addView(f, new LinearLayout.LayoutParams(0, 1, 1f));
            LinearLayout tm = Core.row(a);
            tm.addView(Core.tv(a, Prayers.hm(t[i]), 15f, i == nx ? Core.ACCENT : Core.SOFT, 500));
            TextView sfx = Core.tv(a, " " + Prayers.suffix(t[i]), 10.5f, i == nx ? Core.ACCENT : Core.SOFT, 400);
            tm.addView(sfx);
            Core.margin(sfx, Core.dp(a, 7), Core.dp(a, 3), 0, 0);
            r.addView(tm);
            root.addView(r);
            root.addView(Core.div(a));
        }
        LinearLayout info = Core.card(a);
        Core.margin(info, 0, Core.dp(a, 12), 0, 0);
        info.addView(Core.kicker(a, "التاريخ الهجري"));
        info.addView(Core.tv(a, Hijri.text(), 15f, Core.INK, 700));
        String ev = Hijri.nextEventLine();
        if (ev.length() > 0) {
            TextView e = Core.tv(a, ev, 11.5f, Core.SUB, 400);
            Core.margin(e, 0, Core.dp(a, 5), 0, 0);
            info.addView(e);
        }
        String fn = Hijri.fastingNote();
        if (fn.length() > 0) {
            TextView f0 = Core.tv(a, fn, 11.5f, Core.ACCENT, 700);
            Core.margin(f0, 0, Core.dp(a, 5), 0, 0);
            info.addView(f0);
        }
        info.setOnClickListener(v -> a.open(() -> Screens.fasting(a)));
        root.addView(info);
        TextView n = Core.tv(a, "حساب فلكي محلي · " + Prayers.METHODS[Prayers.methodIdx(a)], 10.5f, Core.SUB, 400);
        Core.margin(n, 0, Core.dp(a, 18), 0, 0);
        root.addView(n);
        TextView n2 = Core.tv(a, "التنبيهات: " + (Core.p.getBoolean("notif_prayer", true) ? "مفعّلة" : "مقفولة") + " · تتظبط من الإعدادات", 10.5f, Core.SUB, 400);
        Core.margin(n2, 0, Core.dp(a, 5), 0, 0);
        root.addView(n2);
        return root;
    }

    // ---------------- القبلة ----------------
    public static View qibla(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "اتجاه القبلة", "القبلة", false));
        double q = Prayers.qibla(a);
        double km = Prayers.kmToKaaba(a);
        if (km < 25) {
            LinearLayout card = Core.card(a);
            Core.margin(card, 0, Core.dp(a, 12), 0, 0);
            card.addView(Core.kicker(a, "إنت على " + Data.ar((int) Math.round(km)) + " كم من الكعبة"));
            TextView t0 = Core.tv(a, "إنت في مكة المكرمة — اتجه ناحية المسجد الحرام. البوصلة مش هتفيدك هنا.", 14f, Core.INK, 500);
            Core.margin(t0, 0, Core.dp(a, 6), 0, 0);
            card.addView(t0);
            root.addView(card);
        }
        TextView d = Core.tv(a, km < 25 ? Prayers.cityName(a) : (Data.ar((int) Math.round(q)) + "° من الشمال · " + Prayers.cityName(a)), 12.5f, Core.SUB, 400);
        Core.margin(d, 0, Core.dp(a, 10), 0, 0);
        root.addView(d);
        QiblaView v = new QiblaView(a, q);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Core.dp(a, 280), Core.dp(a, 280));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        v.setLayoutParams(lp);
        Core.margin(v, 0, Core.dp(a, 26), 0, 0);
        root.addView(v);
        TextView h = Core.tv(a, "وجّه الموبايل لحد ما السهم يستقر على العلامة", 12f, Core.SUB, 400);
        h.setGravity(Gravity.CENTER);
        Core.margin(h, 0, Core.dp(a, 22), 0, 0);
        root.addView(h);
        return root;
    }

    // ---------------- الأدعية ----------------
    public static View duas(final MainActivity a) {
        final LinearLayout root = page(a);
        root.addView(header(a, "قرآنية · نبوية · رقية", "الأدعية", false));
        LinearLayout chips = Core.row(a);
        Core.margin(chips, 0, Core.dp(a, 12), 0, 0);
        String[] names = {"الكل", "قرآنية", "نبوية", "رقية"};
        final LinearLayout list = Core.col(a);
        for (int i = 0; i < names.length; i++) {
            final String f = i == 0 ? "" : names[i];
            final TextView c = chip(a, names[i], i == 0);
            Core.margin(c, 0, 0, Core.dp(a, 8), 0);
            c.setOnClickListener(v2 -> {
                for (int j = 0; j < chips.getChildCount(); j++) {
                    TextView t = (TextView) chips.getChildAt(j);
                    boolean on = t == c;
                    t.setTextColor(on ? Core.ACCENT : Core.SUB);
                    t.setBackground(Core.bg(0x00000000, on ? Core.ACCENT : Core.LINE, 999, a));
                }
                fillDuas(a, list, f);
            });
            chips.addView(c);
        }
        root.addView(chips);
        Core.margin(list, 0, Core.dp(a, 10), 0, 0);
        root.addView(list);
        fillDuas(a, list, "");
        return root;
    }

    static void fillDuas(MainActivity a, LinearLayout list, String f) {
        list.removeAllViews();
        try {
            int shown = 0;
            for (int i = 0; i < Data.duas.length() && shown < 40; i++) {
                JSONObject d = Data.duas.getJSONObject(i);
                if (f.length() > 0 && !d.optString("k").equals(f)) continue;
                LinearLayout card = Core.card(a);
                Core.margin(card, 0, Core.dp(a, 10), 0, 0);
                card.addView(Core.pill(a, d.optString("k"), true));
                TextView t = Core.tv(a, d.getString("t"), 15.5f, Core.INK, 500);
                t.setLineSpacing(Core.dp(a, 6), 1f);
                Core.margin(t, 0, Core.dp(a, 10), 0, 0);
                card.addView(t);
                list.addView(card);
                shown++;
            }
            if (shown == 0) list.addView(Core.tv(a, "مفيش أدعية في القسم ده", 13f, Core.SUB, 400));
        } catch (Exception e) { }
    }

    // ---------------- الأسماء ----------------
    public static View asma(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "٨٢ اسماً بشرحها", "أسماء الله الحسنى", false));
        LinearLayout grid = Core.col(a);
        Core.margin(grid, 0, Core.dp(a, 14), 0, 0);
        try {
            for (int i = 0; i < Data.names.length(); i += 2) {
                LinearLayout r = Core.row(a);
                for (int j = 0; j < 2; j++) {
                    if (i + j >= Data.names.length()) break;
                    JSONObject n = Data.names.getJSONObject(i + j);
                    LinearLayout cell = Core.col(a);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (j == 1) lp.setMargins(Core.dp(a, 16), 0, 0, 0);
                    cell.setLayoutParams(lp);
                    cell.addView(Core.tv(a, n.getString("n"), 17f, Core.INK, 700));
                    TextView m = Core.tv(a, n.getString("m"), 10.5f, Core.SUB, 400);
                    m.setMaxLines(2);
                    Core.margin(m, 0, Core.dp(a, 3), 0, Core.dp(a, 10));
                    cell.addView(m);
                    cell.addView(Core.div(a));
                    r.addView(cell);
                }
                grid.addView(r);
            }
        } catch (Exception e) { }
        root.addView(grid);
        return root;
    }

    // ---------------- الأربعون ----------------
    public static View nawawi(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "٤٢ حديثاً · نص كامل", "الأربعون النووية", false));
        try {
            for (int i = 0; i < Data.nawawi.length(); i++) {
                JSONObject h = Data.nawawi.getJSONObject(i);
                LinearLayout card = Core.card(a);
                Core.margin(card, 0, Core.dp(a, 12), 0, 0);
                card.addView(Core.kicker(a, "الحديث " + Data.ar(h.getInt("n"))));
                TextView t = Core.tv(a, h.getString("t"), 14f, Core.INK, 400);
                t.setLineSpacing(Core.dp(a, 5), 1f);
                Core.margin(t, 0, Core.dp(a, 8), 0, 0);
                card.addView(t);
                TextView g = Core.tv(a, "درجة الحديث من الموسوعة ›", 11f, Core.ACCENT, 700);
                Core.margin(g, 0, Core.dp(a, 10), 0, 0);
                final String head = firstWords(h.getString("t"), 5);
                g.setOnClickListener(v -> a.open(() -> Screens.hadithSearch(a, head)));
                card.addView(g);
                root.addView(card);
            }
        } catch (Exception e) { }
        TextView note = Core.tv(a, "النص من الأربعين النووية زي ما هو. المصدر ما فيهوش درجة، فالدرجة بتتجاب من الموسوعة الحديثية — مش مكتوبة من عندنا.", 10.5f, Core.SUB, 400);
        Core.margin(note, 0, Core.dp(a, 12), 0, 0);
        root.addView(note);
        return root;
    }

    // ---------------- بحث الحديث ----------------
    static String firstWords(String t, int n) {
        String c = t.replace("\n", " ").replace("\"", " ").replaceAll("[\\p{Punct}]", " ").trim();
        String[] w = c.split("\\s+");
        StringBuilder b = new StringBuilder();
        int k = 0;
        for (int i = 0; i < w.length && k < n; i++) {
            if (w[i].length() < 2) continue;
            if (b.length() > 0) b.append(' ');
            b.append(w[i]);
            k++;
        }
        return b.toString();
    }

    public static View hadithSearch(final MainActivity a) { return hadithSearch(a, null); }

    public static View hadithSearch(final MainActivity a, String prefill) {
        final LinearLayout root = page(a);
        root.addView(header(a, "الموسوعة الحديثية · أونلاين", "البحث في الحديث", false));
        final EditText et = new EditText(a);
        et.setHint("اكتب كلمة أو جزء من الحديث");
        et.setTypeface(Core.F);
        et.setTextSize(14f);
        et.setHintTextColor(Core.SUB);
        et.setTextColor(Core.INK);
        et.setBackground(null);
        Core.margin(et, 0, Core.dp(a, 16), 0, 0);
        root.addView(et);
        root.addView(Core.div(a));
        TextView go = Core.button(a, "ابحث", true);
        Core.margin(go, 0, Core.dp(a, 14), 0, 0);
        root.addView(go);
        final LinearLayout out = Core.col(a);
        Core.margin(out, 0, Core.dp(a, 12), 0, 0);
        root.addView(out);
        go.setOnClickListener(v -> {
            String q = et.getText().toString().trim();
            out.removeAllViews();
            if (q.length() < 3) {
                out.addView(Core.tv(a, "اكتب ٣ حروف على الأقل", 13f, Core.SUB, 400));
                return;
            }
            List<String> ids = Data.searchHadithIndex(a, q, 6);
            if (ids.isEmpty()) {
                out.addView(Core.tv(a, "مفيش نتايج", 19f, Core.INK, 700));
                TextView s2 = Core.tv(a, "جرّب كلمة أقصر، أو جزء من نص الحديث زي ما سمعته.", 12f, Core.SUB, 400);
                out.addView(s2);
                Core.margin(s2, 0, Core.dp(a, 6), 0, 0);
                return;
            }
            final TextView st = Core.tv(a, "بيدوّر…", 12f, Core.SUB, 400);
            out.addView(st);
            new Thread(() -> {
                JSONArray res = new JSONArray();
                boolean netFail = false;
                for (int i = 0; i < ids.size() && res.length() < 3; i++) {
                    String id = ids.get(i);
                    String json = Core.p.getString("h_" + id, null);
                    if (json == null) {
                        json = Net.get("https://hadeethenc.com/api/v1/hadeeths/one/?language=ar&id=" + id);
                        if (json == null) netFail = true;
                        else Core.p.edit().putString("h_" + id, json).apply();
                    }
                    try { if (json != null) res.put(new JSONObject(json)); } catch (Exception e) { }
                }
                final JSONArray r2 = res;
                final boolean nf = netFail;
                a.runOnUiThread(() -> {
                    out.removeView(st);
                    if (r2.length() == 0) {
                        out.addView(Core.tv(a, nf ? "مفيش اتصال بالإنترنت" : "مفيش نتايج", 19f, Core.INK, 700));
                        TextView s3 = Core.tv(a, nf ? "البحث في الأحاديث محتاج نت. اللي اتفتح قبل كده متاح من غير نت." : "جرّب كلمة أقصر.", 12f, Core.SUB, 400);
                        out.addView(s3);
                        Core.margin(s3, 0, Core.dp(a, 6), 0, 0);
                        return;
                    }
                    for (int i = 0; i < r2.length(); i++) {
                        try { out.addView(resultCard(a, r2.getJSONObject(i))); } catch (Exception e) { }
                    }
                });
            }).start();
        });
        return root;
    }

    static View resultCard(MainActivity a, JSONObject h) {
        LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 10), 0, 0);
        LinearLayout chips = Core.row(a);
        chips.addView(Core.pill(a, h.optString("grade"), true));
        TextView at = Core.pill(a, h.optString("attribution"), false);
        Core.margin(at, Core.dp(a, 8), 0, 0, 0);
        chips.addView(at);
        card.addView(chips);
        TextView body = Core.tv(a, h.optString("hadeeth"), 14.5f, Core.INK, 400);
        body.setLineSpacing(Core.dp(a, 6), 1f);
        Core.margin(body, 0, Core.dp(a, 10), 0, 0);
        card.addView(body);
        String ref = h.optString("reference");
        if (ref.length() > 0) block(a, card, "التخريج", ref);
        String ex = h.optString("explanation");
        if (ex.length() > 0) block(a, card, "الشرح", ex);
        JSONArray w = h.optJSONArray("words_meanings");
        if (w != null && w.length() > 0) {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < w.length(); i++) {
                try {
                    JSONObject o = w.getJSONObject(i);
                    b.append(o.optString("w")).append(": ").append(o.optString("m")).append("\n");
                } catch (Exception e) { }
            }
            block(a, card, "معاني المفردات", b.toString().trim());
        }
        TextView cr = Core.tv(a, "المصدر: الموسوعة الحديثية — HadeethEnc.com", 9.5f, Core.SUB, 400);
        Core.margin(cr, 0, Core.dp(a, 10), 0, 0);
        card.addView(cr);
        return card;
    }

    // ---------------- الإعدادات ----------------
    public static View settings(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "تخصيص التطبيق", "الإعدادات", false));
        String theme = Core.p.getString("theme", "auto");
        String themeLabel = theme.equals("dark") ? "داكن" : (theme.equals("light") ? "فاتح" : "تلقائي");
        setting(a, root, "الوضع الليلي", themeLabel, v -> {
            String cur = Core.p.getString("theme", "auto");
            String next = cur.equals("auto") ? "light" : (cur.equals("light") ? "dark" : "auto");
            Core.p.edit().putString("theme", next).apply();
            a.rebuild();
        });
        setting(a, root, "تنبيهات الصلوات", Core.p.getBoolean("notif_prayer", true) ? "مفعّلة" : "مقفولة", v -> {
            Core.p.edit().putBoolean("notif_prayer", !Core.p.getBoolean("notif_prayer", true)).apply();
            Notify.cancelAll(a);
            Notify.scheduleAll(a);
            a.rebuild();
        });
        setting(a, root, "تذكير أذكار الصباح والمساء", Core.p.getBoolean("notif_adhkar", true) ? "مفعّل" : "مقفول", v -> {
            Core.p.edit().putBoolean("notif_adhkar", !Core.p.getBoolean("notif_adhkar", true)).apply();
            Notify.cancelAll(a);
            Notify.scheduleAll(a);
            a.rebuild();
        });
        setting(a, root, "تذكير الورد اليومي", Core.p.getBoolean("notif_wird", false) ? "٨:٠٠ م" : "مقفول", v -> {
            Core.p.edit().putBoolean("notif_wird", !Core.p.getBoolean("notif_wird", false)).apply();
            Notify.cancelAll(a);
            Notify.scheduleAll(a);
            a.rebuild();
        });
        setting(a, root, "حجم خط المصحف", Data.ar(Core.p.getInt("font", 23)), v -> {
            int f = Core.p.getInt("font", 23);
            f = f >= 30 ? 18 : f + 3;
            Core.p.edit().putInt("font", f).apply();
            a.rebuild();
        });
        setting(a, root, "المدينة", Prayers.cityName(a), v -> cityDialog(a));
        setting(a, root, "طريقة حساب المواقيت", Prayers.METHODS[Prayers.methodIdx(a)], v -> {
            new AlertDialog.Builder(a).setTitle("طريقة الحساب")
                    .setItems(Prayers.METHODS, (d, w) -> {
                        Core.p.edit().putInt("pmethod", w).apply();
                        Notify.cancelAll(a);
                        Notify.scheduleAll(a);
                        a.rebuild();
                    }).show();
        });
        setting(a, root, "مذهب العصر", Prayers.hanafi(a) ? "حنفي" : "شافعي (الجمهور)", v -> {
            Core.p.edit().putBoolean("pmadhab_hanafi", !Prayers.hanafi(a)).apply();
            Notify.cancelAll(a);
            Notify.scheduleAll(a);
            a.rebuild();
        });
        setting(a, root, "تعديل يدوي للدقايق", offsetSummary(a), v -> offsetDialog(a));
        setting(a, root, "القارئ", Reciters.currentName(a), v -> a.open(() -> Screens.reciters(a)));
        View dvd = Core.div(a);
        Core.margin(dvd, 0, Core.dp(a, 14), 0, 0);
        root.addView(dvd);
        setting(a, root, "المصادر والتحقق", "كل محتوى من فين", v -> a.open(() -> Screens.verify(a)));
        TextView ver = Core.tv(a, "حسنة — الإصدار ٠٫٩٫١٠", 10.5f, Core.SUB, 400);
        Core.margin(ver, 0, Core.dp(a, 18), 0, 0);
        root.addView(ver);
        return root;
    }

    interface OnRow { void onClick(View v); }

    static void setting(MainActivity a, LinearLayout root, String label, String value, final OnRow cb) {
        LinearLayout r = Core.row(a);
        r.setPadding(0, Core.dp(a, 15), 0, Core.dp(a, 15));
        r.addView(Core.tv(a, label, 14f, Core.INK, 400));
        View f = new View(a);
        r.addView(f, new LinearLayout.LayoutParams(0, 1, 1f));
        r.addView(Core.tv(a, value, 12f, Core.SUB, 400));
        if (cb != null) r.setOnClickListener(v -> cb.onClick(v));
        root.addView(r);
        root.addView(Core.div(a));
    }

    static void cityDialog(final MainActivity a) {
        final String[] names = {"المنيا", "القاهرة", "الإسكندرية", "أسيوط", "سوهاج", "الأقصر", "أسوان", "طنطا", "المنصورة", "بورسعيد", "السويس", "الغردقة", "مكة المكرمة", "المدينة المنورة", "الرياض", "جدة"};
        final double[][] coords = {{28.1099, 30.7503}, {30.0444, 31.2357}, {31.2001, 29.9187}, {27.1809, 31.1837}, {26.5591, 31.6957}, {25.6872, 32.6396}, {24.0889, 32.8998}, {30.7865, 31.0004}, {31.0409, 31.3785}, {31.2653, 32.3019}, {29.9668, 32.5498}, {27.2579, 33.8116}, {21.4225, 39.8262}, {24.5247, 39.5692}, {24.7136, 46.6753}, {21.4858, 39.1925}};
        new AlertDialog.Builder(a).setTitle("اختار المدينة")
                .setItems(names, (d, which) -> {
                    Prayers.setLocation(a, names[which], coords[which][0], coords[which][1]);
                    Notify.cancelAll(a);
                    Notify.scheduleAll(a);
                    a.rebuild();
                }).show();
    }

    // ---------------- المزيد ----------------
    public static View more(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "كل حاجة في مكان واحد", "المزيد", false));
        String[][] tiles = {{"الطريق", "تسبيح بمشي"}, {"المكتبة", "كتب موثّقة"}, {"أذكاري", "أذكار مخصصة"}, {"الصلاة على النبي", "عدّاد"}, {"بحث شامل", "قرآن · أذكار · أدعية"}, {"الورد اليومي", "تتبع يومي"}, {"خطة الختمة", "٦٠٤ صفحة"}, {"انتقال سريع", "جزء · صفحة"}, {"الأحاديث بالأبواب", "٤٩٣ باباً"}, {"البحث في الحديث", "أونلاين"}, {"الأدعية", "١٠٢ دعاء"}, {"أسماء الله الحسنى", "٨٢ اسماً"}, {"الأربعون النووية", "٤٢ حديثاً"}, {"المفضلة", "الآيات المحفوظة"}, {"الإعدادات", "الثيم والتنبيهات"}};
        for (int i = 0; i < tiles.length; i++) {
            final int idx = i;
            LinearLayout card = Core.card(a);
            Core.margin(card, 0, Core.dp(a, 10), 0, 0);
            card.addView(Core.tv(a, tiles[i][0], 15.5f, Core.INK, 700));
            TextView d = Core.tv(a, tiles[i][1], 11f, Core.SUB, 400);
            Core.margin(d, 0, Core.dp(a, 3), 0, 0);
            card.addView(d);
            card.setOnClickListener(v -> {
                if (idx == 0) a.open(() -> Screens.path(a));
                else if (idx == 1) a.open(() -> Screens.library(a));
                else if (idx == 2) a.open(() -> Screens.customAdhkar(a));
                else if (idx == 3) a.open(() -> Screens.salawat(a));
                else if (idx == 4) a.open(() -> Screens.search(a));
                else if (idx == 5) a.open(() -> Screens.wird(a));
                else if (idx == 6) a.open(() -> Screens.khatma(a));
                else if (idx == 7) jump(a);
                else if (idx == 8) a.open(() -> Screens.hadithBrowse(a, null, null));
                else if (idx == 9) a.open(() -> Screens.hadithSearch(a));
                else if (idx == 10) a.open(() -> Screens.duas(a));
                else if (idx == 11) a.open(() -> Screens.asma(a));
                else if (idx == 12) a.open(() -> Screens.nawawi(a));
                else if (idx == 13) a.open(() -> Screens.favorites(a));
                else a.open(() -> Screens.settings(a));
            });
            root.addView(card);
        }
        return root;
    }

    // ---------------- المفضلة ----------------
    public static View favorites(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "الآيات المحفوظة", "المفضلة", false));
        java.util.List<String> favs = new java.util.ArrayList<String>(Core.p.getStringSet("fav", new java.util.HashSet<String>()));
        if (favs.isEmpty()) {
            TextView t = Core.tv(a, "مفيش آيات في المفضلة — دوس ☆ جنب أي آية في شاشة القراءة", 13f, Core.SUB, 400);
            Core.margin(t, 0, Core.dp(a, 20), 0, 0);
            root.addView(t);
            return root;
        }
        java.util.Collections.sort(favs, (x, y) -> {
            String[] p1 = x.split(":"), p2 = y.split(":");
            int s1 = Integer.parseInt(p1[0]), s2 = Integer.parseInt(p2[0]);
            if (s1 != s2) return s1 - s2;
            return Integer.parseInt(p1[1]) - Integer.parseInt(p2[1]);
        });
        for (int i = 0; i < favs.size(); i++) {
            String[] p = favs.get(i).split(":");
            final int s = Integer.parseInt(p[0]), ay = Integer.parseInt(p[1]);
            String txt = Data.ayah(s, ay);
            if (txt.length() > 80) txt = txt.substring(0, 80) + "…";
            LinearLayout r = listRow(a, Data.ar(ay), "سورة " + Data.surahName(s) + " · الآية " + Data.ar(ay), txt, "فتح");
            r.setOnClickListener(v -> a.openReader(s, ay));
            root.addView(r);
            root.addView(Core.div(a));
        }
        return root;
    }

    // ---------------- الورد اليومي ----------------
    static final String[] HMONTH = {"محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"};

    static String hijri() {
        try {
            java.time.chrono.HijrahDate h = java.time.chrono.HijrahDate.now();
            int d = h.get(java.time.temporal.ChronoField.DAY_OF_MONTH);
            int m = h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR);
            int y = h.get(java.time.temporal.ChronoField.YEAR);
            return Data.ar(d) + " " + HMONTH[m - 1] + " " + Data.ar(y) + " هـ";
        } catch (Throwable t) { return ""; }
    }

    static String dayKey(int backDays) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -backDays);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    static final String[][] WIRD = {{"تلاوة", "من المصحف"}, {"أذكار الصباح", null}, {"أذكار المساء", null}, {"استغفار ١٠٠", "بالسبحة"}, {"تفسير آية", "الميسر"}};

    /** عدد أذكار الباب من البيانات نفسها (WIRD[1] = باب الصباح، WIRD[2] = باب المساء). */
    static String wirdMeta(int i) {
        if (i == 1 || i == 2) {
            try {
                int n = Data.adhkarCats.getJSONObject(i - 1).getJSONArray("i").length();
                return Data.dhikrCount(n) + " من حصن المسلم";
            } catch (Exception e) { return "من حصن المسلم"; }
        }
        return WIRD[i][1];
    }
    static final String[] WKEY = {"q", "am", "pm", "t", "taf"};

    static int wirdDone(String day) {
        int n = 0;
        for (int i = 0; i < WKEY.length; i++) if (Core.p.getBoolean("w:" + day + ":" + WKEY[i], false)) n++;
        return n;
    }

    static int wirdStreak() {
        int st = 0;
        for (int i = 0; i < 400; i++) {
            if (wirdDone(dayKey(i)) == WKEY.length) st++;
            else if (i == 0) continue;
            else break;
        }
        return st;
    }

    public static View wird(final MainActivity a) {
        final LinearLayout root = page(a);
        root.addView(header(a, hijri(), "الورد اليومي", false));
        final String day = dayKey(0);
        final LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 14), 0, 0);
        int done = wirdDone(day);
        card.addView(Core.kicker(a, "النهاردة"));
        LinearLayout num = Core.row(a);
        TextView big = Core.tv(a, Data.ar(done) + " / " + Data.ar(WKEY.length), 26f, Core.ACCENT, 700);
        Core.margin(big, 0, Core.dp(a, 4), 0, 0);
        num.addView(big);
        View flex = new View(a);
        num.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));
        int streak = wirdStreak();
        num.addView(Core.tv(a, "أيام متواصلة: " + Data.ar(streak), 12f, Core.SOFT, 400));
        card.addView(num);
        LinearLayout bar = Core.row(a);
        bar.setBackground(Core.bg(Core.LINE, 0, 999, a));
        Core.margin(bar, 0, Core.dp(a, 10), 0, 0);
        View fill = new View(a);
        fill.setBackground(Core.bg(Core.ACCENT, 0, 999, a));
        float frac = Math.max(0.02f, done / (float) WKEY.length);
        bar.addView(fill, new LinearLayout.LayoutParams(0, Core.dp(a, 6), frac));
        View rest = new View(a);
        bar.addView(rest, new LinearLayout.LayoutParams(0, Core.dp(a, 6), 1f - frac));
        card.addView(bar);
        root.addView(card);

        for (int i = 0; i < WIRD.length; i++) {
            final int idx = i;
            LinearLayout r = Core.row(a);
            r.setPadding(0, Core.dp(a, 14), 0, Core.dp(a, 14));
            final boolean on = Core.p.getBoolean("w:" + day + ":" + WKEY[i], false);
            final TextView box = Core.tv(a, on ? "✓" : "", 12f, Core.ONACCENT, 700);
            box.setGravity(Gravity.CENTER);
            box.setBackground(on ? Core.bg(Core.ACCENT, 0, 999, a) : Core.bg(0x00000000, Core.LINE, 999, a));
            int sz = Core.dp(a, 24);
            box.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
            box.setOnClickListener(v -> {
                boolean now = !Core.p.getBoolean("w:" + day + ":" + WKEY[idx], false);
                Core.p.edit().putBoolean("w:" + day + ":" + WKEY[idx], now).apply();
                a.rebuild();
            });
            r.addView(box);
            LinearLayout m = Core.col(a);
            Core.margin(m, Core.dp(a, 12), 0, 0, 0);
            m.addView(Core.tv(a, WIRD[i][0], 15f, Core.INK, 500));
            m.addView(Core.tv(a, wirdMeta(i), 10.5f, Core.SUB, 400));
            r.addView(m);
            View f = new View(a);
            r.addView(f, new LinearLayout.LayoutParams(0, 1, 1f));
            TextView open = Core.tv(a, "فتح ›", 11f, Core.ACCENT, 700);
            open.setOnClickListener(v -> {
                if (idx == 0) a.openReader(Core.p.getInt("last_s", 1), Core.p.getInt("last_a", 1));
                else if (idx == 1) a.openDhikr(0, 0);
                else if (idx == 2) a.openDhikr(1, 0);
                else if (idx == 3) a.setTab(3);
                else a.openReader(Core.p.getInt("last_s", 1), Core.p.getInt("last_a", 1));
            });
            r.addView(open);
            root.addView(r);
            root.addView(Core.div(a));
        }
        TextView n = Core.tv(a, "بيتصفّر تلقائي كل يوم · التذكير من الإعدادات", 10.5f, Core.SUB, 400);
        Core.margin(n, 0, Core.dp(a, 14), 0, 0);
        root.addView(n);
        return root;
    }

    // ---------------- خطة الختمة ----------------
    public static View khatma(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "٦٠٤ صفحة", "خطة الختمة", false));
        final int days = Core.p.getInt("kh_days", 0);
        if (days <= 0) {
            TextView t = Core.tv(a, "اختار المدة اللي عايز تختم فيها القرآن، وحسنة هيحسبلك ورد كل يوم.", 13f, Core.SUB, 400);
            t.setLineSpacing(Core.dp(a, 5), 1f);
            Core.margin(t, 0, Core.dp(a, 12), 0, 0);
            root.addView(t);
            final int[] opts = {30, 60, 90, 180};
            String[] labels = {"شهر", "شهرين", "٣ شهور", "٦ شهور"};
            for (int i = 0; i < opts.length; i++) {
                final int d = opts[i];
                LinearLayout card = Core.card(a);
                Core.margin(card, 0, Core.dp(a, 10), 0, 0);
                card.addView(Core.tv(a, labels[i], 15.5f, Core.INK, 700));
                int per = (604 + d - 1) / d;
                card.addView(Core.tv(a, Data.ar(per) + " صفحة في اليوم", 11.5f, Core.SUB, 400));
                card.setOnClickListener(v -> {
                    Core.p.edit().putInt("kh_days", d).putLong("kh_start", System.currentTimeMillis()).apply();
                    a.rebuild();
                });
                root.addView(card);
            }
            return root;
        }
        int per = (604 + days - 1) / days;
        long start = Core.p.getLong("kh_start", System.currentTimeMillis());
        long elapsed = Math.max(0, (System.currentTimeMillis() - start) / 86400000L);
        int target = (int) Math.min(604, (elapsed + 1) * per);
        int cur = Math.max(1, Core.p.getInt("page", 1));
        LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 14), 0, 0);
        card.addView(Core.kicker(a, "خطة " + Data.ar(days) + " يوم · " + Data.ar(per) + " صفحة يومياً"));
        TextView pct = Core.tv(a, Data.ar(cur) + " / ٦٠٤", 26f, Core.ACCENT, 700);
        Core.margin(pct, 0, Core.dp(a, 4), 0, 0);
        card.addView(pct);
        LinearLayout bar = Core.row(a);
        bar.setBackground(Core.bg(Core.LINE, 0, 999, a));
        Core.margin(bar, 0, Core.dp(a, 10), 0, 0);
        View fill = new View(a);
        fill.setBackground(Core.bg(Core.ACCENT, 0, 999, a));
        float frac = Math.max(0.02f, Math.min(1f, cur / 604f));
        bar.addView(fill, new LinearLayout.LayoutParams(0, Core.dp(a, 6), frac));
        View rest = new View(a);
        bar.addView(rest, new LinearLayout.LayoutParams(0, Core.dp(a, 6), 1f - frac));
        card.addView(bar);
        String state = cur >= target ? "إنت متقدم على الخطة — كمّل" : "متأخر " + Data.ar(target - cur) + " صفحة عن خطة النهاردة";
        TextView st = Core.tv(a, "النهاردة المفروض توصل لصفحة " + Data.ar(target) + " · " + state, 11.5f, Core.SOFT, 400);
        Core.margin(st, 0, Core.dp(a, 10), 0, 0);
        card.addView(st);
        root.addView(card);
        TextView go = Core.button(a, "اقرأ من صفحة " + Data.ar(cur), true);
        Core.margin(go, 0, Core.dp(a, 14), 0, 0);
        go.setOnClickListener(v -> {
            int[] st2 = Data.pageStart(cur);
            a.openReader(st2[0], st2[1]);
        });
        root.addView(go);
        TextView reset = Core.button(a, "إلغاء الخطة", false);
        Core.margin(reset, 0, Core.dp(a, 10), 0, 0);
        reset.setOnClickListener(v -> {
            Core.p.edit().putInt("kh_days", 0).apply();
            a.rebuild();
        });
        root.addView(reset);
        return root;
    }

    // ---------------- انتقال جزء / صفحة ----------------
    static void jump(final MainActivity a) {
        String[] kinds = {"جزء (٣٠)", "حزب (٦٠)", "صفحة (٦٠٤)", "آخر موضع"};
        new AlertDialog.Builder(a).setTitle("انتقال").setItems(kinds, (d, w) -> {
            if (w == 0) {
                String[] it = new String[30];
                for (int i = 0; i < 30; i++) it[i] = "الجزء " + Data.ar(i + 1);
                new AlertDialog.Builder(a).setTitle("اختار الجزء").setItems(it, (d2, x) -> {
                    int[] st = Data.juzStart(x + 1);
                    a.openReader(st[0], st[1]);
                }).show();
            } else if (w == 1) {
                String[] it = new String[60];
                for (int i = 0; i < 60; i++) it[i] = "الحزب " + Data.ar(i + 1);
                new AlertDialog.Builder(a).setTitle("اختار الحزب").setItems(it, (d2, x) -> {
                    int[] st = Data.hizbStart(x + 1);
                    a.openReader(st[0], st[1]);
                }).show();
            } else if (w == 2) {
                final EditText et = new EditText(a);
                et.setHint("من ١ إلى ٦٠٤");
                et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                et.setTypeface(Core.F);
                et.setTextColor(Core.INK);
                et.setHintTextColor(Core.SUB);
                new AlertDialog.Builder(a).setTitle("رقم الصفحة").setView(et)
                        .setPositiveButton("انتقال", (d3, y) -> {
                            try {
                                int pg = Integer.parseInt(et.getText().toString().trim());
                                if (pg >= 1 && pg <= 604) {
                                    Core.p.edit().putInt("page", pg).apply();
                                    int[] st = Data.pageStart(pg);
                                    a.openReader(st[0], st[1]);
                                } else a.toast("الصفحة لازم تكون من ١ إلى ٦٠٤");
                            } catch (Exception e) { a.toast("اكتب رقم صحيح"); }
                        }).setNegativeButton("إلغاء", null).show();
            } else {
                a.openReader(Core.p.getInt("last_s", 1), Core.p.getInt("last_a", 1));
            }
        }).show();
    }

    // ---------------- المصادر والتحقق ----------------
    public static View verify(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "كل محتوى من فين", "المصادر والتحقق", true));
        LinearLayout live = Core.card(a);
        Core.margin(live, 0, Core.dp(a, 12), 0, 0);
        live.addView(Core.kicker(a, "المحمّل في التطبيق دلوقتي"));
        int ay = 0, sc = 0;
        try {
            sc = Data.surahCount();
            for (int i = 1; i <= sc; i++) ay += Data.ayahCount(i);
        } catch (Exception e) { }
        int cats = Data.adhkarCats == null ? 0 : Data.adhkarCats.length();
        int items = 0;
        try {
            for (int i = 0; i < cats; i++) items += Data.adhkarCats.getJSONObject(i).getJSONArray("i").length();
        } catch (Exception e) { }
        live.addView(Core.tv(a, Data.ar(sc) + " سورة · " + Data.ar(ay) + " آية · " + Data.ar(cats) + " باب أذكار · " + Data.ar(items) + " ذكر", 14f, Core.INK, 700));
        TextView ok = Core.tv(a, ay == 6236 ? "العدد مطابق للمصحف (٦٢٣٦ آية)" : "العدد مش مطابق — راجعني", 11f, ay == 6236 ? Core.ACCENT : 0xFFC0392B, 700);
        Core.margin(ok, 0, Core.dp(a, 5), 0, 0);
        live.addView(ok);
        root.addView(live);
        try {
            for (int i = 0; i < Data.verify.length(); i++) {
                JSONObject o = Data.verify.getJSONObject(i);
                LinearLayout card = Core.card(a);
                Core.margin(card, 0, Core.dp(a, 10), 0, 0);
                card.addView(Core.tv(a, o.getString("k"), 15f, Core.INK, 700));
                block(a, card, "المصدر", o.getString("src"));
                block(a, card, "الترخيص", o.getString("lic"));
                block(a, card, "العدد", o.getString("cnt"));
                block(a, card, "التحقق", o.getString("chk"));
                TextView at = Core.tv(a, "آخر مراجعة: " + o.getString("at"), 10f, Core.SUB, 400);
                Core.margin(at, 0, Core.dp(a, 8), 0, 0);
                card.addView(at);
                root.addView(card);
            }
        } catch (Exception e) { }
        TextView foot = Core.tv(a, "مفيش أي نص ديني مكتوب من عندنا — كل حرف جاي من مصدر رقمي مذكور فوق.", 11f, Core.SUB, 400);
        Core.margin(foot, 0, Core.dp(a, 14), 0, 0);
        root.addView(foot);
        return root;
    }

    // ---------------- تصفح الأحاديث بالأبواب ----------------
    static JSONArray hcats = null;

    static void loadCats(final MainActivity a, final Runnable then) {
        if (hcats != null) { then.run(); return; }
        String cached = Core.p.getString("hcats", null);
        if (cached != null) {
            try { hcats = new JSONArray(cached); then.run(); return; } catch (Exception e) { }
        }
        new Thread(() -> {
            String j = Net.get("https://hadeethenc.com/api/v1/categories/list/?language=ar");
            if (j != null) {
                try {
                    hcats = new JSONArray(j);
                    Core.p.edit().putString("hcats", j).apply();
                } catch (Exception e) { }
            }
            a.runOnUiThread(then);
        }).start();
    }

    static String parentOf(JSONObject o) {
        if (o.isNull("parent_id")) return "";
        return o.optString("parent_id", "");
    }

    public static View hadithBrowse(final MainActivity a, final String catId, final String title) {
        final LinearLayout root = page(a);
        root.addView(header(a, "الموسوعة الحديثية · HadeethEnc.com", title == null ? "الأحاديث بالأبواب" : title, true));
        final LinearLayout box = Core.col(a);
        Core.margin(box, 0, Core.dp(a, 12), 0, 0);
        root.addView(box);
        TextView st = Core.tv(a, "بيحمّل الأبواب…", 12f, Core.SUB, 400);
        box.addView(st);
        loadCats(a, () -> {
            box.removeAllViews();
            if (hcats == null) {
                box.addView(Core.tv(a, "مفيش اتصال بالإنترنت", 17f, Core.INK, 700));
                TextView s2 = Core.tv(a, "تصفح الأبواب محتاج نت أول مرة بس، وبعدها بيتحفظ.", 12f, Core.SUB, 400);
                box.addView(s2);
                Core.margin(s2, 0, Core.dp(a, 6), 0, 0);
                return;
            }
            if (catId == null) {
                for (int i = 0; i < hcats.length(); i++) {
                    try {
                        JSONObject o = hcats.getJSONObject(i);
                        if (!parentOf(o).isEmpty()) continue;
                        final String id = o.getString("id");
                        final String ti = o.getString("title");
                        LinearLayout r = listRow(a, null, ti, Data.hadithCount(o.optInt("hadeeths_count")), "فتح ›");
                        r.setOnClickListener(v -> a.open(() -> Screens.hadithBrowse(a, id, ti)));
                        box.addView(r);
                        box.addView(Core.div(a));
                    } catch (Exception e) { }
                }
                return;
            }
            java.util.List<JSONObject> kids = new java.util.ArrayList<JSONObject>();
            for (int i = 0; i < hcats.length(); i++) {
                try {
                    JSONObject o = hcats.getJSONObject(i);
                    if (catId.equals(parentOf(o))) kids.add(o);
                } catch (Exception e) { }
            }
            if (!kids.isEmpty()) {
                for (int i = 0; i < kids.size(); i++) {
                    final JSONObject o = kids.get(i);
                    try {
                        final String id = o.getString("id");
                        final String ti = o.getString("title");
                        LinearLayout r = listRow(a, null, ti, Data.hadithCount(o.optInt("hadeeths_count")), "فتح ›");
                        r.setOnClickListener(v -> a.open(() -> Screens.hadithBrowse(a, id, ti)));
                        box.addView(r);
                        box.addView(Core.div(a));
                    } catch (Exception e) { }
                }
                return;
            }
            loadHadiths(a, box, catId, 1);
        });
        return root;
    }

    static void loadHadiths(final MainActivity a, final LinearLayout box, final String catId, final int page) {
        final LinearLayout list = Core.col(a);
        box.addView(list);
        final TextView st = Core.tv(a, "بيجيب الأحاديث…", 12f, Core.SUB, 400);
        box.addView(st);
        new Thread(() -> {
            final String j = Net.get("https://hadeethenc.com/api/v1/hadeeths/list/?language=ar&category_id=" + catId + "&page=" + page + "&per_page=20");
            a.runOnUiThread(() -> {
                box.removeView(st);
                if (j == null) {
                    list.addView(Core.tv(a, "مفيش اتصال بالإنترنت", 15f, Core.INK, 700));
                    return;
                }
                try {
                    JSONObject o = new JSONObject(j);
                    JSONArray data = o.getJSONArray("data");
                    JSONObject meta = o.optJSONObject("meta");
                    int last = meta == null ? page : Integer.parseInt(meta.optString("last_page", String.valueOf(page)));
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject h = data.getJSONObject(i);
                        final String id = h.getString("id");
                        LinearLayout card = Core.card(a);
                        Core.margin(card, 0, Core.dp(a, 8), 0, 0);
                        TextView t = Core.tv(a, h.optString("title"), 14f, Core.INK, 500);
                        t.setLineSpacing(Core.dp(a, 4), 1f);
                        card.addView(t);
                        TextView more = Core.tv(a, "الدرجة والتخريج ›", 10.5f, Core.ACCENT, 700);
                        Core.margin(more, 0, Core.dp(a, 8), 0, 0);
                        card.addView(more);
                        card.setOnClickListener(v -> openHadith(a, id));
                        list.addView(card);
                    }
                    if (page < last) {
                        TextView nx = Core.button(a, "٢٠ حديثاً كمان", false);
                        Core.margin(nx, 0, Core.dp(a, 12), 0, 0);
                        final int np = page + 1;
                        nx.setOnClickListener(v -> {
                            box.removeView(nx);
                            loadHadiths(a, box, catId, np);
                        });
                        box.addView(nx);
                    }
                } catch (Exception e) {
                    list.addView(Core.tv(a, "حصلت مشكلة في تحميل الأحاديث", 14f, Core.INK, 700));
                }
            });
        }).start();
    }

    static void openHadith(final MainActivity a, final String id) {
        a.open(() -> {
            final LinearLayout root = page(a);
            root.addView(header(a, "HadeethEnc.com", "الحديث", true));
            String cached = Core.p.getString("h_" + id, null);
            if (cached != null) {
                try { root.addView(resultCard(a, new JSONObject(cached))); return root; } catch (Exception e) { }
            }
            TextView st = Core.tv(a, "بيجيب الحديث…", 12f, Core.SUB, 400);
            Core.margin(st, 0, Core.dp(a, 12), 0, 0);
            root.addView(st);
            new Thread(() -> {
                final String j = Net.get("https://hadeethenc.com/api/v1/hadeeths/one/?language=ar&id=" + id);
                if (j != null) Core.p.edit().putString("h_" + id, j).apply();
                a.runOnUiThread(() -> {
                    root.removeView(st);
                    if (j == null) {
                        root.addView(Core.tv(a, "مفيش اتصال بالإنترنت", 15f, Core.INK, 700));
                        return;
                    }
                    try { root.addView(resultCard(a, new JSONObject(j))); } catch (Exception e) { }
                });
            }).start();
            return root;
        });
    }

    // ---------------- بحث شامل ----------------
    public static View search(final MainActivity a) {
        final LinearLayout root = page(a);
        root.addView(header(a, "كل حاجة في مكان واحد", "بحث شامل", false));
        final EditText et = new EditText(a);
        et.setHint("اكتب كلمة — قرآن، أذكار، أدعية، أسماء، أحاديث");
        et.setTypeface(Core.F);
        et.setTextSize(14f);
        et.setHintTextColor(Core.SUB);
        et.setTextColor(Core.INK);
        et.setBackground(null);
        Core.margin(et, 0, Core.dp(a, 16), 0, 0);
        root.addView(et);
        root.addView(Core.div(a));
        final LinearLayout out = Core.col(a);
        Core.margin(out, 0, Core.dp(a, 12), 0, 0);
        root.addView(out);

        et.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
            public void onTextChanged(CharSequence s, int x, int y, int z) { }
            public void afterTextChanged(Editable ed) {
                String q = ed.toString().trim();
                out.removeAllViews();
                if (Data.norm(q).length() < 3) {
                    out.addView(Core.tv(a, "اكتب ٣ حروف على الأقل", 12.5f, Core.SUB, 400));
                    return;
                }
                String nq = Data.norm(q);
                int total = 0;

                // القرآن
                List<int[]> ay = Data.searchQuran(q);
                if (!ay.isEmpty()) {
                    out.addView(sectionTitle(a, "القرآن", ay.size()));
                    for (int i = 0; i < Math.min(8, ay.size()); i++) {
                        int[] r = ay.get(i);
                        LinearLayout card = Core.card(a);
                        Core.margin(card, 0, Core.dp(a, 8), 0, 0);
                        card.addView(Core.kicker(a, "سورة " + Data.surahName(r[0]) + " · الآية " + Data.ar(r[1])));
                        String txt = Data.ayah(r[0], r[1]);
                        if (txt.length() > 120) txt = txt.substring(0, 120) + "…";
                        TextView t = Core.tv(a, txt, 14f, Core.INK, 400);
                        t.setLineSpacing(Core.dp(a, 4), 1f);
                        Core.margin(t, 0, Core.dp(a, 6), 0, 0);
                        card.addView(t);
                        card.setOnClickListener(v -> a.openReader(r[0], r[1]));
                        out.addView(card);
                    }
                    total += ay.size();
                }

                // الأذكار
                List<String> adh = new ArrayList<String>();
                try {
                    for (int c = 0; c < Data.adhkarCats.length(); c++) {
                        JSONObject cat = Data.adhkarCats.getJSONObject(c);
                        JSONArray its = cat.getJSONArray("i");
                        for (int k = 0; k < its.length(); k++) {
                            String txt = its.getJSONObject(k).getString("t");
                            if (Data.norm(txt).contains(nq) || Data.norm(cat.getString("n")).contains(nq)) {
                                adh.add(c + ":" + k);
                            }
                        }
                    }
                } catch (Exception e) { }
                if (!adh.isEmpty()) {
                    out.addView(sectionTitle(a, "الأذكار", adh.size()));
                    for (int i = 0; i < Math.min(6, adh.size()); i++) {
                        String[] pr = adh.get(i).split(":");
                        final int c = Integer.parseInt(pr[0]), k = Integer.parseInt(pr[1]);
                        String txt = "";
                        String cname = "";
                        try {
                            cname = Data.adhkarCats.getJSONObject(c).getString("n");
                            txt = Data.adhkarCats.getJSONObject(c).getJSONArray("i").getJSONObject(k).getString("t");
                        } catch (Exception e) { }
                        if (txt.length() > 110) txt = txt.substring(0, 110) + "…";
                        LinearLayout r = listRow(a, null, cname, txt, "فتح ›");
                        r.setOnClickListener(v -> a.openDhikr(c, k));
                        out.addView(r);
                        out.addView(Core.div(a));
                    }
                    total += adh.size();
                }

                // الأدعية
                List<String> du = new ArrayList<String>();
                try {
                    for (int i = 0; i < Data.duas.length(); i++) {
                        JSONObject o = Data.duas.getJSONObject(i);
                        if (Data.norm(o.getString("t")).contains(nq)) du.add(o.getString("t"));
                    }
                } catch (Exception e) { }
                if (!du.isEmpty()) {
                    out.addView(sectionTitle(a, "الأدعية", du.size()));
                    for (int i = 0; i < Math.min(4, du.size()); i++) {
                        String txt = du.get(i);
                        if (txt.length() > 140) txt = txt.substring(0, 140) + "…";
                        LinearLayout card = Core.card(a);
                        Core.margin(card, 0, Core.dp(a, 8), 0, 0);
                        TextView t = Core.tv(a, txt, 13.5f, Core.INK, 400);
                        t.setLineSpacing(Core.dp(a, 4), 1f);
                        card.addView(t);
                        out.addView(card);
                    }
                    total += du.size();
                }

                // الأسماء
                List<String> nm = new ArrayList<String>();
                try {
                    for (int i = 0; i < Data.names.length(); i++) {
                        JSONObject o = Data.names.getJSONObject(i);
                        if (Data.norm(o.getString("n")).contains(nq) || Data.norm(o.optString("m")).contains(nq)) nm.add(o.getString("n") + " — " + o.optString("m"));
                    }
                } catch (Exception e) { }
                if (!nm.isEmpty()) {
                    out.addView(sectionTitle(a, "أسماء الله", nm.size()));
                    for (int i = 0; i < Math.min(4, nm.size()); i++) {
                        TextView t = Core.tv(a, nm.get(i), 13.5f, Core.INK, 400);
                        Core.margin(t, 0, Core.dp(a, 8), 0, 0);
                        out.addView(t);
                    }
                    total += nm.size();
                }

                // الأربعون
                int nw = 0;
                StringBuilder nwb = new StringBuilder();
                try {
                    for (int i = 0; i < Data.nawawi.length(); i++) {
                        JSONObject o = Data.nawawi.getJSONObject(i);
                        if (Data.norm(o.getString("t")).contains(nq)) {
                            nw++;
                            if (nw <= 3) nwb.append("الحديث ").append(Data.ar(o.getInt("n"))).append(" · ");
                        }
                    }
                } catch (Exception e) { }
                if (nw > 0) {
                    out.addView(sectionTitle(a, "الأربعون النووية", nw));
                    TextView t = Core.tv(a, nwb.toString(), 12.5f, Core.SUB, 400);
                    Core.margin(t, 0, Core.dp(a, 8), 0, 0);
                    out.addView(t);
                    total += nw;
                }

                TextView had = Core.button(a, "ابحث في الأحاديث أونلاين", false);
                Core.margin(had, 0, Core.dp(a, 14), 0, 0);
                final String qq = q;
                had.setOnClickListener(v -> a.open(() -> Screens.hadithSearch(a, qq)));
                out.addView(had);

                if (total == 0) {
                    out.addView(Core.tv(a, "مفيش نتايج في المحتوى المحلي", 15f, Core.INK, 700));
                }
            }
        });
        return root;
    }

    static View sectionTitle(MainActivity a, String t, int n) {
        LinearLayout r = Core.row(a);
        Core.margin(r, 0, Core.dp(a, 16), 0, 0);
        r.addView(Core.tv(a, t, 13f, Core.INK, 700));
        View f = new View(a);
        r.addView(f, new LinearLayout.LayoutParams(0, 1, 1f));
        r.addView(Core.tv(a, Data.ar(n) + " نتيجة", 10.5f, Core.SUB, 400));
        return r;
    }

    // ---------------- تفسير آية ----------------
    public static View ayahTafsir(final MainActivity a, final int s, final int ay) {
        final LinearLayout root = page(a);
        root.addView(header(a, "الآية " + Data.ar(ay) + " · التفسير الميسر", "سورة " + Data.surahName(s), true));
        LinearLayout body = Core.card(a);
        Core.margin(body, 0, Core.dp(a, 12), 0, 0);
        TextView verse = Core.qtv(a, Data.ayah(s, ay), 21f, Core.INK);
        verse.setLineSpacing(0, 1.35f);
        verse.setGravity(Gravity.RIGHT);
        body.addView(verse);
        root.addView(body);

        final LinearLayout box = Core.col(a);
        Core.margin(box, 0, Core.dp(a, 12), 0, 0);
        root.addView(box);

        String hit = Tafsir.cached(a, s, ay);
        if (hit != null) {
            showTafsir(a, box, hit, true, s, ay);
            return root;
        }
        TextView load = Core.tv(a, "بيجيب التفسير…", 12f, Core.SUB, 400);
        box.addView(load);
        new Thread(() -> {
            final String t = Tafsir.fetch(a, s, ay);
            a.runOnUiThread(() -> {
                box.removeAllViews();
                if (t != null) showTafsir(a, box, t, true, s, ay);
                else showTafsir(a, box, Data.tafsirOf(s, a), false, s, ay);
            });
        }).start();
        return root;
    }

    static void showTafsir(MainActivity a, LinearLayout box, String text, boolean perAyah, int s, int ay) {
        LinearLayout card = Core.card(a);
        card.addView(Core.kicker(a, perAyah ? "تفسير الآية" : "تفسير السورة كامل (من غير نت)"));
        TextView t = Core.tv(a, text, 14f, Core.INK, 400);
        t.setLineSpacing(Core.dp(a, 7), 1f);
        Core.margin(t, 0, Core.dp(a, 8), 0, 0);
        card.addView(t);
        TextView src = Core.tv(a, perAyah
                ? "المصدر: التفسير الميسر — quranenc.com"
                : "التفصيل لكل آية محتاج نت أول مرة، وبعدها بيتحفظ ويشتغل أوفلاين.", 10.5f, Core.SUB, 400);
        Core.margin(src, 0, Core.dp(a, 10), 0, 0);
        card.addView(src);
        box.addView(card);
    }

    // ---------------- القرّاء ----------------
    public static View reciters(final MainActivity a) {
        final LinearLayout root = page(a);
        final List<Reciters.Person> all = Reciters.people(a);
        root.addView(header(a, Data.ar(Reciters.entryCount(a)) + " مدخل · " + Data.ar(all.size()) + " قارئ", "القرّاء", true));

        final LinearLayout sf = Core.row(a);
        sf.setBackground(Core.bg(Core.BG, Core.LINE, 14, a));
        sf.setPadding(Core.dp(a, 14), Core.dp(a, 2), Core.dp(a, 14), Core.dp(a, 2));
        Core.margin(sf, 0, Core.dp(a, 12), 0, 0);
        TextView mag = Core.tv(a, "⌕", 17f, Core.ACCENT, 700);
        Core.margin(mag, 0, 0, Core.dp(a, 10), 0);
        sf.addView(mag);
        final EditText et = new EditText(a);
        et.setHint("ابحث باسم القارئ");
        et.setTypeface(Core.F);
        et.setTextSize(13.5f);
        et.setHintTextColor(Core.SUB);
        et.setTextColor(Core.INK);
        et.setBackground(null);
        et.setPadding(0, Core.dp(a, 9), 0, Core.dp(a, 9));
        sf.addView(et, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(sf);

        final TextView now = Core.tv(a, "", 11f, Core.SUB, 400);
        Core.margin(now, 0, Core.dp(a, 10), 0, 0);
        root.addView(now);

        final LinearLayout list = Core.col(a);
        Core.margin(list, 0, Core.dp(a, 4), 0, 0);
        root.addView(list);

        final String[] q = {""};
        final String[] openKey = {null};

        final Runnable[] fill = new Runnable[1];
        fill[0] = () -> {
            list.removeAllViews();
            JSONObject cur = Reciters.current(a);
            String curKey = cur == null ? "" : Reciters.keyOf(a, cur);
            now.setText("المختار: " + Reciters.currentName(a)
                    + (Audio.available(a) ? " · بيدعم تلاوة آية آية" : " · تلاوة كاملة بس"));
            String nq = Reciters.normName(q[0]);
            int shown = 0, hidden = 0;
            for (final Reciters.Person p : all) {
                if (nq.length() > 0 && !Reciters.normName(p.name).contains(nq)) continue;
                if (shown >= 80) { hidden++; continue; }
                shown++;
                boolean isOpen = p.name.equals(openKey[0]);
                LinearLayout r = Core.row(a);
                r.setPadding(0, Core.dp(a, 11), 0, Core.dp(a, 11));
                if (p.vip) {
                    TextView vip = Core.tv(a, "VIP", 8.5f, Core.ONACCENT, 700);
                    vip.setBackground(Core.bg(Core.ACCENT, 0, 5, a));
                    vip.setPadding(Core.dp(a, 5), Core.dp(a, 2), Core.dp(a, 5), Core.dp(a, 2));
                    r.addView(vip);
                }
                LinearLayout m = Core.col(a);
                m.addView(Core.tv(a, p.name, 15f, Core.INK, 500));
                String meta;
                if (p.variants.size() > 1) {
                    meta = p.variants.size() == 2 ? "روايتان · اضغط تشوفهم"
                            : Data.ar(p.variants.size()) + " روايات · اضغط تشوفهم";
                } else {
                    JSONObject o0 = p.variants.get(0);
                    meta = Reciters.variantLabel(o0) + " · " + Reciters.sourceLabel(o0)
                            + (Reciters.perAyahDir(o0) != null ? " · آية آية" : " · كاملة بس");
                }
                TextView mt = Core.tv(a, meta, 10.5f, Core.SUB, 400);
                Core.margin(mt, 0, Core.dp(a, 1), 0, 0);
                m.addView(mt);
                r.addView(m);
                Core.margin(m, Core.dp(a, 9), 0, 0, 0);
                r.addView(new View(a), lp(0, 1, 1f));
                boolean sel = false;
                for (JSONObject o1 : p.variants) if (Reciters.keyOf(a, o1).equals(curKey)) sel = true;
                if (sel) {
                    TextView ck = Core.tv(a, "✓ مختار", 10f, Core.ACCENT, 700);
                    Core.margin(ck, 0, 0, Core.dp(a, 8), 0);
                    r.addView(ck);
                }
                r.addView(Core.tv(a, p.variants.size() > 1 ? (isOpen ? "▴" : "▾") : "›", 13f, Core.SUB, 400));
                r.setOnClickListener(v -> {
                    if (p.variants.size() == 1) {
                        select(a, p.variants.get(0), fill[0]);
                    } else {
                        openKey[0] = isOpen ? null : p.name;
                        fill[0].run();
                    }
                });
                list.addView(r);
                if (isOpen) {
                    for (final JSONObject o1 : p.variants) {
                        LinearLayout vr = Core.row(a);
                        vr.setPadding(Core.dp(a, 26), Core.dp(a, 9), Core.dp(a, 4), Core.dp(a, 9));
                        vr.setBackground(Core.bg(Core.CHIP, 0, 10, a));
                        LinearLayout vm = Core.col(a);
                        vm.addView(Core.tv(a, Reciters.variantLabel(o1), 13f, Core.INK, 500));
                        vm.addView(Core.tv(a, Reciters.sourceLabel(o1)
                                + (Reciters.perAyahDir(o1) != null ? " · آية آية" : " · كاملة بس"), 10f, Core.SUB, 400));
                        vr.addView(vm);
                        vr.addView(new View(a), lp(0, 1, 1f));
                        boolean vsel = Reciters.keyOf(a, o1).equals(curKey);
                        vr.addView(Core.tv(a, vsel ? "✓" : "اختار", 11f, vsel ? Core.ACCENT : Core.SUB, 700));
                        vr.setOnClickListener(v -> select(a, o1, fill[0]));
                        list.addView(vr);
                        Core.margin(vr, 0, Core.dp(a, 2), Core.dp(a, 14), Core.dp(a, 4));
                    }
                }
                list.addView(Core.div(a));
            }
            if (shown == 0) list.addView(Core.tv(a, "مفيش قارئ بالاسم ده", 12f, Core.SUB, 400));
            if (hidden > 0) {
                TextView more = Core.tv(a, "وفي " + Data.ar(hidden) + " كمان — اكتب حرف من الاسم", 11f, Core.SUB, 400);
                Core.margin(more, 0, Core.dp(a, 10), 0, 0);
                list.addView(more);
            }
        };
        et.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c2, int x, int y, int z) { }
            public void onTextChanged(CharSequence c2, int x, int y, int z) { }
            public void afterTextChanged(android.text.Editable e2) {
                q[0] = e2 == null ? "" : e2.toString();
                openKey[0] = null;
                fill[0].run();
            }
        });
        fill[0].run();
        return root;
    }

    static void select(MainActivity a, JSONObject o, Runnable refresh) {
        try {
            Reciters.set(a, Reciters.keyOf(a, o), o.optString("n"));
            PlaybackService.send(a, "stop");
            a.toast("اتحفظ: " + o.optString("n"));
            if (refresh != null) refresh.run();
        } catch (Exception e) { }
    }

    // ---------------- المشغّل ----------------
    /** ساعة المشغّل بأرقام لاتينية: «٠» العربي-هندي نقطة، فـ«٠:٠٠» بتتقري ثلاث نقط مش وقت. */
    static CharSequence clock(int ms) {
        int t = Math.max(0, ms) / 1000;
        int h = t / 3600, m = (t % 3600) / 60, sec = t % 60;
        if (h > 0) return String.format(java.util.Locale.US, "%d:%02d:%02d", h, m, sec);
        return String.format(java.util.Locale.US, "%d:%02d", m, sec);
    }

    public static View player(final MainActivity a, final int s) {
        final LinearLayout root = page(a);
        final JSONObject o = Reciters.current(a);
        root.addView(header(a, "تلاوة كاملة", "سورة " + Data.surahName(s), true));

        LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 12), 0, 0);
        card.addView(Core.kicker(a, "القارئ"));
        TextView nm = Core.tv(a, o == null ? "—" : o.optString("n"), 15.5f, Core.INK, 700);
        Core.margin(nm, 0, Core.dp(a, 2), 0, 0);
        card.addView(nm);
        TextView src = Core.tv(a, o == null ? "" : (Reciters.variantLabel(o) + " · " + Reciters.sourceLabel(o)), 10.5f, Core.SUB, 400);
        card.addView(src);

        final LinearLayout track = Core.row(a);
        track.setBackground(Core.bg(Core.LINE, 0, 999, a));
        Core.margin(track, 0, Core.dp(a, 14), 0, 0);
        final View fill = new View(a);
        fill.setBackground(Core.bg(Core.ACCENT, 0, 999, a));
        final View rest = new View(a);
        track.addView(fill, lp(0, Core.dp(a, 8), 0.001f));
        track.addView(rest, lp(0, Core.dp(a, 8), 0.999f));
        card.addView(track);
        track.setOnTouchListener((v, e) -> {
            int d = PlaybackService.durationMs();
            if (d > 0 && v.getWidth() > 0) {
                float f = 1f - Math.min(1f, Math.max(0f, e.getX() / (float) v.getWidth()));
                PlaybackService.seekTo((int) (d * f));
            }
            return true;
        });
        LinearLayout times = Core.row(a);
        final TextView tPos = Core.tv(a, "", 16f, Core.INK, 700);
        tPos.setText(clock(0));
        tPos.setTextDirection(View.TEXT_DIRECTION_LTR);
        final TextView tDur = Core.tv(a, "", 12.5f, Core.SUB, 500);
        tDur.setText("المدة " + clock(0));
        tDur.setTextDirection(View.TEXT_DIRECTION_LTR);
        tPos.setGravity(Gravity.CENTER);
        tDur.setGravity(Gravity.CENTER);
        tPos.setMinWidth(Core.dp(a, 54));
        tDur.setMinWidth(Core.dp(a, 54));
        times.addView(tDur);
        times.addView(new View(a), lp(0, 1, 1f));
        times.addView(tPos);
        card.addView(times);
        Core.margin(times, 0, Core.dp(a, 8), 0, 0);

        final TextView status = Core.tv(a, "", 11f, Core.SUB, 400);
        Core.margin(status, 0, Core.dp(a, 10), 0, 0);
        card.addView(status);
        root.addView(card);

        LinearLayout ctl = Core.row(a);
        ctl.setGravity(Gravity.CENTER);
        Core.margin(ctl, 0, Core.dp(a, 18), 0, 0);
        TextView prev = Core.button(a, "السابقة", false);
        prev.setOnClickListener(v -> {
            if (s > 1) a.open(() -> Screens.player(a, s - 1));
        });
        final TextView pp = Core.button(a, "تشغيل", true);
        pp.setOnClickListener(v -> {
            PlaybackService.playSurah(a, s);
            pp.setText("إيقاف مؤقت");
            status.setText("بيحمّل التلاوة…");
        });
        TextView next = Core.button(a, "التالية", false);
        next.setOnClickListener(v -> {
            if (s < 114) a.open(() -> Screens.player(a, s + 1));
        });
        ctl.addView(prev, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ctl.addView(pp, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ctl.addView(next, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Core.margin(prev, 0, 0, Core.dp(a, 6), 0);
        Core.margin(pp, 0, 0, Core.dp(a, 6), 0);
        root.addView(ctl);

        View dv2 = Core.div(a);
        root.addView(dv2);
        Core.margin(dv2, 0, Core.dp(a, 24), 0, 0);
        TextView change = Core.tv(a, "تغيير القارئ", 12f, Core.ACCENT, 700);
        change.setGravity(Gravity.CENTER);
        change.setOnClickListener(v -> a.open(() -> Screens.reciters(a)));
        root.addView(change);
        Core.margin(change, 0, Core.dp(a, 18), 0, 0);

        // سور القارئ: بدل الفراغ، قائمة حقيقية تنقله لأي سورة بدل «التالية» مية مرة
        View dv3 = Core.div(a);
        root.addView(dv3);
        Core.margin(dv3, 0, Core.dp(a, 20), 0, 0);
        LinearLayout sh = Core.row(a);
        sh.addView(Core.tv(a, "سور القارئ", 13f, Core.INK, 700));
        sh.addView(new View(a), lp(0, 1, 1f));
        sh.addView(Core.tv(a, "١١٤ سورة", 10.5f, Core.SUB, 400));
        Core.margin(sh, 0, Core.dp(a, 16), 0, 0);
        root.addView(sh);
        for (int i = 1; i <= 114; i++) {
            final int si = i;
            boolean cur = (i == s);
            LinearLayout r = Core.row(a);
            r.setPadding(0, Core.dp(a, 10), 0, Core.dp(a, 10));
            TextView n = Core.tv(a, Data.ar(i), 11.5f, cur ? Core.ONACCENT : Core.SUB, 700);
            n.setGravity(Gravity.CENTER);
            n.setBackground(Core.bg(cur ? Core.ACCENT : Core.CHIP, 0, 999, a));
            int sz = Core.dp(a, 28);
            n.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
            r.addView(n);
            LinearLayout m = Core.col(a);
            Core.margin(m, Core.dp(a, 12), 0, 0, 0);
            m.addView(Core.tv(a, Data.surahName(i), 14.5f, cur ? Core.ACCENT : Core.INK, cur ? 700 : 500));
            TextView mm = Core.tv(a, Data.surahType(i) + " · " + Data.ayahCountText(Data.ayahCount(i)), 10f, Core.SUB, 400);
            Core.margin(mm, 0, Core.dp(a, 2), 0, 0);
            m.addView(mm);
            r.addView(m);
            r.addView(new View(a), lp(0, 1, 1f));
            if (cur) {
                TextView now = Core.tv(a, "بتتلا الآن", 9.5f, Core.ACCENT, 700);
                now.setBackground(Core.bg(0x00000000, Core.ACCENT, 999, a));
                now.setPadding(Core.dp(a, 9), Core.dp(a, 4), Core.dp(a, 9), Core.dp(a, 4));
                r.addView(now);
            } else {
                r.addView(Core.tv(a, "›", 15f, Core.SUB, 400));
            }
            r.setOnClickListener(v -> {
                a.open(() -> Screens.player(a, si));
                PlaybackService.playSurah(a, si);
            });
            root.addView(r);
            root.addView(Core.div(a));
        }

        final android.os.Handler h = new android.os.Handler();
        final Runnable tick = new Runnable() {
            public void run() {
                if (!pp.isAttachedToWindow()) return;
                int d = PlaybackService.durationMs(), p2 = PlaybackService.positionMs();
                if (d > 0) {
                    float f = Math.min(1f, Math.max(0f, p2 / (float) d));
                    fill.setLayoutParams(lp(0, Core.dp(a, 8), Math.max(0.001f, f)));
                    rest.setLayoutParams(lp(0, Core.dp(a, 8), Math.max(0.001f, 1f - f)));
                    tPos.setText(clock(p2));
                    tDur.setText("المدة " + clock(d));
                }
                String e2 = PlaybackService.errorText();
                if (e2 != null) status.setText(e2);
                else if (PlaybackService.fellBack()) status.setText("المصدر الكامل مش متاح للقارئ ده — بنشغّل آية آية");
                else if (PlaybackService.playing()) status.setText(PlaybackService.surahMode() ? "شغّال · تلاوة كاملة" : "شغّال · آية آية");
                else status.setText(PlaybackService.alive() ? "متوقف مؤقتًا" : "لسه ما بدأتش");
                pp.setText(PlaybackService.playing() ? "إيقاف مؤقت" : "تشغيل");
                h.postDelayed(this, 700);
            }
        };
        h.postDelayed(tick, 200);

        return root;
    }

    // ---------------- المكتبة ----------------
    static String mb(long bytes) {
        double m = bytes / 1048576.0;
        if (m >= 1) return Data.ar((int) Math.round(m)) + " ميجا";
        return Data.ar((int) Math.round(bytes / 1024.0)) + " كيلو";
    }

    public static View library(final MainActivity a) {
        final LinearLayout root = page(a);
        root.addView(header(a, "كتب موثّقة فقط", "المكتبة", false));
        TextView sub = Core.tv(a, "الكتب المتاحة كلها بمصدر وترخيص واضح. أي كتاب مالوش مصدر موثّق مش موجود هنا.", 11.5f, Core.SUB, 400);
        Core.margin(sub, 0, Core.dp(a, 8), 0, 0);
        root.addView(sub);

        LinearLayout bundled = Core.card(a);
        Core.margin(bundled, 0, Core.dp(a, 14), 0, 0);
        bundled.addView(Core.kicker(a, "جاهز أوفلاين داخل التطبيق"));
        bundled.addView(Core.tv(a, "القرآن الكريم · التفسير الميسر · حصن المسلم · الأربعون النووية", 13f, Core.INK, 500));
        root.addView(bundled);

        try {
            JSONArray arr = Library.books(a);
            for (int i = 0; i < arr.length(); i++) {
                final JSONObject b = arr.getJSONObject(i);
                final String id = b.getString("id");
                LinearLayout card = Core.card(a);
                Core.margin(card, 0, Core.dp(a, 10), 0, 0);
                LinearLayout row = Core.row(a);
                TextView cover = Core.tv(a, b.getString("n").substring(0, 1), 22f, Core.ACCENT, 700);
                cover.setTypeface(Core.Q);
                cover.setGravity(Gravity.CENTER);
                cover.setBackground(Core.bg(0x00000000, Core.LINE, 12, a));
                int cs = Core.dp(a, 46);
                cover.setLayoutParams(new LinearLayout.LayoutParams(cs, cs));
                row.addView(cover);
                LinearLayout col = Core.col(a);
                Core.margin(col, Core.dp(a, 12), 0, 0, 0);
                col.addView(Core.tv(a, b.getString("n"), 15f, Core.INK, 700));
                col.addView(Core.tv(a, b.getString("a"), 11f, Core.SUB, 400));
                col.addView(Core.tv(a, Data.hadithCount(b.optInt("cnt")) + " · " + mb(b.optLong("size")), 10.5f, Core.SUB, 400));
                TextView lic = Core.tv(a, b.optString("lic"), 9.5f, Core.SUB, 400);
                Core.margin(lic, 0, Core.dp(a, 1), 0, 0);
                col.addView(lic);
                row.addView(col);
                card.addView(row);

                final TextView state = Core.tv(a, "", 11f, Core.ACCENT, 700);
                final LinearLayout actions = Core.row(a);
                LinearLayout actRow = Core.row(a);
                Core.margin(actRow, 0, Core.dp(a, 12), 0, 0);
                actRow.addView(state);
                actRow.addView(new View(a), lp(0, 1, 1f));
                actRow.addView(actions);
                card.addView(actRow);

                final Runnable[] ref = new Runnable[1];
                ref[0] = new Runnable() {
                    public void run() {
                        actions.removeAllViews();
                        if (Library.downloaded(a, id)) {
                            state.setText("محفوظ على الجهاز ✓ · " + mb(Library.onDisk(a, id)));
                            TextView open = Core.pill(a, "افتح الكتاب", true);
                            open.setOnClickListener(v -> a.open(() -> Screens.book(a, id)));
                            actions.addView(open);
                            TextView del = Core.pill(a, "احذف", false);
                            Core.margin(del, Core.dp(a, 8), 0, 0, 0);
                            del.setOnClickListener(v -> {
                                Library.delete(a, id);
                                a.rebuild();
                            });
                            actions.addView(del);
                        } else {
                            state.setText("محتاج نت أول مرة للتحميل");
                            TextView dl = Core.pill(a, "حمّل " + mb(b.optLong("size")), true);
                            dl.setOnClickListener(v -> {
                                state.setText("بيبدأ التحميل…");
                                Library.download(a, id, b.optString("url"), new Library.Progress() {
                                    public void onProgress(final int pct, long done, long total) {
                                        a.runOnUiThread(() -> state.setText("جاري " + Data.ar(pct) + "٪ · " + mb(done) + " من " + mb(total)));
                                    }
                                    public void onDone(final boolean ok) {
                                        a.runOnUiThread(() -> {
                                            if (ok && ref[0] != null) ref[0].run();
                                            else state.setText("التحميل وقف — دوس تاني وهمكمّل من حيث وقف");
                                        });
                                    }
                                });
                            });
                            actions.addView(dl);
                        }
                    }
                };
                ref[0].run();
                root.addView(card);
            }
        } catch (Exception e) { }
        return root;
    }

    public static View book(final MainActivity a, final String id) {
        final LinearLayout root = page(a);
        String title0 = id, src = "", lic = "";
        try {
            JSONArray arr = Library.books(a);
            for (int i = 0; i < arr.length(); i++) {
                if (id.equals(arr.getJSONObject(i).getString("id"))) {
                    title0 = arr.getJSONObject(i).getString("n");
                    src = arr.getJSONObject(i).optString("src");
                    lic = arr.getJSONObject(i).optString("lic");
                    break;
                }
            }
        } catch (Exception e) { }
        final String title = title0;
        root.addView(header(a, "من المكتبة", title, true));
        JSONObject bk = Library.book(a, id);
        if (bk == null) {
            root.addView(Core.tv(a, "الكتاب مش محمّل على الجهاز", 14f, Core.SUB, 400));
            return root;
        }
        TextView note = Core.tv(a, "المصدر: " + src + " · " + lic + " · النص من الطبعة المتداولة", 10f, Core.SUB, 400);
        Core.margin(note, 0, Core.dp(a, 8), 0, 0);
        root.addView(note);

        final EditText et = new EditText(a);
        et.setHint("ابحث جوه الكتاب");
        et.setTypeface(Core.F);
        et.setTextSize(13.5f);
        et.setHintTextColor(Core.SUB);
        et.setTextColor(Core.INK);
        et.setBackground(Core.bg(Core.BG, Core.LINE, 12, a));
        et.setPadding(Core.dp(a, 12), Core.dp(a, 9), Core.dp(a, 12), Core.dp(a, 9));
        Core.margin(et, 0, Core.dp(a, 12), 0, 0);
        root.addView(et);

        final LinearLayout out = Core.col(a);
        Core.margin(out, 0, Core.dp(a, 10), 0, 0);
        root.addView(out);

        final JSONArray hs = Library.hadiths(bk);
        // فهرس الأبواب: تجميع حسب chapterId
        final java.util.LinkedHashMap<Integer, Integer> counts = new java.util.LinkedHashMap<Integer, Integer>();
        for (int i = 0; i < hs.length(); i++) {
            try {
                int cid = hs.getJSONObject(i).optInt("chapterId", 1);
                Integer c = counts.get(cid);
                counts.put(cid, c == null ? 1 : c + 1);
            } catch (Exception e) { }
        }
        int idx = 0;
        for (Integer cid : counts.keySet()) {
            final int c = cid;
            LinearLayout r = listRow(a, null, "الكتاب " + Data.ar(++idx), Data.hadithCount(counts.get(cid)), "فتح ›");
            r.setOnClickListener(v -> a.open(() -> bookChapter(a, id, title, c)));
            out.addView(r);
            out.addView(Core.div(a));
        }

        et.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
            public void onTextChanged(CharSequence s, int x, int y, int z) { }
            public void afterTextChanged(Editable ed) {
                String q = Data.norm(ed.toString().trim());
                if (q.length() < 3) {
                    a.rebuild();
                    return;
                }
                out.removeAllViews();
                int shown = 0;
                for (int i = 0; i < hs.length() && shown < 20; i++) {
                    try {
                        JSONObject h = hs.getJSONObject(i);
                        String text = h.optString("text");
                        if (!Data.norm(text).contains(q)) continue;
                        LinearLayout card = Core.card(a);
                        Core.margin(card, 0, Core.dp(a, 8), 0, 0);
                        card.addView(Core.kicker(a, "الحديث " + Data.ar(h.optInt("hadithnumber", i + 1))));
                        TextView t = Core.qtv(a, text.length() > 400 ? text.substring(0, 400) + "…" : text, 16f, Core.INK);
                        t.setLineSpacing(0, 1.4f);
                        Core.margin(t, 0, Core.dp(a, 6), 0, 0);
                        card.addView(t);
                        out.addView(card);
                        shown++;
                    } catch (Exception e) { }
                }
                if (shown == 0) out.addView(Core.tv(a, "مفيش نتايج جوه الكتاب", 13f, Core.SUB, 400));
            }
        });
        return root;
    }

    public static View bookChapter(final MainActivity a, final String id, final String title, final int chapterId) {
        final LinearLayout root = page(a);
        root.addView(header(a, title, "الكتاب " + Data.ar(chapterId), true));
        JSONObject bk = Library.book(a, id);
        final JSONArray hs = Library.hadiths(bk);
        int shown = 0;
        for (int i = 0; i < hs.length(); i++) {
            try {
                JSONObject h = hs.getJSONObject(i);
                if (h.optInt("chapterId", 1) != chapterId) continue;
                String text = h.optString("text");
                if (text.length() == 0) continue;
                LinearLayout card = Core.card(a);
                Core.margin(card, 0, Core.dp(a, 8), 0, 0);
                card.addView(Core.kicker(a, "الحديث " + Data.ar(h.optInt("hadithnumber", shown + 1))));
                TextView t = Core.qtv(a, text, 17f, Core.INK);
                t.setLineSpacing(0, 1.4f);
                Core.margin(t, 0, Core.dp(a, 6), 0, 0);
                card.addView(t);
                root.addView(card);
                shown++;
            } catch (Exception e) { }
        }
        TextView n = Core.tv(a, Data.hadithCount(shown) + " في هذا الباب", 10.5f, Core.SUB, 400);
        Core.margin(n, 0, Core.dp(a, 12), 0, 0);
        root.addView(n);
        return root;
    }

    // ---------------- الصيام ----------------
    public static View fasting(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "من نفس المواقيت", "الصيام", true));
        Date[] t = Prayers.times(a, new Date());
        long now = System.currentTimeMillis();
        LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 12), 0, 0);
        card.addView(Core.kicker(a, "الإمساك (الفجر)"));
        card.addView(Core.tv(a, Prayers.hm(t[0]) + " " + Prayers.suffix(t[0]), 20f, Core.INK, 700));
        card.addView(Core.kicker(a, "الإفطار (المغرب)"));
        TextView m = Core.tv(a, Prayers.hm(t[4]) + " " + Prayers.suffix(t[4]), 20f, Core.ACCENT, 700);
        Core.margin(m, 0, Core.dp(a, 4), 0, 0);
        card.addView(m);
        long left = t[4].getTime() - now;
        if (left > 0) {
            TextView c = Core.tv(a, "باقي " + Prayers.dur(left) + " على الإفطار", 12f, Core.SUB, 400);
            Core.margin(c, 0, Core.dp(a, 8), 0, 0);
            card.addView(c);
        }
        root.addView(card);
        setting(a, root, "تذكير صيام الاثنين والخميس", Core.p.getBoolean("notif_fast", false) ? "مفعّل" : "مقفول", v -> {
            Core.p.edit().putBoolean("notif_fast", !Core.p.getBoolean("notif_fast", false)).apply();
            Notify.cancelAll(a);
            Notify.scheduleAll(a);
            a.rebuild();
        });
        setting(a, root, "تذكير سورة الكهف يوم الجمعة", Core.p.getBoolean("notif_kahf", false) ? "مفعّل" : "مقفول", v -> {
            Core.p.edit().putBoolean("notif_kahf", !Core.p.getBoolean("notif_kahf", false)).apply();
            Notify.cancelAll(a);
            Notify.scheduleAll(a);
            a.rebuild();
        });
        TextView note = Core.tv(a, "المواقيت محسوبة فلكيًا — راجع تقويم بلدك للتأكيد.", 10.5f, Core.SUB, 400);
        Core.margin(note, 0, Core.dp(a, 12), 0, 0);
        root.addView(note);
        return root;
    }

    static String offsetSummary(MainActivity a) {
        StringBuilder b = new StringBuilder();
        int n = 0;
        for (int i = 0; i < Prayers.NAMES.length; i++) {
            int o = Prayers.offset(a, i);
            if (o != 0) {
                if (n++ > 0) b.append(" · ");
                b.append(Prayers.NAMES[i]).append(' ').append(o > 0 ? "+" : "").append(Data.ar(o));
            }
        }
        return n == 0 ? "مفيش تعديل" : b.toString();
    }

    static void offsetDialog(final MainActivity a) {
        new AlertDialog.Builder(a).setTitle("اختار الصلاة")
                .setItems(Prayers.NAMES, (d, w) -> {
                    final int pi = w;
                    final String[] opts = {"−٥", "−٢", "٠", "+٢", "+٥", "+١٠"};
                    final int[] vals = {-5, -2, 0, 2, 5, 10};
                    new AlertDialog.Builder(a).setTitle(Prayers.NAMES[pi] + " — تعديل بالدقايق")
                            .setItems(opts, (d2, x) -> {
                                Core.p.edit().putInt("poff_" + pi, vals[x]).apply();
                                Notify.cancelAll(a);
                                Notify.scheduleAll(a);
                                a.rebuild();
                            }).show();
                }).show();
    }

    // ---------------- أذكار مخصصة ----------------
    public static View customAdhkar(final MainActivity a) {
        final LinearLayout root = page(a);
        root.addView(header(a, "أذكارك إنت", "أذكاري", true));
        JSONArray arr = CustomAdhkar.all(a);
        if (arr.length() == 0) {
            TextView t = Core.tv(a, "لسه مفيش أذكار خاصة بيك. ضيف ذكر بالعنوان والنص والعدد، وتقدر تحدد تنبيه لكل ذكر.", 12.5f, Core.SUB, 400);
            t.setLineSpacing(Core.dp(a, 5), 1f);
            Core.margin(t, 0, Core.dp(a, 12), 0, 0);
            root.addView(t);
        }
        for (int i = 0; i < arr.length(); i++) {
            try {
                final int idx = i;
                JSONObject o = arr.getJSONObject(i);
                LinearLayout card = Core.card(a);
                Core.margin(card, 0, Core.dp(a, 10), 0, 0);
                card.addView(Core.tv(a, o.optString("t"), 15f, Core.INK, 700));
                TextView x = Core.qtv(a, o.optString("x"), 17f, Core.INK);
                x.setLineSpacing(0, 1.35f);
                Core.margin(x, 0, Core.dp(a, 6), 0, 0);
                card.addView(x);
                String meta = "العدد " + Data.ar(o.optInt("c", 1));
                if (o.optBoolean("on", false)) meta += " · تنبيه " + Data.ar(o.optInt("h", 8)) + ":" + String.format(Locale.US, "%02d", o.optInt("m", 0));
                card.addView(Core.tv(a, meta, 10.5f, Core.SUB, 400));
                LinearLayout acts = Core.row(a);
                Core.margin(acts, 0, Core.dp(a, 8), 0, 0);
                TextView del = Core.pill(a, "احذف", false);
                del.setOnClickListener(v -> {
                    CustomAdhkar.remove(a, idx);
                    Notify.cancelAll(a);
                    Notify.scheduleAll(a);
                    a.rebuild();
                });
                acts.addView(del);
                card.addView(acts);
                root.addView(card);
            } catch (Exception e) { }
        }
        TextView add = Core.button(a, "ضيف ذكر جديد", true);
        Core.margin(add, 0, Core.dp(a, 16), 0, 0);
        add.setOnClickListener(v -> addCustomDialog(a));
        root.addView(add);
        return root;
    }

    static void addCustomDialog(final MainActivity a) {
        LinearLayout box = Core.col(a);
        box.setPadding(Core.dp(a, 18), Core.dp(a, 8), Core.dp(a, 18), 0);
        final EditText title = new EditText(a);
        title.setHint("العنوان (مثال: استغفار)");
        title.setTypeface(Core.F);
        title.setTextColor(Core.INK);
        title.setHintTextColor(Core.SUB);
        box.addView(title);
        final EditText body = new EditText(a);
        body.setHint("نص الذكر");
        body.setTypeface(Core.F);
        body.setTextColor(Core.INK);
        body.setHintTextColor(Core.SUB);
        box.addView(body);
        final EditText count = new EditText(a);
        count.setHint("العدد (١٠٠)");
        count.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        count.setTypeface(Core.F);
        count.setTextColor(Core.INK);
        count.setHintTextColor(Core.SUB);
        box.addView(count);
        final EditText time = new EditText(a);
        time.setHint("وقت التنبيه 24h زي 20:30 (سيبه فاضي لو مش عايز)");
        time.setTypeface(Core.F);
        time.setTextColor(Core.INK);
        time.setHintTextColor(Core.SUB);
        box.addView(time);
        new AlertDialog.Builder(a).setTitle("ذكر جديد").setView(box)
                .setPositiveButton("حفظ", (d, w) -> {
                    String t = title.getText().toString().trim();
                    String x = body.getText().toString().trim();
                    if (t.length() == 0 || x.length() == 0) { a.toast("اكتب عنوان ونص"); return; }
                    int c = 1;
                    try { c = Integer.parseInt(count.getText().toString().trim()); } catch (Exception e) { }
                    int h = -1, m = 0;
                    String tm = time.getText().toString().trim();
                    if (tm.contains(":")) {
                        try {
                            h = Integer.parseInt(tm.split(":")[0]);
                            m = Integer.parseInt(tm.split(":")[1]);
                        } catch (Exception e) { h = -1; }
                    }
                    CustomAdhkar.add(a, t, x, c, h, m);
                    Notify.cancelAll(a);
                    Notify.scheduleAll(a);
                    a.rebuild();
                })
                .setNegativeButton("إلغاء", null).show();
    }

    // ---------------- عدّاد الصلاة على النبي ----------------
    public static View salawat(final MainActivity a) {
        final LinearLayout root = page(a);
        root.addView(header(a, "ذكر مستقل", "الصلاة على النبي", true));
        final String day = dayKey(0);
        final int[] c = {Core.p.getInt("salawat_" + day, 0)};
        final int total = Core.p.getInt("salawat_total", 0);
        LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 14), 0, 0);
        card.addView(Core.kicker(a, "النهاردة"));
        final TextView big = Core.tv(a, Data.ar(c[0]), 58f, Core.ACCENT, 700);
        big.setGravity(Gravity.CENTER);
        card.addView(big);
        TextView all = Core.tv(a, "الإجمالي " + Data.ar(total) + " مرة", 11.5f, Core.SUB, 400);
        all.setGravity(Gravity.CENTER);
        card.addView(all);
        TextView text = Core.qtv(a, "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", 22f, Core.INK);
        text.setGravity(Gravity.CENTER);
        Core.margin(text, 0, Core.dp(a, 14), 0, 0);
        card.addView(text);
        root.addView(card);
        TextView btn = Core.button(a, "صلِّ على النبي", true);
        Core.margin(btn, 0, Core.dp(a, 14), 0, 0);
        btn.setOnClickListener(v -> {
            c[0]++;
            Core.p.edit().putInt("salawat_" + day, c[0]).putInt("salawat_total", Core.p.getInt("salawat_total", 0) + 1).apply();
            big.setText(Data.ar(c[0]));
            all.setText("الإجمالي " + Data.ar(Core.p.getInt("salawat_total", 0)) + " مرة");
        });
        root.addView(btn);
        return root;
    }

    // ---------------- الطريق ----------------
    public static final String[] PATH_DHIKR = {"سُبْحَانَ الله", "الْحَمْدُ لِلَّه", "اللهُ أَكْبَر", "لَا إِلَهَ إِلَّا الله",
            "أَسْتَغْفِرُ الله", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِالله", "سُبْحَانَ اللهِ وَبِحَمْدِه", "اللهُمَّ صَلِّ عَلَى مُحَمَّد"};

    /** شريط الحالة بيبقى غامق على شاشة الطريق زي التصميم. */
    static void sceneBars(MainActivity a, boolean night) {
        try {
            Window w = a.getWindow();
            w.setStatusBarColor(night ? 0xFF04191C : 0xFF0A272F);
            if (Build.VERSION.SDK_INT >= 23) {
                View dv = w.getDecorView();
                int f = dv.getSystemUiVisibility();
                f &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                dv.setSystemUiVisibility(f);
            }
        } catch (Throwable t) { }
    }

    static Drawable cardBg(Context c, boolean night, PathArt art) {
        return new OrnamentBg(night ? 0xFF0D2239 : 0xFF125C5F,
                night ? 0xFF071628 : 0xFF1C4A50,
                night ? 0x99C9A227 : 0x99A98B3F,
                Core.dp(c, 20f), Math.max(1f, Core.dp(c, 0.9f)),
                art == null ? null : art.ornament);
    }

    static Drawable pillBg(Context c, boolean night) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(night ? 0xFF263A3C : 0xFF2F4B51);
        g.setCornerRadius(Core.dp(c, 17f));
        g.setStroke(Math.max(1, Core.dp(c, 0.9f)), night ? 0x99C9A227 : 0x99A98B3F);
        return g;
    }

    public static View path(final MainActivity a) {
        final boolean night = Core.dark;
        final PathArt art = PathArt.get(a);
        sceneBars(a, night);

        final FrameLayout root = new FrameLayout(a);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(night ? 0xFF04191C : 0xFF0A272F);


        LinearLayout chrome = Core.col(a);
        chrome.setPadding(Core.dp(a, 18), Core.dp(a, 14), Core.dp(a, 18), Core.dp(a, 16));
        root.addView(chrome, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final int[] count = {Core.p.getInt("path_count", 0)};
        final int[] stage = {Math.min(10, count[0] / 100 + 1)};
        final int[] inStage = {count[0] % 100};
        final int dayN = epochDay();

        // ---- العالم ثلاثي الأبعاد (WebView محلي، three.js مضمّن، بدون أي شبكة)
        final WebView[] webRef = new WebView[1];
        final int px = a.getResources().getDisplayMetrics().heightPixels;
        try {
            WebView web = new WebView(a);
            WebSettings ws = web.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(false);
            ws.setAllowFileAccess(true);
            ws.setAllowFileAccessFromFileURLs(true);
            ws.setAllowUniversalAccessFromFileURLs(false);
            ws.setBlockNetworkLoads(true);
            ws.setSupportZoom(false);
            ws.setBuiltInZoomControls(false);
            ws.setCacheMode(WebSettings.LOAD_NO_CACHE);
            web.setBackgroundColor(night ? 0xFF04161D : 0xFF2F8F8B);
            web.setVerticalScrollBarEnabled(false);
            web.setHorizontalScrollBarEnabled(false);
            web.setOverScrollMode(View.OVER_SCROLL_NEVER);
            final int st0 = stage[0], in0 = inStage[0];
            web.addJavascriptInterface(new Object() {
                @JavascriptInterface public void onReady(String m) {
                    a.runOnUiThread(new Runnable() { public void run() {
                        WebView w = webRef[0];
                        if (w == null) return;
                        w.evaluateJavascript("HASNA.setWorld(" + st0 + "," + dayN + ")", null);
                        w.evaluateJavascript("HASNA.setNight(" + (night ? "true" : "false") + ")", null);
                        w.evaluateJavascript("HASNA.setStep(" + in0 + ")", null);
                        w.evaluateJavascript("HASNA.snap()", null);
                    }});
                }
                @JavascriptInterface public void onFail(final String m) {
                    a.runOnUiThread(new Runnable() { public void run() { pathFallback(root, webRef, a, art, in0); }});
                }
                @JavascriptInterface public void onDegrade(String m) { }
            }, "Android");
            web.loadUrl("file:///android_asset/web3d/index.html");
            webRef[0] = web;
            root.addView(web, 0, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, px));
        } catch (Throwable t) {
            webRef[0] = null;
        }
        final java.util.function.IntConsumer push3d = new java.util.function.IntConsumer() {
            public void accept(int v) {
                WebView w = webRef[0];
                if (w != null) w.evaluateJavascript("HASNA.setStep(" + v + ")", null);
            }
        };

        // ---- الترويسة: إغلاق (يمين) · المرحلة (وسط) · ترس (شمال)
        LinearLayout top = Core.row(a);
        IconBtn close = new IconBtn(a, IconBtn.CLOSE, night);
        close.setOnClickListener(v -> a.back());
        IconBtn gear = new IconBtn(a, IconBtn.GEAR, night);
        gear.setOnClickListener(v -> a.open(() -> Screens.settings(a)));
        final TextView pill = Core.tv(a, "", 11.5f, 0xFFF0EDE3, 500);
        pill.setGravity(Gravity.CENTER);
        pill.setBackground(pillBg(a, night));
        pill.setPadding(Core.dp(a, 15), Core.dp(a, 6), Core.dp(a, 15), Core.dp(a, 6));
        LinearLayout mid = Core.row(a);
        mid.setGravity(Gravity.CENTER);
        mid.addView(pill);
        top.addView(close, new LinearLayout.LayoutParams(Core.dp(a, 40), Core.dp(a, 40)));
        top.addView(mid, new LinearLayout.LayoutParams(0, Core.dp(a, 40), 1f));
        top.addView(gear, new LinearLayout.LayoutParams(Core.dp(a, 40), Core.dp(a, 40)));
        chrome.addView(top);

        // ---- الكارت
        LinearLayout card = Core.col(a);
        card.setBackground(cardBg(a, night, art));
        card.setPadding(Core.dp(a, 20), Core.dp(a, 14), Core.dp(a, 20), Core.dp(a, 16));
        Core.margin(card, 0, Core.dp(a, 16), 0, 0);

        // الذكر هو بطل الكارت: أكبر عنصر، في النص، بمساحة كافية
        final SceneText word = new SceneText(a, 36f, 0xFFFFFCF2, 8f, 0x77000000);
        word.setText(PATH_DHIKR[(stage[0] - 1) % PATH_DHIKR.length]);
        card.addView(word, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Core.dp(a, 62)));

        // العدّاد و«من ١٠٠» والشريط = مجموعة واحدة متلاصقة
        LinearLayout group = Core.col(a);
        final PathCount counter = new PathCount(a);
        counter.setValue(Data.ar(inStage[0]));
        group.addView(counter, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Core.dp(a, 44)));

        final PathBar bar = new PathBar(a, night);
        bar.setFrac(inStage[0] / 100f);
        Core.margin(bar, 0, Core.dp(a, 2), 0, 0);
        group.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Core.dp(a, 14)));
        Core.margin(group, 0, Core.dp(a, 6), 0, 0);
        card.addView(group);
        chrome.addView(card);

        chrome.addView(new View(a), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // ---- زر التسبيح
        final TapBtn btn = new TapBtn(a, night, art, PATH_DHIKR[(stage[0] - 1) % PATH_DHIKR.length]);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(Core.dp(a, 112), Core.dp(a, 112));
        tlp.gravity = Gravity.CENTER_HORIZONTAL;
        chrome.addView(btn, tlp);


        TextView hint = Core.tv(a, "كل ضغطة خطوة على الطريق", 13f, night ? 0xFFF7F4E6 : 0xFF123330, 600);
        hint.setGravity(Gravity.CENTER);
        if (night) hint.setShadowLayer(Core.dp(a, 3f), 0, Core.dp(a, 1), 0xCC000000);
        Core.margin(hint, 0, Core.dp(a, 6), 0, 0);
        chrome.addView(hint);

        final Runnable paint = new Runnable() {
            public void run() {
                pill.setText("المرحلة " + Data.ar(stage[0]) + " من ١٠");
                counter.setValue(Data.ar(inStage[0]));
                bar.setFrac(inStage[0] / 100f);
            }
        };
        paint.run();

        final Runnable step = new Runnable() {
            public void run() {
                count[0]++;
                int st = Math.min(10, count[0] / 100 + 1);
                int in = count[0] % 100;
                if (count[0] % 100 == 0 && st > stage[0]) {
                    // خلصت مرحلة
                    Core.p.edit().putInt("path_unlocked", Math.min(10, st)).apply();
                    final int done = stage[0];
                    stage[0] = st;
                    inStage[0] = 0;
                    paint.run();
                    push3d.accept(0);
                    word.setText(PATH_DHIKR[(st - 1) % PATH_DHIKR.length]);
                    btn.setWord(PATH_DHIKR[(st - 1) % PATH_DHIKR.length]);
                    Core.p.edit().putInt("path_count", count[0]).apply();
                    showStageDone(a, done);
                    return;
                }
                stage[0] = st;
                inStage[0] = in;
                paint.run();
                push3d.accept(in);
                Core.p.edit().putInt("path_count", count[0])
                        .putInt("tasbih_today", Core.p.getInt("tasbih_today", 0) + 1)
                        .putInt("tasbih_count", Core.p.getInt("tasbih_count", 0) + 1).apply();
            }
        };
        root.setClickable(true);
        root.setOnClickListener(v -> step.run());
        btn.setOnClickListener(v -> step.run());
        return root;
    }

    /** لو الجهاز مش قادر يشغّل WebGL، نرجع للوحة الثنائية بدل شاشة فاضية — وبنسجّل إن ده حصل. */
    static void pathFallback(FrameLayout root, WebView[] webRef, MainActivity a, PathArt art, int in) {
        try {
            if (webRef[0] != null) { root.removeView(webRef[0]); webRef[0] = null; }
            PathView pv = new PathView(a);
            pv.art = art;
            pv.setSteps(in, false);
            root.addView(pv, 0, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable t) { }
    }

    static int epochDay() {
        long now = System.currentTimeMillis() + java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis());
        return (int) (now / 86400000L);
    }

    static Drawable goPill(Context c, boolean night) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(Core.dp(c, 22));
        g.setColor(night ? 0xFFE7C24E : 0xFFF7E3A8);
        g.setStroke(Core.dp(c, 1.4f), 0xFFB8912F);
        return g;
    }

    static void showStageDone(final MainActivity a, int stage) {
        LinearLayout box = Core.col(a);
        box.setPadding(Core.dp(a, 22), Core.dp(a, 10), Core.dp(a, 22), 0);
        TextView t = Core.tv(a, "خلصت المرحلة " + Data.ar(stage) + " من ١٠ — فتحت المرحلة " + Data.ar(Math.min(10, stage + 1)) + ".", 14f, Core.INK, 500);
        t.setLineSpacing(Core.dp(a, 5), 1f);
        box.addView(t);
        new AlertDialog.Builder(a).setTitle("الطريق").setView(box)
                .setPositiveButton("كمّل", null).show();
    }

    // ---------------- مواعظ وحكم ----------------
    static String MZ_THEME = null;

    /** البيانات لازم تكون سليمة، وإلا القسم يختفي بدل ما نعرض حاجة مخترعة. */
    static JSONArray mawaizOk() {
        JSONArray a = Data.mawaiz;
        if (a == null || a.length() == 0) return null;
        try {
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                if (o.optString("text", "").length() == 0) return null;
                if (o.optString("ref", "").length() == 0) return null;
                if (o.optString("id", "").length() == 0) return null;
            }
        } catch (Throwable t) {
            return null;
        }
        return a;
    }

    static String mzf(JSONObject o, String k) {
        try { return o.optString(k, ""); } catch (Throwable t) { return ""; }
    }

    /** أربعة ثابتة طول اليوم، بتتغير بعد نص الليل. */
    static int[] dayPicks(int total, int k) {
        Calendar cl = Calendar.getInstance();
        long seed = cl.get(Calendar.YEAR) * 10000L + (cl.get(Calendar.MONTH) + 1) * 100L + cl.get(Calendar.DAY_OF_MONTH);
        long st = seed * 6364136223846793005L + 1442695040888963407L;
        int[] out = new int[k];
        boolean[] used = new boolean[total];
        for (int i = 0; i < k; i++) {
            st = st * 6364136223846793005L + 1442695040888963407L;
            int idx = (int) ((st >>> 33) % total);
            int guard = 0;
            while (used[idx] && guard++ < total) idx = (idx + 1) % total;
            used[idx] = true;
            out[i] = idx;
        }
        return out;
    }

    static String mzBadge(JSONObject o) {
        if (mzf(o, "kind").equals("hadith")) {
            String g = mzf(o, "grade");
            return g.length() > 0 ? "حديث · " + g : "حديث";
        }
        return "قرآن كريم";
    }

    static void addChip(MainActivity a, LinearLayout row, String label, boolean on, final Runnable act) {
        TextView c = Core.tv(a, label, 12f, on ? Core.ONACCENT : Core.INK, on ? 700 : 400);
        c.setBackground(Core.bg(on ? Core.ACCENT : Core.BG, on ? 0 : Core.LINE, 999, a));
        c.setPadding(Core.dp(a, 13), Core.dp(a, 7), Core.dp(a, 13), Core.dp(a, 7));
        Core.margin(c, Core.dp(a, 6), 0, 0, 0);
        c.setOnClickListener(v -> act.run());
        row.addView(c);
    }

    static View mawaizCard(final MainActivity a) {
        JSONArray mz = mawaizOk();
        if (mz == null) return null;
        LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 12), 0, 0);
        LinearLayout hrow = Core.row(a);
        hrow.addView(Core.tv(a, "مواعظ اليوم", 15f, Core.INK, 700));
        hrow.addView(new View(a), lp(0, 1, 1f));
        TextView all = Core.tv(a, "الكل", 12f, Core.ACCENT, 700);
        hrow.addView(all);
        card.addView(hrow);
        int[] pick = dayPicks(mz.length(), 4);
        for (int k = 0; k < pick.length; k++) {
            JSONObject o;
            try { o = mz.getJSONObject(pick[k]); } catch (Throwable t) { continue; }
            TextView t = Core.qtv(a, mzf(o, "short"), 14.5f, Core.INK);
            t.setLineSpacing(Core.dp(a, 4), 1f);
            Core.margin(t, 0, Core.dp(a, 11), 0, 0);
            card.addView(t);
            TextView r = Core.tv(a, mzf(o, "ref") + " · " + mzBadge(o), 10f, Core.SUB, 400);
            Core.margin(r, 0, Core.dp(a, 3), 0, 0);
            card.addView(r);
        }
        card.setOnClickListener(v -> a.open(() -> Screens.mawaiz(a)));
        return card;
    }

    static View mzItem(final MainActivity a, JSONObject o) {
        LinearLayout card = Core.card(a);
        Core.margin(card, 0, Core.dp(a, 10), 0, 0);
        TextView t = Core.qtv(a, mzf(o, "text"), 16f, Core.INK);
        t.setLineSpacing(Core.dp(a, 8), 1f);
        card.addView(t);
        LinearLayout meta = Core.row(a);
        Core.margin(meta, 0, Core.dp(a, 8), 0, 0);
        meta.addView(Core.tv(a, mzf(o, "ref"), 10.5f, Core.SUB, 400));
        meta.addView(new View(a), lp(0, 1, 1f));
        meta.addView(Core.tv(a, mzBadge(o), 10f, Core.ACCENT, 700));
        card.addView(meta);
        LinearLayout acts = Core.row(a);
        Core.margin(acts, 0, Core.dp(a, 10), 0, 0);
        TextView img = Core.tv(a, "مشاركة كصورة", 11.5f, Core.ACCENT, 700);
        img.setBackground(Core.bg(0x00000000, Core.ACCENT, 999, a));
        img.setPadding(Core.dp(a, 14), Core.dp(a, 7), Core.dp(a, 14), Core.dp(a, 7));
        img.setOnClickListener(v -> Share.mawaizImage(a, o));
        acts.addView(img);
        TextView cp = Core.tv(a, "نسخ للسيرة", 11.5f, Core.SUB, 400);
        cp.setBackground(Core.bg(0x00000000, Core.LINE, 999, a));
        cp.setPadding(Core.dp(a, 14), Core.dp(a, 7), Core.dp(a, 14), Core.dp(a, 7));
        Core.margin(cp, Core.dp(a, 8), 0, 0, 0);
        cp.setOnClickListener(v -> Share.mawaizCopy(a, o));
        acts.addView(cp);
        card.addView(acts);
        return card;
    }

    public static View mawaiz(final MainActivity a) {
        final JSONArray mz = mawaizOk();
        LinearLayout root = page(a);
        if (mz == null) {
            root.addView(header(a, "القسم مقفول", "مواعظ وحكم", true));
            root.addView(Core.tv(a, "بيانات المواعظ مش موجودة أو فيها خلل، فالقسم متوقف لحد ما تتصلّح.", 13f, Core.SUB, 400));
            return root;
        }
        root.addView(header(a, "مختارات موثّقة", "مواعظ وحكم", true));

        LinkedHashMap<String, Integer> cnt = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < mz.length(); i++) {
            try {
                String th = mz.getJSONObject(i).optString("theme", "");
                if (th.length() > 0) cnt.put(th, cnt.containsKey(th) ? cnt.get(th) + 1 : 1);
            } catch (Throwable t) { }
        }
        HorizontalScrollView hs = new HorizontalScrollView(a);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = Core.row(a);
        hs.addView(chips);
        Core.margin(hs, 0, Core.dp(a, 12), 0, 0);
        addChip(a, chips, "الكل " + Data.ar(mz.length()), MZ_THEME == null, () -> { MZ_THEME = null; a.rebuild(); });
        for (String th : cnt.keySet()) {
            final String tf = th;
            addChip(a, chips, th + " " + Data.ar(cnt.get(th)), th.equals(MZ_THEME), () -> { MZ_THEME = tf; a.rebuild(); });
        }
        root.addView(hs);

        int shown = 0;
        for (int i = 0; i < mz.length(); i++) {
            JSONObject o;
            try { o = mz.getJSONObject(i); } catch (Throwable t) { continue; }
            if (MZ_THEME != null && !MZ_THEME.equals(mzf(o, "theme"))) continue;
            shown++;
            root.addView(mzItem(a, o));
        }
        TextView count = Core.tv(a, "معروض " + Data.ar(shown) + " من " + Data.ar(mz.length()), 10.5f, Core.SUB, 400);
        Core.margin(count, 0, Core.dp(a, 12), 0, 0);
        root.addView(count);
        TextView src = Core.button(a, "المصادر والتوثيق", false);
        Core.margin(src, 0, Core.dp(a, 12), 0, 0);
        src.setOnClickListener(v -> a.open(() -> Screens.mawaizSources(a)));
        root.addView(src);
        return root;
    }

    public static View mawaizSources(final MainActivity a) {
        LinearLayout root = page(a);
        root.addView(header(a, "من فين الكلام", "المصادر والتوثيق", true));
        String md = "";
        try { md = Data.read(a, "data/mawaiz_sources.md"); } catch (Throwable t) { }
        if (md.length() == 0) {
            root.addView(Core.tv(a, "ملف المصادر مش موجود.", 13f, Core.SUB, 400));
            return root;
        }
        String[] lines = md.split("\n");
        for (String raw : lines) {
            String l = raw.trim();
            if (l.length() == 0) { root.addView(Core.spacer(a, 6)); continue; }
            if (l.startsWith("###")) { addMd(a, root, l.substring(3), 12f, Core.INK, 700); continue; }
            if (l.startsWith("##")) { addMd(a, root, l.substring(2), 15f, Core.INK, 700); continue; }
            if (l.startsWith("#")) { addMd(a, root, l.substring(1), 18f, Core.INK, 700); continue; }
            if (l.startsWith("- ") || l.startsWith("* ")) { addMd(a, root, "• " + l.substring(2), 12.5f, Core.INK, 400); continue; }
            if (l.startsWith("|")) { addMd(a, root, l.replace("|", " · "), 11f, Core.SUB, 400); continue; }
            addMd(a, root, l, 12.5f, Core.INK, 400);
        }
        return root;
    }

    static void addMd(MainActivity a, LinearLayout root, String text, float size, int color, int weight) {
        TextView t = Core.tv(a, text.replace("**", "").replace("`", ""), size, color, weight);
        t.setLineSpacing(Core.dp(a, 5), 1f);
        Core.margin(t, 0, Core.dp(a, 5), 0, 0);
        root.addView(t);
    }

}
