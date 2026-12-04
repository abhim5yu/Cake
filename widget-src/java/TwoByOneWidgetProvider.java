package com.abhim5yu.cake.widgets;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.widget.RemoteViews;

import com.abhim5yu.cake.R;

import org.json.JSONObject;

import java.io.File;
import java.util.List;

/** Compact 2x1 widget showing the next upcoming birthday. */
public class TwoByOneWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) update(ctx, mgr, id);
    }

    @Override
    public void onDeleted(Context ctx, int[] ids) {
        for (int id : ids) WidgetPrefs.clearWidget(ctx, id);
    }

    private static void update(Context ctx, AppWidgetManager mgr, int widgetId) {
        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_2x1);
        List<JSONObject> all = WidgetPrefs.loadBirthdays(ctx);
        JSONObject best = null;
        int bestDays = Integer.MAX_VALUE;
        for (JSONObject b : all) {
            int days = WidgetPrefs.daysUntil(b);
            if (days < bestDays) {
                bestDays = days;
                best = b;
            }
        }

        int color = WidgetPrefs.getWidgetTextColor(ctx, widgetId);
        float opacity = 1f - WidgetPrefs.getWidgetAlpha(ctx, widgetId) / 100f;
        int alpha = Math.round(Math.max(0f, Math.min(1f, opacity)) * 255);
        rv.setInt(R.id.w2_root, "setBackgroundColor", (alpha << 24) | 0x0016181C);
        rv.setInt(R.id.w2_name, "setTextColor", color);
        rv.setInt(R.id.w2_days, "setTextColor", color);

        if (best == null) {
            rv.setImageViewBitmap(R.id.w2_avatar, avatar(null, "?", color));
            rv.setTextViewText(R.id.w2_name, ctx.getString(R.string.widget_empty));
            rv.setTextViewText(R.id.w2_days, "");
        } else {
            String name = best.optString("name", "");
            rv.setImageViewBitmap(R.id.w2_avatar, avatar(loadPhoto(best.optString("photoPath", "")), name, color));
            rv.setTextViewText(R.id.w2_name, name);
            rv.setTextViewText(R.id.w2_days, bestDays == 0 ? "Today" : bestDays == 1 ? "Tomorrow" : "in " + bestDays + " days");
        }

        Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
        if (launch == null) launch = new Intent();
        launch.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, widgetId,
                launch, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.w2_root, pi);
        mgr.updateAppWidget(widgetId, rv);
    }

    private static Bitmap loadPhoto(String path) {
        if (path == null || path.isEmpty()) return null;
        File f = new File(path);
        return f.exists() ? BitmapFactory.decodeFile(f.getAbsolutePath()) : null;
    }

    private static Bitmap avatar(Bitmap photo, String name, int textColor) {
        int size = 144;
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float center = size / 2f;
        if (photo != null) {
            int side = Math.min(photo.getWidth(), photo.getHeight());
            Rect src = new Rect((photo.getWidth()-side)/2, (photo.getHeight()-side)/2,
                    (photo.getWidth()+side)/2, (photo.getHeight()+side)/2);
            android.graphics.Path clip = new android.graphics.Path();
            clip.addCircle(center, center, center, android.graphics.Path.Direction.CW);
            canvas.clipPath(clip);
            canvas.drawBitmap(photo, src, new Rect(0, 0, size, size), paint);
        } else {
            paint.setColor(0xFF222427);
            canvas.drawCircle(center, center, center, paint);
            String n = name == null ? "" : name.trim();
            String[] words = n.isEmpty() ? new String[]{"?"} : n.split("\\s+");
            String initials = words[0].substring(0,1) + (words.length > 1 ? words[words.length-1].substring(0,1) : "");
            paint.setColor(textColor);
            paint.setTextSize(52);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = paint.getFontMetrics();
            canvas.drawText(initials.toUpperCase(), center, center-(fm.ascent+fm.descent)/2, paint);
        }
        return out;
    }
}
