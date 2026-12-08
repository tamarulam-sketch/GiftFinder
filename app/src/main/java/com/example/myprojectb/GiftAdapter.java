package com.example.myprojectb;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
public class GiftAdapter extends ArrayAdapter<OnlineGift> {
    private Context context;
    private ArrayList<OnlineGift> gifts;
    private boolean favoritesScreen;
    private int budget;
    private String city;
    public GiftAdapter(Context context, ArrayList<OnlineGift> gifts, boolean favoritesScreen) {
        this(context, gifts, favoritesScreen, 0, "");
    }
    public GiftAdapter(Context context, ArrayList<OnlineGift> gifts, boolean favoritesScreen, int budget, String city) {
        super(context, 0, gifts);
        this.context = context;
        this.gifts = gifts;
        this.favoritesScreen = favoritesScreen;
        this.budget = budget;
        this.city = city;
    }
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(context).inflate(R.layout.row_gift, parent, false);
        }
        OnlineGift gift = gifts.get(position);
        TextView tvGiftName = row.findViewById(R.id.tvGiftName);
        TextView tvGiftDescription = row.findViewById(R.id.tvGiftDescription);
        Button btnOpenSearch = row.findViewById(R.id.btnOpenSearch);
        Button btnFavorite = row.findViewById(R.id.btnFavorite);
        tvGiftName.setText(gift.getTitle());
        tvGiftDescription.setText(gift.getDescription());
        updateFavoriteButton(btnFavorite, gift);
        btnOpenSearch.setOnClickListener(v -> {
            Intent intent = new Intent(context, GiftInfoActivity.class);
            intent.putExtra("giftTitle", gift.getTitle());
            intent.putExtra("giftDescription", gift.getDescription());
            intent.putExtra("searchQuery", gift.getSearchQuery());
            intent.putExtra("budget", budget);
            intent.putExtra("city", city);
            context.startActivity(intent);
        });
        btnFavorite.setOnClickListener(v -> {
            if (gift.isFavorite(context)) {
                gift.removeFromFavorites(context);
                Toast.makeText(context, "המתנה הוסרה מהמועדפים", Toast.LENGTH_SHORT).show();
                if (favoritesScreen) {
                    gifts.remove(position);
                    notifyDataSetChanged();
                    return;
                }
            } else {
                gift.addToFavorites(context);
                Toast.makeText(context, "המתנה נוספה למועדפים ❤️", Toast.LENGTH_SHORT).show();
            }
            updateFavoriteButton(btnFavorite, gift);
        });
        return row;
    }
    private void updateFavoriteButton(Button button, OnlineGift gift) {
        button.setText(gift.isFavorite(context) ? "♥" : "♡");
    }
}