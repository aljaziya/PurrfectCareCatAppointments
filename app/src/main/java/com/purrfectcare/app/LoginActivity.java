package com.purrfectcare.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends Activity {
    private EditText email, password;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_login);
        email = findViewById(R.id.email); password = findViewById(R.id.password);
        findViewById(R.id.loginButton).setOnClickListener(v -> login());
        findViewById(R.id.registerLink).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }
    private void login() {
        String e = email.getText().toString().trim(), p = password.getText().toString();
        email.setError(null); password.setError(null);
        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) { email.setError("Enter a valid email address"); email.requestFocus(); return; }
        if (p.length() < 6) { password.setError("Use at least 6 characters"); password.requestFocus(); return; }
        String name = new DatabaseHelper(this).login(e, p);
        if (name == null) { Toast.makeText(this, "Email or password not recognized. Please register first.", Toast.LENGTH_LONG).show(); return; }
        Intent i = new Intent(this, HomeActivity.class); i.putExtra("owner", name); startActivity(i); finish();
    }
}
