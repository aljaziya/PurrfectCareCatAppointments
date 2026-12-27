package com.purrfectcare.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

public class RegisterActivity extends Activity {
    private EditText name, email, password;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_register);
        name = findViewById(R.id.name); email = findViewById(R.id.email); password = findViewById(R.id.password);
        findViewById(R.id.createButton).setOnClickListener(v -> createAccount());
        findViewById(R.id.backToLogin).setOnClickListener(v -> finish());
    }
    private void createAccount() {
        String n = name.getText().toString().trim(), e = email.getText().toString().trim(), p = password.getText().toString();
        if (n.isEmpty()) { name.setError("Enter your name"); name.requestFocus(); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) { email.setError("Enter a valid email address"); email.requestFocus(); return; }
        if (p.length() < 6) { password.setError("Use at least 6 characters"); password.requestFocus(); return; }
        if (!new DatabaseHelper(this).register(n, e, p)) { email.setError("This email is already registered"); email.requestFocus(); return; }
        Toast.makeText(this, "Account created. Welcome!", Toast.LENGTH_SHORT).show();
        Intent i = new Intent(this, HomeActivity.class); i.putExtra("owner", n); i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); startActivity(i); finish();
    }
}
