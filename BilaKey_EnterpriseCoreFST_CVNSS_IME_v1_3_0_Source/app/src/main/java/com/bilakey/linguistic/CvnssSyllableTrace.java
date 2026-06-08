package com.bilakey.linguistic;

public final class CvnssSyllableTrace {
    public final String raw;
    public final String initial;
    public final String rhyme;
    public final String toneMarker;
    public CvnssSyllableTrace(String raw, String initial, String rhyme, String toneMarker) {
        this.raw = raw == null ? "" : raw;
        this.initial = initial == null ? "" : initial;
        this.rhyme = rhyme == null ? "" : rhyme;
        this.toneMarker = toneMarker == null ? "" : toneMarker;
    }
}
