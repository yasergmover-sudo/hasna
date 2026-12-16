package com.yasser.hasna;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class Library {

    public interface Progress { void onProgress(int pct, long done, long total); void onDone(boolean ok); }

    static JSONArray books;
    static final Map<String, JSONObject> cache = new HashMap<String, JSONObject>();

    public static JSONArray books(Context c) {
        if (books != null) return books;
        try {
            InputStream is = c.getAssets().open("data/books.json");
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = is.read(b)) > 0) bo.write(b, 0, n);
            is.close();
            books = new JSONArray(new String(bo.toByteArray(), "UTF-8"));
        } catch (Exception e) {
            books = new JSONArray();
        }
        return books;
    }

    static File dir(Context c) {
        File d = new File(c.getFilesDir(), "books");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static File file(Context c, String id) { return new File(dir(c), id + ".json"); }

    public static boolean downloaded(Context c, String id) {
        File f = file(c, id);
        return f.exists() && f.length() > 1024;
    }

    public static long onDisk(Context c, String id) { return file(c, id).length(); }

    public static void delete(Context c, String id) {
        cache.remove(id);
        try { file(c, id).delete(); } catch (Exception e) { }
    }

    /** تنزيل قابل للاستكمال: لو فيه ملف .part بيكمّل من آخره بـRange. */
    public static void download(final Context c, final String id, final String url, final Progress cb) {
        new Thread(new Runnable() {
            public void run() {
                File part = new File(dir(c), id + ".part");
                long have = part.exists() ? part.length() : 0;
                boolean ok = false;
                HttpURLConnection conn = null;
                try {
                    conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setConnectTimeout(20000);
                    conn.setReadTimeout(30000);
                    conn.setRequestProperty("User-Agent", "hasna/0.8");
                    if (have > 0) conn.setRequestProperty("Range", "bytes=" + have + "-");
                    int code = conn.getResponseCode();
                    if (code != 200 && code != 206) {
                        if (cb != null) cb.onDone(false);
                        return;
                    }
                    if (code == 200) have = 0;
                    long total = conn.getContentLength() + have;
                    InputStream in = conn.getInputStream();
                    FileOutputStream out = new FileOutputStream(part, have > 0);
                    byte[] buf = new byte[16384];
                    long done = have;
                    int lastPct = -1;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                        done += n;
                        int pct = total > 0 ? (int) (done * 100 / total) : 0;
                        if (pct != lastPct && cb != null) {
                            lastPct = pct;
                            cb.onProgress(pct, done, total);
                        }
                    }
                    out.close();
                    in.close();
                    File dest = file(c, id);
                    if (dest.exists()) dest.delete();
                    ok = part.renameTo(dest);
                } catch (Exception e) {
                    ok = false;
                } finally {
                    try { if (conn != null) conn.disconnect(); } catch (Exception e) { }
                }
                if (cb != null) cb.onDone(ok);
            }
        }).start();
    }

    public static JSONObject book(Context c, String id) {
        if (cache.containsKey(id)) return cache.get(id);
        try {
            File f = file(c, id);
            if (!f.exists()) return null;
            byte[] data = new byte[(int) f.length()];
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            int off = 0;
            while (off < data.length) {
                int r = in.read(data, off, data.length - off);
                if (r < 0) break;
                off += r;
            }
            in.close();
            JSONObject o = new JSONObject(new String(data, 0, off, "UTF-8"));
            cache.put(id, o);
            return o;
        } catch (Exception e) {
            return null;
        }
    }

    public static JSONArray hadiths(JSONObject book) {
        return book == null ? new JSONArray() : book.optJSONArray("hadiths");
    }
}
