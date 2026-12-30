package com.androidstudio.habitbloom;

// ייבוא מחלקות נדרשות של אנדרואיד ופיירבייס
import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeActivity extends AppCompatActivity {

    // משתנים לשמירת רכיבי ה-UI והשירותים של פיירבייס
    private LinearLayout sideMenu; // משתנה לתפריט הצדי (המלבן)
    private FirebaseAuth mAuth;   // אובייקט האימות של פיירבייס
    private FirebaseFirestore db;  // אובייקט מסד הנתונים פיירסטור
    private String userId;        // מזהה המשתמש המחובר

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(newBase);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. טעינת עיצוב המסך מתוך קובץ ה-XML (חובה כצעד ראשון ב-onCreate)
        setContentView(R.layout.activity_home);

        // 2. מציאת רכיבי ה-UI מתוך ה-XML לפי המזהים (ID) שלהם
        sideMenu = findViewById(R.id.sideMenu);                       // מציאת מלבן התפריט
        TextView userProfileCircle = findViewById(R.id.userProfileCircle); // מציאת עיגול הפרופיל
        TextView btnSettings = findViewById(R.id.btnSettings);           // מציאת כפתור הגדרות בתוך התפריט
        TextView btnLogout = findViewById(R.id.btnLogout);               // מציאת כפתור התנתקות בתוך התפריט

        // 3. הגדרת מאזין בלחיצה על עיגול הפרופיל לפתיחת/סגירת התפריט הצדי
        if (userProfileCircle != null && sideMenu != null) {
            userProfileCircle.setOnClickListener(v -> {
                // אם התפריט מוסתר כרגע - נציג אותו, ולהפך
                if (sideMenu.getVisibility() == View.GONE) {
                    sideMenu.setVisibility(View.VISIBLE); // הצגת התפריט
                } else {
                    sideMenu.setVisibility(View.GONE);    // הסתרת התפריט
                }
            });
        }

        // 4. הגדרת פעולה בלחיצה על כפתור "הגדרות" בתוך התפריט
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> {
                if (sideMenu != null) sideMenu.setVisibility(View.GONE); // סגירת התפריט בלחיצה
                Toast.makeText(HomeActivity.this, "פתיחת הגדרות", Toast.LENGTH_SHORT).show();
            });
        }

        // 5. הגדרת פעולה בלחיצה על כפתור "התנתקות" בתוך התפריט
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                if (sideMenu != null) sideMenu.setVisibility(View.GONE); // סגירת התפריט
                mAuth.signOut();                                         // ביצוע התנתקות בפיירבייס
                navigateToLogin();                                       // חזרה למסך הראשי/התחברות
            });
        }

        // 6. אתחול פיירבייס ובדיקה אם יש משתמש מחובר
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // אם אין משתמש מחובר - מעבירים אותו למסך הכניסה
        if (mAuth.getCurrentUser() == null) {
            navigateToLogin();
            return;
        }
        userId = mAuth.getCurrentUser().getUid(); // שמירת מזהה המשתמש

        // 7. טעינת שם המשתמש מפיירסטור והצגת האות הראשונה שלו בתוך עיגול הפרופיל
        if (userProfileCircle != null && userId != null) {
            db.collection("users").document(userId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            if (name != null && !name.trim().isEmpty()) {
                                // חילוץ האות הראשונה של השם והפיכתה לאות גדולה
                                String firstLetter = name.trim().substring(0, 1).toUpperCase();
                                userProfileCircle.setText(firstLetter);
                            }
                        }
                    });
        }

        // 8. אתחול ערוץ התראות ובקשת הרשאות התראה
        createNotificationChannel();
        requestNotificationPermission();

        // 9. טיפול בלחיצה על כפתור "חזור" של המכשיר - אם התפריט פתוח, נסגור אותו בראש ובראשונה
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (sideMenu != null && sideMenu.getVisibility() == View.VISIBLE) {
                    sideMenu.setVisibility(View.GONE); // סגירת התפריט במקום יציאה מהמסך
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed(); // יציאה מהמסך במידה והתפריט סגור
                }
            }
        });
    }

    // דיאלוג אישור מחיקת חשבון
    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_account)
                .setMessage(R.string.are_you_sure)
                .setPositiveButton(R.string.delete, (d, w) -> deleteAccount())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    // פונקציה למחיקת חשבון
    private void deleteAccount() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            navigateToLogin();
            return;
        }
        executeAccountDeletion(user);
    }

    // ביצוע מחיקת המשתמש והנתונים שלו מ-Firestore ו-Auth
    private void executeAccountDeletion(FirebaseUser user) {
        String uId = user.getUid();

        if (db != null && uId != null) {
            db.collection("users").document(uId).collection("habits").get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            doc.getReference().delete();
                        }
                        db.collection("users").document(uId).delete();
                    });
        }

        user.delete().addOnCompleteListener(task -> {
            mAuth.signOut();
            Toast.makeText(this, "החשבון נמחק בהצלחה", Toast.LENGTH_SHORT).show();
            navigateToLogin();
        });
    }

    // מעבר למסך הכניסה וסגירת המסך הנוכחי
    private void navigateToLogin() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    // בקשת הרשאת התראות באנדרואיד 13 ומעלה
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    // יצירת ערוץ התראות (Notification Channel) באנדרואיד 8 ומעלה
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelId = "habit_reminders";
            CharSequence name = "Habit Reminders";
            String description = "Notifications for habit reminders";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;

            NotificationChannel channel = new NotificationChannel(channelId, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
