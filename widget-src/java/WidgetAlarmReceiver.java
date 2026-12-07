package com.abhim5yu.cake.widgets;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

/**
 * Fires once a day (see WidgetUpdateScheduler). Re-broadcasts
 * APPWIDGET_UPDATE to every provider so their "days to go" counters roll
 * over at midnight even if the app itself hasn't been opened, then arms
 * tomorrow's alarm.
 */
public class WidgetAlarmReceiver extends BroadcastReceiver {

    private static final String[] PROVIDERS = {
            "com.abhim5yu.cake.widgets.SmallWidgetProvider",
            "com.abhim5yu.cake.widgets.MediumWidgetProvider",
            "com.abhim5yu.cake.widgets.LargeWidgetProvider",
            "com.abhim5yu.cake.widgets.TwoByOneWidgetProvider",
    };

    @Override
    public void onReceive(Context ctx, Intent intent) {
        for (String providerClassName : PROVIDERS) {
            requestUpdate(ctx, providerClassName);
        }
        // Re-arm for tomorrow regardless of outcome above.
        WidgetUpdateScheduler.scheduleNext(ctx);
    }

    private void requestUpdate(Context ctx, String providerClassName) {
        try {
            Class<?> providerClass = Class.forName(providerClassName);
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            ComponentName cn = new ComponentName(ctx, providerClass);
            int[] ids = mgr.getAppWidgetIds(cn);
            if (ids.length == 0) return;
            Intent update = new Intent(ctx, providerClass);
            update.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            update.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            ctx.sendBroadcast(update);
        } catch (ClassNotFoundException ignored) {
            // Provider not built into this APK variant yet.
        }
    }
}
