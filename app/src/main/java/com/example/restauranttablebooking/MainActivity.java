package com.example.restauranttablebooking;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    EditText customerName, mobileNumber, guestCount;
    EditText bookingDate, bookingTime, tableNumber, bookingDuration;

    Button bookTableBtn;

    TextView totalBookings, bookingList;

    DatabaseHelper databaseHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        customerName = findViewById(R.id.customerName);
        mobileNumber = findViewById(R.id.mobileNumber);
        guestCount = findViewById(R.id.guestCount);

        bookingDate = findViewById(R.id.bookingDate);
        bookingTime = findViewById(R.id.bookingTime);
        tableNumber = findViewById(R.id.tableNumber);
        bookingDuration = findViewById(R.id.bookingDuration);

        bookTableBtn = findViewById(R.id.bookTableBtn);

        totalBookings = findViewById(R.id.totalBookings);
        bookingList = findViewById(R.id.bookingList);

        databaseHelper = new DatabaseHelper(this);

        bookTableBtn.setOnClickListener(v -> addBooking());

        bookingList.setOnLongClickListener(v -> {
            showCancelDialog();
            return true;
        });

        loadBookings();
    }

    private void loadBookings() {
        Cursor cursor = databaseHelper.getAllBookings();

        StringBuilder builder = new StringBuilder();

        int count = cursor.getCount();

        if (count == 0) {

            builder.append("No reservations available.");

        } else {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);

                String name = cursor.getString(1);
                String mobile = cursor.getString(2);

                int guests = cursor.getInt(3);

                String date = cursor.getString(4);
                String time = cursor.getString(5);

                int table = cursor.getInt(6);
                int duration = cursor.getInt(7);

                String status = cursor.getString(8);

                builder.append("Booking ID: ").append(id).append("\n");
                builder.append("Customer: ").append(name).append("\n");
                builder.append("Mobile: ").append(mobile).append("\n");
                builder.append("Guests: ").append(guests).append("\n");
                builder.append("Date: ").append(date).append("\n");
                builder.append("Time: ").append(time).append("\n");
                builder.append("Table: ").append(table).append("\n");
                builder.append("Duration: ").append(duration).append(" minutes\n");
                builder.append("Status: ").append(status).append("\n");

                builder.append("-----------------------------\n\n");
            }
        }

        cursor.close();

        bookingList.setText(builder.toString());

        totalBookings.setText(
                "Active Bookings: " + databaseHelper.getBookingCount()
        );

    }

    private void showCancelDialog() {
        EditText input = new EditText(this);

        input.setHint("Enter Booking ID");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        new AlertDialog.Builder(this)
                .setTitle("Cancel Reservation")
                .setMessage("Enter the booking ID you want to cancel.")
                .setView(input)
                .setPositiveButton("Cancel Booking", (dialog, which) -> {

                    String value = input.getText().toString().trim();

                    if (value.isEmpty()) {
                        showMessage("Enter booking ID");
                        return;
                    }

                    try {
                        int id = Integer.parseInt(value);

                        boolean result = databaseHelper.cancelBooking(id);

                        if (result) {
                            showMessage("Booking cancelled successfully");
                        } else {
                            showMessage("Booking not found or already cancelled");
                        }

                        loadBookings();

                    } catch (NumberFormatException e) {
                        showMessage("Invalid booking ID");
                    }

                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void addBooking() {
        String name = customerName.getText().toString().trim();
        String mobile = mobileNumber.getText().toString().trim();
        String guestsText = guestCount.getText().toString().trim();

        String date = bookingDate.getText().toString().trim();
        String time = bookingTime.getText().toString().trim();
        String tableText = tableNumber.getText().toString().trim();
        String durationText = bookingDuration.getText().toString().trim();

        if (name.isEmpty() || mobile.isEmpty() || guestsText.isEmpty()
                || date.isEmpty() || time.isEmpty()
                || tableText.isEmpty() || durationText.isEmpty()) {

            showMessage("Please fill all fields");
            return;
        }

        int guests, table, duration;

        try {
            guests = Integer.parseInt(guestsText);
            table = Integer.parseInt(tableText);
            duration = Integer.parseInt(durationText);

        } catch (NumberFormatException e) {
            showMessage("Enter valid numeric values");
            return;
        }

        if (guests <= 0 || guests > 50 || table <= 0
                || duration <= 0 || duration > 1440) {

            showMessage("Please enter valid guest, table and duration values");
            return;
        }

        if (!isValidDate(date) || !isValidTime(time)) {
            showMessage("Use date YYYY-MM-DD and time HH:mm");
            return;
        }

        if (mobile.length() < 7 || mobile.length() > 15) {
            showMessage("Enter a valid mobile number");
            return;
        }

        boolean result = databaseHelper.addBooking(
                name,
                mobile,
                guests,
                date,
                time,
                table,
                duration
        );

        if (result) {

            showMessage("Table booked successfully!");

            clearFields();
            loadBookings();

        } else {

            showMessage("This table is already booked for the selected time!");
        }
    }

    private void clearFields() {
        customerName.setText("");
        mobileNumber.setText("");
        guestCount.setText("");

        bookingDate.setText("");
        bookingTime.setText("");
        tableNumber.setText("");

        bookingDuration.setText("90");
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    private boolean isValidDate(String value) {

        SimpleDateFormat format =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        format.setLenient(false);

        try {
            Date date = format.parse(value);

            return date != null && format.format(date).equals(value);

        } catch (Exception e) {
            return false;
        }
    }

    private boolean isValidTime(String value) {

        SimpleDateFormat format =
                new SimpleDateFormat("HH:mm", Locale.US);

        format.setLenient(false);

        try {
            Date date = format.parse(value);

            return date != null && format.format(date).equals(value);

        } catch (Exception e) {
            return false;
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}