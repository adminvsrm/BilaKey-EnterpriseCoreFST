package com.bilakey.theme;

import android.content.Context;

public final class ThemeManager {
    private final ThemeStorage storage;
    public ThemeManager(Context context) { storage = new ThemeStorage(context); }
    public ThemeModel current() { return storage.dark() ? BuiltinThemes.dark() : BuiltinThemes.light(); }
    public void toggle() { storage.toggle(); }
}
