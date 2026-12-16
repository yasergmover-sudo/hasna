package com.yasser.hasna;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Date;

public class Notify extends BroadcastReceiver {
    public static final String CH = "hasna";

    public static void channel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel(CH, "تنبيهات حسنة", NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription("مواقيت الصلاة وأذكار الصباح والمساء والورد اليومي");
            nm.createNotificationChannel(ch);
        }
    }

    @Override public void onReceive(Context c, Intent i) {
        channel(c);
        String title = i.getStringExtra("title");
        String body = i.getStringExtra("body");
        if (title == null) title = "حسنة";
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CH) : new Notification.Builder(c);
        b.setContentTitle(title).setContentText(body == null ? "" : body)
                .setSmallIcon(android.R.drawable.ic_dialog_info).setAutoCancel(true);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        try { nm.notify((int) (System.currentTimeMillis() % 100000), b.build()); } catch (Exception e) { }
    }

    static void set(Context c, long at, String title, String body, int code) {
        if (at < System.currentTimeMillis() + 2000) return;
        Intent i = new Intent(c, Notify.class).putExtra("title", title).putExtra("body", body);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getBroadcast(c, code, i, flags);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) am.set(AlarmManager.RTC_WAKEUP, at, pi);
            else if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            else am.setExact(AlarmManager.RTC_WAKEUP, at, pi);
        } catch (Exception e) {
            try { am.set(AlarmManager.RTC_WAKEUP, at, pi); } catch (Exception e2) { }
        }
    }

    public static void scheduleAll(Context c) {
        channel(c);
        int code = 100;
        for (int day = 0; day < 3; day++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, day);
            Date[] t = Prayers.times(c, cal.getTime());
            if (Core.p.getBoolean("notif_prayer", true)) {
                for (int i = 0; i < t.length; i++) {
                    if (i == 1) continue;
                    set(c, t[i].getTime(), "حان وقت صلاة " + Prayers.NAMES[i], "حسنة · مواقيت الصلاة", code++);
                }
            }
            if (Core.p.getBoolean("notif_adhkar", true)) {
                Calendar m = Calendar.getInstance(); m.add(Calendar.DAY_OF_YEAR, day);
                m.set(Calendar.HOUR_OF_DAY, 6); m.set(Calendar.MINUTE, 30); m.set(Calendar.SECOND, 0);
                set(c, m.getTimeInMillis(), "أذكار الصباح", "وقت أذكار الصباح — افتح حسنة", code++);
                m.set(Calendar.HOUR_OF_DAY, 18); m.set(Calendar.MINUTE, 30);
                set(c, m.getTimeInMillis(), "أذكار المساء", "وقت أذكار المساء — افتح حسنة", code++);
            }
            if (Core.p.getBoolean("notif_fast", false)) {
                Calendar f = Calendar.getInstance(); f.add(Calendar.DAY_OF_YEAR, day);
                f.set(Calendar.HOUR_OF_DAY, 21); f.set(Calendar.MINUTE, 0); f.set(Calendar.SECOND, 0);
                int dow = f.get(Calendar.DAY_OF_WEEK);
                if (dow == Calendar.SUNDAY || dow == Calendar.WEDNESDAY) {
                    set(c, f.getTimeInMillis(), "صيام بكرة", "بكرة الاثنين/الخميس — النية للصيام", code++);
                }
            }
            if (Core.p.getBoolean("notif_kahf", false)) {
                Calendar k = Calendar.getInstance(); k.add(Calendar.DAY_OF_YEAR, day);
                k.set(Calendar.HOUR_OF_DAY, 20); k.set(Calendar.MINUTE, 30); k.set(Calendar.SECOND, 0);
                if (k.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY) {
                    set(c, k.getTimeInMillis(), "سورة الكهف بكرة", "الجمعة — وقت قراءة سورة الكهف", code++);
                }
            }
            JSONArray cust = CustomAdhkar.all(c);
            for (int ci = 0; ci < cust.length(); ci++) {
                try {
                    JSONObject o = cust.getJSONObject(ci);
                    if (!o.optBoolean("on", false)) continue;
                    Calendar w = Calendar.getInstance(); w.add(Calendar.DAY_OF_YEAR, day);
                    w.set(Calendar.HOUR_OF_DAY, o.optInt("h", 8));
                    w.set(Calendar.MINUTE, o.optInt("m", 0));
                    w.set(Calendar.SECOND, 0);
                    set(c, w.getTimeInMillis(), o.optString("t", "ذكر"), "تذكير ذكرك الخاص — افتح حسنة", code++);
                } catch (Exception e) { }
            }
            if (Core.p.getBoolean("notif_wird", false)) {
                Calendar w = Calendar.getInstance(); w.add(Calendar.DAY_OF_YEAR, day);
                w.set(Calendar.HOUR_OF_DAY, Core.p.getInt("wird_h", 20)); w.set(Calendar.MINUTE, Core.p.getInt("wird_m", 0));
                w.set(Calendar.SECOND, 0);
                set(c, w.getTimeInMillis(), "ورد اليوم", "لسه فاضل من وردك — افتح حسنة", code++);
            }
        }
    }

    public static void cancelAll(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(c, Notify.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        for (int code = 100; code < 260; code++) {
            PendingIntent pi = PendingIntent.getBroadcast(c, code, i, flags);
            am.cancel(pi);
        }
    }
}
