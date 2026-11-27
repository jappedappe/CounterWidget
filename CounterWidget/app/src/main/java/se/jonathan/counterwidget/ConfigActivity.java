package se.jonathan.counterwidget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

/**
 * Shown when a widget is placed (name it), when the name is tapped or the widget's
 * settings are opened (rename / set value), and from the app drawer (how-to text).
 */
public class ConfigActivity extends Activity {

    static final String EXTRA_EDIT = "edit";

    private int widgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setResult(RESULT_CANCELED);

        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
        }

        setContentView(R.layout.activity_config);
        TextView title = findViewById(R.id.title);
        TextView help = findViewById(R.id.help);
        View form = findViewById(R.id.form);

        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            // Opened from the app drawer: just explain how to add the widget.
            title.setText(R.string.app_name);
            help.setText(R.string.how_to);
            form.setVisibility(View.GONE);
            Button close = findViewById(R.id.save);
            close.setVisibility(View.VISIBLE);
            close.setText(R.string.ok);
            close.setOnClickListener(v -> finish());
            return;
        }

        boolean existing = CounterStore.hasName(this, widgetId);
        title.setText(existing ? R.string.edit_title : R.string.new_title);
        help.setVisibility(View.GONE);

        EditText name = findViewById(R.id.name_input);
        EditText value = findViewById(R.id.value_input);
        if (existing) {
            name.setText(CounterStore.getName(this, widgetId));
            name.setSelection(name.getText().length());
        }
        value.setText(String.valueOf(CounterStore.getCount(this, widgetId)));

        name.setOnEditorActionListener((v, actionId, e) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) { save(name, value); return true; }
            return false;
        });
        findViewById(R.id.save).setOnClickListener(v -> save(name, value));
        findViewById(R.id.reset).setOnClickListener(v -> value.setText("0"));
    }

    private void save(EditText nameField, EditText valueField) {
        String name = nameField.getText().toString().trim();
        if (TextUtils.isEmpty(name)) name = getString(R.string.default_name);
        CounterStore.setName(this, widgetId, name);

        try {
            CounterStore.setCount(this, widgetId,
                    Integer.parseInt(valueField.getText().toString().trim()));
        } catch (NumberFormatException ignored) {
            // keep the old value
        }

        CounterWidgetProvider.render(this, AppWidgetManager.getInstance(this), widgetId);
        setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId));
        finish();
    }
}
