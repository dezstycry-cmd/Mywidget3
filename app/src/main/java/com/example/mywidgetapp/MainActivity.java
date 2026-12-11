package com.example.mywidgetapp;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    static final String PREFS = "widget_prefs";
    static final String KEY_OFFSET = "day_offset";
    static final String KEY_THEME = "accent_theme";
    static final int[] ACCENTS = {0xFFEC4899,0xFF9B5CFF,0xFF16C7E8,0xFF35D07F,0xFFFFA52E,0xFFE5E7EB};
    static final String[] THEME_NAMES = {"Розовый","Фиолетовый","Голубой","Зелёный","Оранжевый","Серебро"};
    private TextView date, schedule;
    private LinearLayout dayBar, root;
    private int offset, theme;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF090B14);
        getWindow().setNavigationBarColor(0xFF090B14);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        offset = prefs.getInt(KEY_OFFSET, 0); theme = prefs.getInt(KEY_THEME, 0);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(24), dp(18), dp(18)); root.setBackgroundColor(0xFF090B14);
        TextView heading = text("МОЁ РАСПИСАНИЕ", 13, accent(), true); heading.setLetterSpacing(.12f); root.addView(heading);
        TextView subtitle = text("Учись с комфортом  ✦", 14, 0xFF9DA8C4, false); addTop(root, subtitle, 5);
        date = text("", 27, 0xFFFFFFFF, true); addTop(root, date, 18);
        dayBar = new LinearLayout(this); dayBar.setOrientation(LinearLayout.HORIZONTAL); dayBar.setGravity(Gravity.CENTER);
        addTop(root, dayBar, 14);
        TextView themeLabel = text("ЦВЕТОВАЯ ТЕМА", 11, 0xFF8F9AB5, true); addTop(root, themeLabel, 18);
        LinearLayout themes = new LinearLayout(this); themes.setGravity(Gravity.CENTER); themes.setOrientation(LinearLayout.HORIZONTAL); addTop(root, themes, 8);
        for (int i=0;i<ACCENTS.length;i++) { final int index=i; TextView swatch = new TextView(this); swatch.setText(i==theme?"✓":""); swatch.setTextColor(Color.WHITE); swatch.setTextSize(15); swatch.setGravity(Gravity.CENTER); GradientDrawable gd=new GradientDrawable(); gd.setColor(ACCENTS[i]); gd.setCornerRadius(dp(18)); if(i==theme) gd.setStroke(dp(3),Color.WHITE); swatch.setBackground(gd); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(38),1); p.setMargins(dp(4),0,dp(4),0); themes.addView(swatch,p); swatch.setOnClickListener(v->{theme=index;getSharedPreferences(PREFS,MODE_PRIVATE).edit().putInt(KEY_THEME,theme).apply();render();updateWidget();}); }
        schedule = text("", 16, 0xFFF4F6FC, false); schedule.setLineSpacing(dp(9),1f); schedule.setPadding(dp(16),dp(18),dp(16),dp(18)); schedule.setBackground(round(0xFF171B2A,18)); LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(-1,0,1); slp.topMargin=dp(16); root.addView(schedule,slp);
        Button edit = button("✎   Редактировать расписание", accent()); LinearLayout.LayoutParams elp=new LinearLayout.LayoutParams(-1,dp(52)); elp.topMargin=dp(14); root.addView(edit,elp); edit.setOnClickListener(v->startActivity(new Intent(this,ScheduleEditorActivity.class).putExtra("day",dayOfWeekForOffset())));
        TextView hint=text("Выбери день и цвет — виджет обновится автоматически",13,0xFF8791AA,false); hint.setGravity(Gravity.CENTER); addTop(root,hint,12);
        setContentView(root); render();
    }
    @Override protected void onResume(){super.onResume(); if(date!=null){theme=getSharedPreferences(PREFS,MODE_PRIVATE).getInt(KEY_THEME,0);render();}}
    private void render(){ if(date==null)return; Calendar c=Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR,offset); date.setText(offset==0?"Сегодня":new SimpleDateFormat("EEEE, d MMMM",new Locale("ru")).format(c.getTime()));
        dayBar.removeAllViews(); String[] names={"Пн","Вт","Ср","Чт","Пт","Сб","Вс"}; int[] ids={Calendar.MONDAY,Calendar.TUESDAY,Calendar.WEDNESDAY,Calendar.THURSDAY,Calendar.FRIDAY,Calendar.SATURDAY,Calendar.SUNDAY}; int selected=c.get(Calendar.DAY_OF_WEEK);
        for(int i=0;i<7;i++){final int day=ids[i]; TextView chip=text(names[i],12,selected==day?Color.WHITE:0xFFB7C0D6,true); chip.setGravity(Gravity.CENTER); chip.setBackground(round(selected==day?accent():0xFF1B2030,16)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(42),1);p.setMargins(dp(2),0,dp(2),0);dayBar.addView(chip,p);chip.setOnClickListener(v->{Calendar now=Calendar.getInstance(); int delta=(day-now.get(Calendar.DAY_OF_WEEK)+7)%7; if(delta>3)delta-=7; offset=delta;getSharedPreferences(PREFS,MODE_PRIVATE).edit().putInt(KEY_OFFSET,offset).apply();render();updateWidget();});}
        String raw=ScheduleWidgetData.forDay(this,selected); if(raw==null||raw.trim().isEmpty())schedule.setText("Выходной\n\nМожно отдохнуть и набраться сил ✨"); else schedule.setText(raw.replace(" (", "   •   ").replace(")",""));
    }
    private int dayOfWeekForOffset(){Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,offset);return c.get(Calendar.DAY_OF_WEEK);}
    private int accent(){return ACCENTS[Math.max(0,Math.min(theme,ACCENTS.length-1))];}
    private void updateWidget(){Intent i=new Intent(this,ScheduleWidget.class).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS,AppWidgetManager.getInstance(this).getAppWidgetIds(new ComponentName(this,ScheduleWidget.class)));sendBroadcast(i);}
    private void addTop(LinearLayout p,android.view.View v,int margin){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(margin);p.addView(v,lp);}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));return t;}
    private Button button(String s,int color){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(ColorStateList.valueOf(color));return b;}
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
}
