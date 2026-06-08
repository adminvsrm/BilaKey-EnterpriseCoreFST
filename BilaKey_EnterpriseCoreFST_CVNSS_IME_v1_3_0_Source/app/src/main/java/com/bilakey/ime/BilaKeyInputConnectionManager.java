package com.bilakey.ime;

import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.InputConnection;

public final class BilaKeyInputConnectionManager {
    private final InputMethodService service;
    public BilaKeyInputConnectionManager(InputMethodService service) { this.service = service; }
    public InputConnection ic() { return service.getCurrentInputConnection(); }
    public void beginBatchEdit() { InputConnection ic = ic(); if (ic != null) ic.beginBatchEdit(); }
    public void endBatchEdit() { InputConnection ic = ic(); if (ic != null) ic.endBatchEdit(); }
    public void setComposing(String text) { InputConnection ic = ic(); if (ic != null) ic.setComposingText(text, 1); }
    public void commit(String text) { InputConnection ic = ic(); if (ic != null) ic.commitText(text, 1); }
    public void finishComposing() { InputConnection ic = ic(); if (ic != null) ic.finishComposingText(); }
    public void deleteBeforeCursor(int chars) { InputConnection ic = ic(); if (ic != null) ic.deleteSurroundingText(chars, 0); }
    public CharSequence beforeCursor(int chars) { InputConnection ic = ic(); return ic == null ? "" : ic.getTextBeforeCursor(chars, 0); }
    public CharSequence selectedText() { InputConnection ic = ic(); return ic == null ? null : ic.getSelectedText(0); }
    public void clearSelectionByCommit() { InputConnection ic = ic(); if (ic != null) ic.commitText("", 1); }
}
