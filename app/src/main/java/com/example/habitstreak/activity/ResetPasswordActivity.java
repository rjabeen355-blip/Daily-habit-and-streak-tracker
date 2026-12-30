package com.example.habitstreak.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.habitstreak.R;
import com.example.habitstreak.data.HabitDbHelper;

public class ResetPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        String email = getIntent().getStringExtra("email");
        HabitDbHelper dbHelper = new HabitDbHelper(this);
        EditText etNew = findViewById(R.id.etNewPassword);
        EditText etConfirm = findViewById(R.id.etConfirmNewPassword);

        findViewById(R.id.btnResetPassword).setOnClickListener(v -> {
            String pass = etNew.getText().toString();
            String confirm = etConfirm.getText().toString();
            if (pass.length() < 6) { etNew.setError("Min 6 characters"); return; }
            if (!pass.equals(confirm)) { etConfirm.setError("Passwords do not match"); return; }

            if (email != null && dbHelper.updatePassword(email, pass)) {
                Toast.makeText(this, "Password updated! Login now.", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update password.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}