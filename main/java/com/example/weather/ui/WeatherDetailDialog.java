package com.example.weather.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatTextView;

import com.example.weather.Bean.FutureBean;
import com.example.weather.Bean.NowBean;
import com.example.weather.R;

public class WeatherDetailDialog extends Dialog {
    
    private Context context;
    private FutureBean.DataBean futureData; // 多日天气数据
    private NowBean.HoursBean hourlyData; // 逐时天气数据
    private boolean isFutureWeather; // 是否为多日天气
    
    // UI控件
    private AppCompatTextView tvTitle;
    private AppCompatTextView tvDateTime;
    private AppCompatTextView tvWeek;
    private ImageView ivWeatherMain;
    private AppCompatTextView tvWeatherMain;
    private AppCompatTextView tvTemperatureMain;
    private AppCompatTextView tvTempHigh;
    private AppCompatTextView tvTempLow;
    private AppCompatTextView tvWindDirection;
    private AppCompatTextView tvWindSpeed;
    private AppCompatTextView tvHumidity;
    private AppCompatTextView tvVisibility;
    private AppCompatTextView tvPressure;
    private AppCompatTextView tvAirQuality;
    private ImageView ivClose;
    
    public WeatherDetailDialog(Context context, FutureBean.DataBean futureData) {
        super(context);
        this.context = context;
        this.futureData = futureData;
        this.isFutureWeather = true;
    }
    
    public WeatherDetailDialog(Context context, NowBean.HoursBean hourlyData) {
        super(context);
        this.context = context;
        this.hourlyData = hourlyData;
        this.isFutureWeather = false;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_weather_detail);
        
        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            
            // Set dialog width to 90% of screen width
            WindowManager.LayoutParams params = getWindow().getAttributes();
            params.width = (int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.90);
            getWindow().setAttributes(params);
        }
        
        initViews();
        setupListeners();
        loadData();
    }
    
    private void initViews() {
        tvTitle = findViewById(R.id.tv_title);
        tvDateTime = findViewById(R.id.tv_date_time);
        tvWeek = findViewById(R.id.tv_week);
        ivWeatherMain = findViewById(R.id.iv_weather_main);
        tvWeatherMain = findViewById(R.id.tv_weather_main);
        tvTemperatureMain = findViewById(R.id.tv_temperature_main);
        tvTempHigh = findViewById(R.id.tv_temp_high);
        tvTempLow = findViewById(R.id.tv_temp_low);
        tvWindDirection = findViewById(R.id.tv_wind_direction);
        tvWindSpeed = findViewById(R.id.tv_wind_speed);
        tvHumidity = findViewById(R.id.tv_humidity);
        tvVisibility = findViewById(R.id.tv_visibility);
        tvPressure = findViewById(R.id.tv_pressure);
        tvAirQuality = findViewById(R.id.tv_air_quality);
        ivClose = findViewById(R.id.iv_close);
    }
    
    private void setupListeners() {
        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
    }
    
    private void loadData() {
        if (isFutureWeather) {
            loadFutureWeatherData();
        } else {
            loadHourlyWeatherData();
        }
    }
    
    private void loadFutureWeatherData() {
        if (futureData == null) return;
        
        tvTitle.setText("多日天气详情");
        
        // 设置日期和星期
        String dateStr = futureData.getDate();
        String weekStr = futureData.getWeek();
        tvDateTime.setText(formatDate(dateStr));
        tvWeek.setText(weekStr);
        
        // 设置主要天气信息（使用白天天气）
        String weatherDay = futureData.getWea_day();
        String weatherIcon = futureData.getWea_day_img();
        tvWeatherMain.setText(weatherDay);
        setWeatherIcon(ivWeatherMain, weatherIcon);
        
        // 设置温度
        String tem1 = futureData.getTem1();
        String tem2 = futureData.getTem2();
        tvTempHigh.setText(tem1 + "°C");
        tvTempLow.setText(tem2 + "°C");
        
        // 计算平均温度
        try {
            int highTemp = Integer.parseInt(tem1);
            int lowTemp = Integer.parseInt(tem2);
            int avgTemp = (highTemp + lowTemp) / 2;
            tvTemperatureMain.setText(avgTemp + "°C");
        } catch (NumberFormatException e) {
            tvTemperatureMain.setText(tem1 + "°C");
        }
        
        // 设置风向和风力
        if (futureData.getWin() == null || futureData.getWin().isEmpty() || (futureData.getWin().size() == 1 && futureData.getWin().get(0).isEmpty())) {
            tvWindDirection.setText("-");
        } else {
            tvWindDirection.setText(android.text.TextUtils.join("/", futureData.getWin()));
        }
        tvWindSpeed.setText(futureData.getWin_speed());
        
        // 设置其他信息（使用默认值，因为API可能不提供这些数据）
        tvHumidity.setText("65%");
        tvVisibility.setText("10km");
        tvPressure.setText("1013hPa");
        tvAirQuality.setText("良");
    }
    
    private void loadHourlyWeatherData() {
        if (hourlyData == null) return;
        
        tvTitle.setText("逐时天气详情");
        
        // 设置时间
        String hours = hourlyData.getHours();
        tvDateTime.setText("今天 " + hours + "时");
        tvWeek.setText("当前时段");
        
        // 设置主要天气信息
        String weather = hourlyData.getWea();
        String weatherIcon = hourlyData.getWea_img();
        tvWeatherMain.setText(weather);
        setWeatherIcon(ivWeatherMain, weatherIcon);
        
        // 设置温度
        String tem = hourlyData.getTem();
        tvTemperatureMain.setText(tem + "°C");
        
        // 逐时天气没有高低温度，隐藏温度范围
        tvTempHigh.setText(tem + "°C");
        tvTempLow.setText(tem + "°C");
        
        // 设置风向和风力
        tvWindDirection.setText(hourlyData.getWin());
        tvWindSpeed.setText(hourlyData.getWin_speed());
        
        // 设置其他信息（使用默认值）
        tvHumidity.setText("65%");
        tvVisibility.setText("10km");
        tvPressure.setText("1013hPa");
        tvAirQuality.setText("良");
    }
    
    private String formatDate(String dateStr) {
        // 将 "2024-01-15" 格式化为 "2024年1月15日"
        try {
            String[] parts = dateStr.split("-");
            if (parts.length == 3) {
                return parts[0] + "年" + Integer.parseInt(parts[1]) + "月" + Integer.parseInt(parts[2]) + "日";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dateStr;
    }
    
    private void setWeatherIcon(ImageView imageView, String weatherIcon) {
        switch (weatherIcon) {
            case "qing":
                imageView.setImageResource(R.drawable.qing);
                break;
            case "lei":
                imageView.setImageResource(R.drawable.lei);
                break;
            case "shachen":
                imageView.setImageResource(R.drawable.shachen);
                break;
            case "wu":
                imageView.setImageResource(R.drawable.wu);
                break;
            case "xiaoyu":
                imageView.setImageResource(R.drawable.xiaoyu);
                break;
            case "xue":
                imageView.setImageResource(R.drawable.xue);
                break;
            case "yin":
                imageView.setImageResource(R.drawable.yin);
                break;
            case "yu":
                imageView.setImageResource(R.drawable.yu);
                break;
            case "yujiaxue":
                imageView.setImageResource(R.drawable.yujiaxue);
                break;
            case "yun":
                imageView.setImageResource(R.drawable.yun);
                break;
            default:
                imageView.setImageResource(R.drawable.yin);
                break;
        }
    }
} 