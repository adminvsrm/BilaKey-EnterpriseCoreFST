package com.bilakey.linguistic;

import com.bilakey.engine.fst.CvnssFstRuntime;
import com.bilakey.engine.fst.FstCandidate;
import java.util.List;

public final class GraphSearchEngine {
    private final CvnssFstRuntime fst;
    public GraphSearchEngine(CvnssFstRuntime fst) { this.fst = fst; }
    public FstCandidate exact(String raw) { return fst == null ? null : fst.lookup(raw); }
    public List<FstCandidate> prefix(String raw, int limit) { return fst == null ? java.util.Collections.<FstCandidate>emptyList() : fst.prefix(raw, limit); }
}
