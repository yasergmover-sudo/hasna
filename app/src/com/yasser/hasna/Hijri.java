package com.yasser.hasna;

import java.util.Calendar;

public class Hijri {

    public static final String[] MONTHS = {"محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
            "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"};

    public static int[] today() {
        try {
            java.time.chrono.HijrahDate h = java.time.chrono.HijrahDate.now();
            return new int[]{
                    h.get(java.time.temporal.ChronoField.DAY_OF_MONTH),
                    h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR),
                    h.get(java.time.temporal.ChronoField.YEAR)};
        } catch (Throwable t) {
            return new int[]{0, 0, 0};
        }
    }

    public static String text() {
        int[] t = today();
        if (t[2] == 0) return "";
        return Data.ar(t[0]) + " " + MONTHS[t[1] - 1] + " " + Data.ar(t[2]) + " هـ";
    }

    /** المناسبات الثابتة في السنة الهجرية (تاريخ هجري ثابت). */
    public static final Object[][] EVENTS = {
            {"١ محرم", "رأس السنة الهجرية", 1, 1},
            {"١٠ محرم", "يوم عاشوراء", 1, 10},
            {"١٢ ربيع الأول", "المولد النبوي", 3, 12},
            {"٢٧ رجب", "الإسراء والمعراج", 7, 27},
            {"١ رمضان", "أول رمضان", 9, 1},
            {"١ شوال", "عيد الفطر", 10, 1},
            {"٩ ذو الحجة", "يوم عرفة", 12, 9},
            {"١٠ ذو الحجة", "عيد الأضحى", 12, 10},
    };

    /** عدد الأيام المتبقية لمناسبة هجرية في السنة الحالية أو القادمة (تقريبي ±يوم). */
    public static int daysUntil(int month, int day) {
        int[] t = today();
        if (t[2] == 0) return -1;
        int[] cur = {t[0], t[1], t[2]};
        int diff = (month - cur[1]) * 30 + (day - cur[0]);
        if (diff < 0) diff += 354;
        return diff;
    }

    public static String nextEventLine() {
        int best = 10000;
        String name = "";
        for (Object[] e : EVENTS) {
            int d = daysUntil((Integer) e[2], (Integer) e[3]);
            if (d >= 0 && d < best) {
                best = d;
                name = (String) e[1];
            }
        }
        if (name.length() == 0) return "";
        if (best == 0) return name + " — النهاردة";
        return name + " بعد " + Data.ar(best) + " يوم";
    }

    public static boolean isFriday() {
        return Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY;
    }

    /** أيام الصيام المستحبة: الاثنين والخميس والأيام البيض (١٣ · ١٤ · ١٥ هجري). */
    public static String fastingNote() {
        int[] t = today();
        Calendar c = Calendar.getInstance();
        int dow = c.get(Calendar.DAY_OF_WEEK);
        if (dow == Calendar.MONDAY) return "النهاردة الاثنين — صيام مستحب";
        if (dow == Calendar.THURSDAY) return "النهاردة الخميس — صيام مستحب";
        if (t[0] == 13 || t[0] == 14 || t[0] == 15) return "النهاردة من الأيام البيض — صيام مستحب";
        return "";
    }
}
