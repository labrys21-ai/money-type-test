package com.drumpractice.metronome;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;

import java.io.PrintWriter;
import java.io.StringWriter;

/** Keeps the last crash's stack trace so the next launch can show it to the user. */
final class CrashStore {
    private static final String PREFS = "crash_report";
    private static final String KEY = "trace";

    private CrashStore() {}

    static void install(Context context) {
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                StringWriter sw = new StringWriter();
                error.printStackTrace(new PrintWriter(sw));
                String report = deviceInfo(app) + "\nthread: " + thread.getName() + "\n\n" + sw;
                app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, report).commit();
            } catch (Throwable ignored) {
                // Never let the reporter hide the original crash.
            }
            if (previous != null) previous.uncaughtException(thread, error);
        });
    }

    static String get(Context context) {
        String report = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null);
        // A report saved by an older version is stale once the app has been updated.
        if (report != null && !report.startsWith(appLine())) {
            clear(context);
            return null;
        }
        return report;
    }

    static void clear(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).commit();
    }

    private static String appLine() {
        return "app: " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")";
    }

    static String deviceInfo(Context context) {
        String browser = "unknown";
        try {
            ResolveInfo ri = context.getPackageManager().resolveActivity(
                    new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")), 0);
            if (ri != null && ri.activityInfo != null) browser = ri.activityInfo.packageName;
        } catch (Throwable ignored) {}
        return appLine()
                + "\ndevice: " + Build.MANUFACTURER + " " + Build.MODEL
                + "\nandroid: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                + "\ndefault browser: " + browser;
    }
}
