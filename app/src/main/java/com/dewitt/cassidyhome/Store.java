package com.dewitt.cassidyhome;

import android.content.Context;
import android.content.SharedPreferences;

/** Fail-safe prefs (Call Guard v1.2.2 lesson: typed getters can throw
 *  ClassCastException on type-mismatched state — never crash launch). */
final class Store {

    private final SharedPreferences prefs;

    Store(Context ctx) {
        SharedPreferences p = null;
        try {
            p = ctx.getSharedPreferences("cassidy_home", Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
        }
        prefs = p;
    }

    boolean getBool(String key, boolean def) {
        try {
            Object v = prefs == null ? null : prefs.getAll().get(key);
            return v instanceof Boolean ? (Boolean) v : def;
        } catch (Throwable t) {
            return def;
        }
    }

    long getLong(String key, long def) {
        try {
            Object v = prefs == null ? null : prefs.getAll().get(key);
            return v instanceof Number ? ((Number) v).longValue() : def;
        } catch (Throwable t) {
            return def;
        }
    }

    void putBool(String key, boolean value) {
        try {
            if (prefs != null) prefs.edit().putBoolean(key, value).apply();
        } catch (Throwable ignored) {
        }
    }

    void putLong(String key, long value) {
        try {
            if (prefs != null) prefs.edit().putLong(key, value).apply();
        } catch (Throwable ignored) {
        }
    }
}
