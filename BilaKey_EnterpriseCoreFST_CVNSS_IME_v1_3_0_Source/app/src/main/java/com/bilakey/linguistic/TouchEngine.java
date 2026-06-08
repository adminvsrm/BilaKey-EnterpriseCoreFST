package com.bilakey.linguistic;

/** Raw touch -> raw character + spatial probability. Platform UI supplies the char. */
public final class TouchEngine {
    public SpatialProbabilityMatrix matrixFor(char key, long timestampMs) {
        return new SpatialProbabilityMatrix(key, 1.0f, timestampMs);
    }
}
