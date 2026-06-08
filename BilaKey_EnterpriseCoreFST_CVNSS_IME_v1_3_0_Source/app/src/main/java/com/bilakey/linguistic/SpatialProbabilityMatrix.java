package com.bilakey.linguistic;

public final class SpatialProbabilityMatrix {
    public final char primary;
    public final float confidence;
    public final long timestampMs;
    public SpatialProbabilityMatrix(char primary, float confidence, long timestampMs) {
        this.primary = primary; this.confidence = confidence; this.timestampMs = timestampMs;
    }
}
