package com.bilakey.suggest;

import com.bilakey.keyboard.BilaKeyKeyboardView;
import java.util.Collections;
import java.util.List;

/** UI adapter for candidates. It keeps suggestion state out of InputMethodService. */
public final class SuggestionStripController {
    private final BilaKeyKeyboardView view;
    public SuggestionStripController(BilaKeyKeyboardView view) { this.view = view; }
    public void show(List<Candidate> candidates) {
        if (view != null) view.setSuggestions(candidates == null ? Collections.<Candidate>emptyList() : candidates);
    }
}
