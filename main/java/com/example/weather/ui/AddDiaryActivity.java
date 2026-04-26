package com.example.weather.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.weather.R;
import com.example.weather.Data.CalendarDBHelper;
import com.example.weather.util.TimePickerCustom;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class AddDiaryActivity extends AppCompatActivity {
    private int currentYear;
    private int currentMonth;
    private int currentDay;
    private String date;
    private CalendarDBHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private String currentUsername;
    
    // 天气相关控件
    private ImageView ivWeather;
    private AppCompatTextView tvWeather;
    private AppCompatTextView tvTemperature;
    private String currentCity = "北京"; // 默认城市
    private String weatherInfo = ""; // 天气信息，用于保存到日记中

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_add_diary);
        
        dbHelper = new CalendarDBHelper(this);
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentUsername = sharedPreferences.getString("current_username", "");
        
        // 获取当前城市
        currentCity = sharedPreferences.getString("current_city", "北京");
        
        initViews();
        initData();
        setupListeners();
    }
    
    private void initViews() {
        AppCompatTextView tvTime = findViewById(R.id.tv_time);
        AppCompatEditText etTitle = findViewById(R.id.et_title);
        AppCompatEditText etContent = findViewById(R.id.et_content);
        LinearLayout llModify = findViewById(R.id.ll_submit_modify);
        AppCompatTextView tvModify = findViewById(R.id.tv_submit_modify);
        AppCompatTextView tvDelete = findViewById(R.id.tv_submit_delete);
        AppCompatTextView tvSubmit = findViewById(R.id.tv_submit);
        
        // 天气相关控件
        ivWeather = findViewById(R.id.iv_weather);
        tvWeather = findViewById(R.id.tv_weather);
        tvTemperature = findViewById(R.id.tv_temperature);
        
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
        
        // 检查是否强制新建模式
        boolean forceNew = getIntent().getBooleanExtra("force_new", false);
        
        // 检查是否已有日记
        Map<String, Object> existingDiary = dbHelper.getDiaryForDate(currentYear, currentMonth, currentDay, currentUsername);
        if (existingDiary != null && !forceNew) {
            // 如果已有日记且不是强制新建模式，显示修改界面
            etTitle.setText((String) existingDiary.get("title"));
            etContent.setText((String) existingDiary.get("content"));
            llModify.setVisibility(View.VISIBLE);
            tvSubmit.setVisibility(View.GONE);
        } else {
            // 如果没有日记或强制新建模式，显示新建界面
            llModify.setVisibility(View.GONE);
            tvSubmit.setVisibility(View.VISIBLE);
        }
    }
    
    private void initData() {
        // 获取天气信息
        loadWeatherInfo();
    }
    
    private void setupListeners() {
        AppCompatTextView tvTime = findViewById(R.id.tv_time);
        AppCompatTextView tvSubmit = findViewById(R.id.tv_submit);
        AppCompatTextView tvModify = findViewById(R.id.tv_submit_modify);
        AppCompatTextView tvDelete = findViewById(R.id.tv_submit_delete);
        
        tvTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TimePickerCustom timePickerCustom = new TimePickerCustom(AddDiaryActivity.this, "设置日记时间", (year, month, day) -> {
                    tvTime.setText(year + "年" + month + "月" + day + "日");
                    currentYear = year;
                    currentMonth = month;
                    currentDay = day;
                    // 重新获取天气信息
                    loadWeatherInfo();
                });
                timePickerCustom.show();
            }
        });
        
        tvSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveDiary(false);
            }
        });
        
        tvModify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveDiary(true);
            }
        });
        
        tvDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dbHelper.deleteDiary(currentYear, currentMonth, currentDay, currentUsername);
                setResult(RESULT_OK);
                finish();
            }
        });
    }
    
    private void saveDiary(boolean isUpdate) {
        AppCompatEditText etTitle = findViewById(R.id.et_title);
        AppCompatEditText etContent = findViewById(R.id.et_content);
        
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();
        
        if (title.isEmpty()) {
            title = "无标题";
        }
        
        // 在日记内容开头添加天气信息
        String weatherPrefix = "";
        if (!weatherInfo.isEmpty()) {
            weatherPrefix = "【" + date + " " + weatherInfo + "】\n\n";
        }
        
        String finalContent = weatherPrefix + content;
        
        if (isUpdate) {
            dbHelper.updateDiary(currentYear, currentMonth, currentDay, title, finalContent, currentUsername);
        } else {
            dbHelper.addDiary(currentYear, currentMonth, currentDay, title, finalContent, currentUsername);
        }
        
        setResult(RESULT_OK);
        finish();
    }
    
    private void loadWeatherInfo() {
        // 检查日期是否为今天、过去或未来
        java.util.Calendar today = java.util.Calendar.getInstance();
        java.util.Calendar selectedDate = java.util.Calendar.getInstance();
        selectedDate.set(currentYear, currentMonth - 1, currentDay);
        
        // 比较日期
        if (isSameDay(today, selectedDate)) {
            // 今天，获取实时天气
            getCurrentWeather();
        } else if (selectedDate.after(today)) {
            // 未来日期，显示未知
            setWeatherInfo("未知", "", "未知");
        } else {
            // 过去日期，显示未知
            setWeatherInfo("未知", "", "未知");
        }
    }
    
    private boolean isSameDay(java.util.Calendar cal1, java.util.Calendar cal2) {
        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
               cal1.get(java.util.Calendar.MONTH) == cal2.get(java.util.Calendar.MONTH) &&
               cal1.get(java.util.Calendar.DAY_OF_MONTH) == cal2.get(java.util.Calendar.DAY_OF_MONTH);
    }
    
    private void getCurrentWeather() {
        RequestQueue queue = Volley.newRequestQueue(this);
        String weatherUrl = "http://v1.yiketianqi.com/api?unescape=1&version=v62&appid=67576641&appsecret=RCo4zeu4&city=" + currentCity;
        
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, weatherUrl, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String wea = response.optString("wea", "未知");
                            String tem = response.optString("tem", "0");
                            String weaImg = response.optString("wea_img", "yin");
                            
                            // 设置天气信息
                            setWeatherInfo(wea, tem, weaImg);
                            
                            // 保存天气信息用于日记
                            weatherInfo = wea + " " + tem + "°C";
                            
                        } catch (Exception e) {
                            Log.e("WeatherDebug", "解析天气数据失败", e);
                            setWeatherInfo("未知", "", "未知");
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("WeatherDebug", "天气数据请求失败", error);
                setWeatherInfo("未知", "", "未知");
            }
        });
        
        queue.add(request);
    }
    
    private void setWeatherInfo(String weather, String temperature, String weatherIcon) {
        tvWeather.setText(weather);
        if (!temperature.isEmpty()) {
            tvTemperature.setText(temperature + "°C");
        } else {
            tvTemperature.setText("");
        }
        
        // 设置天气图标
        int iconResId = getWeatherIconResource(weatherIcon);
        ivWeather.setImageResource(iconResId);
    }
    
    private int getWeatherIconResource(String weatherIcon) {
        switch (weatherIcon) {
            case "qing": return R.drawable.qing;
            case "yun": return R.drawable.yun;
            case "yin": return R.drawable.yin;
            case "yu": return R.drawable.yu;
            case "xue": return R.drawable.xue;
            case "wu": return R.drawable.wu;
            case "lei": return R.drawable.lei;
            case "shachen": return R.drawable.shachen;
            case "yujiaxue": return R.drawable.yujiaxue;
            case "xiche": return R.drawable.xiche;
            case "yundong": return R.drawable.yundong;
            case "ziwaixian": return R.drawable.ziwaixian;
            case "liangshai": return R.drawable.liangshai;
            case "lvyou": return R.drawable.lvyou;
            case "chenlian": return R.drawable.chenlian;
            case "chuanyi": return R.drawable.chuanyi;
            case "daisan": return R.drawable.daisan;
            case "diaoyu": return R.drawable.diaoyu;
            case "ganmao": return R.drawable.ganmao;
            case "jinghuaqi": return R.drawable.jinghuaqi;
            case "kouzhao": return R.drawable.kouzhao;
            default: return R.drawable.yin;
        }
    }
} 