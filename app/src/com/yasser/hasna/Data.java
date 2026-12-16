package com.yasser.hasna;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class Data {
    public static JSONObject quran;
    public static JSONArray adhkarCats, names, duas, nawawi, sources, verify, mawaiz;
    public static JSONObject tafsir;
    public static boolean ready = false, loading = false, failed = false;

    public static int[][] JUZ, PAGE, HIZB;
    static String[] nAyah;   // normalized ayah text
    static String[] nAyahS;  // skeleton (بدون ا و ي) لكتابة المصحف الإملائية
    static int[] nSura, nAya;
    static int[] surahStart; // index into arrays

    static String read(Context c, String path) throws Exception {
        InputStream is = c.getAssets().open(path);
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] b = new byte[16384];
        int n;
        while ((n = is.read(b)) > 0) bo.write(b, 0, n);
        is.close();
        return new String(bo.toByteArray(), "UTF-8");
    }

    public static void loadAsync(final Context c) {
        if (ready || loading) return;
        loading = true;
        new Thread(new Runnable() {
            public void run() {
                try { load(c); } catch (Exception e) { failed = true; }
                loading = false;
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() { if (MainActivity.current != null) MainActivity.current.onDataReady(); }
                });
            }
        }).start();
    }

    public static synchronized void load(Context c) throws Exception {
        if (ready) return;
        quran = new JSONObject(read(c, "data/quran.json"));
        adhkarCats = new JSONObject(read(c, "data/adhkar.json")).getJSONArray("categories");
        names = new JSONArray(read(c, "data/names.json"));
        duas = new JSONArray(read(c, "data/duas.json"));
        nawawi = new JSONArray(read(c, "data/nawawi.json"));
        sources = new JSONArray(read(c, "data/sources.json"));
        verify = new JSONArray(read(c, "data/verify.json"));
        JSONObject nv = new JSONObject(read(c, "data/nav.json"));
        JUZ = grid(nv.getJSONArray("juz"));
        PAGE = grid(nv.getJSONArray("pages"));
        HIZB = grid(nv.getJSONArray("hizb"));
        try {
            mawaiz = new JSONArray(read(c, "data/mawaiz.json"));
        } catch (Throwable t) {
            mawaiz = null;
        }
        buildIndex();
        ready = true;
    }

    static int[][] grid(JSONArray a) throws Exception {
        int[][] o = new int[a.length()][];
        for (int i = 0; i < a.length(); i++) {
            JSONObject j = a.getJSONObject(i);
            o[i] = new int[]{j.getInt("i"), j.getInt("s"), j.getInt("a")};
        }
        return o;
    }

    public static int[] juzStart(int i) { return new int[]{JUZ[i - 1][1], JUZ[i - 1][2]}; }

    public static int[] pageStart(int p) { return new int[]{PAGE[p - 1][1], PAGE[p - 1][2]}; }

    public static int[] hizbStart(int i) { return new int[]{HIZB[i - 1][1], HIZB[i - 1][2]}; }

    public static int pageOf(int s, int ay) {
        int best = 1;
        for (int i = 0; i < PAGE.length; i++) {
            if (PAGE[i][1] < s || (PAGE[i][1] == s && PAGE[i][2] <= ay)) best = i + 1;
            else break;
        }
        return best;
    }

    static void buildIndex() throws Exception {
        JSONArray surahs = quran.getJSONArray("surahs");
        int total = 0;
        for (int i = 0; i < surahs.length(); i++) total += surahs.getJSONObject(i).getJSONArray("ayahs").length();
        nAyah = new String[total]; nAyahS = new String[total]; nSura = new int[total]; nAya = new int[total];
        int k = 0;
        for (int i = 0; i < surahs.length(); i++) {
            JSONObject s = surahs.getJSONObject(i);
            JSONArray ay = s.getJSONArray("ayahs");
            for (int j = 0; j < ay.length(); j++) {
                nAyah[k] = norm(ay.getString(j));
                nAyahS[k] = skeleton(nAyah[k]);
                nSura[k] = i + 1;
                nAya[k] = j + 1;
                k++;
            }
        }
    }

    public static JSONObject surah(int i) throws Exception {
        return quran.getJSONArray("surahs").getJSONObject(i - 1);
    }
    public static int surahCount() throws Exception { return quran.getJSONArray("surahs").length(); }
    public static String surahName(int i) { try { return surah(i).getString("name"); } catch (Exception e) { return ""; } }
    public static String surahType(int i) { try { return "Meccan".equals(surah(i).getString("type")) ? "مكية" : "مدنية"; } catch (Exception e) { return ""; } }
    public static int ayahCount(int i) { try { return surah(i).getJSONArray("ayahs").length(); } catch (Exception e) { return 0; } }
    public static String ayah(int s, int a) { try { return surah(s).getJSONArray("ayahs").getString(a - 1); } catch (Exception e) { return ""; } }

    public static String tafsirOf(int s, Context c) {
        try {
            if (tafsir == null) tafsir = new JSONObject(read(c, "data/tafsir.json"));
            return tafsir.optString(String.valueOf(s), "");
        } catch (Exception e) { return ""; }
    }

    public static String norm(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= 0x064B && ch <= 0x0652) continue;
            if (ch == 0x0670 || (ch >= 0x06D6 && ch <= 0x06ED)) continue;
            if (ch == 'أ' || ch == 'إ' || ch == 'آ' || ch == 0x0671 || ch == 0x0622) ch = 'ا';
            else if (ch == 0x0649 || ch == 0x0626) ch = 'ي';
            else if (ch == 0x0624) ch = 'و';
            else if (ch == 'ى') ch = 'ي';
            else if (ch == 'ة') ch = 'ه';
            else if (ch == 'ـ') continue;
            b.append(ch);
        }
        return b.toString();
    }

    /** بيشيل ا و ي: المصحف بيكتب «الصلوة» والمستخدم بيكتب «الصلاة». */
    static String skeleton(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == 'ا' || ch == 'و' || ch == 'ي') continue;
            b.append(ch);
        }
        return b.toString();
    }

    public static List<int[]> searchQuran(String q) {
        List<int[]> out = new ArrayList<int[]>();
        if (nAyah == null) return out;
        String nq = norm(q.trim());
        if (nq.length() < 2) return out;
        for (int i = 0; i < nAyah.length && out.size() < 120; i++) {
            if (nAyah[i].contains(nq)) out.add(new int[]{nSura[i], nAya[i]});
        }
        if (out.isEmpty()) {
            String sk = skeleton(nq);
            if (sk.length() >= 2) {
                for (int i = 0; i < nAyahS.length && out.size() < 120; i++) {
                    if (nAyahS[i].contains(sk)) out.add(new int[]{nSura[i], nAya[i]});
                }
            }
        }
        return out;
    }

    public static String hadithCount(int n) {
        if (n == 1) return "حديث واحد";
        if (n == 2) return "حديثان";
        if (n >= 3 && n <= 10) return ar(n) + " أحاديث";
        return ar(n) + " حديثاً";
    }

    public static String ayahCountText(int n) {
        if (n == 1) return "آية واحدة";
        if (n == 2) return "آيتان";
        if (n >= 3 && n <= 10) return ar(n) + " آيات";
        return ar(n) + " آية";
    }

    public static String dhikrCount(int n) {
        if (n == 1) return "ذكر واحد";
        if (n == 2) return "ذكران";
        if (n >= 3 && n <= 10) return ar(n) + " أذكار";
        return ar(n) + " ذكراً";
    }

    public static String ar(int n) {
        char[] d = {'٠','١','٢','٣','٤','٥','٦','٧','٨','٩'};
        StringBuilder b = new StringBuilder();
        String s = String.valueOf(n);
        for (int i = 0; i < s.length(); i++) b.append(d[s.charAt(i) - '0']);
        return b.toString();
    }

    static JSONArray hindex;

    public static List<String> searchHadithIndex(Context c, String q, int max) {
        List<String> out = new ArrayList<String>();
        try {
            if (hindex == null) hindex = new JSONArray(read(c, "data/hindex.json"));
            String nq = norm(q);
            if (nq.length() < 3) return out;
            for (int i = 0; i < hindex.length() && out.size() < max; i++) {
                JSONObject o = hindex.getJSONObject(i);
                if (o.getString("n").contains(nq)) out.add(o.getString("id"));
            }
        } catch (Exception e) { }
        return out;
    }
}
