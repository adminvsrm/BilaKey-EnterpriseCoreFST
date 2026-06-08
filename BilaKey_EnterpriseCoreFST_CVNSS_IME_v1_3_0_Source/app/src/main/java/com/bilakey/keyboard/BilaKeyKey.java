package com.bilakey.keyboard;

import android.graphics.RectF;

public final class BilaKeyKey {
    public enum Type { CHAR, NUMBER, SPACE, BACKSPACE, SHIFT, MODE, ENTER, PUNCT, SYMBOLS, EMOJI, THEME, SUGGESTION }
    public final RectF bounds = new RectF();
    public String label;
    public Type type;
    public Object payload;

    public BilaKeyKey(String label, Type type) { this.label = label; this.type = type; }
    public boolean contains(float x, float y) { return bounds.contains(x, y); }
    public char outputChar() { return label == null || label.isEmpty() ? 0 : label.charAt(0); }
}
