package com.abhim5yu.cake.widgets;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Alarms are cleared on reboot, so re-schedule the daily widget refresh. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            WidgetUpdateScheduler.scheduleNext(ctx);
        }
    }
}
