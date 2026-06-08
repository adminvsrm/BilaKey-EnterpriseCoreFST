package com.bilakey.suggest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class CandidateRanker {
    public List<Candidate> rank(List<Candidate> input, int limit) {
        ArrayList<Candidate> copy = new ArrayList<>(input);
        copy.sort(Comparator.comparingDouble(this::weightedScore).reversed()
                .thenComparingInt(c -> c.text.length()));
        return copy.size() <= limit ? copy : new ArrayList<>(copy.subList(0, limit));
    }

    private double weightedScore(Candidate c) {
        double score = c.score;
        if ("FST_STRICT".equals(c.source)) score += 120.0;
        else if ("DICTIONARY".equals(c.source)) score += 100.0;
        else if ("FORMULA_FALLBACK".equals(c.source)) score += 80.0;
        else if ("DICTIONARY_PREFIX".equals(c.source)) score += 50.0;
        else if ("RAW_SAFE".equals(c.source)) score -= 5.0;
        else if ("PROTECTED_TOKEN".equals(c.source)) score -= 100.0;
        if (c.raw != null && c.raw.equalsIgnoreCase(c.text)) score -= 2.0;
        return score;
    }
}
