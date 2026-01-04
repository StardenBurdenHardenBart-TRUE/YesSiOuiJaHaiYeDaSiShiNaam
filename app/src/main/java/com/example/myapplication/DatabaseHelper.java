package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "pixel";

    // Nama Tabel
    public static final String TABLE_PESANAN = "table_pesanan";
    public static final String TABLE_USERS = "table_users";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Membuat Tabel Pesanan
        db.execSQL("CREATE TABLE " + TABLE_PESANAN + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, NAMA TEXT, TOTAL INTEGER, ITEM TEXT)");

        // 2. Membuat Tabel Users (Lokal)
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, NAMA TEXT, EMAIL TEXT, PASSWORD TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PESANAN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- FUNGSI UNTUK TABEL USERS ---

    // Tambahkan fungsi ini agar LoginActivity tidak error!
    public int getIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Menggunakan "ID" sesuai dengan CREATE TABLE di atas
        Cursor cursor = db.rawQuery("SELECT ID FROM " + TABLE_USERS + " WHERE EMAIL=?", new String[]{email});
        int id = 0;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }
        cursor.close();
        return id;
    }

    // Simpan User Baru (Registrasi)
    public boolean registerUser(String nama, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("NAMA", nama);
        values.put("EMAIL", email);
        values.put("PASSWORD", password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    // Cek Login (Validasi Email & Password)
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE EMAIL=? AND PASSWORD=?", new String[]{email, password});
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    // Ambil Nama Berdasarkan Email
    public String getNamaByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT NAMA FROM " + TABLE_USERS + " WHERE EMAIL=?", new String[]{email});
        if (cursor.moveToFirst()) {
            String nama = cursor.getString(0);
            cursor.close();
            return nama;
        }
        cursor.close();
        return "Guest";
    }

    // --- FUNGSI UNTUK TABEL PESANAN ---
    public boolean simpanPesanan(String nama, int total, String item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("NAMA", nama);
        values.put("TOTAL", total);
        values.put("ITEM", item);
        long result = db.insert(TABLE_PESANAN, null, values);
        return result != -1;
    }
}