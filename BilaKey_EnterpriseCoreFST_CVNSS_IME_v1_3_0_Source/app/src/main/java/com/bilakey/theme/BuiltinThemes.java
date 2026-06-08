package com.bilakey.theme;

import android.graphics.Color;

public final class BuiltinThemes {
    private BuiltinThemes() {}
    public static ThemeModel light() { return new ThemeModel("Light", Color.rgb(235,238,244), Color.WHITE, Color.rgb(220,235,255), Color.rgb(20,28,42)); }
    public static ThemeModel dark() { return new ThemeModel("Dark", Color.rgb(25,27,33), Color.rgb(45,49,58), Color.rgb(45,70,105), Color.WHITE); }
}
