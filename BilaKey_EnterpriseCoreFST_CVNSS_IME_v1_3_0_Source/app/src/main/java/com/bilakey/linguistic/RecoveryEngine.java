package com.bilakey.linguistic;

import java.util.ArrayList;
import java.util.List;

/** Fuzzy recovery placeholder: raw touch matrix can produce nearby-key alternatives later. */
public final class RecoveryEngine {
    public List<String> alternatives(String raw, SpatialProbabilityMatrix matrix) {
        ArrayList<String> out = new ArrayList<>(1);
        if (raw != null && !raw.isEmpty()) out.add(raw);
        return out;
    }
}
