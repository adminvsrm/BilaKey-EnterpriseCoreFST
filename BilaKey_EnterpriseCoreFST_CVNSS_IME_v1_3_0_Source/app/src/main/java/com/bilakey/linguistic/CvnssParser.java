package com.bilakey.linguistic;

/** Rule Definition Layer parser: traces a CVNSS token without committing. */
public final class CvnssParser {
    public CvnssSyllableTrace trace(String raw) {
        if (raw == null || raw.isEmpty()) return new CvnssSyllableTrace("", "", "", "");
        int split = Math.min(raw.length(), Math.max(1, raw.length() / 3));
        String initial = raw.substring(0, split);
        String tail = raw.substring(split);
        String tone = raw.length() > 0 ? raw.substring(raw.length() - 1) : "";
        return new CvnssSyllableTrace(raw, initial, tail, tone);
    }
}
