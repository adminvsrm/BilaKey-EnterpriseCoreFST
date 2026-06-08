package com.bilakey.runtime;

import android.view.inputmethod.EditorInfo;

/** Single Source of Truth for editor/input context. */
public final class StateManager {
    private EditorInfo editorInfo;
    private int cursorStart = -1;
    private int cursorEnd = -1;
    public void onStartInput(EditorInfo info) { editorInfo = info; cursorStart = cursorEnd = -1; }
    public void onSelectionChanged(int start, int end) { cursorStart = start; cursorEnd = end; }
    public EditorInfo editorInfo() { return editorInfo; }
    public int cursorStart() { return cursorStart; }
    public int cursorEnd() { return cursorEnd; }
    public void clear() { editorInfo = null; cursorStart = cursorEnd = -1; }
}
