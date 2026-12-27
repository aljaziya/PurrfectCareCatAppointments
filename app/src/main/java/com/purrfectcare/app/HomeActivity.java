package com.purrfectcare.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class HomeActivity extends Activity {
    private String owner;
    private DatabaseHelper db;
    private ScrollView homePanel, bookingsPanel, profilePanel;
    private LinearLayout bookingList;
    private TextView navHome, navBookings, navProfile;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_home);
        owner = getIntent().getStringExtra("owner"); if (owner == null || owner.isEmpty()) owner = "Cat lover";
        db = new DatabaseHelper(this);
        homePanel = findViewById(R.id.homePanel); bookingsPanel = findViewById(R.id.bookingsPanel); profilePanel = findViewById(R.id.profilePanel); bookingList = findViewById(R.id.bookingList);
        navHome = findViewById(R.id.navHome); navBookings = findViewById(R.id.navBookings); navProfile = findViewById(R.id.navProfile);
        ((TextView)findViewById(R.id.greeting)).setText("Hello, " + owner.split(" ")[0] + "!");
        ((TextView)findViewById(R.id.profileName)).setText(owner);
        ((TextView)findViewById(R.id.profileInitial)).setText(owner.substring(0, 1).toUpperCase());
        findViewById(R.id.bookFromHome).setOnClickListener(v -> openBooking(-1));
        navHome.setOnClickListener(v -> showPanel(0)); navBookings.setOnClickListener(v -> showPanel(1)); navProfile.setOnClickListener(v -> showPanel(2));
        findViewById(R.id.logoutButton).setOnClickListener(v -> { startActivity(new Intent(this, LoginActivity.class)); finish(); });
        showPanel(0);
    }
    @Override protected void onResume() { super.onResume(); if (db != null) refreshBookings(); }
    private void showPanel(int panel) {
        homePanel.setVisibility(panel == 0 ? View.VISIBLE : View.GONE);
        bookingsPanel.setVisibility(panel == 1 ? View.VISIBLE : View.GONE);
        profilePanel.setVisibility(panel == 2 ? View.VISIBLE : View.GONE);
        navHome.setTextColor(getColor(panel == 0 ? R.color.plum : R.color.muted));
        navBookings.setTextColor(getColor(panel == 1 ? R.color.plum : R.color.muted));
        navProfile.setTextColor(getColor(panel == 2 ? R.color.plum : R.color.muted));
        if (panel == 1) refreshBookings();
    }
    private void openBooking(int id) {
        Intent intent = new Intent(this, BookingActivity.class); intent.putExtra("owner", owner); if (id >= 0) intent.putExtra("appointment_id", id); startActivity(intent);
    }
    private void refreshBookings() {
        if (bookingList == null) return;
        bookingList.removeAllViews(); int count = 0;
        try (Cursor c = db.appointments()) {
            while (c.moveToNext()) {
                count++; int id = c.getInt(c.getColumnIndexOrThrow("id"));
                View row = LayoutInflater.from(this).inflate(R.layout.booking_item, bookingList, false);
                ((TextView)row.findViewById(R.id.catName)).setText(c.getString(c.getColumnIndexOrThrow("cat")));
                ((TextView)row.findViewById(R.id.serviceName)).setText(c.getString(c.getColumnIndexOrThrow("service")));
                ((TextView)row.findViewById(R.id.price)).setText("$" + c.getInt(c.getColumnIndexOrThrow("price")));
                ((TextView)row.findViewById(R.id.appointmentDate)).setText(c.getString(c.getColumnIndexOrThrow("date")) + "  ·  " + c.getString(c.getColumnIndexOrThrow("time")));
                ((TextView)row.findViewById(R.id.ownerPhone)).setText(c.getString(c.getColumnIndexOrThrow("owner")) + "  ·  " + c.getString(c.getColumnIndexOrThrow("phone")));
                row.findViewById(R.id.editButton).setOnClickListener(v -> openBooking(id));
                row.findViewById(R.id.deleteButton).setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Cancel appointment?").setMessage("This booking will be removed from this device.").setNegativeButton("Keep", null).setPositiveButton("Cancel booking", (d, w) -> { db.deleteAppointment(id); Toast.makeText(this, "Appointment cancelled", Toast.LENGTH_SHORT).show(); refreshBookings(); }).show());
                bookingList.addView(row);
            }
        }
        if (count == 0) {
            TextView empty = new TextView(this); empty.setText("🐾\n\nNo appointments yet\nBook a little pampering for your cat."); empty.setTextColor(getColor(R.color.muted)); empty.setTextSize(16); empty.setGravity(android.view.Gravity.CENTER); empty.setPadding(24, 38, 24, 38); empty.setBackgroundResource(R.drawable.card_lavender); bookingList.addView(empty);
        }
        ((TextView)findViewById(R.id.bookingCount)).setText("Appointments · " + count + " saved booking" + (count == 1 ? "" : "s"));
    }
}
