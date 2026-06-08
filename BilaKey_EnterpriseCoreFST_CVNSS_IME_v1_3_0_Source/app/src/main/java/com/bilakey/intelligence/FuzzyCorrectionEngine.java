package com.bilakey.intelligence;

import com.bilakey.suggest.Candidate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Single-edit-distance fuzzy correction for nearby-key typos.
 *
 * Status: Scaffolded with QWERTY neighbor map
 * Default: OFF in v1.4.0 (requires testing before enabling)
 *
 * Algorithm:
 * 1. For each position in raw token, substitute with neighboring keys
 * 2. Lookup each alternative in FST/dictionary
 * 3. Return valid alternatives as fuzzy candidates with penalty
 *
 * Rules:
 * - Only edit distance 1
 * - Only neighboring keys from QWERTY layout
 * - Cap at MAX_ALTERNATIVES to prevent hot-path overload
 * - Never autocorrect fuzzy unless confidence is very high
 */
public final class FuzzyCorrectionEngine {

    private static final int MAX_ALTERNATIVES = 8;
    private static final float FUZZY_PENALTY = -15.0f;

    private boolean enabled = false;

    /** QWERTY key neighbor map (lowercase only) */
    private static final Map<Character, char[]> NEIGHBORS = buildNeighborMap();

    public FuzzyCorrectionEngine() {}

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }

    /**
     * Generate single-edit-distance alternatives for the given raw token.
     * Each alternative is a raw string with one character substituted by a neighbor.
     *
     * @param raw The original raw CVNSS token
     * @return List of alternative raw strings (max MAX_ALTERNATIVES)
     */
    public List<String> alternatives(String raw) {
        if (!enabled || raw == null || raw.isEmpty() || raw.length() > 12) {
            return Collections.emptyList();
        }
        String lower = raw.toLowerCase(java.util.Locale.ROOT);
        ArrayList<String> out = new ArrayList<>();
        for (int i = 0; i < lower.length() && out.size() < MAX_ALTERNATIVES; i++) {
            char original = lower.charAt(i);
            char[] neighbors = NEIGHBORS.get(original);
            if (neighbors == null) continue;
            for (char neighbor : neighbors) {
                if (out.size() >= MAX_ALTERNATIVES) break;
                StringBuilder alt = new StringBuilder(lower);
                alt.setCharAt(i, neighbor);
                String altStr = alt.toString();
                if (!altStr.equals(lower)) {
                    out.add(altStr);
                }
            }
        }
        return out;
    }

    /**
     * Create a fuzzy candidate from a valid alternative.
     */
    public Candidate createFuzzyCandidate(String originalRaw, String correctedText, float baseScore) {
        return new Candidate(originalRaw, correctedText, baseScore + FUZZY_PENALTY, "FUZZY_CORRECTION");
    }

    public float penalty() { return FUZZY_PENALTY; }

    private static Map<Character, char[]> buildNeighborMap() {
        Map<Character, char[]> m = new HashMap<>(30);
        m.put('q', new char[]{'w', 'a'});
        m.put('w', new char[]{'q', 'e', 'a', 's'});
        m.put('e', new char[]{'w', 'r', 's', 'd'});
        m.put('r', new char[]{'e', 't', 'd', 'f'});
        m.put('t', new char[]{'r', 'y', 'f', 'g'});
        m.put('y', new char[]{'t', 'u', 'g', 'h'});
        m.put('u', new char[]{'y', 'i', 'h', 'j'});
        m.put('i', new char[]{'u', 'o', 'j', 'k'});
        m.put('o', new char[]{'i', 'p', 'k', 'l'});
        m.put('p', new char[]{'o', 'l'});
        m.put('a', new char[]{'q', 'w', 's', 'z'});
        m.put('s', new char[]{'a', 'w', 'e', 'd', 'z', 'x'});
        m.put('d', new char[]{'s', 'e', 'r', 'f', 'x', 'c'});
        m.put('f', new char[]{'d', 'r', 't', 'g', 'c', 'v'});
        m.put('g', new char[]{'f', 't', 'y', 'h', 'v', 'b'});
        m.put('h', new char[]{'g', 'y', 'u', 'j', 'b', 'n'});
        m.put('j', new char[]{'h', 'u', 'i', 'k', 'n', 'm'});
        m.put('k', new char[]{'j', 'i', 'o', 'l', 'm'});
        m.put('l', new char[]{'k', 'o', 'p'});
        m.put('z', new char[]{'a', 's', 'x'});
        m.put('x', new char[]{'z', 's', 'd', 'c'});
        m.put('c', new char[]{'x', 'd', 'f', 'v'});
        m.put('v', new char[]{'c', 'f', 'g', 'b'});
        m.put('b', new char[]{'v', 'g', 'h', 'n'});
        m.put('n', new char[]{'b', 'h', 'j', 'm'});
        m.put('m', new char[]{'n', 'j', 'k'});
        return m;
    }
}
