package com.bilakey.suggest;

import com.bilakey.engine.CvnssOneWayConverter;
import java.util.List;

public final class CandidateRouter {
    private final CvnssOneWayConverter converter = CvnssOneWayConverter.getInstance();
    private final CandidateRanker ranker = new CandidateRanker();
    private final ContextScorer contextScorer = new ContextScorer();

    public List<Candidate> suggestions(String raw, boolean vietnameseMode, boolean sensitive, int limit) {
        if (!vietnameseMode || sensitive) return java.util.Collections.emptyList();
        List<Candidate> base = converter.suggest(raw, limit + 2);
        // ContextScorer is intentionally lightweight in v1.2.3. It is wired so
        // Markov/context upgrades can be added without changing IME core.
        return ranker.rank(base, limit);
    }
}
