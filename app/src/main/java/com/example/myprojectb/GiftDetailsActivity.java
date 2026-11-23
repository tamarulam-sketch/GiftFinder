package com.example.myprojectb;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class GiftDetailsActivity extends AppCompatActivity {

    private EditText etName, etCity, etBudget, etForWho;
    private Button btnFindGift;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gift_details);

        etName = findViewById(R.id.etName);
        etCity = findViewById(R.id.etCity);
        etBudget = findViewById(R.id.etBudget);
        etForWho = findViewById(R.id.etForWho);
        btnFindGift = findViewById(R.id.btnFindGift);

        btnFindGift.setOnClickListener(v -> findGifts());
    }

    private void findGifts() {
        String name = etName.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String budgetText = etBudget.getText().toString().trim();
        String forWho = etForWho.getText().toString().trim();

        if (name.isEmpty() || city.isEmpty() || budgetText.isEmpty() || forWho.isEmpty()) {
            Toast.makeText(this, "צריך למלא את כל הפרטים", Toast.LENGTH_SHORT).show();
            return;
        }

        int budget;

        //נועד כדי למנוע שגיאה כאשר ממירים טקסט למספר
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

        intent.putExtra("name", name);
        intent.putExtra("city", city);
        intent.putExtra("budget", budget);
        intent.putExtra("forWho", forWho);

        startActivity(intent);
    }
}