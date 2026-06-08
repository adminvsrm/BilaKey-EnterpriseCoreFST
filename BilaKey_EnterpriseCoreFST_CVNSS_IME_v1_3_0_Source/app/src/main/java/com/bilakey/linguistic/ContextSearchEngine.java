package com.bilakey.linguistic;

import com.bilakey.suggest.Candidate;
import java.util.Collections;
import java.util.List;

/** Dynamic context branch. v1.3.0 uses local-only stub; no network, no text upload. */
public final class ContextSearchEngine {
    public List<Candidate> predict(String previousWord, String raw, int limit) { return Collections.emptyList(); }
}
