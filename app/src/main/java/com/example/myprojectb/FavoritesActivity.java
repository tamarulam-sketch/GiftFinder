package com.example.myprojectb;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * מסך המציג את כל המתנות שהמשתמש שמר כמועדפות.
 */
public class FavoritesActivity extends AppCompatActivity {

    private ListView lvFavorites;
    private TextView tvEmptyFavorites;
    private ArrayList<OnlineGift> favorites;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        lvFavorites = findViewById(R.id.lvFavorites);
        tvEmptyFavorites = findViewById(R.id.tvEmptyFavorites);
    }

    @Override
    protected void onResume() {
        super.onResume();

        favorites = FavoriteManager.getFavorites(this);

        GiftAdapter adapter = new GiftAdapter(this, favorites, true);
        lvFavorites.setAdapter(adapter);

        if (favorites.isEmpty()) {
            tvEmptyFavorites.setText("עדיין לא שמרת מתנות במועדפים 💗");
            tvEmptyFavorites.setVisibility(TextView.VISIBLE);
        } else {
            tvEmptyFavorites.setVisibility(TextView.GONE);
        }
    }
}