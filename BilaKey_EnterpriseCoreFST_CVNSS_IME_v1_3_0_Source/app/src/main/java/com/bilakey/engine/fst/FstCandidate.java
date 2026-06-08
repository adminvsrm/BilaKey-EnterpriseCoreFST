package com.bilakey.engine.fst;

public final class FstCandidate {
    public final String raw;
    public final String output;
    public final float weight;
    public final String source;
    public FstCandidate(String raw, String output, float weight, String source) {
        this.raw = raw == null ? "" : raw;
        this.output = output == null ? "" : output;
        this.weight = weight;
        this.source = source == null ? "FST" : source;
    }
}
