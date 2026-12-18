package com.student.smartexpense.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.student.smartexpense.R;
import com.student.smartexpense.logic.Money;
import com.student.smartexpense.util.Notifier;
import com.student.smartexpense.util.Prefs;

/** Monthly budget, theme and logout. */
public class SettingsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        showBackArrow();
        Prefs prefs = new Prefs(this);

        EditText budget = findViewById(R.id.inputBudget);
        if (savedInstanceState == null && prefs.budget() > 0) {
            budget.setText(Money.plain(prefs.budget()));
        }
        findViewById(R.id.buttonSaveBudget).setOnClickListener(v -> {
            long minor = Money.parse(budget.getText().toString());
            if (minor < 0) {
                budget.setError("Enter an amount greater than 0");
                return;
            }
            prefs.setBudget(minor);
            Notifier.checkBudget(this);
            Toast.makeText(this, "Budget saved", Toast.LENGTH_SHORT).show();
        });

        RadioGroup theme = findViewById(R.id.groupTheme);
        int mode = prefs.nightMode();
        theme.check(mode == AppCompatDelegate.MODE_NIGHT_NO ? R.id.themeLight
                : mode == AppCompatDelegate.MODE_NIGHT_YES ? R.id.themeDark : R.id.themeSystem);
        theme.setOnCheckedChangeListener((group, id) -> {
            int chosen = id == R.id.themeLight ? AppCompatDelegate.MODE_NIGHT_NO
                    : id == R.id.themeDark ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            prefs.setNightMode(chosen);
            AppCompatDelegate.setDefaultNightMode(chosen);
        });

        findViewById(R.id.buttonLogout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Log out?")
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton("Log out", (dialog, which) -> {
                            if (!FirebaseApp.getApps(this).isEmpty()) {
                                FirebaseAuth.getInstance().signOut();
                            }
                            prefs.logout();
                            startActivity(new Intent(this, LoginActivity.class)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                        })
                        .show());
    }
}
