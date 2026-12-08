package com.example.myprojectb;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class GiftDetailsActivity extends AppCompatActivity {

    private EditText etCity, etBudget, etForWho;
    private Button btnFindGift;
    private String userName = "";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gift_details);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etCity = findViewById(R.id.etCity);
        etBudget = findViewById(R.id.etBudget);
        etForWho = findViewById(R.id.etForWho);
        btnFindGift = findViewById(R.id.btnFindGift);

        btnFindGift.setEnabled(false);

        loadUserName();

        btnFindGift.setOnClickListener(v -> findGifts());
    }

    private void loadUserName() {

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "יש להתחבר מחדש לחשבון", Toast.LENGTH_LONG).show();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        userName = document.getString("firstName");

                        if (userName != null && !userName.trim().isEmpty()) {
                            userName = userName.trim();
                            btnFindGift.setEnabled(true);
                        } else {
                            Toast.makeText(this, "לא נמצא שם בחשבון", Toast.LENGTH_LONG).show();
                        }

                    } else {
                        Toast.makeText(this, "לא נמצאו פרטי משתמש", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "שגיאה בטעינת פרטי המשתמש", Toast.LENGTH_LONG).show());
    }

    private void findGifts() {

        String city = etCity.getText().toString().trim();
        String budgetText = etBudget.getText().toString().trim();
        String forWho = etForWho.getText().toString().trim();

        if (city.isEmpty() || budgetText.isEmpty() || forWho.isEmpty()) {
            Toast.makeText(this, "צריך למלא את כל הפרטים", Toast.LENGTH_SHORT).show();
            return;
        }

        int budget;

        // נועד כדי למנוע שגיאה כאשר ממירים טקסט למספר
        try {
            budget = Integer.parseInt(budgetText);

            if (budget <= 0) {
                Toast.makeText(this, "התקציב חייב להיות גדול מאפס", Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "נא להזין תקציב תקין", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(GiftDetailsActivity.this, GiftResultsActivity.class);

        intent.putExtra("name", userName);
        intent.putExtra("city", city);
        intent.putExtra("budget", budget);
        intent.putExtra("forWho", forWho);

        startActivity(intent);
    }
}
