package com.example.weather.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.weather.R;

public class SettingsActivity extends AppCompatActivity {
    
    private ImageView imgBack;
    private LinearLayout layoutAutoMusic;
    private LinearLayout layoutTheme;
    private TextView tvAutoMusicStatus;
    private TextView tvThemeStatus;
    
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "AppSettings";
    private static final String KEY_AUTO_MUSIC = "auto_music_enabled";
    private static final String KEY_THEME_MODE = "theme_mode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        initView();
        initData();
        setupClickListeners();
    }

    private void initView() {
        imgBack = findViewById(R.id.img_back);
        layoutAutoMusic = findViewById(R.id.layout_auto_music);
        layoutTheme = findViewById(R.id.layout_theme);
        tvAutoMusicStatus = findViewById(R.id.tv_auto_music_status);
        tvThemeStatus = findViewById(R.id.tv_theme_status);
        
        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private void initData() {
        // 加载音乐自动播放设置
        boolean autoMusicEnabled = sharedPreferences.getBoolean(KEY_AUTO_MUSIC, true);
        tvAutoMusicStatus.setText(autoMusicEnabled ? "开启" : "关闭");
        
        // 加载主题设置
        int themeMode = sharedPreferences.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        updateThemeStatus(themeMode);
    }

    private void setupClickListeners() {
        imgBack.setOnClickListener(v -> finish());
        
        layoutAutoMusic.setOnClickListener(v -> showAutoMusicDialog());
        
        layoutTheme.setOnClickListener(v -> showThemeDialog());
    }

    private void showAutoMusicDialog() {
        boolean currentStatus = sharedPreferences.getBoolean(KEY_AUTO_MUSIC, true);
        String[] options = {"开启", "关闭"};
        int selectedIndex = currentStatus ? 0 : 1;
        
        new AlertDialog.Builder(this)
                .setTitle("音乐自动播放")
                .setSingleChoiceItems(options, selectedIndex, (dialog, which) -> {
                    boolean newStatus = which == 0;
                    sharedPreferences.edit().putBoolean(KEY_AUTO_MUSIC, newStatus).apply();
                    tvAutoMusicStatus.setText(newStatus ? "开启" : "关闭");
                    Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showThemeDialog() {
        int currentTheme = sharedPreferences.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        String[] options = {"跟随系统", "浅色模式", "深色模式"};
        int selectedIndex;
        
        switch (currentTheme) {
            case AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM:
                selectedIndex = 0;
                break;
            case AppCompatDelegate.MODE_NIGHT_NO:
                selectedIndex = 1;
                break;
            case AppCompatDelegate.MODE_NIGHT_YES:
                selectedIndex = 2;
                break;
            default:
                selectedIndex = 0;
                break;
        }
        
        new AlertDialog.Builder(this)
                .setTitle("主题设置")
                .setSingleChoiceItems(options, selectedIndex, (dialog, which) -> {
                    int newTheme;
                    switch (which) {
                        case 0:
                            newTheme = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                            break;
                        case 1:
                            newTheme = AppCompatDelegate.MODE_NIGHT_NO;
                            break;
                        case 2:
                            newTheme = AppCompatDelegate.MODE_NIGHT_YES;
                            break;
                        default:
                            newTheme = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                            break;
                    }
                    
                    sharedPreferences.edit().putInt(KEY_THEME_MODE, newTheme).apply();
                    updateThemeStatus(newTheme);
                    
                    // 应用主题并立即生效
                    AppCompatDelegate.setDefaultNightMode(newTheme);
                    
                    // 重新创建当前Activity以应用新主题
                    Intent intent = new Intent(this, SettingsActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                    
                    Toast.makeText(this, "主题设置已保存", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void updateThemeStatus(int themeMode) {
        String status;
        switch (themeMode) {
            case AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM:
                status = "跟随系统";
                break;
            case AppCompatDelegate.MODE_NIGHT_NO:
                status = "浅色模式";
                break;
            case AppCompatDelegate.MODE_NIGHT_YES:
                status = "深色模式";
                break;
            default:
                status = "跟随系统";
                break;
        }
        tvThemeStatus.setText(status);
    }
} 