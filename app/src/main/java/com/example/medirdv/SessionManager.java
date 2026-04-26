package com.example.medirdv;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREFS = "medirdv_session";
    private static final String KEY_USER_ID = "user_id";

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void save(Context ctx, long userId) {
        prefs(ctx).edit().putLong(KEY_USER_ID, userId).apply();
    }

    public static long getUserId(Context ctx) {
        return prefs(ctx).getLong(KEY_USER_ID, -1L);
    }

    public static void clear(Context ctx) {
        prefs(ctx).edit().clear().apply();
    }
}
