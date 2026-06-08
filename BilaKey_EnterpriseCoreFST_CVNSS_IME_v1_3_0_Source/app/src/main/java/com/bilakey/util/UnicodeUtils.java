package com.bilakey.util;

import java.text.Normalizer;

public final class UnicodeUtils {
    private UnicodeUtils() {}
    public static String nfc(String s) {
        return s == null ? "" : Normalizer.normalize(s, Normalizer.Form.NFC);
    }
    public static boolean isLetter(String s) {
        return s != null && s.codePoints().allMatch(Character::isLetter);
    }
    public static String upperFirstVi(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase(java.util.Locale.forLanguageTag("vi-VN")) + s.substring(1);
    }
}
