package com.bilakey.suggest;

public final class Candidate {
    public final String raw;
    public final String text;
    public final float score;
    public final String source;

    public Candidate(String raw, String text, float score, String source) {
        this.raw = raw == null ? "" : raw;
        this.text = text == null ? "" : text;
        this.score = score;
        this.source = source == null ? "UNKNOWN" : source;
    }
    public static Candidate raw(String raw) { return new Candidate(raw, raw, 0.1f, "RAW_SAFE"); }
    public static Candidate protectedRaw(String raw) { return new Candidate(raw, raw, 0.0f, "PROTECTED_TOKEN"); }
    @Override public String toString() { return text; }
}
