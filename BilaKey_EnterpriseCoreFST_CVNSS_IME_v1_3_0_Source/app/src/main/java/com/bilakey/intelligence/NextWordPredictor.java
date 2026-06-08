package com.bilakey.intelligence;

import com.bilakey.suggest.Candidate;
import java.util.Collections;
import java.util.List;

/**
 * Next-word prediction interface.
 *
 * Status: Scaffolded (delegates to BigramModel)
 * Default: Returns empty suggestions until bigram model is loaded
 *
 * After a word is committed, the suggestion strip can show predicted next words
 * without requiring the user to start typing.
 */
public final class NextWordPredictor {

    private final BigramModel bigramModel;

    public NextWordPredictor(BigramModel bigramModel) {
        this.bigramModel = bigramModel;
    }

    /**
     * Predict likely next words based on the last committed word.
     *
     * @param lastCommittedWord The Unicode text of the last committed word
     * @param limit Maximum number of predictions to return
     * @return List of candidate predictions (may be empty)
     */
    public List<Candidate> predict(String lastCommittedWord, int limit) {
        if (bigramModel == null || !bigramModel.isLoaded()) {
            return Collections.emptyList();
        }
        if (lastCommittedWord == null || lastCommittedWord.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return bigramModel.predictNext(lastCommittedWord.trim(), limit);
    }

    /**
     * Score a candidate given the previous context.
     *
     * @param previousWord Last committed word
     * @param candidate Candidate to score
     * @return Context bonus [0.0, 0.4]
     */
    public float contextScore(String previousWord, Candidate candidate) {
        if (bigramModel == null) return 0.0f;
        return bigramModel.scoreNext(previousWord, candidate);
    }
}
