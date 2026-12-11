package com.example.mywidgetapp;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Simple editor for one editable, persistent weekly timetable. */
public class ScheduleEditorActivity extends Activity {
    private static final int BG = 0xFF090B14, PANEL = 0xFF171B2A;
    private int PINK = 0xFFEC4899;
    private static final String[] DAYS = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
    private static final int[] DAY_IDS = {Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
            Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY};
    private final ArrayList<LessonRow> rows = new ArrayList<>();
    private LinearLayout root, dayBar, lessonList;
    private TextView dayTitle;
    private int selected = Calendar.MONDAY;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        selected = getIntent().getIntExtra("day", Calendar.MONDAY);
        int themeIndex = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE).getInt(MainActivity.KEY_THEME, 0);
        PINK = MainActivity.ACCENTS[Math.max(0, Math.min(themeIndex, MainActivity.ACCENTS.length - 1))];
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(24), dp(18), dp(24));
        root.setBackgroundColor(BG);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = text("РЕДАКТОР РАСПИСАНИЯ", 13, PINK, true);
        root.addView(title);
        TextView subtitle = text("Одно расписание на всю неделю. До 8 уроков в день. Изменения сохраняются на устройстве.", 14, 0xFFAAAAAF, false);
        LinearLayout.LayoutParams subLp = lp(-1, -2); subLp.topMargin = dp(8); root.addView(subtitle, subLp);

        dayBar = new LinearLayout(this); dayBar.setOrientation(LinearLayout.HORIZONTAL); dayBar.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dayLp = lp(-1, -2); dayLp.topMargin = dp(20); root.addView(dayBar, dayLp);
        dayTitle = text("", 21, 0xFFFFFFFF, true);
        LinearLayout.LayoutParams titleLp = lp(-1, -2); titleLp.topMargin = dp(20); root.addView(dayTitle, titleLp);
        lessonList = new LinearLayout(this); lessonList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listLp = lp(-1, -2); listLp.topMargin = dp(12); root.addView(lessonList, listLp);

        Button add = button("＋  Добавить урок", PINK);
        LinearLayout.LayoutParams addLp = lp(-1, dp(50)); addLp.topMargin = dp(14); root.addView(add, addLp);
        add.setOnClickListener(v -> {
            syncRows();
            if (rows.size() >= 8) { Toast.makeText(this, "В виджете помещается максимум 8 уроков в день", Toast.LENGTH_SHORT).show(); return; }
            saveCurrent(false); addRow("Новый предмет", "08:30", ""); renderRows();
        });
        Button save = button("Сохранить расписание", 0xFF292930);
        LinearLayout.LayoutParams saveLp = lp(-1, dp(52)); saveLp.topMargin = dp(12); root.addView(save, saveLp);
        save.setOnClickListener(v -> saveCurrent(true));
        Button back = button("Назад", 0xFF202026);
        LinearLayout.LayoutParams backLp = lp(-1, dp(48)); backLp.topMargin = dp(8); root.addView(back, backLp);
        back.setOnClickListener(v -> { saveCurrent(false); finish(); });
        renderDayBar(); loadDay();
    }

    private void renderDayBar() {
        dayBar.removeAllViews();
        for (int i = 0; i < DAY_IDS.length; i++) {
            final int day = DAY_IDS[i];
            Button b = button(DAYS[i], day == selected ? PINK : 0xFF292930);
            b.setTextSize(12);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(42), 1);
            p.setMargins(dp(2), 0, dp(2), 0); dayBar.addView(b, p);
            b.setOnClickListener(v -> { saveCurrent(false); selected = day; renderDayBar(); loadDay(); });
        }
    }

    private void loadDay() {
        rows.clear();
        String raw = ScheduleWidgetData.forDay(this, selected);
        Pattern pattern = Pattern.compile("\\d+\\.\\s+(\\d{1,2}:\\d{2})\\s+(.+?)\\s+\\((.*)\\)");
        if (raw != null && !raw.trim().isEmpty()) {
            for (String line : raw.split("\\n")) {
                Matcher m = pattern.matcher(line.trim());
                if (m.matches()) addRow(m.group(2), m.group(1), m.group(3));
            }
        }
        dayTitle.setText(new String[]{"", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"}[selected]);
        renderRows();
    }

    private void addRow(String subject, String time, String room) {
        LessonRow row = new LessonRow(); row.subject = subject; row.time = time; row.room = room; rows.add(row);
    }

    private void renderRows() {
        lessonList.removeAllViews();
        if (rows.isEmpty()) {
            TextView empty = text("Пока нет уроков. Нажми «Добавить урок».", 14, 0xFFAAAAAF, false);
            empty.setPadding(dp(14), dp(18), dp(14), dp(18)); empty.setBackgroundColor(PANEL); lessonList.addView(empty);
        }
        for (int i = 0; i < rows.size(); i++) {
            final LessonRow row = rows.get(i);
            LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(12), dp(10), dp(12), dp(10)); card.setBackgroundColor(PANEL);
            LinearLayout.LayoutParams cp = lp(-1, -2); cp.bottomMargin = dp(9); lessonList.addView(card, cp);
            TextView number = text("УРОК " + (i + 1), 11, PINK, true); card.addView(number);
            EditText subject = field("Название предмета", row.subject, InputType.TYPE_CLASS_TEXT);
            LinearLayout.LayoutParams fp = lp(-1, dp(46)); fp.topMargin = dp(7); card.addView(subject, fp);
            LinearLayout details = new LinearLayout(this); details.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams dp = lp(-1, dp(46)); dp.topMargin = dp(7); card.addView(details, dp);
            EditText time = field("08:30", row.time, InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_TIME);
            EditText room = field("Кабинет", row.room, InputType.TYPE_CLASS_TEXT);
            details.addView(time, new LinearLayout.LayoutParams(0, -1, 1));
            LinearLayout.LayoutParams roomLp = new LinearLayout.LayoutParams(0, -1, 1); roomLp.leftMargin = dp(8); details.addView(room, roomLp);
            Button delete = button("Удалить урок", 0xFF382027);
            LinearLayout.LayoutParams delLp = lp(-1, dp(38)); delLp.topMargin = dp(7); card.addView(delete, delLp);
            row.subjectField = subject; row.timeField = time; row.roomField = room;
            delete.setOnClickListener(v -> { syncRows(); rows.remove(row); renderRows(); });
        }
    }

    private void syncRows() {
        for (LessonRow r : rows) if (r.subjectField != null) {
            r.subject = r.subjectField.getText().toString().trim();
            r.time = r.timeField.getText().toString().trim();
            r.room = r.roomField.getText().toString().trim();
        }
    }

    private void saveCurrent(boolean notify) {
        syncRows(); StringBuilder out = new StringBuilder(); int n = 1;
        for (LessonRow r : rows) {
            if (r.subject.isEmpty()) continue;
            String time = r.time.trim();
            if (!time.matches("\\d{1,2}:\\d{2}")) {
                if (notify) Toast.makeText(this, "Проверь время урока: используй формат 08:30", Toast.LENGTH_LONG).show();
                return;
            }
            String[] parts = time.split(":"); int hour = Integer.parseInt(parts[0]), minute = Integer.parseInt(parts[1]);
            if (hour > 23 || minute > 59) { if (notify) Toast.makeText(this, "Некорректное время: " + time, Toast.LENGTH_LONG).show(); return; }
            if (out.length() > 0) out.append('\n');
            out.append(n++).append(". ").append(String.format(java.util.Locale.US, "%02d:%02d", hour, minute))
                    .append(' ').append(r.subject).append(" (").append(r.room).append(')');
        }
        ScheduleWidgetData.saveDay(this, selected, out.toString());
        Intent update = new Intent(this, ScheduleWidget.class).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        update.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, AppWidgetManager.getInstance(this)
                .getAppWidgetIds(new ComponentName(this, ScheduleWidget.class)));
        sendBroadcast(update);
        if (notify) Toast.makeText(this, "Расписание сохранено", Toast.LENGTH_SHORT).show();
    }

    private EditText field(String hint, String value, int type) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setText(value); e.setHint(hint); e.setTextSize(14);
        e.setTextColor(0xFFFFFFFF); e.setHintTextColor(0xFF777780); e.setInputType(type);
        e.setPadding(dp(10), 0, dp(10), 0); e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF55555F));
        return e;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD); return t;
    }
    private Button button(String value, int color) {
        Button b = new Button(this); b.setText(value); b.setAllCaps(false); b.setTextColor(0xFFFFFFFF);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color)); return b;
    }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }

    private static class LessonRow {
        String subject, time, room; EditText subjectField, timeField, roomField;
    }
}
