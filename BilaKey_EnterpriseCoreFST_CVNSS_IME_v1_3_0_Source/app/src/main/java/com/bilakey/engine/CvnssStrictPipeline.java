package com.bilakey.engine;

/**
 * Guard pipeline before CVNSS conversion. The order is intentionally strict:
 * protected token -> English/name guard -> structural CVNSS validator -> allow.
 */
public final class CvnssStrictPipeline {
    public enum Decision {
        CVNSS_ALLOWED,
        PROTECTED_TOKEN,
        ENGLISH_NAME,
        NOT_CVNSS,
        EMPTY
    }

    private CvnssStrictPipeline() {}

    public static Decision decide(String raw) {
        if (raw == null || raw.isEmpty()) return Decision.EMPTY;
        if (ProtectedTokenDetector.isProtected(raw)) return Decision.PROTECTED_TOKEN;
        if (EnglishNameGuard.shouldProtect(raw)) return Decision.ENGLISH_NAME;
        if (!VietnameseSyllableValidator.isLikelyCvnss(raw)) return Decision.NOT_CVNSS;
        return Decision.CVNSS_ALLOWED;
    }

    public static boolean canConvert(String raw) {
        return decide(raw) == Decision.CVNSS_ALLOWED;
    }
}
