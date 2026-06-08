package com.bilakey.suggest;

public final class MarkovScorer {
    public float score(String previousWord, Candidate candidate) {
        return candidate == null ? 0f : candidate.score;
    }
}
