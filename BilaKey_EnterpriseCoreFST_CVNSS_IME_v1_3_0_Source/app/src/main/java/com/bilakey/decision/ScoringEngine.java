package com.bilakey.decision;

import com.bilakey.suggest.Candidate;

public final class ScoringEngine {
    public float score(Candidate c, float spatialConfidence) {
        if (c == null) return -1000f;
        float source = "FST_STRICT".equals(c.source) ? 100f : "DICTIONARY".equals(c.source) ? 80f : "RAW_SAFE".equals(c.source) ? 10f : 50f;
        return source + c.score + (spatialConfidence * 10f);
    }
}
