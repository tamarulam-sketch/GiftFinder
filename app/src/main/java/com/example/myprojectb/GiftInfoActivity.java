package com.example.myprojectb;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
public class GiftInfoActivity extends AppCompatActivity {
    private TextView tvGiftTitle, tvGiftDescription, tvBudget, tvStatus;
    private ProgressBar progressBar;
    private LinearLayout shopsContainer, sourcesContainer;
    private WebView webSearchEntryPoint;
    private String giftTitle, description, city;
    private int budget;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gift_info);
        tvGiftTitle = findViewById(R.id.tvGiftTitle);
        tvGiftDescription = findViewById(R.id.tvGiftDescription);
        tvBudget = findViewById(R.id.tvBudget);
        tvStatus = findViewById(R.id.tvStatus);
        progressBar = findViewById(R.id.progressBar);
        shopsContainer = findViewById(R.id.shopsContainer);
        sourcesContainer = findViewById(R.id.sourcesContainer);
        webSearchEntryPoint = findViewById(R.id.webSearchEntryPoint);
        giftTitle = getIntent().getStringExtra("giftTitle");
        description = getIntent().getStringExtra("giftDescription");
        city = getIntent().getStringExtra("city");
        budget = getIntent().getIntExtra("budget", 0);
        if (giftTitle == null) giftTitle = "";
        if (description == null) description = "";
        if (city == null) city = "";
        tvGiftTitle.setText(giftTitle);
        tvGiftDescription.setText(description);
        tvBudget.setText("התקציב שלך: " + budget + " ₪");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        searchForShops();
    }
    private void searchForShops() {
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("Gemini מחפש חנויות עבורך... 🔎");
        GiftInfoSearchManager manager = new GiftInfoSearchManager();
        manager.searchShops(giftTitle, description, city, budget, new GiftInfoSearchManager.GiftInfoCallback() {
            @Override
            public void onSuccess(ArrayList<GiftShop> shops, String searchHtml, ArrayList<GiftSource> sources) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    if (shops.isEmpty()) {
                        tvStatus.setVisibility(View.VISIBLE);
                        tvStatus.setText("לא נמצאו חנויות מתאימות. אפשר לנסות שוב מאוחר יותר.");
                    } else {
                        tvStatus.setVisibility(View.GONE);
                        displayShops(shops);
                    }
                    displaySearchEntryPoint(searchHtml);
                    displaySources(sources);
                });
            }
            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvStatus.setVisibility(View.VISIBLE);
                    tvStatus.setText(message);
                });
            }
        });
    }
    private void displaySearchEntryPoint(String html) {
        if (html == null || html.trim().isEmpty()) return;
        webSearchEntryPoint.setVisibility(View.VISIBLE);
        webSearchEntryPoint.loadDataWithBaseURL(
                "https://www.google.com", html, "text/html", "UTF-8", null
        );
    }
    private void displaySources(ArrayList<GiftSource> sources) {
        sourcesContainer.removeAllViews();
        if (sources.isEmpty()) return;
        TextView heading = new TextView(this);
        heading.setText("מקורות מידע 🔗");
        heading.setTextSize(18);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(Color.rgb(136, 14, 79));
        heading.setPadding(0, dp(12), 0, dp(8));
        sourcesContainer.addView(heading);
        for (GiftSource source : sources) {
            TextView link = new TextView(this);
            link.setText("• " + source.getTitle());
            link.setTextSize(15);
            link.setTextColor(Color.rgb(25, 118, 210));
            link.setPadding(0, dp(6), 0, dp(6));
            link.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(source.getUrl())));
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this, "לא ניתן לפתוח את המקור", Toast.LENGTH_SHORT).show();
                }
            });
            sourcesContainer.addView(link);
        }
    }
    private void displayShops(ArrayList<GiftShop> shops) {
        shopsContainer.removeAllViews();
        for (GiftShop shop : shops) {
            shopsContainer.addView(createShopCard(shop));
        }
    }
    private View createShopCard(GiftShop shop) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(16));
        background.setStroke(dp(1), Color.rgb(243, 183, 201));
        card.setBackground(background);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);
        TextView tvName = new TextView(this);
        tvName.setText(shop.getName());
        tvName.setTextSize(19);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setTextColor(Color.rgb(173, 20, 87));
        card.addView(tvName);
        if (shop.getAddress() != null && !shop.getAddress().isEmpty()) {
            TextView tvAddress = new TextView(this);
            tvAddress.setText("כתובת: " + shop.getAddress());
            tvAddress.setTextSize(15);
            tvAddress.setTextColor(Color.DKGRAY);
            tvAddress.setPadding(0, dp(8), 0, 0);
            card.addView(tvAddress);
        }
        TextView tvPrice = new TextView(this);
        String priceText = shop.getPrice().isEmpty() ? "המחיר לא צוין" : "מחיר שפורסם: " + shop.getPrice();
        tvPrice.setText(priceText);
        tvPrice.setTextSize(16);
        tvPrice.setTextColor(Color.rgb(136, 14, 79));
        tvPrice.setPadding(0, dp(8), 0, dp(12));
        card.addView(tvPrice);
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        Button btnMaps = new Button(this);
        btnMaps.setText("📍 Google Maps");
        btnMaps.setTextColor(Color.WHITE);
        btnMaps.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(233, 30, 99)));
        buttons.addView(btnMaps, new LinearLayout.LayoutParams(0, dp(48), 1));
        Button btnWebsite = new Button(this);
        btnWebsite.setText("לאתר החנות");
        btnWebsite.setTextColor(Color.WHITE);
        btnWebsite.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(136, 14, 79)));
        LinearLayout.LayoutParams websiteParams = new LinearLayout.LayoutParams(0, dp(48), 1);
        websiteParams.setMargins(dp(8), 0, 0, 0);
        buttons.addView(btnWebsite, websiteParams);
        card.addView(buttons);
        btnMaps.setOnClickListener(v -> openGoogleMaps(shop));
        btnWebsite.setOnClickListener(v -> openWebsite(shop));
        return card;
    }
    private void openGoogleMaps(GiftShop shop) {
        String location = shop.getName();
        if (shop.getAddress() != null && !shop.getAddress().isEmpty()) {
            location += " " + shop.getAddress();
        } else if (!city.isEmpty()) {
            location += " " + city;
        }
        String encoded = Uri.encode(location);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + encoded));
        try {
            startActivity(mapIntent);
        } catch (ActivityNotFoundException e) {
            Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + encoded);
            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }
    private void openWebsite(GiftShop shop) {
        String url = shop.getWebsiteUrl();
        if (url == null || !(url.startsWith("https://") || url.startsWith("http://"))) {
            url = "https://www.google.com/search?q=" + Uri.encode(shop.getName() + " " + giftTitle);
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "לא ניתן לפתוח את הקישור", Toast.LENGTH_SHORT).show();
        }
    }
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
    @Override
    protected void onDestroy() {
        if (webSearchEntryPoint != null) {
            webSearchEntryPoint.destroy();
        }
        super.onDestroy();
    }
}