package com.example.myprojectb;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etUsername, etPassword;
    private Button btnRegister, btnLogin;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);

        btnRegister = findViewById(R.id.btnRegister);
        btnLogin = findViewById(R.id.btnLogin);

        btnRegister.setOnClickListener(v -> register());

        btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
        });
    }

    private void register() {

        String name = etName.getText().toString().trim();

        String username = etUsername.getText().toString()
                .trim().toLowerCase();

        String password = etPassword.getText().toString().trim();

        if (name.isEmpty() || username.isEmpty()
                || password.isEmpty()) {

            Toast.makeText(this,
                    "יש למלא את כל הפרטים",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.length() < 2) {
            etName.setError("יש להזין שם תקין");
            return;
        }

        if (!username.matches("[a-z0-9._-]{3,20}")) {
            etUsername.setError(
                    "שם משתמש חייב להכיל 3-20 תווים באנגלית או מספרים");
            return;
        }

        if (password.length() < 6) {
            etPassword.setError(
                    "הסיסמה חייבת להכיל לפחות 6 תווים");
            return;
        }

        String internalEmail = username + "@giftly-user.app";
        Toast.makeText(this,
                "ניסיון הרשמה: " + internalEmail, Toast.LENGTH_LONG).show();

        mAuth.createUserWithEmailAndPassword(
                        internalEmail, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        saveUser(name, username);

                    } else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "שגיאה לא ידועה";

                        if (error.contains("email-already-in-use")) {
                            error = "שם המשתמש כבר תפוס";
                        }

                        Toast.makeText(this,
                                "ההרשמה נכשלה: " + error,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUser(String name, String username) {

        String uid = mAuth.getCurrentUser().getUid();

        Map<String, Object> user = new HashMap<>();

        user.put("firstName", name);
        user.put("username", username);

        db.collection("users")
                .document(uid)
                .set(user)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(this,
                            "נרשמת בהצלחה!",
                            Toast.LENGTH_SHORT).show();

                    openMain();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "שמירת המשתמש נכשלה: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void openMain() {

        Intent intent = new Intent(
                RegisterActivity.this,
                MainActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
