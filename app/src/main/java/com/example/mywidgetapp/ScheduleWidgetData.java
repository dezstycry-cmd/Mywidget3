package com.example.mywidgetapp;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;

/** Persistent editable weekly schedule shared by the app and home-screen widget. */
final class ScheduleWidgetData {
    private static final String PREFS = "widget_prefs";
    private static final String PREFIX = "schedule_day_";

    private static final String[] DEFAULTS = new String[8];
    static {
        DEFAULTS[Calendar.MONDAY] = "1. 8:30 Разговоры о важном (301А)\n2. 9:25 Технология (А)\n3. 10:20 Технология (А)\n4. 11:15 История (326Б)\n5. 12:15 Алгебра (301А)\n6. 13:15 Физ. практикум (111А)\n7. 14:15 Русский язык (319Б)\n8. 15:10 Логика и алгоритмы (110А)";
        DEFAULTS[Calendar.TUESDAY] = "1. 8:30 Русский язык (319Б)\n2. 9:25 Информатика (110А)\n3. 10:20 Английский язык (210Б)\n4. 11:15 Физика (111А)\n5. 12:15 Физика (111А)\n6. 13:15 Алгебра (301А)\n7. 14:15 Алгебра (301А)";
        DEFAULTS[Calendar.WEDNESDAY] = "1. 8:30 Русский язык (319Б)\n2. 9:25 Вероятность и статистика (301А)\n3. 10:20 Геометрия (316Б)\n4. 11:15 Биология (420Б)\n5. 12:15 Алгебра (301А)\n6. 13:15 Литература (319Б)\n7. 14:15 Множества и операции (301А)\n8. 15:10 Доп. Геометрия (316Б)";
        DEFAULTS[Calendar.THURSDAY] = "1. 8:30 Английский язык (210Б)\n2. 9:25 География (120Б)\n3. 10:20 История (326Б)\n4. 11:15 Литература (319Б)\n5. 12:15 Физика (111А)\n6. 13:15 Русский язык (319Б)\n7. 14:15 Доп. Алгебра (301А)\n8. 15:10 Россия - мои горизонты (301А)";
        DEFAULTS[Calendar.FRIDAY] = "1. 8:30 Геометрия (316Б)\n2. 9:25 Физкультура (С2)\n3. 10:20 География (120Б)\n4. 11:15 Английский язык (210Б)\n5. 12:15 История (326Б)\n6. 13:15 Геометрия (316Б)";
        DEFAULTS[Calendar.SATURDAY] = "";
        DEFAULTS[Calendar.SUNDAY] = "";
    }

    static String forDay(Context context, int day) {
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String key = PREFIX + day;
        return p.contains(key) ? p.getString(key, "") : DEFAULTS[day];
    }

    static void saveDay(Context context, int day, String value) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(PREFIX + day, value == null ? "" : value).apply();
    }

    static String defaultForDay(int day) { return DEFAULTS[day] == null ? "" : DEFAULTS[day]; }
    private ScheduleWidgetData() {}
}
