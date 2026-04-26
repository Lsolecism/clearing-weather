package com.example.weather.Data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "Users.db";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE_NAME = "users_table";
    private static final String COL_1 = "ID";
    private static final String COL_2 = "USERNAME";
    private static final String COL_3 = "PASSWORD";
    private static final String COL_4 = "CITY";
    private static final String COL_5 = "EMAIL";
    private static final String COL_6 = "AVATAR_PATH";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, USERNAME TEXT, PASSWORD TEXT, CITY TEXT, EMAIL TEXT, AVATAR_PATH TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // 添加新字段
            db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COL_5 + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COL_6 + " TEXT");
        }
    }

    public boolean insertData(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        String[] cityArray = {};
        String arrayAsJson = new JSONArray(Arrays.asList(cityArray)).toString();

        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, username);
        contentValues.put(COL_3, password);
        contentValues.put(COL_4, arrayAsJson);
        contentValues.put(COL_5, ""); // 邮箱初始为空
        contentValues.put(COL_6, ""); // 头像路径初始为空
        long result = db.insert(TABLE_NAME, null, contentValues);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = "USERNAME" + " = ?" + " AND " + "PASSWORD" + " = ?";
        String[] selectionArgs = { username, password };
        Cursor cursor = db.query(TABLE_NAME, null, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();

        return count > 0;
    }

    public void updateCity(String username, String[] city){
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = "USERNAME" + " = ?";
        String[] selectionArgs = { username };
        String arrayAsJson = new JSONArray(Arrays.asList(city)).toString();
        
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_4, arrayAsJson);
        db.update(TABLE_NAME, contentValues, selection, selectionArgs);
    }

    // 更新用户邮箱
    public boolean updateUserEmail(String username, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = "USERNAME" + " = ?";
        String[] selectionArgs = { username };
        
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_5, email);
        int result = db.update(TABLE_NAME, contentValues, selection, selectionArgs);
        return result > 0;
    }

    // 更新用户头像路径
    public boolean updateUserAvatar(String username, String avatarPath) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = "USERNAME" + " = ?";
        String[] selectionArgs = { username };
        
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_6, avatarPath);
        int result = db.update(TABLE_NAME, contentValues, selection, selectionArgs);
        return result > 0;
    }

    // 更新用户密码
    public boolean updateUserPassword(String username, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = "USERNAME" + " = ?";
        String[] selectionArgs = { username };
        
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_3, newPassword);
        int result = db.update(TABLE_NAME, contentValues, selection, selectionArgs);
        return result > 0;
    }

    // 获取用户邮箱
    public String getUserEmail(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = "USERNAME" + " = ?";
        String[] selectionArgs = { username };
        
        Cursor cursor = db.query(TABLE_NAME, new String[]{COL_5}, selection, selectionArgs, null, null, null);
        String email = "";
        if (cursor.moveToFirst()) {
            email = cursor.getString(cursor.getColumnIndexOrThrow(COL_5));
        }
        cursor.close();
        return email != null ? email : "";
    }

    // 获取用户头像路径
    public String getUserAvatar(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = "USERNAME" + " = ?";
        String[] selectionArgs = { username };
        
        Cursor cursor = db.query(TABLE_NAME, new String[]{COL_6}, selection, selectionArgs, null, null, null);
        String avatarPath = "";
        if (cursor.moveToFirst()) {
            avatarPath = cursor.getString(cursor.getColumnIndexOrThrow(COL_6));
        }
        cursor.close();
        return avatarPath != null ? avatarPath : "";
    }

    // 验证用户密码
    public boolean verifyUserPassword(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = "USERNAME" + " = ?" + " AND " + "PASSWORD" + " = ?";
        String[] selectionArgs = { username, password };
        
        Cursor cursor = db.query(TABLE_NAME, null, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    // 获取所有用户账号
    public String[] getAllUsernames() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, new String[]{COL_2}, null, null, null, null, null);
        
        String[] usernames = new String[cursor.getCount()];
        int index = 0;
        
        if (cursor.moveToFirst()) {
            do {
                usernames[index] = cursor.getString(cursor.getColumnIndexOrThrow(COL_2));
                index++;
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return usernames;
    }

    // 获取所有用户信息
    public List<UserInfo> getAllUserInfo() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, null, null, null, null, null, null);
        
        List<UserInfo> userList = new ArrayList<>();
        
        if (cursor.moveToFirst()) {
            do {
                UserInfo userInfo = new UserInfo();
                userInfo.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COL_2)));
                userInfo.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_5)));
                userInfo.setAvatarPath(cursor.getString(cursor.getColumnIndexOrThrow(COL_6)));
                userList.add(userInfo);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return userList;
    }

    // 根据用户名获取用户信息
    public UserInfo getUserInfo(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = "USERNAME" + " = ?";
        String[] selectionArgs = { username };
        
        Cursor cursor = db.query(TABLE_NAME, null, selection, selectionArgs, null, null, null);
        
        UserInfo userInfo = null;
        if (cursor.moveToFirst()) {
            userInfo = new UserInfo();
            userInfo.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COL_2)));
            userInfo.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_5)));
            userInfo.setAvatarPath(cursor.getString(cursor.getColumnIndexOrThrow(COL_6)));
        }
        
        cursor.close();
        return userInfo;
    }

    // 用户信息类
    public static class UserInfo {
        private String username;
        private String email;
        private String avatarPath;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getAvatarPath() {
            return avatarPath;
        }

        public void setAvatarPath(String avatarPath) {
            this.avatarPath = avatarPath;
        }
    }
}