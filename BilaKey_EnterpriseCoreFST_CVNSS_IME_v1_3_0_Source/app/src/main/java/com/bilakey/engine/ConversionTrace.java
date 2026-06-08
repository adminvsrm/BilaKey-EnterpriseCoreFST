package com.bilakey.engine;

public final class ConversionTrace {
    public final String raw;
    public final String output;
    public final String source;
    public final float confidence;
    public final boolean protectedToken;
    public final String explanation;

    public ConversionTrace(String raw, String output, String source, float confidence, boolean protectedToken, String explanation) {
        this.raw = raw;
        this.output = output;
        this.source = source;
        this.confidence = confidence;
        this.protectedToken = protectedToken;
        this.explanation = explanation;
    }
}
