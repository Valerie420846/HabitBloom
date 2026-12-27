package com.androidstudio.habitbloom;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    private EditText nameInput, emailInput, passwordInput;
    private Button registerButton;
    private ImageView backButton;
    private FirebaseAuth mAuth;
    private int selectedRegisterBg = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sign_up);

        mAuth = FirebaseAuth.getInstance();

        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        registerButton = findViewById(R.id.registerButton);
        backButton = findViewById(R.id.backButton1);

        if (registerButton != null) registerButton.setText(R.string.register);

        if (registerButton != null) {
            registerButton.setOnClickListener(v -> registerUser());
        }

        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }
    }

    private void registerUser() {
        String name = nameInput != null ? nameInput.getText().toString().trim() : "";
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "נא להזין שם", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, R.string.please_enter_email, Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.please_enter_password, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, R.string.password_length_error, Toast.LENGTH_SHORT).show();
            return;
        }

        performRegistration(name, email, password, 3);
    }

    private void performRegistration(String name, String email, String password, int chosenBg) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(SignUpActivity.this, R.string.registration_successful, Toast.LENGTH_SHORT).show();
                        if (mAuth.getCurrentUser() != null) {
                            String uId = mAuth.getCurrentUser().getUid();
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("name", name); // שמירת השם ב-Firebase Firestore
                            userData.put("mainBackground", chosenBg);

                            FirebaseFirestore.getInstance()
                                    .collection("users").document(uId)
                                    .set(userData, SetOptions.merge());

                            // שמירת השם במכשיר
                            getSharedPreferences("Settings", MODE_PRIVATE).edit()
                                    .putString("user_name", name)
                                    .putInt("main_screen_background", chosenBg)
                                    .apply();
                        }
                        navigateToHome();
                    } else {
                        String errMsg = task.getException() != null ? task.getException().getMessage() : "";
                        Toast.makeText(SignUpActivity.this, getString(R.string.registration_failed, errMsg), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void navigateToHome() {
        Intent intent = new Intent(SignUpActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}