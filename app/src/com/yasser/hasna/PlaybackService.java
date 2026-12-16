package com.yasser.hasna;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.os.Build;
import android.os.IBinder;

import java.io.File;

public class PlaybackService extends Service {
    public static final String CH = "hasna_play";
    static PlaybackService inst;
    MediaPlayer mp;
    MediaSession session;
    int s = 1, a = 1;
    String mode = "ayah";      // "surah" تلاوة كاملة · "ayah" آية آية
    boolean prepared = false;
    boolean fellBack = false;  // السورة الكاملة فشلت، بنشتغل آية آية
    String err = null;
    int durMs = 0;

    public static void play(Context c, int surah, int ayah) {
        Intent i = new Intent(c, PlaybackService.class).putExtra("cmd", "play").putExtra("s", surah).putExtra("a", ayah);
        go(c, i);
    }

    public static void playSurah(Context c, int surah) {
        Intent i = new Intent(c, PlaybackService.class).putExtra("cmd", "surah").putExtra("s", surah);
        go(c, i);
    }

    public static void send(Context c, String cmd) {
        go(c, new Intent(c, PlaybackService.class).putExtra("cmd", cmd));
    }

    static void go(Context c, Intent i) {
        try {
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
            else c.startService(i);
        } catch (Exception e) { }
    }

    public static boolean alive() { return inst != null; }

    public static boolean playing() {
        try { return inst != null && inst.mp != null && inst.mp.isPlaying(); } catch (Exception e) { return false; }
    }

    public static boolean surahMode() { return inst != null && "surah".equals(inst.mode); }

    public static boolean fellBack() { return inst != null && inst.fellBack; }

    public static String errorText() { return inst == null ? null : inst.err; }

    public static int positionMs() {
        try { return inst == null || inst.mp == null ? 0 : inst.mp.getCurrentPosition(); } catch (Exception e) { return 0; }
    }

    public static int durationMs() {
        try { return inst == null || inst.mp == null ? 0 : inst.mp.getDuration(); } catch (Exception e) { return 0; }
    }

    public static void seekTo(int ms) {
        try { if (inst != null && inst.mp != null) inst.mp.seekTo(ms); } catch (Exception e) { }
    }

