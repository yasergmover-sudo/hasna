package com.yasser.hasna;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

public class CustomAdhkar {

    static final String KEY = "custom_adhkar";

    public static JSONArray all(Context c) {
        try {
            String raw = Core.p.getString(KEY, null);
            if (raw == null) return new JSONArray();
            return new JSONArray(raw);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    static void save(Context c, JSONArray a) {
        Core.p.edit().putString(KEY, a.toString()).apply();
    }

    public static void add(Context c, String title, String text, int count, int hour, int minute) {
        JSONArray a = all(c);
        try {
            JSONObject o = new JSONObject();
            o.put("t", title);
            o.put("x", text);
            o.put("c", Math.max(1, count));
            o.put("h", hour);
            o.put("m", minute);
            o.put("on", hour >= 0);
            a.put(o);
            save(c, a);
        } catch (Exception e) { }
    }

    public static void remove(Context c, int index) {
        JSONArray a = all(c);
        JSONArray out = new JSONArray();
        for (int i = 0; i < a.length(); i++) {
            if (i == index) continue;
            try { out.put(a.get(i)); } catch (Exception e) { }
        }
        save(c, out);
    }
}
