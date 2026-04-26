package com.example.weather.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.weather.Data.DatabaseHelper;
import com.example.weather.R;
import com.example.weather.Adapter.AccountSelectionAdapter;

import java.io.File;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {
    
    private static final int REQUEST_PERSONAL_INFO = 1001;
    
    private ImageView imgBack;
    private ImageView profileAvatar;
    private TextView tvUsername;
    private TextView tvEmail;
    private LinearLayout layoutPersonalInfo;
    private LinearLayout layoutSettings;
    private LinearLayout layoutSwitchAccount;
    private LinearLayout layoutLogout;
    private LinearLayout layoutAbout;
    
    private DatabaseHelper databaseHelper;
    private SharedPreferences sharedPreferences;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        initView();
        initData();
        setupClickListeners();
    }

    private void initView() {
        imgBack = findViewById(R.id.img_back);
        profileAvatar = findViewById(R.id.profile_avatar);
        tvUsername = findViewById(R.id.tv_username);
        tvEmail = findViewById(R.id.tv_email);
        layoutPersonalInfo = findViewById(R.id.layout_personal_info);
        layoutSettings = findViewById(R.id.layout_settings);
        layoutSwitchAccount = findViewById(R.id.layout_switch_account);
        layoutLogout = findViewById(R.id.layout_logout);
        layoutAbout = findViewById(R.id.layout_about);
        
        databaseHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
    }

    private void initData() {
        // 获取当前登录用户信息
        currentUsername = sharedPreferences.getString("current_username", "");
        if (!currentUsername.isEmpty()) {
            tvUsername.setText(currentUsername);
            
            // 使用注册时的用户名获取邮箱
            String registerUsername = sharedPreferences.getString("register_username", currentUsername);
            String email = databaseHelper.getUserEmail(registerUsername);
            if (email != null && !email.isEmpty()) {
                tvEmail.setText(email);
            } else {
                tvEmail.setText("未设置邮箱");
            }
            
            // 加载用户头像
            loadUserAvatar();
        }
    }

    private void loadUserAvatar() {
        try {
            String avatarPath = databaseHelper.getUserAvatar(currentUsername);
            if (avatarPath != null && !avatarPath.isEmpty()) {
                File avatarFile = new File(avatarPath);
                if (avatarFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(avatarPath);
                    if (bitmap != null) {
                        profileAvatar.setImageBitmap(bitmap);
                        return; // 成功加载头像，直接返回
                    }
                }
            }
            
            // 如果数据库中没有头像路径，尝试用注册时的用户名查找
            String registerUsername = sharedPreferences.getString("register_username", currentUsername);
            if (!registerUsername.equals(currentUsername)) {
                File avatarDir = new File(getFilesDir(), "avatars");
                File avatarFile = new File(avatarDir, registerUsername + "_avatar.jpg");
                if (avatarFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(avatarFile.getAbsolutePath());
                    if (bitmap != null) {
                        profileAvatar.setImageBitmap(bitmap);
                        // 更新数据库中的头像路径
                        databaseHelper.updateUserAvatar(currentUsername, avatarFile.getAbsolutePath());
                        return;
                    }
                }
            }
            
            // 如果没有头像或加载失败，使用默认头像
            profileAvatar.setImageResource(R.drawable.default_avatar);
        } catch (Exception e) {
            e.printStackTrace();
            // 出现异常时使用默认头像
            profileAvatar.setImageResource(R.drawable.default_avatar);
        }
    }

    private void setupClickListeners() {
        // 返回按钮
        imgBack.setOnClickListener(v -> finish());
        
        // 个人信息
        layoutPersonalInfo.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, PersonalInfoActivity.class);
            startActivityForResult(intent, REQUEST_PERSONAL_INFO);
        });
        
        // 设置
        layoutSettings.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
        
        // 切换账号
        layoutSwitchAccount.setOnClickListener(v -> showSwitchAccountDialog());
        
        // 退出登录
        layoutLogout.setOnClickListener(v -> showLogoutDialog());
        
        // 关于
        layoutAbout.setOnClickListener(v -> showAboutDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 每次页面恢复时都刷新数据，确保显示最新信息
        refreshUserData();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PERSONAL_INFO && resultCode == RESULT_OK) {
            // 从个人信息页面返回，刷新数据
            refreshUserData();
        }
    }

    private void refreshUserData() {
        // 重新加载用户信息
        currentUsername = sharedPreferences.getString("current_username", "");
        if (!currentUsername.isEmpty()) {
            tvUsername.setText(currentUsername);
            
            // 使用注册时的用户名获取邮箱
            String registerUsername = sharedPreferences.getString("register_username", currentUsername);
            String email = databaseHelper.getUserEmail(registerUsername);
            if (email != null && !email.isEmpty()) {
                tvEmail.setText(email);
            } else {
                tvEmail.setText("未设置邮箱");
            }
            
            // 重新加载头像
            loadUserAvatar();
            
            // 强制刷新UI
            profileAvatar.invalidate();
            tvUsername.invalidate();
            tvEmail.invalidate();
        }
    }

    private void showSwitchAccountDialog() {
        // 获取所有用户信息
        List<DatabaseHelper.UserInfo> userList = databaseHelper.getAllUserInfo();
        
        if (userList.isEmpty()) {
            Toast.makeText(this, "数据库中没有账号", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 创建对话框
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择要切换的账号");
        
        // 创建用户名数组用于显示
        String[] usernames = new String[userList.size()];
        for (int i = 0; i < userList.size(); i++) {
            String username = userList.get(i).getUsername();
            String email = userList.get(i).getEmail();
            if (email != null && !email.isEmpty()) {
                usernames[i] = username + " (" + email + ")";
            } else {
                usernames[i] = username + " (未设置邮箱)";
            }
        }
        
        // 创建简单的列表选择对话框
        builder.setItems(usernames, (dialog, which) -> {
            DatabaseHelper.UserInfo selectedUser = userList.get(which);
            
            // 如果选择的是当前用户，不执行切换
            if (selectedUser.getUsername().equals(currentUsername)) {
                Toast.makeText(this, "当前已是该账号", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // 切换到选中的账号
            switchToAccount(selectedUser.getUsername());
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    private void switchToAccount(String username) {
        // 更新SharedPreferences中的用户信息
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("current_username", username);
        editor.putString("register_username", username);
        editor.putBoolean("is_logged_in", true);
        editor.apply();
        
        // 刷新界面显示
        refreshUserData();
        
        Toast.makeText(this, "已切换到账号: " + username, Toast.LENGTH_SHORT).show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("退出登录")
                .setMessage("确定要退出当前账号吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    // 清除用户数据
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.clear();
                    editor.apply();
                    
                    // 跳转到启动页面
                    Intent intent = new Intent(ProfileActivity.this, StartActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                    
                    Toast.makeText(ProfileActivity.this, "已退出登录", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("关于天气应用")
                .setMessage("Weather App\n版本: 1.0.0\n\n一个简洁优雅的天气应用，为您提供准确的天气信息和丰富的生活服务。")
                .setPositiveButton("确定", null)
                .show();
    }
} 