package com.example.habitstreak.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.habitstreak.R;
import com.example.habitstreak.data.HabitDbHelper;

public class ForgotPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        HabitDbHelper dbHelper = new HabitDbHelper(this);
        EditText etEmail = findViewById(R.id.etForgotEmail);

        findViewById(R.id.btnSendRecovery).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email");
                return;
            }
            if (!dbHelper.userExists(email)) {
                Toast.makeText(this, "No account found with this email", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Simulated recovery code verified!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, ResetPasswordActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
            finish();
        });
    }
}