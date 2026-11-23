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

public class LoginActivity extends AppCompatActivity {

    private EditText etPhone;
    private Button btnLogin;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        etPhone = findViewById(R.id.etLoginPhone);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> login());
    }

    private void login() {

        String phone = etPhone.getText().toString().trim();
        phone = phone.replaceAll("[\\s-]", "");

        if (phone.startsWith("0")) {
            phone = "+972" + phone.substring(1);
        }

        if (!phone.matches("\\+972[0-9]{9}")) {
            etPhone.setError("מספר טלפון לא תקין");
            return;
        }

        sendCode(phone);
    }

    private void sendCode(String phone) {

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
                                                LoginActivity.this,
                                                VerificationActivity.class);

                                        intent.putExtra("verificationId", verificationId);
                                        intent.putExtra("phone", phone);
                                        intent.putExtra("mode", "login");

                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onVerificationCompleted(
                                            @NonNull com.google.firebase.auth.PhoneAuthCredential credential) {
                                    }

                                    @Override
                                    public void onVerificationFailed(
                                            @NonNull FirebaseException e) {

                                        Toast.makeText(LoginActivity.this,
                                                "לא ניתן לשלוח קוד: " + e.getMessage(),
                                                Toast.LENGTH_LONG).show();
                                    }
                                })
                        .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }
}