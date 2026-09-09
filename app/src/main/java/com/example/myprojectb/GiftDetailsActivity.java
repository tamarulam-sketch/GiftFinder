package com.example.myprojectb;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class GiftDetailsActivity extends AppCompatActivity {


    EditText etName;
    EditText etCity;
    EditText etBudget;
    EditText etForWho;
    Button btnFindGift;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gift_details);

        etName = findViewById(R.id.etName);
        etCity = findViewById(R.id.etCity);
        etBudget = findViewById(R.id.etBudget);
        etForWho = findViewById(R.id.etForWho);

        btnFindGift = findViewById(R.id.btnFindGift);

        btnFindGift.setOnClickListener(v -> {

            String name = etName.getText().toString();
            String city = etCity.getText().toString();
            String budget = etBudget.getText().toString();
            String forWho = etForWho.getText().toString();

            Intent intent = new Intent(GiftDetailsActivity.this,
                    GiftResultsActivity.class);

            intent.putExtra("name", name);
            intent.putExtra("city", city);
            intent.putExtra("budget", budget);
            intent.putExtra("forWho", forWho);

            startActivity(intent);
        });
    }
}