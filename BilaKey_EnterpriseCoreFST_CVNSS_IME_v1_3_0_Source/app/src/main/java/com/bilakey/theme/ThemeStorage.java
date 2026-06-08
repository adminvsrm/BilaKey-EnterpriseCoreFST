package com.bilakey.theme;

import android.content.Context;
import android.content.SharedPreferences;

public final class ThemeStorage {
    private static final String PREF = "bilakey_theme";
    private static final String KEY_DARK = "dark";
    private final SharedPreferences sp;
    public ThemeStorage(Context context) { sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE); }
    public boolean dark() { return sp.getBoolean(KEY_DARK, false); }
    public void setDark(boolean dark) { sp.edit().putBoolean(KEY_DARK, dark).apply(); }
    public void toggle() { setDark(!dark()); }
}
