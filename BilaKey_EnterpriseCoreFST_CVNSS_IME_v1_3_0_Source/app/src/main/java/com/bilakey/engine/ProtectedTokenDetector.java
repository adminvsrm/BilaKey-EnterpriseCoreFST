package com.bilakey.engine;

import java.util.regex.Pattern;

/** Protects tokens that must never be interpreted as CVNSS. */
public final class ProtectedTokenDetector {
    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern URL = Pattern.compile(
            "^(https?://|www\\.|[A-Za-z0-9.-]+\\.(com|vn|net|org|edu|gov)).*",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern OTP = Pattern.compile("^[0-9]{4,8}$");
    private static final Pattern TECH_TOKEN = Pattern.compile(".*[A-Za-z][0-9].*|.*[0-9][A-Za-z].*");

    private ProtectedTokenDetector() {}

    public static boolean isProtected(String raw) {
        if (raw == null || raw.isEmpty()) return true;
        if (raw.length() > 40) return true;
        if (raw.contains("@") || raw.contains("://") || raw.contains("\\")) return true;
        if (EMAIL.matcher(raw).matches() || URL.matcher(raw).matches() || OTP.matcher(raw).matches()) return true;
        return TECH_TOKEN.matcher(raw).matches();
    }
}
