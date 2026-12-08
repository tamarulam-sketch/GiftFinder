package com.example.myprojectb;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnStart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnStart = findViewById(R.id.btnStart);

        btnStart.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, GiftDetailsActivity.class);
            startActivity(intent);
        });
    }
}