package com.example.weather;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class WeatherApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // 应用主题设置
        applyThemeSettings();
    }
    
    private void applyThemeSettings() {
        SharedPreferences sharedPreferences = getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        int themeMode = sharedPreferences.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(themeMode);
    }
} 