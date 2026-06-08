package com.bilakey.engine;

public final class VietnameseSyllableValidator {
    private VietnameseSyllableValidator() {}
    public static boolean isLikelyCvnss(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        if (ProtectedTokenDetector.isProtected(raw)) return false;
        return raw.matches("[A-Za-z0-9]+") && raw.length() <= 24;
    }
}
