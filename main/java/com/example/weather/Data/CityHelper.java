package com.example.weather.Data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class CityHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "city.db";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE_NAME = "city_table";
    private static final String COL_1 = "ID";
    private static final String COL_2 = "city";
    private static final String COL_3 = "username";

    public CityHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, city TEXT, username TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COL_3 + " TEXT");
        }
    }

    public boolean insertData(String city, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, city);
        contentValues.put(COL_3, username);
        long result = db.insert(TABLE_NAME, null, contentValues);
        return result != -1;
    }

    // 查询指定用户的所有城市数据
    public Cursor getAllData(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.query(TABLE_NAME, null, COL_3 + "=?", new String[]{username}, null, null, null);
    }

    // 根据城市名和用户名删除数据
    public int deleteData(String city, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_NAME, COL_2 + "=? AND " + COL_3 + "=?", new String[]{city, username});
        db.close();
        return rowsAffected;
    }

    // 根据城市名称和用户名查询是否重复
    public boolean checkDuplicate(String city, String username) {
        if (city != null && (city.endsWith("市") || city.endsWith("区"))) {
            city = city.substring(0, city.length() - 1);
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, null, COL_2 + "=? AND " + COL_3 + "=?", new String[]{city, username}, null, null, null);
        boolean isDuplicate = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return isDuplicate;
    }
}