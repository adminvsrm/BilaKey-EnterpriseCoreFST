package com.bilakey.suggest;

import java.util.Collections;
import java.util.List;

public final class UserDictionary {
    public List<Candidate> suggest(String raw) { return Collections.emptyList(); }
    public void learn(String raw, String chosen, boolean sensitive) { /* disabled for privacy-first version */ }
}
