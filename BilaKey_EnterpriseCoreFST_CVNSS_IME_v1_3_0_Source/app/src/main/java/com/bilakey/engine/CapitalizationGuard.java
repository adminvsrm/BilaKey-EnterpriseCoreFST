package com.bilakey.engine;

import java.util.Locale;

public final class CapitalizationGuard {
    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private CapitalizationGuard() {}
    public static String apply(String raw, String value) {
        if (raw == null || raw.isEmpty() || value == null || value.isEmpty()) return value;
        boolean hasLetter = raw.codePoints().anyMatch(Character::isLetter);
        if (hasLetter && raw.equals(raw.toUpperCase(VI))) return value.toUpperCase(VI);
        int first = raw.codePointAt(0);
        if (Character.isUpperCase(first)) {
            return value.substring(0, 1).toUpperCase(VI) + value.substring(1);
        }
        return value;
    }
}
