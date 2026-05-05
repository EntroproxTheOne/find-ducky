package com.findducky.favorites;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class FavoriteStore {
    private static final String PREFS = "find_ducky_favorites";
    private static final String IDS = "ids";

    private final SharedPreferences preferences;

    public FavoriteStore(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean isFavorite(String id) {
        return preferences.getStringSet(IDS, new HashSet<>()).contains(id);
    }

    public void toggle(String id) {
        Set<String> next = new HashSet<>(preferences.getStringSet(IDS, new HashSet<>()));
        if (next.contains(id)) {
            next.remove(id);
        } else {
            next.add(id);
        }
        preferences.edit().putStringSet(IDS, next).apply();
    }
}

