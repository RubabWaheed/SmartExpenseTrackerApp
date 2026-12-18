package com.student.smartexpense.ui;

import android.os.Bundle;
import android.widget.TextView;

import com.student.smartexpense.R;
import com.student.smartexpense.data.ExpenseDbHelper;
import com.student.smartexpense.logic.Money;
import com.student.smartexpense.util.Months;
import com.student.smartexpense.util.Prefs;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.Map;

/** Category breakdown for any month. */
public class ReportsActivity extends BaseActivity {
    private ExpenseDbHelper db;
    private int offset;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_reports);
        showBackArrow();
        db = new ExpenseDbHelper(this);
        if (state != null) offset = state.getInt("offset");
        findViewById(R.id.buttonPrevious).setOnClickListener(v -> {
            offset--;
            render();
        });
        findViewById(R.id.buttonNext).setOnClickListener(v -> {
            if (offset < 0) offset++;
            render();
        });
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("offset", offset);
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }

    private void render() {
        String user = new Prefs(this).userId();
        Map<String, Long> totals =
                db.totalsByCategory(user, Months.from(offset), Months.to(offset));
        long total = db.total(user, Months.from(offset), Months.to(offset));
        ((TextView) findViewById(R.id.textMonth)).setText(
                new SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                        .format(Months.start(offset).getTime()));
        ((TextView) findViewById(R.id.textTotal)).setText(total == 0
                ? "No expenses this month" : "Total: " + Money.format(total));
        ((CategoryChartView) findViewById(R.id.chart)).setData(totals);
        findViewById(R.id.buttonNext).setEnabled(offset < 0);
    }
}
