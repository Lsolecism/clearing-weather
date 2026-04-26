package com.example.weather.Data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.weather.model.MusicData;

import java.util.ArrayList;
import java.util.List;

public class MusicDBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "Music.db";
    private static final int DATABASE_VERSION = 1;
    
    // 表名
    private static final String TABLE_MUSIC = "user_music";
    
    // 列名
    private static final String COL_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_MUSIC_ID = "music_id";
    private static final String COL_NAME = "name";
    private static final String COL_ARTIST = "artist";
    private static final String COL_PLAY_URL = "play_url";
    private static final String COL_PIC_URL = "pic_url";
    private static final String COL_LOCAL_PATH = "local_path";
    private static final String COL_IS_LOCAL = "is_local";
    private static final String COL_ADD_TIME = "add_time";

    public MusicDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建用户音乐表
        String CREATE_MUSIC_TABLE = "CREATE TABLE " + TABLE_MUSIC + "("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USERNAME + " TEXT NOT NULL,"
                + COL_MUSIC_ID + " TEXT NOT NULL,"
                + COL_NAME + " TEXT NOT NULL,"
                + COL_ARTIST + " TEXT,"
                + COL_PLAY_URL + " TEXT,"
                + COL_PIC_URL + " TEXT,"
                + COL_LOCAL_PATH + " TEXT,"
                + COL_IS_LOCAL + " INTEGER DEFAULT 0,"
                + COL_ADD_TIME + " INTEGER"
                + ")";
        db.execSQL(CREATE_MUSIC_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 如果需要升级数据库，删除旧表并重新创建
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MUSIC);
        onCreate(db);
    }

    public boolean addMusic(String username, MusicData musicData) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        // 检查是否为默认歌曲，默认歌曲不存储到数据库
        if ("1".equals(musicData.getId()) || "2".equals(musicData.getId())) {
            return false; // 默认歌曲不添加到数据库
        }
        
        // 检查是否已存在相同的音乐（基于用户名和音乐ID）
        if (isMusicExists(username, musicData.getId())) {
            return false; // 音乐已存在
        }
        
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_MUSIC_ID, musicData.getId());
        values.put(COL_NAME, musicData.getName());
        values.put(COL_ARTIST, musicData.getArtist());
        values.put(COL_PLAY_URL, musicData.getPlayUrl());
        values.put(COL_PIC_URL, musicData.getPicUrl());
        values.put(COL_LOCAL_PATH, musicData.getLocalPath());
        values.put(COL_IS_LOCAL, musicData.isLocal() ? 1 : 0);
        values.put(COL_ADD_TIME, System.currentTimeMillis());
        
        long result = db.insert(TABLE_MUSIC, null, values);
        return result != -1;
    }


    public boolean isMusicExists(String username, String musicId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_USERNAME + " = ? AND " + COL_MUSIC_ID + " = ?";
        String[] selectionArgs = {username, musicId};
        
        Cursor cursor = db.query(TABLE_MUSIC, null, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        
        return count > 0;
    }


    public List<MusicData> getUserMusic(String username) {
        List<MusicData> musicList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selection = COL_USERNAME + " = ?";
        String[] selectionArgs = {username};
        String orderBy = COL_ADD_TIME + " DESC"; // 按添加时间倒序排列
        
        Cursor cursor = db.query(TABLE_MUSIC, null, selection, selectionArgs, null, null, orderBy);
        
        if (cursor.moveToFirst()) {
            do {
                MusicData musicData = cursorToMusicData(cursor);
                musicList.add(musicData);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return musicList;
    }


    public List<MusicData> getUserOnlineMusic(String username) {
        List<MusicData> musicList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selection = COL_USERNAME + " = ? AND " + COL_IS_LOCAL + " = ?";
        String[] selectionArgs = {username, "0"};
        String orderBy = COL_ADD_TIME + " DESC";
        
        Cursor cursor = db.query(TABLE_MUSIC, null, selection, selectionArgs, null, null, orderBy);
        
        if (cursor.moveToFirst()) {
            do {
                MusicData musicData = cursorToMusicData(cursor);
                musicList.add(musicData);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return musicList;
    }


    public boolean deleteMusic(String username, String musicId) {
        // 检查是否为默认歌曲，默认歌曲不能删除
        if ("1".equals(musicId) || "2".equals(musicId)) {
            return false; // 默认歌曲不能删除
        }
        
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = COL_USERNAME + " = ? AND " + COL_MUSIC_ID + " = ?";
        String[] selectionArgs = {username, musicId};
        
        int result = db.delete(TABLE_MUSIC, selection, selectionArgs);
        return result > 0;
    }


    public int deleteAllUserMusic(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = COL_USERNAME + " = ?";
        String[] selectionArgs = {username};
        
        return db.delete(TABLE_MUSIC, selection, selectionArgs);
    }


    public boolean updateMusic(String username, MusicData musicData) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = COL_USERNAME + " = ? AND " + COL_MUSIC_ID + " = ?";
        String[] selectionArgs = {username, musicData.getId()};
        
        ContentValues values = new ContentValues();
        values.put(COL_NAME, musicData.getName());
        values.put(COL_ARTIST, musicData.getArtist());
        values.put(COL_PLAY_URL, musicData.getPlayUrl());
        values.put(COL_PIC_URL, musicData.getPicUrl());
        values.put(COL_LOCAL_PATH, musicData.getLocalPath());
        values.put(COL_IS_LOCAL, musicData.isLocal() ? 1 : 0);
        
        int result = db.update(TABLE_MUSIC, values, selection, selectionArgs);
        return result > 0;
    }

    public List<MusicData> searchUserMusic(String username, String keyword) {
        List<MusicData> musicList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selection = COL_USERNAME + " = ? AND (" + COL_NAME + " LIKE ? OR " + COL_ARTIST + " LIKE ?)";
        String[] selectionArgs = {username, "%" + keyword + "%", "%" + keyword + "%"};
        String orderBy = COL_ADD_TIME + " DESC";
        
        Cursor cursor = db.query(TABLE_MUSIC, null, selection, selectionArgs, null, null, orderBy);
        
        if (cursor.moveToFirst()) {
            do {
                MusicData musicData = cursorToMusicData(cursor);
                musicList.add(musicData);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return musicList;
    }


    public int getUserMusicCount(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_USERNAME + " = ?";
        String[] selectionArgs = {username};
        
        Cursor cursor = db.query(TABLE_MUSIC, null, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        
        return count;
    }


    private MusicData cursorToMusicData(Cursor cursor) {
        MusicData musicData = new MusicData();
        musicData.setId(cursor.getString(cursor.getColumnIndexOrThrow(COL_MUSIC_ID)));
        musicData.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)));
        musicData.setArtist(cursor.getString(cursor.getColumnIndexOrThrow(COL_ARTIST)));
        musicData.setPlayUrl(cursor.getString(cursor.getColumnIndexOrThrow(COL_PLAY_URL)));
        musicData.setPicUrl(cursor.getString(cursor.getColumnIndexOrThrow(COL_PIC_URL)));
        musicData.setLocalPath(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCAL_PATH)));
        musicData.setLocal(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_LOCAL)) == 1);
        return musicData;
    }

    /**
     * 批量添加音乐
     * @param username 用户名
     * @param musicList 音乐列表
     * @return 成功添加的数量
     */
    public int addMusicList(String username, List<MusicData> musicList) {
        int successCount = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        
        db.beginTransaction();
        try {
            for (MusicData musicData : musicList) {
                if (!isMusicExists(username, musicData.getId())) {
                    ContentValues values = new ContentValues();
                    values.put(COL_USERNAME, username);
                    values.put(COL_MUSIC_ID, musicData.getId());
                    values.put(COL_NAME, musicData.getName());
                    values.put(COL_ARTIST, musicData.getArtist());
                    values.put(COL_PLAY_URL, musicData.getPlayUrl());
                    values.put(COL_PIC_URL, musicData.getPicUrl());
                    values.put(COL_LOCAL_PATH, musicData.getLocalPath());
                    values.put(COL_IS_LOCAL, musicData.isLocal() ? 1 : 0);
                    values.put(COL_ADD_TIME, System.currentTimeMillis());
                    
                    long result = db.insert(TABLE_MUSIC, null, values);
                    if (result != -1) {
                        successCount++;
                    }
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        
        return successCount;
    }

} 