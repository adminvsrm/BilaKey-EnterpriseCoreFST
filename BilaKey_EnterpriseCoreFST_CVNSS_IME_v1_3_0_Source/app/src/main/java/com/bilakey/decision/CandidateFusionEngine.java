package com.bilakey.decision;

import com.bilakey.suggest.Candidate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public final class CandidateFusionEngine {
    public List<Candidate> fuse(List<Candidate> graph, List<Candidate> context, int limit) {
        ArrayList<Candidate> out = new ArrayList<>();
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        add(out, seen, graph, limit); add(out, seen, context, limit);
        return out;
    }
    private void add(List<Candidate> out, LinkedHashSet<String> seen, List<Candidate> src, int limit) {
        if (src == null) return;
        for (Candidate c : src) { if (c != null && seen.add(c.text)) out.add(c); if (out.size() >= limit) return; }
    }
}
