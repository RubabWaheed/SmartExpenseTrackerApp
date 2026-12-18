package com.student.smartexpense.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.student.smartexpense.R;
import com.student.smartexpense.data.Expense;
import com.student.smartexpense.data.ExpenseDbHelper;
import com.student.smartexpense.logic.Money;
import com.student.smartexpense.logic.SmartInsights;
import com.student.smartexpense.util.Months;
import com.student.smartexpense.util.Notifier;
import com.student.smartexpense.util.Prefs;

import java.io.File;
import java.util.Calendar;
import java.util.List;

/** Dashboard: month summary, smart advice and the expense list. */
public class MainActivity extends AppCompatActivity implements ExpenseAdapter.Listener {
    private ExpenseDbHelper db;
    private Prefs prefs;
    private ExpenseAdapter adapter;

    private final ActivityResultLauncher<String> askNotifications =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) Notifier.checkBudget(this);
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new ExpenseDbHelper(this);
        prefs = new Prefs(this);

        RecyclerView list = findViewById(R.id.recycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(this);
        list.setAdapter(adapter);

        findViewById(R.id.buttonAdd).setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class)));

        if (savedInstanceState == null && Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }

    private void refresh() {
        List<Expense> expenses = db.all(prefs.userId());
        adapter.submit(expenses);
        findViewById(R.id.textEmpty).setVisibility(expenses.isEmpty() ? View.VISIBLE : View.GONE);

        long spent = db.total(prefs.userId(), Months.from(0), Months.to(0));
        long budget = prefs.budget();
        Calendar now = Calendar.getInstance();
        int day = now.get(Calendar.DAY_OF_MONTH);
        int days = now.getActualMaximum(Calendar.DAY_OF_MONTH);

        ((TextView) findViewById(R.id.textSpent)).setText(Money.format(spent));
        ((TextView) findViewById(R.id.textBudget)).setText(budget > 0
                ? "of " + Money.format(budget) + " budget" : "No budget set");
        ((ProgressBar) findViewById(R.id.progress)).setProgress(
                Math.min(100, SmartInsights.percentUsed(budget, spent)));

        String forecast = Money.format(SmartInsights.forecast(spent, day, days));
        String daily = Money.format(SmartInsights.safePerDay(budget, spent, day, days));
        String advice;
        switch (SmartInsights.level(budget, spent, day, days)) {
            case NO_BUDGET:
                advice = "Set a monthly budget in Settings. Month-end forecast: " + forecast;
                break;
            case OVER:
                advice = "Over budget by " + Money.format(spent - budget) + ".";
                break;
            case NEAR_LIMIT:
                advice = "Careful: 80% or more used. Safe to spend " + daily + " a day.";
                break;
            case AT_RISK:
                advice = "At this pace you will reach " + forecast + ". Limit: " + daily + " a day.";
                break;
            default:
                advice = "On track. You can spend " + daily + " a day.";
        }
        ((TextView) findViewById(R.id.textAdvice)).setText(advice);
    }

    @Override
    public void onOpen(Expense e) {
        startActivity(new Intent(this, AddExpenseActivity.class)
                .putExtra(AddExpenseActivity.EXTRA_ID, e.id));
    }

    @Override
    public void onDelete(Expense e) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete expense?")
                .setMessage(e.title + " - " + Money.format(e.amountMinor))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.delete(prefs.userId(), e.id);
                    if (e.receiptPath != null) new File(e.receiptPath).delete();
                    Notifier.checkBudget(this);
                    refresh();
                })
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuReports) {
            startActivity(new Intent(this, ReportsActivity.class));
        } else if (id == R.id.menuCurrency) {
            startActivity(new Intent(this, CurrencyActivity.class));
        } else if (id == R.id.menuSettings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }
}
