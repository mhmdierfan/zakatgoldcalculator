package com.example.zakatgold;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private EditText etWeight, etGoldPrice;
    private RadioGroup rgType;
    private RadioButton rbKeep, rbWear;
    private Button btnCalculate, btnReset;
    private TextView tvTotalValue, tvZakatPayable, tvTotalZakat;
    private LinearLayout layoutResults;

    private static final String APP_URL = "https://github.com/yourusername/ZakatGold";
    private static final double NISAB_KEEP = 85.0;
    private static final double NISAB_WEAR = 200.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enable Edge-to-Edge to allow gradient background to go behind status bar
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.app_name));
        }

        // Apply Window Insets to push interactive content into safe areas
        View mainView = findViewById(R.id.main);
        View appBar = findViewById(R.id.appBarLayout);
        
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            
            // Add padding to AppBar so Toolbar content is below the status bar and clickable
            appBar.setPadding(0, systemBars.top, 0, 0);
            
            // Add padding to root view bottom to avoid overlap with navigation bar
            v.setPadding(0, 0, 0, systemBars.bottom);
            
            return insets;
        });

        // Bind views
        etWeight       = findViewById(R.id.etWeight);
        etGoldPrice    = findViewById(R.id.etGoldPrice);
        rgType         = findViewById(R.id.rgType);
        rbKeep         = findViewById(R.id.rbKeep);
        rbWear         = findViewById(R.id.rbWear);
        btnCalculate   = findViewById(R.id.btnCalculate);
        btnReset       = findViewById(R.id.btnReset);
        tvTotalValue   = findViewById(R.id.tvTotalValue);
        tvZakatPayable = findViewById(R.id.tvZakatPayable);
        tvTotalZakat   = findViewById(R.id.tvTotalZakat);
        layoutResults  = findViewById(R.id.layoutResults);

        layoutResults.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> resetForm());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_share) {
            shareApp();
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Zakat Gold Calculator App");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out this Zakat Gold Calculator app!\n" + APP_URL);
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    private void calculate() {
        String weightStr = etWeight.getText().toString().trim();
        String priceStr  = etGoldPrice.getText().toString().trim();

        if (weightStr.isEmpty()) {
            etWeight.setError("Please enter gold weight");
            etWeight.requestFocus();
            return;
        }
        if (priceStr.isEmpty()) {
            etGoldPrice.setError("Please enter gold price per gram");
            etGoldPrice.requestFocus();
            return;
        }
        if (rgType.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select gold type", Toast.LENGTH_SHORT).show();
            return;
        }

        double weight = Double.parseDouble(weightStr);
        double price  = Double.parseDouble(priceStr);

        if (weight <= 0) {
            etWeight.setError("Weight must be greater than 0");
            etWeight.requestFocus();
            return;
        }
        if (price <= 0) {
            etGoldPrice.setError("Price must be greater than 0");
            etGoldPrice.requestFocus();
            return;
        }

        double nisab           = rbKeep.isChecked() ? NISAB_KEEP : NISAB_WEAR;
        double totalGoldValue  = weight * price;
        double zakatableWeight = weight - nisab;
        double zakatableValue  = (zakatableWeight > 0) ? zakatableWeight * price : 0;
        double totalZakat      = zakatableValue * 0.025;

        tvTotalValue.setText(String.format("RM %.2f", totalGoldValue));
        tvZakatPayable.setText(String.format("RM %.2f", zakatableValue));
        tvTotalZakat.setText(String.format("RM %.2f", totalZakat));

        if (layoutResults.getVisibility() == View.GONE) {
            layoutResults.setVisibility(View.VISIBLE);
            Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
            layoutResults.startAnimation(fadeIn);
        }
    }

    private void resetForm() {
        etWeight.setText("");
        etGoldPrice.setText("");
        rgType.clearCheck();
        layoutResults.setVisibility(View.GONE);
        etWeight.requestFocus();
    }
}
