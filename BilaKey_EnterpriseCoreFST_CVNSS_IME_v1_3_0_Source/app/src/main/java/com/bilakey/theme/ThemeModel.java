package com.bilakey.theme;

public final class ThemeModel {
    public final int background, keyBackground, suggestionBackground, textColor;
    public final String name;
    public ThemeModel(String name, int background, int keyBackground, int suggestionBackground, int textColor) {
        this.name = name; this.background = background; this.keyBackground = keyBackground; this.suggestionBackground = suggestionBackground; this.textColor = textColor;
    }
}
