package com.yasser.hasna;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Locale;

public class Audio {
    public interface Done { void onDone(); }
    static MediaPlayer mp;

    public static final String[] RNAME = {"مشاري راشد العفاسي", "عبد الباسط عبد الصمد (مرتل)", "عبد الباسط عبد الصمد (مجود)", "محمود خليل الحصري", "محمد صديق المنشاوي (مرتل)", "ماهر المعيقلي", "سعد الغامدي", "علي الحذيفي"};
    public static final String[] RDIR = {"Alafasy_128kbps", "Abdul_Basit_Murattal_192kbps", "Abdul_Basit_Mujawwad_128kbps", "Husary_128kbps", "Minshawy_Murattal_128kbps", "MaherAlMuaiqly128kbps", "Ghamadi_40kbps", "Hudhaify_128kbps"};

    public static int reciterIdx(Context c) {
        String d = Core.p.getString("reciter", RDIR[0]);
        for (int i = 0; i < RDIR.length; i++) if (RDIR[i].equals(d)) return i;
        return 0;
    }

    public static String reciterName(Context c) { return Reciters.currentName(c); }

    /** دليل everyayah للقارئ المختار، أو null لو القارئ ده مالوش تلاوة آية-آية. */
    public static String dirOf(Context c) {
        try { return Reciters.perAyahDir(Reciters.current(c)); } catch (Exception e) { return null; }
    }

    public static boolean available(Context c) { return dirOf(c) != null; }

    public static String url(Context c, int s, int a) {
        String d = dirOf(c);
        if (d == null) return null;
        return String.format(Locale.US, "https://everyayah.com/data/" + d + "/%03d%03d.mp3", s, a);
    }

    public static File file(Context c, int s, int a) {
        String dir = dirOf(c);
        File d = new File(new File(c.getFilesDir(), "audio"), dir == null ? RDIR[0] : dir);
        if (!d.exists()) d.mkdirs();
        return new File(d, String.format(Locale.US, "%03d%03d.mp3", s, a));
    }

    public static int downloaded(Context c, int s) {
        int n = 0;
        for (int a = 1; a <= Data.ayahCount(s); a++) if (file(c, s, a).exists()) n++;
        return n;
    }

    public static void playAyah(Context c, int s, int a, Done d) {
        File f = file(c, s, a);
        if (f.exists()) { playPath(f.getAbsolutePath(), d); return; }
        String u = url(c, s, a);
        if (u != null) play(u, d);
    }

    public static boolean isPlaying() { try { return mp != null && mp.isPlaying(); } catch (Exception e) { return false; } }

    public static void stop() {
        try { if (mp != null) { mp.stop(); mp.release(); } } catch (Exception e) { }
        mp = null;
    }

    static void setup(final Done d) {
        mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
        mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            public void onPrepared(MediaPlayer m) { try { m.start(); } catch (Exception e) { } }
        });
        mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            public void onCompletion(MediaPlayer m) { if (d != null) d.onDone(); }
        });
        try { mp.prepareAsync(); } catch (Exception e) { }
    }

    public static void play(String u, Done d) {
        stop();
        try { mp = new MediaPlayer(); mp.setDataSource(u); setup(d); } catch (Exception e) { }
    }

    public static void playPath(String p, Done d) {
        stop();
        try { mp = new MediaPlayer(); mp.setDataSource(p); setup(d); } catch (Exception e) { }
    }

    public static void downloadSurah(final Context c, final int s, final Runnable onDone) {
        new Thread(new Runnable() {
            public void run() {
                int n = Data.ayahCount(s);
                if (dirOf(c) == null) { if (onDone != null) onDone.run(); return; }
                for (int a = 1; a <= n; a++) {
                    File f = file(c, s, a);
                    if (f.exists()) continue;
                    InputStream in = null;
                    FileOutputStream o = null;
                    try {
                        in = new URL(url(c, s, a)).openStream();
                        o = new FileOutputStream(f);
                        byte[] b = new byte[8192];
                        int k;
                        while ((k = in.read(b)) > 0) o.write(b, 0, k);
                    } catch (Exception e) {
                    } finally {
                        try { if (o != null) o.close(); } catch (Exception e) { }
                        try { if (in != null) in.close(); } catch (Exception e) { }
                    }
                }
                if (onDone != null) onDone.run();
            }
        }).start();
    }
}
