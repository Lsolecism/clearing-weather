package com.example.weather.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.example.weather.R;
import com.example.weather.util.TimePickerCustom;
import com.example.weather.util.TimePickerDialogUtil;
import com.example.weather.util.AlarmManagerUtil;
import com.getbase.floatingactionbutton.FloatingActionButton;
import com.getbase.floatingactionbutton.FloatingActionsMenu;
import com.haibin.calendarview.Calendar;
import com.haibin.calendarview.CalendarView;

import java.util.HashMap;
import java.util.Map;

public class AddDateEventActivity extends AppCompatActivity {
    private int currentYear;
    private int currentMonth;
    private int currentDay;
    private int currentHour = 0;
    private int currentMinute = 0;
    private int currentAlarmId = -1;
    String date;
    
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // 设置全屏模式 - 更彻底的设置
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            View decorView = getWindow().getDecorView();
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            decorView.setSystemUiVisibility(flags);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
        } else {
            // 对于旧版本Android
            getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            );
        }
        
        setContentView(R.layout.layout_add_date_event);
        
        // 创建通知渠道
        AlarmManagerUtil.createNotificationChannel(this);
        
        AppCompatTextView tvTitle = findViewById(R.id.tv_title);
        AppCompatTextView tvTime = findViewById(R.id.tv_time);
        AppCompatTextView tvTimePicker = findViewById(R.id.tv_time_picker);
        AppCompatEditText etRemark = findViewById(R.id.et_remark);
        LinearLayout llModify = findViewById(R.id.ll_submit_modify);
        AppCompatTextView tvModify = findViewById(R.id.tv_submit_modify);
        AppCompatTextView tvDelete = findViewById(R.id.tv_submit_delete);
        AppCompatTextView tvSubmit = findViewById(R.id.tv_submit);
        
        String result = getIntent().getStringExtra("result");
        date = getIntent().getStringExtra("date");
        
        if (result != null && !result.isEmpty()){
            tvTitle.setText("编辑日程");
            tvTime.setText(date);
            etRemark.setText(result);
            llModify.setVisibility(View.VISIBLE);
            tvSubmit.setVisibility(View.GONE);
            
            // 获取原有的时间信息
            currentHour = getIntent().getIntExtra("hour", 0);
            currentMinute = getIntent().getIntExtra("minute", 0);
            currentAlarmId = getIntent().getIntExtra("alarm_id", -1);
            
            if (currentHour > 0 || currentMinute > 0) {
                tvTimePicker.setText(String.format("%02d:%02d", currentHour, currentMinute));
            }
            
            try {
                String[] parts = date.replace("年", "-").replace("月", "-").replace("日", "").split("-");
                currentYear = Integer.parseInt(parts[0]);
                currentMonth = Integer.parseInt(parts[1]);
                currentDay = Integer.parseInt(parts[2]);
            } catch (Exception e) {
                java.util.Calendar c = java.util.Calendar.getInstance();
                currentYear = c.get(java.util.Calendar.YEAR);
                currentMonth = c.get(java.util.Calendar.MONTH) + 1;
                currentDay = c.get(java.util.Calendar.DAY_OF_MONTH);
            }
        } else {
            java.util.Calendar c = java.util.Calendar.getInstance();
            currentYear = c.get(java.util.Calendar.YEAR);
            currentMonth = c.get(java.util.Calendar.MONTH) + 1;
            currentDay = c.get(java.util.Calendar.DAY_OF_MONTH);
            tvTime.setText(currentYear + "年" + currentMonth + "月" + currentDay + "日");
        }
        
        tvTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TimePickerCustom timePickerCustom = new TimePickerCustom(AddDateEventActivity.this, "设置日程日期", (year, month, day) -> {
                    tvTime.setText(year + "年" + month + "月" + day + "日");
                    currentYear = year;
                    currentMonth = month;
                    currentDay = day;
                });
                timePickerCustom.show();
            }
        });
        
        tvTimePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TimePickerDialogUtil.showTimePicker(AddDateEventActivity.this, new TimePickerDialogUtil.OnTimeSelectedListener() {
                    @Override
                    public void onTimeSelected(int hourOfDay, int minute) {
                        currentHour = hourOfDay;
                        currentMinute = minute;
                        tvTimePicker.setText(String.format("%02d:%02d", hourOfDay, minute));
                    }
                });
            }
        });
        
        tvSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 生成唯一的闹钟ID
                currentAlarmId = (int) System.currentTimeMillis();
                
                Intent intent = new Intent();
                intent.putExtra("date", date);
                intent.putExtra("result", getSchemeCalendar(currentYear, currentMonth, currentDay, etRemark.getText().toString()));
                intent.putExtra("hour", currentHour);
                intent.putExtra("minute", currentMinute);
                intent.putExtra("alarm_id", currentAlarmId);
                setResult(0x001, intent);
                finish();
            }
        });
        
        tvModify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.putExtra("date", date);
                intent.putExtra("original_scheme", getIntent().getStringExtra("result"));
                intent.putExtra("result", getSchemeCalendar(currentYear, currentMonth, currentDay, etRemark.getText().toString()));
                intent.putExtra("hour", currentHour);
                intent.putExtra("minute", currentMinute);
                intent.putExtra("alarm_id", currentAlarmId);
                intent.putExtra("original_alarm_id", getIntent().getIntExtra("alarm_id", -1));
                setResult(0x002, intent);
                finish();
            }
        });
        
        tvDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.putExtra("date", date);
                String originalScheme = getIntent().getStringExtra("result");
                intent.putExtra("result", getSchemeCalendar(currentYear, currentMonth, currentDay, originalScheme));
                intent.putExtra("hour", currentHour);
                intent.putExtra("minute", currentMinute);
                intent.putExtra("alarm_id", currentAlarmId);
                setResult(0x003, intent);
                finish();
            }
        });
    }

    private Calendar getSchemeCalendar(int year, int month, int day, String text) {
        Calendar calendar = new Calendar();
        calendar.setYear(year);
        calendar.setMonth(month);
        calendar.setDay(day);
        calendar.setSchemeColor(R.color.colorPrimary);//如果单独标记颜色、则会使用这个颜色
        calendar.setScheme(text);
        return calendar;
    }
}
