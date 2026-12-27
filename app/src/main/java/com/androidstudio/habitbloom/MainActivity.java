package com.androidstudio.habitbloom;

// ייבוא מחלקות נדרשות של אנדרואיד
import android.content.Context; // מספק מידע על סביבת האפליקציה
import android.content.Intent; // משמש למעבר בין מסכים באפליקציה
import android.graphics.Paint; // משמש להוספת עיצובים לטקסט (כמו קו תחתון)
import android.os.Bundle; // משמש להעברת נתונים בעת יצירת המסך
import android.view.View; // מחלקת הבסיס לכל רכיבי ה-UI (כפתורים, טקסטים וכו')
import android.widget.Button; // רכיב כפתור
import android.widget.TextView; // רכיב להצגת טקסט
import androidx.appcompat.app.AppCompatActivity; // מחלקת הבסיס למסכים באנדרואיד

// ייבוא מחלקות של Firebase לאימות משתמשים
import com.google.firebase.auth.FirebaseAuth; // מחלקת האימות של פיירבייס
import com.google.firebase.auth.FirebaseUser; // מייצגת משתמש מחובר בפיירבייס

public class MainActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(newBase);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // קריאה למתודת האב ליצירת המסך
        super.onCreate(savedInstanceState);

        // בדיקה אם המשתמש כבר מחובר מראש למערכת
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            // אם המשתמש מחובר - עבור ישירות לדף הבית (HomeActivity)
            startActivity(new Intent(MainActivity.this, HomeActivity.class));
            // סגור את המסך הנוכחי כדי שהמשתמש לא יוכל לחזור אליו בלחיצה על כפתור חזור
            finish();
            return;
        }

        // טעינת עיצוב ה-XML של המסך הראשי (activity_main.xml)
        setContentView(R.layout.activity_main);

        // מציאת כפתור "מתחילים לצמוח" מתוך ה-XML לפי המזהה שלו (startButton)
        Button startButton = findViewById(R.id.startButton);
        if (startButton != null) { // בדיקה שהכפתור אכן קיים במסך
            // הגדרת מאזין ללחיצה על הכפתור "מתחילים לצמוח"
            startButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { // מתודה שתופעל בעת לחיצה על הכפתור
                    // יצירת כוונה למעבר למסך ההרשמה/התחברות (SecondActivity)
                    Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
                    // הפעלת המעבר למסך השני
                    startActivity(intent);
                }
            });
        }

        // מציאת הטקסט-כפתור "כניסה" מתוך ה-XML לפי המזהה שלו (logInButton)
        TextView logInButton = findViewById(R.id.logInButton);
        if (logInButton != null) { // בדיקה שהרכיב אכן קיים במסך
            // הוספת קו תחתון לטקסט "כניסה" ליצירת מראה של קישור
            logInButton.setPaintFlags(logInButton.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

            // הגדרת מאזין ללחיצה על הטקסט "כניסה"
            logInButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { // מתודה שתופעל בעת לחיצה על "כניסה"
                    // יצירת כוונה למעבר למסך ההרשמה/התחברות (SecondActivity)
                    Intent logIn = new Intent(MainActivity.this, SignUpActivity.class);
                    // הפעלת המעבר למסך השני
                    startActivity(logIn);
                }
            });
        }
    }
}
