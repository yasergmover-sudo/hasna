package com.yasser.hasna;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

public class Reciters {

    static JSONArray list;

    public static JSONArray all(Context c) {
        if (list != null) return list;
        try {
            InputStream is = c.getAssets().open("data/reciters.json");
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = is.read(b)) > 0) bo.write(b, 0, n);
            is.close();
            list = new JSONArray(new String(bo.toByteArray(), "UTF-8"));
        } catch (Exception e) {
            list = new JSONArray();
        }
        return list;
    }

    // ---------------- تجميع: القارئ الواحد بكل رواياته ----------------

    public static class Person {
        public String name;
        public boolean vip;
        public final List<JSONObject> variants = new ArrayList<JSONObject>();
    }

    /** تطبيع للاسم: نشيل التشكيل وأشكال الألف والياء والتاء، ونشيل صيغة الرواية بين قوسين أو لوحدها. */
    public static String normName(String s) {
        if (s == null) return "";
        String t = bare(s);
        t = t.replaceAll("\\([^)]*\\)", " ");
        t = t.replace("المصحف المعلم", " ");
        t = t.replace("المرتل", " ").replace("مرتل", " ");
        t = t.replace("المجوّد", " ").replace("المجود", " ").replace("مجوّد", " ").replace("مجود", " ");
        t = t.replace("المعلّم", " ").replace("معلم", " ");
        return t.replaceAll("\\s+", " ").trim();
    }

    /** تطبيع خفيف: تشكيل وأشكال حروف بس — بيحافظ على كلمة الرواية. */
    public static String bare(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= 0x064B && ch <= 0x0652) continue;
            if (ch == 0x0670 || (ch >= 0x06D6 && ch <= 0x06ED)) continue;
            if (ch == 'أ' || ch == 'إ' || ch == 'آ') ch = 'ا';
            else if (ch == 'ى') ch = 'ي';
            else if (ch == 'ة') ch = 'ه';
            b.append(ch);
        }
        return b.toString();
    }

    public static String displayName(String n) {
        if (n == null) return "";
        return n.replaceAll("\\([^)]*\\)", "").replaceAll("\\s+", " ").trim();
    }

    public static String riwayah(JSONObject o) {
        String k = o == null ? "" : o.optString("k", "");
        return k.length() == 0 ? "مرتل" : k;
    }

    /** اسم الرواية للعرض: اللي بين قوسين في الاسم لو موجود، وإلا حقل k. */
    public static String variantLabel(JSONObject o) {
        String n = o == null ? "" : o.optString("n");
        String k = riwayah(o);
        int i = n.indexOf('('), j = n.indexOf(')', i + 1);
        if (i >= 0 && j > i) {
            String paren = n.substring(i + 1, j).trim();
            if (paren.length() > 0) {
                String bp = bare(paren), bk = bare(k);
                if (bp.length() > 0 && bk.length() > 0 && (bp.contains(bk) || bk.contains(bp))) return paren;
                return paren + " · " + k;
            }
        }
        return k;
    }

    public static String sourceLabel(JSONObject o) {
        return o != null && "mq".equals(o.optString("src")) ? "mp3quran" : "islamic.network";
    }

    /** القرّاء مجمّعين: الشخص الواحد صف واحد، ورواياته جواه. VIP الأول وبعدين أبجدي. */
    public static List<Person> people(Context c) {
        JSONArray a = all(c);
        LinkedHashMap<String, Person> map = new LinkedHashMap<String, Person>();
        for (int i = 0; i < a.length(); i++) {
            try {
                JSONObject o = a.getJSONObject(i);
                String key = normName(o.optString("n"));
                if (key.length() == 0) continue;
                Person p = map.get(key);
                if (p == null) {
                    p = new Person();
                    p.name = displayName(o.optString("n"));
                    map.put(key, p);
                }
                p.variants.add(o);
                if (o.optBoolean("vip")) p.vip = true;
            } catch (Exception e) { }
        }
        // دمج صيغ الاسم اللي بتشير لنفس القارئ (مشاري العفاسي = مشاري راشد العفاسي)
        List<String> keys = new ArrayList<String>(map.keySet());
        for (int i = 0; i < keys.size(); i++) {
            for (int j = 0; j < keys.size(); j++) {
                if (i == j) continue;
                String ka = keys.get(i), kb = keys.get(j);
                Person pa = map.get(ka), pb = map.get(kb);
                if (pa == null || pb == null) continue;
                if (!subsetName(ka, kb)) continue;
                boolean both = subsetName(kb, ka);
                if (both && ka.compareTo(kb) < 0) continue;  // نفس الكلمات بترتيب مختلف: ندمج مرة واحدة بس
                pb.variants.addAll(pa.variants);
                if (pa.vip) pb.vip = true;
                map.remove(ka);
            }
        }

        List<Person> out = new ArrayList<Person>(map.values());
        final Collator col = Collator.getInstance(new Locale("ar"));
        Collections.sort(out, (x, y) -> {
            if (x.vip != y.vip) return x.vip ? -1 : 1;
            return col.compare(x.name, y.name);
        });
        return out;
    }

    /** اسم قصير كلماته كلها موجودة في الاسم الطويل (٢ كلمة على الأقل) — يعني نفس القارئ بصيغة أقصر. */
    static boolean subsetName(String shortName, String longName) {
        if (shortName.equals(longName)) return false;
        String[] a = shortName.split(" "), b = longName.split(" ");
        if (a.length < 2 || b.length < a.length) return false;
        for (String t : a) {
            boolean hit = false;
            for (String u : b) if (u.equals(t)) { hit = true; break; }
            if (!hit) return false;
        }
        return true;
    }

    public static int entryCount(Context c) { return all(c).length(); }

    public static int vipCount(Context c) {
        int n = 0;
        JSONArray a = all(c);
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null && o.optBoolean("vip")) n++;
        }
        return n;
    }

    public static JSONObject byKey(Context c, String key) {
        JSONArray a = all(c);
        for (int i = 0; i < a.length(); i++) {
            try {
                JSONObject o = a.getJSONObject(i);
                if (keyOf(c, o).equals(key)) return o;
            } catch (Exception e) { }
        }
        return null;
    }

    public static JSONObject current(Context c) { return byKey(c, currentKey(c)); }

    public static String currentName(Context c) {
        JSONObject o = current(c);
        if (o == null) return "مشاري العفاسي";
        return o.optString("n");
    }

    public static void set(Context c, String key, String name) {
        Core.p.edit().putString("reciter_key", key).putString("reciter", name).apply();
    }

    /** مفتاح القارئ: "ic:<identifier>" أو "mq:<server>" */
    public static String keyOf(Context c, JSONObject o) {
        try {
            if ("mq".equals(o.optString("src"))) return "mq:" + o.getString("srv");
            return "ic:" + o.getString("id");
        } catch (Exception e) { return "ic:ar.alafasy"; }
    }

    public static String currentKey(Context c) {
        String k = Core.p.getString("reciter_key", null);
        if (k != null) return k;
        JSONArray a = all(c);
        try { if (a.length() > 0) return keyOf(c, a.getJSONObject(0)); } catch (Exception e) { }
        return "ic:ar.alafasy";
    }

    /** رابط ملف السورة كامل — من سيرفر mp3quran أو من islamic.network حسب المصدر. */
    public static String urlForKey(String key, int surah) {
        return fullUrl(byKeyLoose(key), surah);
    }

    static JSONObject loose;

    static JSONObject byKeyLoose(String key) {
        if (key == null) return null;
        if (loose != null) {
            String k = "";
            try { k = "mq".equals(loose.optString("src")) ? "mq:" + loose.getString("srv") : "ic:" + loose.getString("id"); } catch (Exception e) { }
            if (key.equals(k)) return loose;
        }
        if (list == null) return null;
        for (int i = 0; i < list.length(); i++) {
            try {
                JSONObject o = list.getJSONObject(i);
                String k = "mq".equals(o.optString("src")) ? "mq:" + o.getString("srv") : "ic:" + o.getString("id");
                if (key.equals(k)) { loose = o; return o; }
            } catch (Exception e) { }
        }
        return null;
    }

    /** التلاوة الكاملة للسورة من مصدر القارئ. */
    public static String fullUrl(JSONObject o, int surah) {
        if (o == null) return null;
        try {
            if ("mq".equals(o.optString("src"))) {
                String srv = o.getString("srv");
                if (!srv.endsWith("/")) srv += "/";
                return srv + String.format(Locale.US, "%03d", surah) + ".mp3";
            }
            return "https://cdn.islamic.network/quran/audio-surah/128/" + o.getString("id") + "/" + surah + ".mp3";
        } catch (Exception e) { return null; }
    }

    /** دليل everyayah للتلاوة آية-آية — بس للقرّاء اللي اتأكدنا منهم. */
    static final String[][] AYAH_DIRS = {
            {"مشاري راشد العفاسي|مرتل", "Alafasy_128kbps"},
            {"مشاري العفاسي|مرتل", "Alafasy_128kbps"},
            {"عبد الباسط عبد الصمد|مرتل", "Abdul_Basit_Murattal_192kbps"},
            {"عبد الباسط عبد الصمد|مجوّد", "Abdul_Basit_Mujawwad_128kbps"},
            {"محمود خليل الحصري|مرتل", "Husary_128kbps"},
            {"محمد صديق المنشاوي|مرتل", "Minshawy_Murattal_128kbps"},
            {"ماهر المعيقلي|مرتل", "MaherAlMuaiqly128kbps"},
            {"سعد الغامدي|مرتل", "Ghamadi_40kbps"},
            {"علي الحذيفي|مرتل", "Hudhaify_128kbps"}
    };

    public static String perAyahDir(JSONObject o) {
        if (o == null) return null;
        String name = bare(displayName(o.optString("n"))).trim();
        String riw = bare(riwayah(o)).trim();
        for (String[] d : AYAH_DIRS) {
            int bar = d[0].indexOf('|');
            if (bar < 0) continue;
            if (bare(d[0].substring(0, bar)).trim().equals(name) && bare(d[0].substring(bar + 1)).trim().equals(riw))
                return d[1];
        }
        return null;
    }

    public static List<String> ids(Context c) {
        List<String> out = new ArrayList<String>();
        JSONArray a = all(c);
        for (int i = 0; i < a.length(); i++) {
            try { out.add(a.getJSONObject(i).getString("id")); } catch (Exception e) { }
        }
        return out;
    }
}
