package com.student.smartexpense.util;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.student.smartexpense.R;
import com.student.smartexpense.data.ExpenseDbHelper;
import com.student.smartexpense.logic.Money;
import com.student.smartexpense.logic.SmartInsights;
import com.student.smartexpense.ui.MainActivity;

import java.util.Calendar;

/** Sends a notification at 80% of the monthly budget and again when it is exceeded. */
public final class Notifier {
    private static final String CHANNEL = "budget_alerts";

    private Notifier() { }

    public static void createChannel(Context context) {
        NotificationChannelCompat channel = new NotificationChannelCompat.Builder(
                CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.channel_name))
                .build();
        NotificationManagerCompat.from(context).createNotificationChannel(channel);
    }

    public static void checkBudget(Context context) {
        Prefs prefs = new Prefs(context);
        long budget = prefs.budget();
        if (budget <= 0) return;

        ExpenseDbHelper db = new ExpenseDbHelper(context);
        long spent = db.total(prefs.userId(), Months.from(0), Months.to(0));
        db.close();

        int percent = SmartInsights.percentUsed(budget, spent);
        int level = spent > budget ? 2 : (percent >= 80 ? 1 : 0);
        Calendar now = Calendar.getInstance();
        String month = now.get(Calendar.YEAR) + "_" + now.get(Calendar.MONTH);
        if (level <= prefs.alertedLevel(month)) {
            prefs.setAlertedLevel(month, level); // re-arm if spending dropped
            return;
        }

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        PendingIntent open = PendingIntent.getActivity(context, 0,
                new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        String title = level == 2 ? "Budget exceeded" : "Budget almost used";
        String text = Money.format(spent) + " spent of " + Money.format(budget);
        NotificationManagerCompat.from(context).notify(1,
                new NotificationCompat.Builder(context, CHANNEL)
                        .setSmallIcon(R.drawable.ic_wallet)
                        .setContentTitle(title)
                        .setContentText(text)
                        .setContentIntent(open)
                        .setAutoCancel(true)
                        .build());
        prefs.setAlertedLevel(month, level);
    }
}
