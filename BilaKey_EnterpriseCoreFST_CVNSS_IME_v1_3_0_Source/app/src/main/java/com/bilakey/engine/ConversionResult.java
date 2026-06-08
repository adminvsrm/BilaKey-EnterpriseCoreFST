package com.bilakey.engine;

import java.util.Collections;
import java.util.List;

public final class ConversionResult {
    public final String raw;
    public final String bestUnicode;
    public final List<String> candidates;
    public final boolean isProtected;
    public final boolean isValidVietnamese;
    public final String source;
    public final String explanation;

    public ConversionResult(String raw, String bestUnicode, List<String> candidates,
            boolean isProtected, boolean isValidVietnamese, String source, String explanation) {
        this.raw = raw == null ? "" : raw;
        this.bestUnicode = bestUnicode == null ? this.raw : bestUnicode;
        this.candidates = candidates == null ? Collections.<String>emptyList() : candidates;
        this.isProtected = isProtected;
        this.isValidVietnamese = isValidVietnamese;
        this.source = source == null ? "UNKNOWN" : source;
        this.explanation = explanation == null ? "" : explanation;
    }
}
