
package com.example.myprojectb;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etPhone;
    private Button btnRegister, btnLogin;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        // אם המשתמש כבר מחובר, עוברים למסך הראשי
        if (mAuth.getCurrentUser() != null) {
            openMain();
            return;
        }

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        btnRegister = findViewById(R.id.btnRegister);
        btnLogin = findViewById(R.id.btnLogin);

        btnRegister.setOnClickListener(v -> register());

        btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
        });
    }

    private void register() {

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this,
                    "יש למלא את כל הפרטים",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.length() < 2) {
            etName.setError("יש להזין שם תקין");
            return;
        }

        phone = normalizePhone(phone);

        if (phone == null) {
            etPhone.setError("מספר טלפון לא תקין");
            return;
        }

        sendCode(phone, name);
    }

    private String normalizePhone(String phone) {

        phone = phone.replaceAll("[\\s-]", "");

        if (phone.startsWith("0")) {
            phone = "+972" + phone.substring(1);
        }

        if (phone.matches("\\+972[0-9]{9}")) {
            return phone;
        }

        return null;
    }

    private void sendCode(String phone, String name) {

        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(mAuth)
                        .setPhoneNumber(phone)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(this)
                        .setCallbacks(
                                new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                                    @Override
                                    public void onCodeSent(
                                            @NonNull String verificationId,
                                            @NonNull PhoneAuthProvider.ForceResendingToken token) {

                                        Intent intent = new Intent(
                                                RegisterActivity.this,
                                                VerificationActivity.class);

                                        intent.putExtra("verificationId", verificationId);
                                        intent.putExtra("phone", phone);
                                        intent.putExtra("name", name);
                                        intent.putExtra("mode", "register");

                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onVerificationCompleted(
                                            @NonNull com.google.firebase.auth.PhoneAuthCredential credential) {
                                        // אפשרות לאימות אוטומטי על ידי Firebase
                                    }

                                    @Override
                                    public void onVerificationFailed(
                                            @NonNull FirebaseException e) {

                                        Toast.makeText(RegisterActivity.this,
                                                "שליחת הקוד נכשלה: " + e.getMessage(),
                                                Toast.LENGTH_LONG).show();
                                    }
                                })
                        .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}