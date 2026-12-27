package com.purrfectcare.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Local SQLite storage for demo accounts and cat-care appointments. */
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "purrfect_care.db";
    private static final int DB_VERSION = 1;
    public DatabaseHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT UNIQUE NOT NULL, password TEXT NOT NULL)");
        db.execSQL("CREATE TABLE appointments (id INTEGER PRIMARY KEY AUTOINCREMENT, owner TEXT NOT NULL, phone TEXT NOT NULL, cat TEXT NOT NULL, service TEXT NOT NULL, date TEXT NOT NULL, time TEXT NOT NULL, price INTEGER NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { db.execSQL("DROP TABLE IF EXISTS appointments"); db.execSQL("DROP TABLE IF EXISTS users"); onCreate(db); }

    public boolean register(String name, String email, String password) {
        ContentValues values = new ContentValues(); values.put("name", name); values.put("email", email.toLowerCase()); values.put("password", passwordHash(password));
        try { return getWritableDatabase().insertOrThrow("users", null, values) != -1; } catch (Exception ignored) { return false; }
    }
    public String login(String email, String password) {
        try (Cursor c = getReadableDatabase().query("users", new String[]{"name"}, "email=? AND password=?", new String[]{email.toLowerCase(), passwordHash(password)}, null, null, null)) { return c.moveToFirst() ? c.getString(0) : null; }
    }
    public long insertAppointment(String owner, String phone, String cat, String service, String date, String time, int price) {
        ContentValues v = appointmentValues(owner, phone, cat, service, date, time, price); return getWritableDatabase().insert("appointments", null, v);
    }
    public int updateAppointment(int id, String owner, String phone, String cat, String service, String date, String time, int price) {
        return getWritableDatabase().update("appointments", appointmentValues(owner, phone, cat, service, date, time, price), "id=?", new String[]{String.valueOf(id)});
    }
    public int deleteAppointment(int id) { return getWritableDatabase().delete("appointments", "id=?", new String[]{String.valueOf(id)}); }
    public Cursor appointments() { return getReadableDatabase().query("appointments", null, null, null, null, null, "date ASC, id DESC"); }
    private ContentValues appointmentValues(String owner, String phone, String cat, String service, String date, String time, int price) {
        ContentValues v = new ContentValues(); v.put("owner", owner); v.put("phone", phone); v.put("cat", cat); v.put("service", service); v.put("date", date); v.put("time", time); v.put("price", price); return v;
    }
    private String passwordHash(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder(); for (byte b : digest) out.append(String.format(java.util.Locale.US, "%02x", b)); return out.toString();
        } catch (Exception e) { throw new IllegalStateException("Password hashing is unavailable", e); }
    }
}
