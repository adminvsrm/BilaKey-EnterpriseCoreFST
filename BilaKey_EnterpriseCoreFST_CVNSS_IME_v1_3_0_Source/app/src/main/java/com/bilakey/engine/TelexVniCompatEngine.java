package com.bilakey.engine;

import com.bilakey.suggest.Candidate;
import java.util.Collections;
import java.util.List;

/**
 * Reserved isolated stream for future Telex/VNI compatibility.
 * v1.2.3 deliberately does not auto-convert TE stream to protect CVNSS purity.
 */
public final class TelexVniCompatEngine {
    public List<Candidate> suggest(String raw) {
        if (raw == null || raw.length() == 0) return Collections.emptyList();
        return Collections.singletonList(Candidate.raw(raw));
    }
}
