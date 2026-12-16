package com.yasser.hasna;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.RemoteViews;

import java.util.Date;

public class Widget extends AppWidgetProvider {

    static void refresh(Context c) {
        try {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            int[] ids = m.getAppWidgetIds(new ComponentName(c, Widget.class));
            for (int id : ids) m.updateAppWidget(id, build(c));
        } catch (Throwable t) { }
    }

    static RemoteViews build(Context c) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget);
        String line = "—";
        try {
            Date[] t = Prayers.times(c, new Date());
            int nx = Prayers.nextIndex(t);
            if (nx >= 0) line = Prayers.NAMES[nx] + " · " + Prayers.hhmm(t[nx]);
        } catch (Throwable e) { }
        rv.setTextViewText(R.id.w_time, line);
        try { rv.setTextViewText(R.id.w_city, Prayers.cityName(c)); } catch (Throwable e) { }
        try { rv.setTextViewText(R.id.w_hijri, Screens.hijri()); } catch (Throwable e) { }
        Intent i = new Intent(c, MainActivity.class);
        int f = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) f |= PendingIntent.FLAG_IMMUTABLE;
        try {
            rv.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(c, 0, i, f));
        } catch (Throwable e) { }
        return rv;
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        try { if (Core.p == null) Core.init(c); } catch (Throwable t) { }
        for (int id : ids) m.updateAppWidget(id, build(c));
    }

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        try { if (Core.p == null) Core.init(c); } catch (Throwable t) { }
        refresh(c);
    }
}
