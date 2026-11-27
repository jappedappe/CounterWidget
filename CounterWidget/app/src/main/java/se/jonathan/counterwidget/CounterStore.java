package se.jonathan.counterwidget;

import android.content.Context;
import android.content.SharedPreferences;

/** Saves each widget's name and count, keyed by its widget id. */
final class CounterStore {
    static final int MIN = 0;
    static final int MAX = 1000;

    private static final String PREFS = "counters";

    private CounterStore() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String getName(Context c, int id) {
        return prefs(c).getString("name_" + id, c.getString(R.string.default_name));
    }

    static int getCount(Context c, int id) {
        return prefs(c).getInt("count_" + id, 0);
    }

    static boolean hasName(Context c, int id) {
        return prefs(c).contains("name_" + id);
    }

    static void setName(Context c, int id, String name) {
        prefs(c).edit().putString("name_" + id, name).apply();
    }

    /** Adds delta and keeps the count between MIN and MAX. Returns the new value. */
    static int change(Context c, int id, int delta) {
        int next = clamp(getCount(c, id) + delta);
        prefs(c).edit().putInt("count_" + id, next).commit();
        return next;
    }

    static void setCount(Context c, int id, int value) {
        prefs(c).edit().putInt("count_" + id, clamp(value)).apply();
    }

    static void delete(Context c, int id) {
        prefs(c).edit().remove("name_" + id).remove("count_" + id).apply();
    }

    static int clamp(int v) {
        return Math.max(MIN, Math.min(MAX, v));
    }
}
