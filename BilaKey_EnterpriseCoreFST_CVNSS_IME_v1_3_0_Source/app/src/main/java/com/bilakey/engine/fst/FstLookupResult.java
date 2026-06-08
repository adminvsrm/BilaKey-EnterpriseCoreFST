package com.bilakey.engine.fst;

import java.util.Collections;
import java.util.List;

public final class FstLookupResult {
    public final FstCandidate best;
    public final List<FstCandidate> candidates;
    public FstLookupResult(FstCandidate best, List<FstCandidate> candidates) {
        this.best = best;
        this.candidates = candidates == null ? Collections.<FstCandidate>emptyList() : candidates;
    }
    public boolean hasBest() { return best != null && best.output != null && !best.output.isEmpty(); }
}
