package com.bilakey.keyboard;

import java.util.HashMap;
import java.util.Map;

/**
 * Long-press special character panel for Vietnamese diacritical characters.
 *
 * Status: Scaffolded
 * Default: ON (350ms threshold)
 *
 * When a key is held for 350ms, a popup row appears with related characters.
 * User slides to select, releases to commit.
 */
public final class LongPressPanel {

    private static final long LONG_PRESS_THRESHOLD_MS = 350L;
    private static final Map<Character, char[]> LONG_PRESS_MAP = buildMap();

    private boolean enabled = true;
    private boolean showing;
    private char baseChar;
    private char[] options;
    private int selectedIndex = -1;
    private long pressStartMs;

    public LongPressPanel() {}

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }

    /**
     * Check if the given character has long-press options.
     */
    public boolean hasOptions(char c) {
        return enabled && LONG_PRESS_MAP.containsKey(Character.toLowerCase(c));
    }

    /**
     * Start tracking a potential long-press.
     */
    public void startPress(char c) {
        if (!enabled) return;
        char lower = Character.toLowerCase(c);
        char[] opts = LONG_PRESS_MAP.get(lower);
        if (opts == null) return;
        baseChar = c;
        options = opts;
        pressStartMs = System.currentTimeMillis();
        showing = false;
        selectedIndex = -1;
    }

    /**
     * Check if long-press threshold has been reached.
     */
    public boolean shouldShow() {
        if (!enabled || options == null) return false;
        if (showing) return true;
        if (System.currentTimeMillis() - pressStartMs >= LONG_PRESS_THRESHOLD_MS) {
            showing = true;
            return true;
        }
        return false;
    }

    /**
     * Get the available options for the current long-press.
     */
    public char[] options() { return options; }
    public char baseChar() { return baseChar; }
    public boolean isShowing() { return showing; }
    public int selectedIndex() { return selectedIndex; }

    /**
     * Update selection based on horizontal slide position.
     * @param normalizedX 0.0 = leftmost option, 1.0 = rightmost option
     */
    public void updateSelection(float normalizedX) {
        if (!showing || options == null || options.length == 0) return;
        selectedIndex = Math.max(0, Math.min(options.length - 1,
                (int) (normalizedX * options.length)));
    }

    /**
     * Get the selected character (or 0 if none selected).
     */
    public char selectedChar() {
        if (!showing || options == null || selectedIndex < 0 || selectedIndex >= options.length) return 0;
        return options[selectedIndex];
    }

    /**
     * Cancel the long-press.
     */
    public void cancel() {
        showing = false;
        options = null;
        selectedIndex = -1;
        pressStartMs = 0L;
    }

    private static Map<Character, char[]> buildMap() {
        Map<Character, char[]> m = new HashMap<>(12);
        m.put('a', new char[]{'\u00e0', '\u00e1', '\u1ea3', '\u00e3', '\u1ea1', '\u00e2', '\u0103'});  // à á ả ã ạ â ă
        m.put('e', new char[]{'\u00e8', '\u00e9', '\u1ebb', '\u1ebd', '\u1eb9', '\u00ea'});             // è é ẻ ẽ ẹ ê
        m.put('i', new char[]{'\u00ec', '\u00ed', '\u1ec9', '\u0129', '\u1ecb'});                       // ì í ỉ ĩ ị
        m.put('o', new char[]{'\u00f2', '\u00f3', '\u1ecf', '\u00f5', '\u1ecd', '\u00f4', '\u01a1'});  // ò ó ỏ õ ọ ô ơ
        m.put('u', new char[]{'\u00f9', '\u00fa', '\u1ee7', '\u0169', '\u1ee5', '\u01b0'});             // ù ú ủ ũ ụ ư
        m.put('y', new char[]{'\u1ef3', '\u00fd', '\u1ef7', '\u1ef9', '\u1ef5'});                       // ỳ ý ỷ ỹ ỵ
        m.put('d', new char[]{'\u0111'});                                                                // đ
        m.put('.', new char[]{',', ';', ':', '!', '?', '\u2026', '\u2014', '\u2013'});                  // , ; : ! ? … — –
        m.put('0', new char[]{')', ']', '}', '>', '\u00b0'});                                            // ) ] } > °
        m.put('1', new char[]{'!', '@', '#', '$', '%'});
        return m;
    }
}
