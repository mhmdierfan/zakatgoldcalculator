package com.example.zakatgold;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class AboutActivity extends AppCompatActivity {

    // ── Replace with your actual GitHub URL ───────────────────────────────────
    private static final String APP_URL = "https://github.com/yourusername/ZakatGold";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Set up Toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbarAbout);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("About");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Set clickable URL — opens GitHub in browser
        TextView tvUrl = findViewById(R.id.tvAppUrl);
        tvUrl.setText(APP_URL);
        tvUrl.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(APP_URL));
            startActivity(browserIntent);
        });
    }

    // Back arrow goes back to MainActivity
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}