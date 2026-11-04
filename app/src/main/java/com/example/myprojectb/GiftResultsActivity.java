package com.example.myprojectb;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * מסך תוצאות החיפוש. מציג הצעות מתנה בהתאם לפרטים שהתקבלו.
 */
public class GiftResultsActivity extends AppCompatActivity {

    private TextView tvTitle;
    private ListView lvGifts;
    private Button btnFavorites;
    private ArrayList<OnlineGift> gifts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gift_results);

        tvTitle = findViewById(R.id.tvTitle);
        lvGifts = findViewById(R.id.lvGifts);
        btnFavorites = findViewById(R.id.btnFavorites);

        String name = getIntent().getStringExtra("name");
        String city = getIntent().getStringExtra("city");
        int budget = getIntent().getIntExtra("budget", 0);
        String forWho = getIntent().getStringExtra("forWho");

        tvTitle.setText("היי " + name + "! הנה רעיונות למתנות 🎁");

        GiftSearchCriteria criteria = new GiftSearchCriteria(name, city, budget, forWho);

        GiftSearchManager searchManager = new GiftSearchManager();

        gifts = searchManager.searchGifts(criteria);

        GiftAdapter adapter = new GiftAdapter(this, gifts, false);
        lvGifts.setAdapter(adapter);

        btnFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(GiftResultsActivity.this, FavoritesActivity.class);
            startActivity(intent);
        });
    }
}