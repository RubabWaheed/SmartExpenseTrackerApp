package com.student.smartexpense.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/** SharedPreferences wrapper: session, budget, theme and cached rates. */
public class Prefs {
    public static final String LOCAL_USER = "local";

    private final SharedPreferences p;

    public Prefs(Context context) {
        p = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    /** Null means nobody has entered the app yet. */
    public String userId() { return p.getString("user_id", null); }

    public void setUserId(String id) { p.edit().putString("user_id", id).apply(); }

    public void logout() { p.edit().remove("user_id").apply(); }

    public long budget() { return p.getLong("budget_" + userId(), 0); }

    public void setBudget(long minor) { p.edit().putLong("budget_" + userId(), minor).apply(); }

    public int nightMode() {
        return p.getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public void setNightMode(int mode) { p.edit().putInt("night_mode", mode).apply(); }

    public String cachedRates() { return p.getString("rates_json", null); }

    public long ratesSavedAt() { return p.getLong("rates_time", 0); }

    public void cacheRates(String json) {
        p.edit().putString("rates_json", json)
                .putLong("rates_time", System.currentTimeMillis()).apply();
    }

    public int alertedLevel(String month) { return p.getInt("alert_" + userId() + month, 0); }

    public void setAlertedLevel(String month, int level) {
        p.edit().putInt("alert_" + userId() + month, level).apply();
    }
}
