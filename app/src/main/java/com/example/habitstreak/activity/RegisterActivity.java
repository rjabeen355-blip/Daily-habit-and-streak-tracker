package com.example.habitstreak.activity;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.habitstreak.R;
import com.example.habitstreak.data.HabitDbHelper;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        HabitDbHelper dbHelper = new HabitDbHelper(this);
        EditText etName = findViewById(R.id.etRegName);
        EditText etEmail = findViewById(R.id.etRegEmail);
        EditText etPass = findViewById(R.id.etRegPassword);
        EditText etConfirm = findViewById(R.id.etRegConfirmPassword);

        findViewById(R.id.btnRegisterSubmit).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString();
            String confirm = etConfirm.getText().toString();

            if (name.isEmpty()) { etName.setError("Name required"); return; }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.setError("Valid email required"); return; }
            if (pass.length() < 6) { etPass.setError("Min 6 characters"); return; }
            if (!pass.equals(confirm)) { etConfirm.setError("Passwords do not match"); return; }

            if (dbHelper.registerUser(name, email, pass)) {
                Toast.makeText(this, "Registered! Please login.", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Email already exists.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}