package com.bilakey.intelligence;

import com.bilakey.suggest.Candidate;

/**
 * Threshold-based autocorrect decision engine.
 *
 * This policy determines whether a candidate should be auto-committed at a boundary
 * or whether the user should choose from the suggestion strip.
 *
 * Status: Implemented (behind feature flag)
 * Default: ON for high-confidence FST_STRICT candidates only
 */
public final class AutocorrectPolicy {

    public static final float AUTO_COMMIT_THRESHOLD = 0.85f;
    public static final float AMBIGUOUS_THRESHOLD = 0.55f;

    public enum Decision {
        /** Confidence is high enough to commit automatically */
        AUTO_COMMIT,
        /** Show candidates in strip, let user decide */
        SHOW_CANDIDATES,
        /** Pass raw through without conversion (protected/unknown) */
        RAW_PASSTHROUGH
    }

    private boolean enabled = true;

    public AutocorrectPolicy() {}

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }

    /**
     * Decide what to do with the best candidate at a commit boundary.
     *
     * @param bestCandidate The highest-ranked candidate from the engine
     * @param isProtectedField Whether the current field is password/email/URL/OTP
     * @param userExplicitlySelected Whether the user tapped a suggestion
     * @return Decision on how to handle the commit
     */
    public Decision decide(
            Candidate bestCandidate,
            boolean isProtectedField,
            boolean userExplicitlySelected) {

        if (!enabled) return Decision.SHOW_CANDIDATES;
        if (isProtectedField) return Decision.RAW_PASSTHROUGH;
        if (bestCandidate == null) return Decision.RAW_PASSTHROUGH;
        if (userExplicitlySelected) return Decision.AUTO_COMMIT;

        float confidence = computeConfidence(bestCandidate);

        if (confidence >= AUTO_COMMIT_THRESHOLD && isExactSource(bestCandidate)) {
            return Decision.AUTO_COMMIT;
        }

        if (confidence >= AMBIGUOUS_THRESHOLD) {
            return Decision.SHOW_CANDIDATES;
        }

        return Decision.RAW_PASSTHROUGH;
    }

    /**
     * Compute confidence from candidate source and score.
     * FST_STRICT gets highest confidence. RAW gets lowest.
     */
    private float computeConfidence(Candidate c) {
        if (c == null) return 0f;
        String source = c.source;
        if ("FST_STRICT".equals(source)) return Math.min(1.0f, 0.90f + c.score * 0.05f);
        if ("DICTIONARY".equals(source)) return Math.min(1.0f, 0.80f + c.score * 0.05f);
        if ("FORMULA_FALLBACK".equals(source)) return Math.min(0.80f, 0.60f + c.score * 0.05f);
        if ("RAW_SAFE".equals(source)) return 0.1f;
        if ("PROTECTED_TOKEN".equals(source)) return 0.0f;
        return 0.5f;
    }

    /**
     * Check if the candidate comes from an exact-match source (not fuzzy, not prefix).
     */
    private boolean isExactSource(Candidate c) {
        if (c == null || c.source == null) return false;
        return "FST_STRICT".equals(c.source)
                || "DICTIONARY".equals(c.source)
                || "FORMULA_FALLBACK".equals(c.source);
    }
}
