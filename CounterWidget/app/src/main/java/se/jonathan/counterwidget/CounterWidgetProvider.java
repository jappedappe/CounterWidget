package se.jonathan.counterwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class CounterWidgetProvider extends AppWidgetProvider {

    static final String ACTION_PLUS = "se.jonathan.counterwidget.PLUS";
    static final String ACTION_MINUS = "se.jonathan.counterwidget.MINUS";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            render(context, manager, id);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID);
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return;

        if (ACTION_PLUS.equals(action)) {
            CounterStore.change(context, id, +1);
        } else if (ACTION_MINUS.equals(action)) {
            CounterStore.change(context, id, -1);
        } else {
            return;
        }
        render(context, AppWidgetManager.getInstance(context), id);
    }

    @Override
    public void onDeleted(Context context, int[] ids) {
        for (int id : ids) CounterStore.delete(context, id);
    }

    static void render(Context context, AppWidgetManager manager, int id) {
        int count = CounterStore.getCount(context, id);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_counter);

        views.setTextViewText(R.id.counter_name, CounterStore.getName(context, id));
        views.setTextViewText(R.id.counter_value, String.valueOf(count));

        // Dim a button when it can't go further.
        views.setFloat(R.id.btn_minus, "setAlpha", count <= CounterStore.MIN ? 0.35f : 1f);
        views.setFloat(R.id.btn_plus, "setAlpha", count >= CounterStore.MAX ? 0.35f : 1f);

        views.setOnClickPendingIntent(R.id.btn_plus, actionIntent(context, ACTION_PLUS, id));
        views.setOnClickPendingIntent(R.id.btn_minus, actionIntent(context, ACTION_MINUS, id));

        // Tap the name to rename or reset.
        Intent edit = new Intent(context, ConfigActivity.class)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .putExtra(ConfigActivity.EXTRA_EDIT, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        views.setOnClickPendingIntent(R.id.counter_name, PendingIntent.getActivity(
                context, id * 10 + 3, edit,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        manager.updateAppWidget(id, views);
    }

    private static PendingIntent actionIntent(Context context, String action, int id) {
        Intent i = new Intent(context, CounterWidgetProvider.class)
                .setAction(action)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        int requestCode = id * 10 + (ACTION_PLUS.equals(action) ? 1 : 2);
        return PendingIntent.getBroadcast(context, requestCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void renderAll(Context context) {
        AppWidgetManager m = AppWidgetManager.getInstance(context);
        for (int id : m.getAppWidgetIds(new ComponentName(context, CounterWidgetProvider.class))) {
            render(context, m, id);
        }
    }
}
