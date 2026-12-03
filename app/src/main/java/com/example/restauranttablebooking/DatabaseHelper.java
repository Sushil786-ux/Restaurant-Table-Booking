package com.example.restauranttablebooking;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "RestaurantBooking.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "customer_name TEXT, " +
                "mobile TEXT, " +
                "guests INTEGER, " +
                "booking_date TEXT, " +
                "booking_time TEXT, " +
                "table_number INTEGER, " +
                "duration INTEGER, " +
                "status TEXT DEFAULT 'Booked')";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS bookings");
        onCreate(db);
    }

    public boolean isTableAvailable(
            int tableNumber,
            String date,
            String time,
            int duration) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM bookings " +
                        "WHERE table_number=? " +
                        "AND booking_date=? " +
                        "AND status='Booked' " +
                        "AND booking_time < ? " +
                        "AND time(booking_time, '+' || duration || ' minutes') > ?",

                new String[]{
                        String.valueOf(tableNumber),
                        date,
                        addMinutes(time, duration),
                        time
                }
        );

        boolean available = cursor.getCount() == 0;

        cursor.close();

        return available;
    }

    private String addMinutes(String time, int minutes) {

        try {
            java.text.SimpleDateFormat format =
                    new java.text.SimpleDateFormat("HH:mm", java.util.Locale.US);

            format.setLenient(false);

            java.util.Date date = format.parse(time);

            if (date == null) {
                return time;
            }

            java.util.Calendar calendar =
                    java.util.Calendar.getInstance();

            calendar.setTime(date);
            calendar.add(java.util.Calendar.MINUTE, minutes);

            return format.format(calendar.getTime());

        } catch (Exception e) {
            return time;
        }
    }

    public boolean addBooking(
            String name,
            String mobile,
            int guests,
            String date,
            String time,
            int table,
            int duration) {

        SQLiteDatabase db = this.getWritableDatabase();

        db.beginTransaction();

        try {

            Cursor cursor = db.rawQuery(
                    "SELECT id FROM bookings " +
                            "WHERE table_number=? " +
                            "AND booking_date=? " +
                            "AND status='Booked' " +
                            "AND booking_time < ? " +
                            "AND time(booking_time, '+' || duration || ' minutes') > ?",

                    new String[]{
                            String.valueOf(table),
                            date,
                            addMinutes(time, duration),
                            time
                    }
            );

            boolean available = cursor.getCount() == 0;
            cursor.close();

            if (!available) {
                return false;
            }

            ContentValues values = new ContentValues();

            values.put("customer_name", name);
            values.put("mobile", mobile);
            values.put("guests", guests);
            values.put("booking_date", date);
            values.put("booking_time", time);
            values.put("table_number", table);
            values.put("duration", duration);
            values.put("status", "Booked");

            long result = db.insert("bookings", null, values);

            if (result == -1) {
                return false;
            }

            db.setTransactionSuccessful();

            return true;

        } finally {
            db.endTransaction();
        }
    }

    public Cursor getAllBookings() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bookings ORDER BY booking_date DESC, booking_time DESC",
                null
        );
    }

    public boolean cancelBooking(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("status", "Cancelled");

        int result = db.update(
                "bookings",
                values,
                "id=? AND status='Booked'",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    public int getBookingCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM bookings WHERE status='Booked'",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }
}
