package com.yasser.hasna;

import android.content.Context;

import com.batoulapps.adhan.CalculationMethod;
import com.batoulapps.adhan.CalculationParameters;
import com.batoulapps.adhan.Madhab;
import com.batoulapps.adhan.Coordinates;
import com.batoulapps.adhan.data.DateComponents;
import com.batoulapps.adhan.PrayerTimes;

import java.util.Calendar;
import java.util.Date;

public class Prayers {
    public static final String[] NAMES = {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"};

    public static double lat(Context c) { return Double.longBitsToDouble(Core.p.getLong("lat", Double.doubleToLongBits(28.1099))); }
    public static double lon(Context c) { return Double.longBitsToDouble(Core.p.getLong("lon", Double.doubleToLongBits(30.7503))); }
    public static String cityName(Context c) { return Core.p.getString("city", "المنيا"); }

    public static void setLocation(Context c, String name, double la, double lo) {
        Core.p.edit().putString("city", name)
                .putLong("lat", Double.doubleToLongBits(la))
                .putLong("lon", Double.doubleToLongBits(lo)).apply();
    }

    public static final String[] METHODS = {"الهيئة المصرية العامة للمساحة", "رابطة العالم الإسلامي", "أم القرى (مكة)",
            "جامعة العلوم الإسلامية بكراتشي", "دبي", "أمريكا الشمالية (ISNA)", "الكويت", "قطر", "سنغافورة"};

    public static int methodIdx(Context c) {
        int i = Core.p.getInt("pmethod", 0);
        return (i < 0 || i >= METHODS.length) ? 0 : i;
    }

    static CalculationMethod methodOf(int i) {
        switch (i) {
            case 1: return CalculationMethod.MUSLIM_WORLD_LEAGUE;
            case 2: return CalculationMethod.UMM_AL_QURA;
            case 3: return CalculationMethod.KARACHI;
            case 4: return CalculationMethod.DUBAI;
            case 5: return CalculationMethod.NORTH_AMERICA;
            case 6: return CalculationMethod.KUWAIT;
            case 7: return CalculationMethod.QATAR;
            case 8: return CalculationMethod.SINGAPORE;
            default: return CalculationMethod.EGYPTIAN;
        }
    }

    public static boolean hanafi(Context c) { return Core.p.getBoolean("pmadhab_hanafi", false); }

    public static int offset(Context c, int prayer) { return Core.p.getInt("poff_" + prayer, 0); }

    public static Date[] times(Context c, Date day) {
        Coordinates co = new Coordinates(lat(c), lon(c));
        DateComponents dc = DateComponents.from(day);
        CalculationParameters pr = methodOf(methodIdx(c)).getParameters();
        try { pr.madhab = hanafi(c) ? Madhab.HANAFI : Madhab.SHAFI; } catch (Throwable t) { }
        PrayerTimes pt = new PrayerTimes(co, dc, pr);
        Date[] out = new Date[]{pt.fajr, pt.sunrise, pt.dhuhr, pt.asr, pt.maghrib, pt.isha};
        for (int i = 0; i < out.length; i++) {
            int off = offset(c, i);
            if (off != 0) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(out[i]);
                cal.add(Calendar.MINUTE, off);
                out[i] = cal.getTime();
            }
        }
        return out;
    }

    public static double qibla(Context c) {
        double la1 = Math.toRadians(lat(c)), lo1 = Math.toRadians(lon(c));
        double la2 = Math.toRadians(21.4225), lo2 = Math.toRadians(39.8262);
        double y = Math.sin(lo2 - lo1) * Math.cos(la2);
        double x = Math.cos(la1) * Math.sin(la2) - Math.sin(la1) * Math.cos(la2) * Math.cos(lo2 - lo1);
        double d = Math.toDegrees(Math.atan2(y, x));
        return (d + 360) % 360;
    }

    public static double kmToKaaba(Context c) {
        double la1 = Math.toRadians(lat(c)), lo1 = Math.toRadians(lon(c));
        double la2 = Math.toRadians(21.4225), lo2 = Math.toRadians(39.8262);
        double dla = la2 - la1, dlo = lo2 - lo1;
        double h = Math.sin(dla / 2) * Math.sin(dla / 2) + Math.cos(la1) * Math.cos(la2) * Math.sin(dlo / 2) * Math.sin(dlo / 2);
        return 6371.0 * 2 * Math.asin(Math.min(1, Math.sqrt(h)));
    }

    public static int nextIndex(Date[] t) {
        Date now = new Date();
        for (int i = 0; i < t.length; i++) if (t[i].after(now)) return i;
        return -1;
    }

    public static String hhmm(Date d) {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.US);
        return ar2(f.format(d));
    }

    public static String hhmm12(Date d) {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("h:mm", java.util.Locale.US);
        java.text.SimpleDateFormat h24 = new java.text.SimpleDateFormat("HH", java.util.Locale.US);
        String ampm = Integer.parseInt(h24.format(d)) < 12 ? "\u00A0ص" : "\u00A0م";
        return ar2(f.format(d)) + ampm;
    }

    public static String hm(Date d) {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("hh:mm", java.util.Locale.US);
        return ar2(f.format(d));
    }

    public static String suffix(Date d) {
        java.text.SimpleDateFormat h24 = new java.text.SimpleDateFormat("HH", java.util.Locale.US);
        return Integer.parseInt(h24.format(d)) < 12 ? "ص" : "م";
    }

    public static String ar2(String hhmm) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < hhmm.length(); i++) {
            char c = hhmm.charAt(i);
            if (c >= '0' && c <= '9') b.append(Data.ar(c - '0'));
            else b.append(c);
        }
        return b.toString();
    }

    /** بالكلام مش بساعة: «٠٠:٣٤» بيبان نقط، والصفر العربي-هندي نفسه نقطة. */
    public static String dur(long ms) {
        long m = Math.max(0, ms / 60000);
        long h = m / 60, mm = m % 60;
        if (h == 0) return mins((int) mm);
        if (mm == 0) return hours((int) h);
        return hours((int) h) + " و" + mins((int) mm);
    }

    static String mins(int n) {
        if (n <= 0) return "أقل من دقيقة";
        if (n == 1) return "دقيقة";
        if (n == 2) return "دقيقتين";
        if (n <= 10) return Data.ar(n) + " دقايق";
        return Data.ar(n) + " دقيقة";
    }

    static String hours(int n) {
        if (n == 1) return "ساعة";
        if (n == 2) return "ساعتين";
        if (n <= 10) return Data.ar(n) + " ساعات";
        return Data.ar(n) + " ساعة";
    }
}
