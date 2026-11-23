package com.example.myprojectb;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class VerificationActivity extends AppCompatActivity {

    private EditText etCode;
    private Button btnVerify;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private String verificationId;
    private String phone;
    private String name;
    private String mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        etCode = findViewById(R.id.etCode);
        btnVerify = findViewById(R.id.btnVerify);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        verificationId = getIntent().getStringExtra("verificationId");
        phone = getIntent().getStringExtra("phone");
        name = getIntent().getStringExtra("name");
        mode = getIntent().getStringExtra("mode");

        btnVerify.setOnClickListener(v -> verifyCode());
    }

    private void verifyCode() {

        String code = etCode.getText().toString().trim();

        if (code.isEmpty() || code.length() != 6) {
            etCode.setError("יש להזין קוד בן 6 ספרות");
            return;
        }

        PhoneAuthCredential credential =
                PhoneAuthProvider.getCredential(verificationId, code);

        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {
                        saveOrCheckUser();
                    } else {
                        Toast.makeText(this,
                                "קוד שגוי או שפג תוקפו",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveOrCheckUser() {

        String uid = mAuth.getCurrentUser().getUid();

        if ("register".equals(mode)) {

            Map<String, Object> user = new HashMap<>();
            user.put("firstName", name);
            user.put("phoneNumber", phone);

            db.collection("users")
                    .document(uid)
                    .set(user)
                    .addOnSuccessListener(unused -> openMain())
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "שמירת המשתמש נכשלה",
                                    Toast.LENGTH_LONG).show());

        } else {

            db.collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener(document -> {

                        if (document.exists()) {
                            openMain();
                        } else {
                            mAuth.signOut();

                            Toast.makeText(this,
                                    "לא נמצא משתמש רשום במספר הזה",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        }
    }

    private void openMain() {

        Intent intent = new Intent(
                VerificationActivity.this,
                MainActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}