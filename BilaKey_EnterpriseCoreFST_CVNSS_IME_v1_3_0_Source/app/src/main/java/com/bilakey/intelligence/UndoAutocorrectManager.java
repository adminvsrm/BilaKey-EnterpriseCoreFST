package com.bilakey.intelligence;

/**
 * Manages undo window after autocorrect.
 *
 * Status: Scaffolded
 * Default: 3-second undo window after autocorrect commit
 *
 * After an autocorrect commit, the user can undo by:
 * 1. Tapping the raw fallback in suggestion strip (within 3s)
 * 2. Pressing Backspace immediately (uses existing 2-step restore)
 *
 * The undo window closes when:
 * - User starts typing next token
 * - 3 seconds elapse
 * - User moves cursor
 * - User switches apps
 */
public final class UndoAutocorrectManager {

    private static final long UNDO_WINDOW_MS = 3000L;

    private String lastAutocorrectedRaw;
    private String lastAutocorrectedUnicode;
    private long autocorrectTimestampMs;
    private boolean undoAvailable;

    public UndoAutocorrectManager() {
        reset();
    }

    /**
     * Record that an autocorrect just happened.
     */
    public void recordAutocorrect(String raw, String committedUnicode) {
        this.lastAutocorrectedRaw = raw;
        this.lastAutocorrectedUnicode = committedUnicode;
        this.autocorrectTimestampMs = System.currentTimeMillis();
        this.undoAvailable = true;
    }

    /**
     * Check if undo is still available (within time window).
     */
    public boolean canUndo() {
        if (!undoAvailable) return false;
        if (System.currentTimeMillis() - autocorrectTimestampMs > UNDO_WINDOW_MS) {
            reset();
            return false;
        }
        return true;
    }

    /**
     * Get the raw token that was autocorrected (for undo).
     */
    public String undoRaw() {
        return canUndo() ? lastAutocorrectedRaw : null;
    }

    /**
     * Get the Unicode that was committed by autocorrect (for deletion during undo).
     */
    public String undoUnicode() {
        return canUndo() ? lastAutocorrectedUnicode : null;
    }

    /**
     * Close the undo window (user started new action).
     */
    public void reset() {
        lastAutocorrectedRaw = null;
        lastAutocorrectedUnicode = null;
        autocorrectTimestampMs = 0L;
        undoAvailable = false;
    }
}
