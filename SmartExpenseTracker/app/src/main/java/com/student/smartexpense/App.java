package com.student.smartexpense;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.color.DynamicColors;
import com.student.smartexpense.util.Notifier;
import com.student.smartexpense.util.Prefs;

/** Runs once when the app starts. */
public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(new Prefs(this).nightMode());
        DynamicColors.applyToActivitiesIfAvailable(this); // Material You (Android 12+)
        Notifier.createChannel(this);
    }
}
