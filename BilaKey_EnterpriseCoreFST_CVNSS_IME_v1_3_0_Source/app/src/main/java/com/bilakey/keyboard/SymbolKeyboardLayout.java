package com.bilakey.keyboard;

/**
 * Symbol keyboard layout definitions for 123/symbols panel.
 *
 * Status: Scaffolded
 * Default: ON (accessible via 123 key)
 *
 * Two pages:
 * - Page 1: Common symbols and numbers
 * - Page 2: Extended symbols (currency, math, arrows)
 */
public final class SymbolKeyboardLayout {

    public static final int PAGE_1 = 0;
    public static final int PAGE_2 = 1;

    /** Symbol rows for page 1 */
    public static final String[] PAGE1_ROWS = {
            "1234567890",
            "!@#$%^&*()",
            "-_=+[]{}",
            "\\|;:'\",.<>?/"
    };

    /** Symbol rows for page 2 */
    public static final String[] PAGE2_ROWS = {
            "~`\u20ac\u00a3\u00a5\u20ab\u00a2\u00b9\u00b2\u00b3",  // ~ ` € £ ¥ ₫ ¢ ¹ ² ³
            "\u00a9\u00ae\u2122\u2022\u2026\u2020\u2021\u00a7\u00b6\u2030",  // © ® ™ • … † ‡ § ¶ ‰
            "\u00f7\u00d7\u00b1\u221e\u2260\u2248\u2264\u2265\u00ab\u00bb",  // ÷ × ± ∞ ≠ ≈ ≤ ≥ « »
            "\u2190\u2192\u2191\u2193\u2713\u2717\u2605\u2606\u266a\u2764"   // ← → ↑ ↓ ✓ ✗ ★ ☆ ♪ ❤
    };

    /** Labels for navigation keys */
    public static final String LABEL_ABC = "ABC";
    public static final String LABEL_PAGE_1 = "1/2";
    public static final String LABEL_PAGE_2 = "2/2";

    private int currentPage = PAGE_1;
    private boolean active = false;

    public SymbolKeyboardLayout() {}

    public boolean isActive() { return active; }
    public int currentPage() { return currentPage; }

    public void activate() { active = true; currentPage = PAGE_1; }
    public void deactivate() { active = false; currentPage = PAGE_1; }

    public void nextPage() {
        currentPage = (currentPage == PAGE_1) ? PAGE_2 : PAGE_1;
    }

    public String[] currentRows() {
        return currentPage == PAGE_1 ? PAGE1_ROWS : PAGE2_ROWS;
    }

    public String pageLabel() {
        return currentPage == PAGE_1 ? LABEL_PAGE_1 : LABEL_PAGE_2;
    }
}
