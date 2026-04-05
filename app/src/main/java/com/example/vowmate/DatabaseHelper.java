package com.example.vowmate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "wedding.db";
    public static final int DATABASE_VERSION = 1;
    public static final String TABLE_NAME = "weddings";

    public static final String COL_ID = "id";
    public static final String COL_PARTNER1 = "partner1";
    public static final String COL_PARTNER2 = "partner2";
    public static final String COL_DATE = "wedding_date";
    public static final String COL_GUEST_COUNT = "guest_count";
    public static final String COL_TIMESTAMP = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PARTNER1 + " TEXT, " +
                COL_PARTNER2 + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_GUEST_COUNT + " TEXT, " +
                COL_TIMESTAMP + " INTEGER" +
                ")";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Simple upgrade: drop and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public boolean insertWeddingDetails(String partner1, String partner2, String date, String guestCount, long timestamp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PARTNER1, partner1);
        cv.put(COL_PARTNER2, partner2);
        cv.put(COL_DATE, date);
        cv.put(COL_GUEST_COUNT, guestCount);
        cv.put(COL_TIMESTAMP, timestamp);

        long result = db.insert(TABLE_NAME, null, cv);
        db.close();
        return result != -1;
    }

    public Cursor getLatestWedding() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC LIMIT 1", null);
    }
}
