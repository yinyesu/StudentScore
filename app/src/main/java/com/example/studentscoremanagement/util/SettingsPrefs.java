package com.example.studentscoremanagement.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.studentscoremanagement.R;

/**
 * SharedPreferences 封装：保存全局及格线与界面主题。
 */
public final class SettingsPrefs {
    private static final String PREFS_NAME = "student_score_settings";
    private static final String KEY_PASS_LINE = "pass_line";
    private static final String KEY_THEME = "theme_key";

    public static final String THEME_BLUE = "blue";
    public static final String THEME_GREEN = "green";
    public static final String THEME_ORANGE = "orange";
    public static final int DEFAULT_PASS_LINE = 60;

    private SettingsPrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static int getPassLine(Context context) {
        return prefs(context).getInt(KEY_PASS_LINE, DEFAULT_PASS_LINE);
    }

    public static void setPassLine(Context context, int passLine) {
        prefs(context).edit().putInt(KEY_PASS_LINE, passLine).apply();
    }

    public static String getThemeKey(Context context) {
        return prefs(context).getString(KEY_THEME, THEME_BLUE);
    }

    public static void setThemeKey(Context context, String themeKey) {
        prefs(context).edit().putString(KEY_THEME, themeKey).apply();
    }

    public static int getThemeRes(Context context) {
        String key = getThemeKey(context);
        if (THEME_GREEN.equals(key)) {
            return R.style.Theme_StudentScoreManagement_Green;
        }
        if (THEME_ORANGE.equals(key)) {
            return R.style.Theme_StudentScoreManagement_Orange;
        }
        return R.style.Theme_StudentScoreManagement;
    }
}
