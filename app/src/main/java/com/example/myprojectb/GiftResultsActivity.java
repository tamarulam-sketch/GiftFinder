package com.example.myprojectb;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GiftResultsActivity extends AppCompatActivity {

    TextView tvTitle;
    TextView tvGift1;
    TextView tvGift2;
    TextView tvGift3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gift_results);

        tvGift1 = findViewById(R.id.tvGift1);
        tvGift2 = findViewById(R.id.tvGift2);
        tvGift3 = findViewById(R.id.tvGift3);

        tvGift1.setText("🎧 אוזניות אלחוטיות\nמתאימות למי שאוהב מוזיקה");
        tvGift2.setText("🎀 מארז טיפוח\nמתנה יפה ומפנקת");
        tvGift3.setText("🍫 מארז שוקולדים\nמתנה מתוקה לכל אירוע");

        tvTitle = findViewById(R.id.tvTitle);

        String name = getIntent().getStringExtra("name");

        tvTitle.setText("🎁 " + name + " , we found you present!");
    }
}