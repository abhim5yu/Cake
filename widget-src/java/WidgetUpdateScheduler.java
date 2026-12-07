package com.abhim5yu.cake.widgets;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

/**
 * Schedules a one-shot alarm that fires a little after midnight to refresh
 * the "days to go" text on every widget, then re-arms itself for the next
 * day. Widgets otherwise only redraw when the app syncs data, so a widget
 * left untouched overnight would keep showing yesterday's countdown.
 *
 * Call {@link #scheduleNext(Context)} from app startup, right after a
 * birthday sync, and after boot — it's cheap and idempotent (re-scheduling
 * just replaces the pending alarm with the same target time).
 */
public final class WidgetUpdateScheduler {

    private WidgetUpdateScheduler() {}

    private static final int REQUEST_CODE = 9001;

    public static void scheduleNext(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, 0);
        next.set(Calendar.MINUTE, 2);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (!next.after(Calendar.getInstance())) {
            next.add(Calendar.DAY_OF_YEAR, 1);
        }

        PendingIntent pi = PendingIntent.getBroadcast(
                ctx,
                REQUEST_CODE,
                new Intent(ctx, WidgetAlarmReceiver.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long triggerAt = next.getTimeInMillis();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Wakes the device if needed but still lets Doze batch it a
                // little, which is fine for a once-a-day countdown refresh.
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            }
        } catch (SecurityException e) {
            // Extremely locked-down OEM setups; the app-open and sync
            // triggers still keep the widget reasonably fresh.
        }
    }
}
