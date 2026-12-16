package com.yasser.hasna;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

public class Tafsir {

    public static final String BASE = "https://quranenc.com/api/v1/translation/aya/arabic_moyassar/";

    public static String cacheKey(int s, int a) {
        return "tf_" + s + "_" + a;
    }

    /** يرجّع نص التفسير للآية من الكاش، أو null لو مش محفوظ. */
    public static String cached(Context c, int s, int a) {
        return Core.p.getString(cacheKey(s, a), null);
    }

    /** ينزّل تفسير آية من quranenc ويحفظه. لازم يتنادى من ثريد خلفي. */
    public static String fetch(Context c, int s, int a) {
        String hit = cached(c, s, a);
        if (hit != null) return hit;
        String raw = Net.get(BASE + s + "/" + a);
        if (raw == null) return null;
        try {
            JSONObject o = new JSONObject(raw).getJSONObject("result");
            String t = o.optString("translation", "");
            if (t.length() == 0) return null;
            Core.p.edit().putString(cacheKey(s, a), t).apply();
            return t;
        } catch (Exception e) {
            return null;
        }
    }

    /** تفسير الآية لو متاح أوفلاين، وإلا تفسير السورة المدمج. */
    public static String offline(Context c, int s, int a) {
        String hit = cached(c, s, a);
        if (hit != null) return hit;
        return Data.tafsirOf(s, c);
    }

    public static boolean isOfflinePerAyah(Context c, int s, int a) {
        return cached(c, s, a) != null;
    }
}
