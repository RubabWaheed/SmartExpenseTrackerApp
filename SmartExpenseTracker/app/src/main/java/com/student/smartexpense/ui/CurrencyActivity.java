package com.student.smartexpense.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.student.smartexpense.R;
import com.student.smartexpense.logic.Money;
import com.student.smartexpense.network.RateClient;
import com.student.smartexpense.util.Prefs;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Converts foreign amounts to PKR using a REST API, cached for 24 hours. */
public class CurrencyActivity extends BaseActivity {
    private static final String[] CODES = {"USD", "EUR", "GBP", "SAR", "AED", "CNY", "INR", "TRY"};
    private static final long CACHE_MS = 24L * 60 * 60 * 1000;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private Prefs prefs;
    private JSONObject rates;
    private EditText input;
    private Spinner spinner;
    private TextView result;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency);
        showBackArrow();
        prefs = new Prefs(this);
        input = findViewById(R.id.inputForeign);
        spinner = findViewById(R.id.spinnerCurrency);
        result = findViewById(R.id.textResult);
        status = findViewById(R.id.textStatus);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CODES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        findViewById(R.id.buttonConvert).setOnClickListener(v -> convert());
        findViewById(R.id.textCredit).setOnClickListener(v -> startActivity(new Intent(
                Intent.ACTION_VIEW, Uri.parse("https://www.exchangerate-api.com"))));
        load();
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    private void load() {
        boolean haveCache = use(prefs.cachedRates());
        if (haveCache && System.currentTimeMillis() - prefs.ratesSavedAt() < CACHE_MS) return;
        status.setText("Loading rates...");
        executor.execute(() -> {
            try {
                String json = RateClient.fetch();
                main.post(() -> {
                    if (isDestroyed()) return;
                    if (use(json)) prefs.cacheRates(json);
                    else status.setText("The rate service returned an unexpected reply.");
                });
            } catch (IOException e) {
                main.post(() -> {
                    if (isDestroyed()) return;
                    status.setText(rates != null ? "Offline: using saved rates."
                            : "Could not load rates. Check your internet.");
                });
            }
        });
    }

    /** Parses a response; returns false if it is missing or invalid. */
    private boolean use(String json) {
        if (json == null) return false;
        try {
            JSONObject root = new JSONObject(json);
            if (!"success".equals(root.getString("result"))) return false;
            rates = root.getJSONObject("rates");
            long updated = root.getLong("time_last_update_unix") * 1000;
            status.setText("Rates updated "
                    + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(updated)));
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    private void convert() {
        long minor = Money.parse(input.getText().toString());
        if (minor < 0) {
            input.setError("Enter an amount greater than 0");
            return;
        }
        String code = (String) spinner.getSelectedItem();
        double perRupee = rates == null ? 0 : rates.optDouble(code, 0);
        if (perRupee <= 0) {
            result.setText("Rates not available yet");
            load();
            return;
        }
        long pkr = Math.round(minor / perRupee);
        result.setText(String.format(Locale.US, "%s %s = %s",
                Money.plain(minor), code, Money.format(pkr)));
    }
}
