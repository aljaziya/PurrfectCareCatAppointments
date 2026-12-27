package com.purrfectcare.app;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;
import java.util.Locale;

public class BookingActivity extends Activity {
    private static final String[] CATS = {"Milo — British Shorthair", "Luna — Ragdoll", "Coco — Maine Coon", "Nala — Persian"};
    private static final String[] SERVICES = {"Bath & brush", "Gentle grooming", "Wellness check", "Nail trim"};
    private static final int[] PRICES = {25, 35, 20, 15};
    private static final String[] TIMES = {"10:00 AM", "11:30 AM", "1:00 PM", "2:30 PM", "4:00 PM"};
    private EditText owner, phone;
    private Spinner cat, service, time;
    private Button dateButton, saveButton;
    private TextView total;
    private DatabaseHelper db;
    private int appointmentId = -1, year, month, day;
    private String selectedDate = "";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_booking); db = new DatabaseHelper(this);
        owner = findViewById(R.id.owner); phone = findViewById(R.id.phone); cat = findViewById(R.id.catSpinner); service = findViewById(R.id.serviceSpinner); time = findViewById(R.id.timeSpinner); dateButton = findViewById(R.id.dateButton); saveButton = findViewById(R.id.saveButton); total = findViewById(R.id.totalPrice);
        setupSpinner(cat, CATS); setupSpinner(service, SERVICES); setupSpinner(time, TIMES);
        Calendar today = Calendar.getInstance(); today.add(Calendar.DAY_OF_YEAR, 1); year = today.get(Calendar.YEAR); month = today.get(Calendar.MONTH); day = today.get(Calendar.DAY_OF_MONTH); setDateText();
        owner.setText(getIntent().getStringExtra("owner"));
        service.setOnItemSelectedListener(new SimpleSelectionListener(() -> updatePrice()));
        dateButton.setOnClickListener(v -> chooseDate());
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.resetButton).setOnClickListener(v -> resetFields());
        appointmentId = getIntent().getIntExtra("appointment_id", -1);
        if (appointmentId >= 0) { ((TextView)findViewById(R.id.bookingTitle)).setText("Update appointment"); saveButton.setText("Save changes"); loadAppointment(); }
        else updatePrice();
        saveButton.setOnClickListener(v -> save());
    }
    private void setupSpinner(Spinner spinner, String[] values) { ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, values); adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); spinner.setAdapter(adapter); }
    private void updatePrice() { int position = service.getSelectedItemPosition(); if (position >= 0) total.setText("$" + PRICES[position]); }
    private void chooseDate() {
        Calendar min = Calendar.getInstance(); DatePickerDialog picker = new DatePickerDialog(this, (view, y, m, d) -> { year = y; month = m; day = d; setDateText(); }, year, month, day); picker.getDatePicker().setMinDate(min.getTimeInMillis()); picker.show();
    }
    private void setDateText() { selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day); dateButton.setText(String.format(Locale.US, "%02d/%02d/%04d", day, month + 1, year)); }
    private void loadAppointment() {
        try (android.database.Cursor c = db.appointments()) {
            while (c.moveToNext()) if (c.getInt(c.getColumnIndexOrThrow("id")) == appointmentId) {
                owner.setText(c.getString(c.getColumnIndexOrThrow("owner"))); phone.setText(c.getString(c.getColumnIndexOrThrow("phone")));
                String catName = c.getString(c.getColumnIndexOrThrow("cat")); for (int i=0;i<CATS.length;i++) if (CATS[i].startsWith(catName)) cat.setSelection(i);
                String serviceName = c.getString(c.getColumnIndexOrThrow("service")); for (int i=0;i<SERVICES.length;i++) if (SERVICES[i].equals(serviceName)) service.setSelection(i);
                String timeValue = c.getString(c.getColumnIndexOrThrow("time")); for (int i=0;i<TIMES.length;i++) if (TIMES[i].equals(timeValue)) time.setSelection(i);
                String dateValue = c.getString(c.getColumnIndexOrThrow("date")); try { year = Integer.parseInt(dateValue.substring(0,4)); month = Integer.parseInt(dateValue.substring(5,7))-1; day = Integer.parseInt(dateValue.substring(8,10)); } catch (Exception ignored) {} setDateText(); return;
            }
        }
    }
    private void resetFields() {
        owner.setText(""); phone.setText(""); cat.setSelection(0); service.setSelection(0); time.setSelection(0);
        Calendar next = Calendar.getInstance(); next.add(Calendar.DAY_OF_YEAR, 1); year=next.get(Calendar.YEAR); month=next.get(Calendar.MONTH); day=next.get(Calendar.DAY_OF_MONTH); setDateText(); updatePrice();
    }
    private void save() {
        String ownerValue = owner.getText().toString().trim(), phoneValue = phone.getText().toString().trim();
        if (ownerValue.isEmpty()) { owner.setError("Enter the owner name"); owner.requestFocus(); return; }
        if (phoneValue.length() < 7) { phone.setError("Enter a valid phone number"); phone.requestFocus(); return; }
        String catValue = CATS[cat.getSelectedItemPosition()].split(" — ")[0]; String serviceValue = SERVICES[service.getSelectedItemPosition()]; String timeValue = TIMES[time.getSelectedItemPosition()]; int price = PRICES[service.getSelectedItemPosition()];
        if (appointmentId >= 0) db.updateAppointment(appointmentId, ownerValue, phoneValue, catValue, serviceValue, selectedDate, timeValue, price);
        else db.insertAppointment(ownerValue, phoneValue, catValue, serviceValue, selectedDate, timeValue, price);
        Toast.makeText(this, appointmentId >= 0 ? "Appointment updated" : "Appointment booked", Toast.LENGTH_SHORT).show(); finish();
    }
    private static class SimpleSelectionListener implements android.widget.AdapterView.OnItemSelectedListener {
        private final Runnable action; SimpleSelectionListener(Runnable action) { this.action = action; }
        @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) { action.run(); }
        @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
    }
}
