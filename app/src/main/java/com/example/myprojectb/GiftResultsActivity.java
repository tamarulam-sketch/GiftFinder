package com.example.myprojectb;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

/**
 * מסך תוצאות החיפוש.
 * מקבל הצעות מ-Gemini ומציג אותן למשתמשת.
 */
public class GiftResultsActivity extends AppCompatActivity {

    private TextView tvTitle;
    private TextView tvStatus;

    private ListView lvGifts;
    private Button btnFavorites;
    private Button btnBack;
    private ProgressBar progressBar;

    private ArrayList<OnlineGift> gifts;
    private GiftAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_gift_results);

        // קישור לרכיבים ב-XML
        tvTitle = findViewById(R.id.tvTitle);
        tvStatus = findViewById(R.id.tvStatus);

        lvGifts = findViewById(R.id.lvGifts);
        btnFavorites = findViewById(R.id.btnFavorites);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);

        // קבלת פרטי החיפוש מהמסך הקודם
        String name = getIntent().getStringExtra("name");
        String city = getIntent().getStringExtra("city");

        int budget = getIntent().getIntExtra("budget", 0);

        String forWho = getIntent().getStringExtra("forWho");

        if (name == null) name = "";
        if (city == null) city = "";
        if (forWho == null) forWho = "";

        tvTitle.setText("היי " + name + "! מחפשים לך מתנות 🎁");

        // יצירת אובייקט שמרכז את פרטי החיפוש
        GiftSearchCriteria criteria = new GiftSearchCriteria(
                        name, city, budget, forWho );

        // יצירת רשימת מתנות ריקה
        gifts = new ArrayList<>();

        // חיבור הרשימה ל-Adapter
        adapter = new GiftAdapter(
                this, gifts, false);

        lvGifts.setAdapter(adapter);

        // כפתור מעבר למועדפים
        btnFavorites.setOnClickListener(v -> {

            Intent intent = new Intent(
                    GiftResultsActivity.this, FavoritesActivity.class);

            startActivity(intent);
        });

        //כפתור חזור
        btnBack.setOnClickListener(v -> {

            Intent intent = new Intent (
                    GiftResultsActivity.this, GiftDetailsActivity.class);
            startActivity(intent);
        });

        // התחלת חיפוש באמצעות Gemini
        searchWithGemini(criteria);
    }

    /**
     * שליחת פרטי החיפוש ל-Gemini.
     */
    private void searchWithGemini(
            GiftSearchCriteria criteria) {

        showLoading(
                true, "Gemini מחפש לך רעיונות למתנות...");

        GiftSearchManager searchManager = new GiftSearchManager();

        searchManager.searchGifts(criteria,
                new GiftSearchManager.GiftSearchCallback() {

                    @Override
                    public void onSuccess(
                            ArrayList<OnlineGift> results) {

                        runOnUiThread(() -> {

                            showLoading(false, "");

                            gifts.clear();
                            gifts.addAll(results);

                            adapter.notifyDataSetChanged();

                            tvTitle.setText(
                                    "מצאנו לך " +
                                            gifts.size() +
                                            " רעיונות למתנות 🎁"
                            );
                        });
                    }

                    @Override
                    public void onError(String message) {

                        runOnUiThread(() -> {

                            showLoading(false, message);
                        });
                    }
                }
        );
    }

    /**
     * הצגת והסתרת מסך הטעינה.
     */
    private void showLoading(
            boolean loading,
            String message) {

        progressBar.setVisibility(
                loading ? View.VISIBLE : View.GONE
        );

        lvGifts.setVisibility(
                loading ? View.GONE : View.VISIBLE
        );

        tvStatus.setVisibility(
                message == null || message.isEmpty()
                        ? View.GONE
                        : View.VISIBLE
        );

        tvStatus.setText(
                message == null ? "" : message
        );
    }
}
