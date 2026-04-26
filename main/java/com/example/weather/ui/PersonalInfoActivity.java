package com.example.weather.ui;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.weather.Data.DatabaseHelper;
import com.example.weather.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class PersonalInfoActivity extends AppCompatActivity {
    
    private static final int REQUEST_IMAGE_PICK = 1001;
    private static final int REQUEST_PERMISSION = 1002;
    
    private ImageView imgBack;
    private ImageView profileAvatar;
    private TextView tvUsername;
    private LinearLayout layoutChangeNickname;
    private LinearLayout layoutChangeEmail;
    private LinearLayout layoutChangePassword;
    private LinearLayout layoutChangeAvatar;
    
    private SharedPreferences sharedPreferences;
    private DatabaseHelper databaseHelper;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_info);
        
        initView();
        initData();
        setupClickListeners();
    }

    private void initView() {
        imgBack = findViewById(R.id.img_back);
        profileAvatar = findViewById(R.id.profile_avatar);
        tvUsername = findViewById(R.id.tv_username);
        layoutChangeNickname = findViewById(R.id.layout_change_nickname);
        layoutChangeEmail = findViewById(R.id.layout_change_email);
        layoutChangePassword = findViewById(R.id.layout_change_password);
        layoutChangeAvatar = findViewById(R.id.layout_change_avatar);
        
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        databaseHelper = new DatabaseHelper(this);
    }

    private void initData() {
        currentUsername = sharedPreferences.getString("current_username", "");
        if (!currentUsername.isEmpty()) {
            tvUsername.setText(currentUsername);
            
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
        imgBack.setOnClickListener(v -> {
            // 返回时设置结果，通知ProfileActivity刷新
            setResult(RESULT_OK);
            finish();
        });
        
        layoutChangeNickname.setOnClickListener(v -> showChangeNicknameDialog());
        
        layoutChangeEmail.setOnClickListener(v -> showChangeEmailDialog());
        
        layoutChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        
        layoutChangeAvatar.setOnClickListener(v -> checkPermissionAndPickImage());
    }

    private void checkPermissionAndPickImage() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 
                    REQUEST_PERMISSION);
        } else {
            pickImageFromGallery();
        }
    }

    private void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickImageFromGallery();
            } else {
                Toast.makeText(this, "需要存储权限来选择头像", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                saveAndSetAvatar(selectedImageUri);
            }
        }
    }

    private void saveAndSetAvatar(Uri imageUri) {
        InputStream inputStream = null;
        try {
            inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                Toast.makeText(this, "无法读取图片", Toast.LENGTH_SHORT).show();
                return;
            }
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (bitmap != null) {
                File avatarDir = new File(getFilesDir(), "avatars");
                if (!avatarDir.exists()) {
                    boolean created = avatarDir.mkdirs();
                    if (!created) {
                        Toast.makeText(this, "无法创建头像目录", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
                
                // 使用注册时的用户名作为头像文件名，而不是当前昵称
                String registerUsername = sharedPreferences.getString("register_username", currentUsername);
                String avatarFileName = registerUsername + "_avatar.jpg";
                File avatarFile = new File(avatarDir, avatarFileName);

                // 先删除旧头像文件
                if (avatarFile.exists()) {
                    boolean deleted = avatarFile.delete();
                    if (!deleted) {
                        Toast.makeText(this, "无法删除旧头像文件", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                FileOutputStream outputStream = new FileOutputStream(avatarFile);
                boolean compressed = bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
                outputStream.close();
                if (!compressed) {
                    Toast.makeText(this, "图片压缩失败", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // 检查文件是否真的写入了
                if (!avatarFile.exists() || avatarFile.length() == 0) {
                    Toast.makeText(this, "头像文件写入失败", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // 先设置头像显示，再更新数据库
                profileAvatar.setImageBitmap(bitmap);
                
                // 使用注册时的用户名更新数据库，而不是当前昵称
                boolean dbUpdated = databaseHelper.updateUserAvatar(registerUsername, avatarFile.getAbsolutePath());
                if (dbUpdated) {
                    Toast.makeText(this, "头像更新成功", Toast.LENGTH_SHORT).show();
                } else {
                    // 数据库更新失败，但文件已保存，显示部分成功
                    Toast.makeText(this, "头像已保存，但数据库更新失败", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "图片读取失败", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "头像处理失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "未知错误: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            if (inputStream != null) try { inputStream.close(); } catch (IOException e) { e.printStackTrace(); }
        }
    }

    private void showChangeNicknameDialog() {
        EditText editText = new EditText(this);
        editText.setHint("请输入新昵称");
        editText.setText(currentUsername);
        
        new AlertDialog.Builder(this)
                .setTitle("修改昵称")
                .setView(editText)
                .setPositiveButton("确定", (dialog, which) -> {
                    String newNickname = editText.getText().toString().trim();
                    if (!newNickname.isEmpty()) {
                        // 更新SharedPreferences
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("current_username", newNickname);
                        editor.apply();
                        
                        // 更新数据库中的用户名（这里需要特殊处理，因为用户名是主键）
                        // 由于数据库结构限制，我们暂时只更新SharedPreferences
                        // 在实际应用中，可能需要创建一个用户信息表来存储昵称
                        
                        tvUsername.setText(newNickname);
                        currentUsername = newNickname;
                        Toast.makeText(this, "昵称修改成功", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "昵称不能为空", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showChangeEmailDialog() {
        EditText editText = new EditText(this);
        editText.setHint("请输入邮箱地址");
        // 使用注册时的用户名获取当前邮箱
        String registerUsername = sharedPreferences.getString("register_username", currentUsername);
        String currentEmail = databaseHelper.getUserEmail(registerUsername);
        if (!currentEmail.isEmpty()) {
            editText.setText(currentEmail);
        }
        
        new AlertDialog.Builder(this)
                .setTitle("修改邮箱")
                .setView(editText)
                .setPositiveButton("确定", (dialog, which) -> {
                    String newEmail = editText.getText().toString().trim();
                    if (!newEmail.isEmpty() && newEmail.contains("@")) {
                        // 使用注册时的用户名更新数据库，而不是当前昵称
                        if (databaseHelper.updateUserEmail(registerUsername, newEmail)) {
                            Toast.makeText(this, "邮箱修改成功", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "邮箱修改失败", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "请输入有效的邮箱地址", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showChangePasswordDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        
        EditText oldPasswordEdit = new EditText(this);
        oldPasswordEdit.setHint("请输入原密码");
        oldPasswordEdit.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        
        EditText newPasswordEdit = new EditText(this);
        newPasswordEdit.setHint("请输入新密码");
        newPasswordEdit.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        
        EditText confirmPasswordEdit = new EditText(this);
        confirmPasswordEdit.setHint("请确认新密码");
        confirmPasswordEdit.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        
        layout.addView(oldPasswordEdit);
        layout.addView(newPasswordEdit);
        layout.addView(confirmPasswordEdit);
        
        new AlertDialog.Builder(this)
                .setTitle("修改密码")
                .setView(layout)
                .setPositiveButton("确定", (dialog, which) -> {
                    String oldPassword = oldPasswordEdit.getText().toString().trim();
                    String newPassword = newPasswordEdit.getText().toString().trim();
                    String confirmPassword = confirmPasswordEdit.getText().toString().trim();
                    
                    if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                        Toast.makeText(this, "所有字段都不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (!newPassword.equals(confirmPassword)) {
                        Toast.makeText(this, "两次输入的新密码不一致", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (newPassword.length() < 6) {
                        Toast.makeText(this, "新密码长度不能少于6位", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // 验证原密码
                    if (databaseHelper.verifyUserPassword(currentUsername, oldPassword)) {
                        // 使用注册时的用户名更新数据库，而不是当前昵称
                        String registerUsername = sharedPreferences.getString("register_username", currentUsername);
                        if (databaseHelper.updateUserPassword(registerUsername, newPassword)) {
                            Toast.makeText(this, "密码修改成功", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "密码修改失败", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "原密码错误", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
} 