package com.example.weather.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;

import com.example.weather.R;
import com.example.weather.Data.CalendarDBHelper;
import com.example.weather.util.TimePickerCustom;

import java.util.Map;

public class AddMoodActivity extends AppCompatActivity {
    private int currentYear;
    private int currentMonth;
    private int currentDay;
    private String date;
    private CalendarDBHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private String currentUsername;
    private int selectedMoodType = 0; // 0: 开心, 1: 一般, 2: 难过, 3: 生气

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_add_mood);
        
        dbHelper = new CalendarDBHelper(this);
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentUsername = sharedPreferences.getString("current_username", "");
        
        AppCompatTextView tvTime = findViewById(R.id.tv_time);
        AppCompatEditText etNote = findViewById(R.id.et_note);
        LinearLayout llModify = findViewById(R.id.ll_submit_modify);
        AppCompatTextView tvModify = findViewById(R.id.tv_submit_modify);
        AppCompatTextView tvDelete = findViewById(R.id.tv_submit_delete);
        AppCompatTextView tvSubmit = findViewById(R.id.tv_submit);
        
        // 心情选择按钮
        ImageView ivHappy = findViewById(R.id.iv_happy);
        ImageView ivNormal = findViewById(R.id.iv_normal);
        ImageView ivSad = findViewById(R.id.iv_sad);
        ImageView ivAngry = findViewById(R.id.iv_angry);
        
        date = getIntent().getStringExtra("date");
        
        // 解析日期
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
        
        tvTime.setText(date);
        
        // 检查是否已有心情记录
        Map<String, Object> existingMood = dbHelper.getMoodForDate(currentYear, currentMonth, currentDay, currentUsername);
        if (existingMood != null) {
            selectedMoodType = (Integer) existingMood.get("mood_type");
            etNote.setText((String) existingMood.get("note"));
            updateMoodSelection(selectedMoodType);
            llModify.setVisibility(View.VISIBLE);
            tvSubmit.setVisibility(View.GONE);
        } else {
            llModify.setVisibility(View.GONE);
            tvSubmit.setVisibility(View.VISIBLE);
            // 默认选择开心心情
            updateMoodSelection(selectedMoodType);
        }
        
        // 心情选择监听器
        ivHappy.setOnClickListener(v -> {
            selectedMoodType = 0;
            updateMoodSelection(selectedMoodType);
        });
        
        ivNormal.setOnClickListener(v -> {
            selectedMoodType = 1;
            updateMoodSelection(selectedMoodType);
        });
        
        ivSad.setOnClickListener(v -> {
            selectedMoodType = 2;
            updateMoodSelection(selectedMoodType);
        });
        
        ivAngry.setOnClickListener(v -> {
            selectedMoodType = 3;
            updateMoodSelection(selectedMoodType);
        });
        
        tvTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TimePickerCustom timePickerCustom = new TimePickerCustom(AddMoodActivity.this, "设置心情时间", (year, month, day) -> {
                    tvTime.setText(year + "年" + month + "月" + day + "日");
                    currentYear = year;
                    currentMonth = month;
                    currentDay = day;
                });
                timePickerCustom.show();
            }
        });
        
        tvSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String note = etNote.getText().toString().trim();
                dbHelper.addMood(currentYear, currentMonth, currentDay, selectedMoodType, note, currentUsername);
                setResult(RESULT_OK);
                finish();
            }
        });
        
        tvModify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String note = etNote.getText().toString().trim();
                dbHelper.updateMood(currentYear, currentMonth, currentDay, selectedMoodType, note, currentUsername);
                setResult(RESULT_OK);
                finish();
            }
        });
        
        tvDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dbHelper.deleteMood(currentYear, currentMonth, currentDay, currentUsername);
                setResult(RESULT_OK);
                finish();
            }
        });
    }
    
    private void updateMoodSelection(int moodType) {
        ImageView ivHappy = findViewById(R.id.iv_happy);
        ImageView ivNormal = findViewById(R.id.iv_normal);
        ImageView ivSad = findViewById(R.id.iv_sad);
        ImageView ivAngry = findViewById(R.id.iv_angry);
        
        // 重置所有选择状态
        ivHappy.setAlpha(0.5f);
        ivNormal.setAlpha(0.5f);
        ivSad.setAlpha(0.5f);
        ivAngry.setAlpha(0.5f);
        
        // 设置选中状态
        switch (moodType) {
            case 0:
                ivHappy.setAlpha(1.0f);
                break;
            case 1:
                ivNormal.setAlpha(1.0f);
                break;
            case 2:
                ivSad.setAlpha(1.0f);
                break;
            case 3:
                ivAngry.setAlpha(1.0f);
                break;
        }
    }
} 