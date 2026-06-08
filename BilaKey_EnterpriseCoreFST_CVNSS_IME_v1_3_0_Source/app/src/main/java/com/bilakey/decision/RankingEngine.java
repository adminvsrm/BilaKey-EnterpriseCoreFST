package com.bilakey.decision;

import com.bilakey.suggest.Candidate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class RankingEngine {
    private final ScoringEngine scoring = new ScoringEngine();
    public List<Candidate> rank(List<Candidate> candidates, final float spatialConfidence, int limit) {
        ArrayList<Candidate> out = new ArrayList<>();
        if (candidates != null) out.addAll(candidates);
        Collections.sort(out, new Comparator<Candidate>() {
            @Override public int compare(Candidate a, Candidate b) { return Float.compare(scoring.score(b, spatialConfidence), scoring.score(a, spatialConfidence)); }
        });
        return out.size() > limit ? out.subList(0, limit) : out;
    }
}