    public static int[] current() { return inst == null ? null : new int[]{inst.s, inst.a}; }

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        inst = this;
        try { if (Core.p == null) Core.init(this); } catch (Throwable t) { }
        ch();
        try {
            session = new MediaSession(this, "hasna");
            session.setActive(true);
        } catch (Throwable t) { session = null; }
    }

    void ch() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            NotificationChannel c = new NotificationChannel(CH, "تشغيل التلاوة", NotificationManager.IMPORTANCE_LOW);
            c.setShowBadge(false);
            nm.createNotificationChannel(c);
        }
    }

    @Override public int onStartCommand(Intent it, int flags, int startId) {
        if (it == null) {
            stopSelf();
            return START_NOT_STICKY;
        }
        String cmd = it.getStringExtra("cmd");
        if ("play".equals(cmd)) {
            s = it.getIntExtra("s", 1);
            a = it.getIntExtra("a", 1);
            mode = "ayah";
            fellBack = false;
            err = null;
            startForeground(9, notif());
            start();
        } else if ("surah".equals(cmd)) {
            s = it.getIntExtra("s", 1);
            a = 1;
            mode = "surah";
            fellBack = false;
            err = null;
            startForeground(9, notif());
            startSurah();
        } else if ("toggle".equals(cmd)) {
            startForeground(9, notif());
            toggle();
        } else if ("next".equals(cmd)) {
            startForeground(9, notif());
            step(1);
        } else if ("prev".equals(cmd)) {
            startForeground(9, notif());
            step(-1);
        } else if ("stop".equals(cmd)) {
            release();
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        } else {
            startForeground(9, notif());
        }
        return START_STICKY;
    }

    void toggle() {
        if (mp == null) {
            if ("surah".equals(mode)) startSurah(); else start();
            return;
        }
        try {
            if (mp.isPlaying()) mp.pause();
            else mp.start();
        } catch (Exception e) { }
        notifUpdate();
    }

    void step(int dir) {
        if (!Data.ready) return;
        if ("surah".equals(mode)) {
            int ns = s + dir;
            if (ns < 1 || ns > 114) return;
            s = ns;
            a = 1;
            startSurah();
            return;
        }
        int n = Data.ayahCount(s);
        int na = a + dir;
        if (na < 1) {
            if (s > 1) { s = s - 1; na = Math.max(1, Data.ayahCount(s)); }
            else na = 1;
        } else if (na > n) {
            if (s < 114) { s = s + 1; na = 1; }
            else { na = n; }
        }
        a = na;
        start();
    }

    /** تلاوة السورة كاملة من مصدر القارئ المختار. */
    void startSurah() {
        release();
        fellBack = false;
        err = null;
        String u = Reciters.urlForKey(Reciters.currentKey(this), s);
        if (u == null) {
            err = "مفيش مصدر تلاوة للقارئ ده";
            notifUpdate();
            return;
        }
        try {
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            mp.setDataSource(u);
            mp.setOnPreparedListener(m -> {
                prepared = true;
                try { durMs = m.getDuration(); } catch (Exception e) { durMs = 0; }
                try { m.start(); } catch (Exception e) { }
                notifUpdate();
            });
            mp.setOnCompletionListener(m -> {
                prepared = false;
                if (s < 114) { s = s + 1; a = 1; startSurah(); }
                else { release(); stopForeground(true); stopSelf(); }
            });
            mp.setOnErrorListener((m, what, extra) -> {
                prepared = false;
                String dir = Reciters.perAyahDir(Reciters.current(this));
                if (dir != null) {
                    mode = "ayah";
                    fellBack = true;
                    a = 1;
                    start();
                } else {
                    err = "التلاوة الكاملة مش متاحة للقارئ ده، ومفيش مصدر آية-آية";
                    release();
                    notifUpdate();
                }
                return true;
            });
            mp.prepareAsync();
        } catch (Exception e) {
            err = "مش قادر يفتح مصدر التلاوة";
        }
    }

    void start() {
        release();
        try {
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            File f = Audio.file(this, s, a);
            if (f.exists()) {
                mp.setDataSource(f.getAbsolutePath());
            } else {
                String u = Audio.url(this, s, a);
                if (u == null) {
                    err = "القارئ ده مالوش تلاوة آية-آية";
                    release();
                    notifUpdate();
                    return;
                }
                mp.setDataSource(u);
            }
            mp.setOnPreparedListener(m -> {
                prepared = true;
                try { durMs = m.getDuration(); } catch (Exception e) { durMs = 0; }
                try { m.start(); } catch (Exception e) { }
                notifUpdate();
            });
            mp.setOnCompletionListener(m -> {
                prepared = false;
                if (Data.ready && a < Data.ayahCount(s)) { a = a + 1; start(); }
                else { release(); stopForeground(true); stopSelf(); }
            });
            mp.setOnErrorListener((m, what, extra) -> {
                prepared = false;
                err = "مصدر الصوت مش رادّ";
                notifUpdate();
                return true;
            });
            mp.prepareAsync();
        } catch (Exception e) { }
    }

    void release() {
        prepared = false;
        durMs = 0;
        try { if (mp != null) { mp.reset(); mp.release(); } } catch (Exception e) { }
        mp = null;
    }

    void notifUpdate() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.notify(9, notif());
        } catch (Exception e) { }
    }

    PendingIntent act(String cmd) {
        Intent i = new Intent(this, PlaybackService.class).putExtra("cmd", cmd);
        int f = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) f |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getService(this, cmd.hashCode(), i, f);
    }

    Notification notif() {
        int f = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) f |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), f);
        String title = Data.ready ? ("سورة " + Data.surahName(s)) : "التلاوة";
        String sub;
        if ("surah".equals(mode)) sub = "تلاوة كاملة · " + Reciters.currentName(this);
        else sub = "الآية " + Data.ar(a) + " · " + Reciters.currentName(this) + (fellBack ? " · آية آية" : "");
        if (err != null) sub = err;
        boolean isPlaying = playing();
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CH) : new Notification.Builder(this);
        b.setContentTitle(title)
                .setContentText(sub)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(open)
                .setOngoing(isPlaying)
                .setOnlyAlertOnce(true)
                .addAction(android.R.drawable.ic_media_previous, "السابق", act("prev"))
                .addAction(isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play, isPlaying ? "إيقاف مؤقت" : "تشغيل", act("toggle"))
                .addAction(android.R.drawable.ic_media_next, "التالي", act("next"))
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إغلاق", act("stop"));
        try {
            if (session != null) {
                b.setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0, 1, 2));
            }
        } catch (Throwable t) { }
        return b.build();
    }

    @Override public void onDestroy() {
        release();
        try { if (session != null) { session.setActive(false); session.release(); } } catch (Exception e) { }
        if (inst == this) inst = null;
        super.onDestroy();
    }
}
