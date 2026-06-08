package com.bilakey.suggest;

/** Lightweight context score placeholder. It never stores sensitive text. */
public final class ContextScorer {
    public float score(String previousUnicode, Candidate candidate) {
        if (candidate == null) return 0f;
        if (previousUnicode == null || previousUnicode.trim().isEmpty()) return 0f;
        if ("nghĩa".equals(candidate.text) && previousUnicode.endsWith("chữ")) return 0.15f;
        return 0.0f;
    }
}
