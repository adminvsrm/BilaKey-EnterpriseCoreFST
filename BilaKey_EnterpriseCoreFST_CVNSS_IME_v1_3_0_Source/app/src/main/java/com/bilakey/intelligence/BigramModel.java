package com.bilakey.intelligence;

import com.bilakey.suggest.Candidate;
import java.util.Collections;
import java.util.List;

/**
 * Language model interface for bigram/trigram scoring.
 *
 * Status: Interface with sample implementation
 * Default: Returns neutral scores (does not affect ranking until corpus is loaded)
 *
 * Future: Load binary bigram file (~5MB) trained on Vietnamese corpus.
 * Binary format (roadmap):
 *   Header: magic(4B) | version(2B) | count(4B) | offset_table_offset(4B)
 *   Entry: word1_hash(4B) | word2_hash(4B) | log_probability(2B fixed-point)
 */
public final class BigramModel {

    private volatile boolean loaded = false;

    public BigramModel() {}

    /**
     * Score how likely candidate is to follow previousWord.
     * Returns 0.0 if no data available (neutral, does not affect ranking).
     *
     * @param previousWord The last committed word (Unicode)
     * @param candidate The candidate being scored
     * @return Score bonus in range [0.0, 0.4]
     */
    public float scoreNext(String previousWord, Candidate candidate) {
        if (!loaded || previousWord == null || candidate == null) return 0.0f;
        // Sample hardcoded bigrams for common Vietnamese patterns
        String text = candidate.text;
        if (text == null) return 0.0f;

        // High-frequency Vietnamese bigrams (sample)
        if ("xin".equals(previousWord) && "chào".equals(text)) return 0.35f;
        if ("cảm".equals(previousWord) && "ơn".equals(text)) return 0.35f;
        if ("không".equals(previousWord) && "biết".equals(text)) return 0.20f;
        if ("không".equals(previousWord) && "có".equals(text)) return 0.18f;
        if ("không".equals(previousWord) && "được".equals(text)) return 0.15f;
        if ("chữ".equals(previousWord) && "nghĩa".equals(text)) return 0.30f;
        if ("tiếng".equals(previousWord) && "Việt".equals(text)) return 0.30f;

        return 0.0f;
    }

    /**
     * Predict next words after previousWord.
     * Returns empty list if no data available.
     */
    public List<Candidate> predictNext(String previousWord, int limit) {
        if (!loaded || previousWord == null) return Collections.emptyList();
        // Placeholder: full implementation requires binary bigram asset
        return Collections.emptyList();
    }

    /**
     * Load bigram data. Safe to call from background thread.
     * Currently activates sample hardcoded bigrams.
     */
    public void loadSample() {
        // In v1.4.0, we use hardcoded sample bigrams above.
        // Future: load from assets/bigrams_vi.bin
        loaded = true;
    }

    public boolean isLoaded() { return loaded; }
}
