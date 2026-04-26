package com.example.weather.Data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.haibin.calendarview.Calendar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalendarDBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CalendarEvents.db";
    private static final int DATABASE_VERSION = 5;

    public static final String TABLE_NAME = "events";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_YEAR = "year";
    public static final String COLUMN_MONTH = "month";
    public static final String COLUMN_DAY = "day";
    public static final String COLUMN_SCHEME = "scheme";
    public static final String COLUMN_HOUR = "hour";
    public static final String COLUMN_MINUTE = "minute";
    public static final String COLUMN_ALARM_ID = "alarm_id";
    public static final String COLUMN_USERNAME = "username";

    // 日记表
    public static final String TABLE_DIARY = "diary";
    public static final String COLUMN_DIARY_ID = "_id";
    public static final String COLUMN_DIARY_YEAR = "year";
    public static final String COLUMN_DIARY_MONTH = "month";
    public static final String COLUMN_DIARY_DAY = "day";
    public static final String COLUMN_DIARY_CONTENT = "content";
    public static final String COLUMN_DIARY_TITLE = "title";
    public static final String COLUMN_DIARY_USERNAME = "username";

    // 心情表
    public static final String TABLE_MOOD = "mood";
    public static final String COLUMN_MOOD_ID = "_id";
    public static final String COLUMN_MOOD_YEAR = "year";
    public static final String COLUMN_MOOD_MONTH = "month";
    public static final String COLUMN_MOOD_DAY = "day";
    public static final String COLUMN_MOOD_TYPE = "mood_type";
    public static final String COLUMN_MOOD_NOTE = "note";
    public static final String COLUMN_MOOD_USERNAME = "username";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_YEAR + " INTEGER, " +
                    COLUMN_MONTH + " INTEGER, " +
                    COLUMN_DAY + " INTEGER, " +
                    COLUMN_SCHEME + " TEXT, " +
                    COLUMN_HOUR + " INTEGER DEFAULT 0, " +
                    COLUMN_MINUTE + " INTEGER DEFAULT 0, " +
                    COLUMN_ALARM_ID + " INTEGER DEFAULT -1, " +
                    COLUMN_USERNAME + " TEXT);";

    private static final String TABLE_DIARY_CREATE =
            "CREATE TABLE " + TABLE_DIARY + " (" +
                    COLUMN_DIARY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_DIARY_YEAR + " INTEGER, " +
                    COLUMN_DIARY_MONTH + " INTEGER, " +
                    COLUMN_DIARY_DAY + " INTEGER, " +
                    COLUMN_DIARY_TITLE + " TEXT, " +
                    COLUMN_DIARY_CONTENT + " TEXT, " +
                    COLUMN_DIARY_USERNAME + " TEXT);";

    private static final String TABLE_MOOD_CREATE =
            "CREATE TABLE " + TABLE_MOOD + " (" +
                    COLUMN_MOOD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_MOOD_YEAR + " INTEGER, " +
                    COLUMN_MOOD_MONTH + " INTEGER, " +
                    COLUMN_MOOD_DAY + " INTEGER, " +
                    COLUMN_MOOD_TYPE + " INTEGER, " +
                    COLUMN_MOOD_NOTE + " TEXT, " +
                    COLUMN_MOOD_USERNAME + " TEXT);";

    public CalendarDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
        db.execSQL(TABLE_DIARY_CREATE);
        db.execSQL(TABLE_MOOD_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(TABLE_DIARY_CREATE);
            db.execSQL(TABLE_MOOD_CREATE);
        }
        if (oldVersion < 4) {
            // 添加时间字段到日程表
            db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COLUMN_HOUR + " INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COLUMN_MINUTE + " INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COLUMN_ALARM_ID + " INTEGER DEFAULT -1");
        }
        if (oldVersion < 5) {
            // 添加用户名字段到所有表
            db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COLUMN_USERNAME + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_DIARY + " ADD COLUMN " + COLUMN_DIARY_USERNAME + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_MOOD + " ADD COLUMN " + COLUMN_MOOD_USERNAME + " TEXT");
        }
    }

    public void addEvent(Calendar calendar, int hour, int minute, int alarmId, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_YEAR, calendar.getYear());
        values.put(COLUMN_MONTH, calendar.getMonth());
        values.put(COLUMN_DAY, calendar.getDay());
        values.put(COLUMN_SCHEME, calendar.getScheme());
        values.put(COLUMN_HOUR, hour);
        values.put(COLUMN_MINUTE, minute);
        values.put(COLUMN_ALARM_ID, alarmId);
        values.put(COLUMN_USERNAME, username);
        db.insert(TABLE_NAME, null, values);
        db.close();
    }
    
    public void updateEvent(Calendar calendar, String originalScheme, int hour, int minute, int alarmId, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SCHEME, calendar.getScheme());
        values.put(COLUMN_HOUR, hour);
        values.put(COLUMN_MINUTE, minute);
        values.put(COLUMN_ALARM_ID, alarmId);
        String whereClause = COLUMN_YEAR + "=? AND " + COLUMN_MONTH + "=? AND " + COLUMN_DAY + "=? AND " + COLUMN_SCHEME + "=? AND " + COLUMN_USERNAME + "=?";
        String[] whereArgs = {String.valueOf(calendar.getYear()), String.valueOf(calendar.getMonth()), String.valueOf(calendar.getDay()), originalScheme, username};
        db.update(TABLE_NAME, values, whereClause, whereArgs);
        db.close();
    }

    public void deleteEvent(Calendar calendar, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COLUMN_YEAR + "=? AND " + COLUMN_MONTH + "=? AND " + COLUMN_DAY + "=? AND " + COLUMN_SCHEME + " = ? AND " + COLUMN_USERNAME + "=?";
        String[] whereArgs = {String.valueOf(calendar.getYear()), String.valueOf(calendar.getMonth()), String.valueOf(calendar.getDay()), calendar.getScheme(), username};
        db.delete(TABLE_NAME, whereClause, whereArgs);
        db.close();
    }

    public Map<String, Calendar> getSchemeDates(String username) {
        Map<String, Calendar> schemeDates = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COLUMN_YEAR + ", " + COLUMN_MONTH + ", " + COLUMN_DAY + " FROM " + TABLE_NAME + " WHERE " + COLUMN_USERNAME + "=?" +
                " UNION " +
                "SELECT " + COLUMN_DIARY_YEAR + ", " + COLUMN_DIARY_MONTH + ", " + COLUMN_DIARY_DAY + " FROM " + TABLE_DIARY + " WHERE " + COLUMN_DIARY_USERNAME + "=?" +
                " UNION " +
                "SELECT " + COLUMN_MOOD_YEAR + ", " + COLUMN_MOOD_MONTH + ", " + COLUMN_MOOD_DAY + " FROM " + TABLE_MOOD + " WHERE " + COLUMN_MOOD_USERNAME + "=?";

        Cursor cursor = db.rawQuery(query, new String[]{username, username, username});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int year = cursor.getInt(0);
                int month = cursor.getInt(1);
                int day = cursor.getInt(2);

                Calendar calendar = new Calendar();
                calendar.setYear(year);
                calendar.setMonth(month);
                calendar.setDay(day);

                if (!schemeDates.containsKey(calendar.toString())) {
                    calendar.setScheme("●");
                    calendar.setSchemeColor(0xFF6200EE); // colorPrimary
                    schemeDates.put(calendar.toString(), calendar);
                }
            }
            cursor.close();
        }
        db.close();
        return schemeDates;
    }

    public Map<String, Calendar> getAllEvents(String username) {
        Map<String, Calendar> events = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, null, COLUMN_USERNAME + "=?", new String[]{username}, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                int year = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_YEAR));
                int month = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MONTH));
                int day = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DAY));
                String scheme = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCHEME));
                
                Calendar calendar = new Calendar();
                calendar.setYear(year);
                calendar.setMonth(month);
                calendar.setDay(day);
                calendar.setScheme(scheme);
                
                String key = year + "年" + month + "月" + day + "日";
                events.put(key, calendar);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return events;
    }

    // 获取指定日期的所有日程
    public List<Map<String, Object>> getEventsForDate(int year, int month, int day, String username) {
        List<Map<String, Object>> events = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_YEAR + " = ? AND " + COLUMN_MONTH + " = ? AND " + COLUMN_DAY + " = ? AND " + COLUMN_USERNAME + " = ?";
        String[] selectionArgs = { String.valueOf(year), String.valueOf(month), String.valueOf(day), username };

        Cursor cursor = db.query(TABLE_NAME, null, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Map<String, Object> event = new HashMap<>();
                event.put("scheme", cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCHEME)));
                event.put("hour", cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HOUR)));
                event.put("minute", cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MINUTE)));
                event.put("alarm_id", cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ALARM_ID)));
                events.add(event);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return events;
    }

    public Calendar getEventForDate(int year, int month, int day, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_YEAR + " = ? AND " + COLUMN_MONTH + " = ? AND " + COLUMN_DAY + " = ? AND " + COLUMN_USERNAME + " = ?";
        String[] selectionArgs = { String.valueOf(year), String.valueOf(month), String.valueOf(day), username };

        Cursor cursor = db.query(TABLE_NAME, null, selection, selectionArgs, null, null, null);

        Calendar calendar = null;
        if (cursor.moveToFirst()) {
            String scheme = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCHEME));
            calendar = new Calendar();
            calendar.setYear(year);
            calendar.setMonth(month);
            calendar.setDay(day);
            calendar.setScheme(scheme);
        }

        cursor.close();
        db.close();
        return calendar;
    }

    // 日记相关方法
    public void addDiary(int year, int month, int day, String title, String content, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DIARY_YEAR, year);
        values.put(COLUMN_DIARY_MONTH, month);
        values.put(COLUMN_DIARY_DAY, day);
        values.put(COLUMN_DIARY_TITLE, title);
        values.put(COLUMN_DIARY_CONTENT, content);
        values.put(COLUMN_DIARY_USERNAME, username);
        db.insert(TABLE_DIARY, null, values);
        db.close();
    }

    public void updateDiary(int year, int month, int day, String title, String content, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DIARY_TITLE, title);
        values.put(COLUMN_DIARY_CONTENT, content);
        String whereClause = COLUMN_DIARY_YEAR + "=? AND " + COLUMN_DIARY_MONTH + "=? AND " + COLUMN_DIARY_DAY + "=? AND " + COLUMN_DIARY_USERNAME + "=?";
        String[] whereArgs = {String.valueOf(year), String.valueOf(month), String.valueOf(day), username};
        db.update(TABLE_DIARY, values, whereClause, whereArgs);
        db.close();
    }

    public void deleteDiary(int year, int month, int day, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COLUMN_DIARY_YEAR + "=? AND " + COLUMN_DIARY_MONTH + "=? AND " + COLUMN_DIARY_DAY + "=? AND " + COLUMN_DIARY_USERNAME + "=?";
        String[] whereArgs = {String.valueOf(year), String.valueOf(month), String.valueOf(day), username};
        db.delete(TABLE_DIARY, whereClause, whereArgs);
        db.close();
    }

    public Map<String, Object> getDiaryForDate(int year, int month, int day, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_DIARY_YEAR + " = ? AND " + COLUMN_DIARY_MONTH + " = ? AND " + COLUMN_DIARY_DAY + " = ? AND " + COLUMN_DIARY_USERNAME + " = ?";
        String[] selectionArgs = { String.valueOf(year), String.valueOf(month), String.valueOf(day), username };

        Cursor cursor = db.query(TABLE_DIARY, null, selection, selectionArgs, null, null, null);

        Map<String, Object> diary = null;
        if (cursor.moveToFirst()) {
            diary = new HashMap<>();
            diary.put("title", cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_TITLE)));
            diary.put("content", cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIARY_CONTENT)));
        }

        cursor.close();
        db.close();
        return diary;
    }

    // 心情相关方法
    public void addMood(int year, int month, int day, int moodType, String note, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MOOD_YEAR, year);
        values.put(COLUMN_MOOD_MONTH, month);
        values.put(COLUMN_MOOD_DAY, day);
        values.put(COLUMN_MOOD_TYPE, moodType);
        values.put(COLUMN_MOOD_NOTE, note);
        values.put(COLUMN_MOOD_USERNAME, username);
        db.insert(TABLE_MOOD, null, values);
        db.close();
    }

    public void updateMood(int year, int month, int day, int moodType, String note, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MOOD_TYPE, moodType);
        values.put(COLUMN_MOOD_NOTE, note);
        String whereClause = COLUMN_MOOD_YEAR + "=? AND " + COLUMN_MOOD_MONTH + "=? AND " + COLUMN_MOOD_DAY + "=? AND " + COLUMN_MOOD_USERNAME + "=?";
        String[] whereArgs = {String.valueOf(year), String.valueOf(month), String.valueOf(day), username};
        db.update(TABLE_MOOD, values, whereClause, whereArgs);
        db.close();
    }

    public void deleteMood(int year, int month, int day, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COLUMN_MOOD_YEAR + "=? AND " + COLUMN_MOOD_MONTH + "=? AND " + COLUMN_MOOD_DAY + "=? AND " + COLUMN_MOOD_USERNAME + "=?";
        String[] whereArgs = {String.valueOf(year), String.valueOf(month), String.valueOf(day), username};
        db.delete(TABLE_MOOD, whereClause, whereArgs);
        db.close();
    }

    public Map<String, Object> getMoodForDate(int year, int month, int day, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_MOOD_YEAR + " = ? AND " + COLUMN_MOOD_MONTH + " = ? AND " + COLUMN_MOOD_DAY + " = ? AND " + COLUMN_MOOD_USERNAME + " = ?";
        String[] selectionArgs = { String.valueOf(year), String.valueOf(month), String.valueOf(day), username };

        Cursor cursor = db.query(TABLE_MOOD, null, selection, selectionArgs, null, null, null);

        Map<String, Object> mood = null;
        if (cursor.moveToFirst()) {
            mood = new HashMap<>();
            mood.put("mood_type", cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MOOD_TYPE)));
            mood.put("note", cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOOD_NOTE)));
        }

        cursor.close();
        db.close();
        return mood;
    }
} 