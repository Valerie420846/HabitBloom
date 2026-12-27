package com.androidstudio.habitbloom;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LogInActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button logInButton;
    private ImageView backButton;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.log_in);

        mAuth = FirebaseAuth.getInstance();

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        logInButton = findViewById(R.id.logInButton);
        backButton = findViewById(R.id.backButton1);

        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        if (logInButton != null) {
            logInButton.setOnClickListener(v -> loginUser());
        }
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, R.string.please_enter_email, Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.please_enter_password, Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LogInActivity.this, R.string.login_successful, Toast.LENGTH_SHORT).show();
                        fetchAndSaveUserNameAndNavigate();
                    } else {
                        String errMsg = task.getException() != null ? task.getException().getMessage() : "";
                        Toast.makeText(LogInActivity.this, getString(R.string.login_failed, errMsg), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void fetchAndSaveUserNameAndNavigate() {
        if (mAuth.getCurrentUser() != null) {
            String uId = mAuth.getCurrentUser().getUid();

            // שליפת שם המשתמש מ-Firestore
            FirebaseFirestore.getInstance().collection("users").document(uId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists() && documentSnapshot.contains("name")) {
                            String userName = documentSnapshot.getString("name");

                            // שמירת השם במכשיר
                            getSharedPreferences("Settings", MODE_PRIVATE).edit()
                                    .putString("user_name", userName)
                                    .apply();
                        }
                        navigateToHome();
                    })
                    .addOnFailureListener(e -> navigateToHome());
        } else {
            navigateToHome();
        }
    }

    private void navigateToHome() {
        Intent intent = new Intent(LogInActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}