package com.bilakey.ime;

import android.view.inputmethod.EditorInfo;
import com.bilakey.engine.CvnssOneWayConverter;
import com.bilakey.suggest.Candidate;
import com.bilakey.suggest.CandidateRouter;
import java.util.Collections;
import com.bilakey.util.UnicodeUtils;
import java.util.List;

/**
 * Commit transaction layer. Policy: raw CVNSS stays in composing; Unicode lives
 * in candidate strip and is committed only at a boundary: Space, punctuation,
 * Enter or explicit candidate selection.
 */
public final class BilaKeyCommitController {
    public interface SuggestionSink { void onSuggestions(List<Candidate> candidates); }

    private final BilaKeyInputConnectionManager icm;
    private final BilaKeyStateMachine state;
    private final BilaKeyComposer composer;
    private final LastCommitLedger ledger;
    private final CvnssOneWayConverter converter = CvnssOneWayConverter.getInstance();
    private final CandidateRouter candidateRouter = new CandidateRouter();
    private SuggestionSink suggestionSink;

    public BilaKeyCommitController(
            BilaKeyInputConnectionManager icm,
            BilaKeyStateMachine state,
            BilaKeyComposer composer,
            LastCommitLedger ledger) {
        this.icm = icm;
        this.state = state;
        this.composer = composer;
        this.ledger = ledger;
    }

    public void setSuggestionSink(SuggestionSink sink) { this.suggestionSink = sink; }

    public void onStartInput(EditorInfo info) {
        composer.reset();
        ledger.invalidate();
        state.toState(BilaKeyStateMachine.ImeState.IDLE);
        updateSuggestions();
        icm.finishComposing();
    }

    public boolean hasRawBuffer() { return composer.isComposing(); }

    public void refreshSuggestions() { updateSuggestions(); }

    /** Commit text that must bypass CVNSS composing, e.g. number row or safe actions. */
    public void handleDirectText(String text) {
        if (text == null || text.isEmpty()) return;
        if (composer.isComposing()) {
            // Direct keys end the raw token safely before emitting the direct text.
            commitCurrentToken("", false);
        }
        icm.commit(text);
        state.afterCommitText(text);
        ledger.invalidate();
        updateSuggestions();
    }

    /**
     * Mode switching is a transaction boundary. Never leave active composing raw
     * while toggling VI/EN; preserve visible raw text instead of converting it blindly.
     */
    public void prepareForModeSwitch() {
        if (!composer.isComposing()) {
            ledger.invalidate();
            return;
        }
        String raw = composer.raw();
        composer.reset();
        icm.beginBatchEdit();
        icm.commit(raw);
        icm.finishComposing();
        icm.endBatchEdit();
        ledger.invalidate();
        updateSuggestions();
    }

    public void onExternalSelectionChanged(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd, int candidatesStart, int candidatesEnd) {
        boolean selectionActuallyMoved = oldSelStart != newSelStart || oldSelEnd != newSelEnd;
        if (!selectionActuallyMoved) return;
        boolean cursorInsideComposing = composer.isComposing()
                && candidatesStart >= 0
                && candidatesEnd >= candidatesStart
                && newSelStart >= candidatesStart
                && newSelStart <= candidatesEnd
                && newSelEnd == newSelStart;
        if (!cursorInsideComposing) {
            composer.reset();
            ledger.invalidate();
            icm.finishComposing();
            state.toState(BilaKeyStateMachine.ImeState.IDLE);
            updateSuggestions();
        }
    }

    public void handleCharacter(char c) {
        if (state.isRawAsciiField() || !state.isVietnameseMode()) {
            c = state.applyShift(c);
            icm.commit(String.valueOf(c));
            state.afterLetter();
            ledger.invalidate();
            return;
        }
        c = state.applyShift(c);
        composer.append(c, BilaKeyComposer.TokenType.CVNSS_RAW);
        icm.setComposing(composer.raw());
        state.afterLetter();
        state.toState(BilaKeyStateMachine.ImeState.SHOWING_CANDIDATES);
        updateSuggestions();
    }

    public void handleSpace() {
        if (!composer.isComposing()) {
            icm.commit(" ");
            state.afterCommitText(" ");
            return;
        }
        commitCurrentToken(" ", true);
    }

    public void handleEnter() {
        if (composer.isComposing()) commitCurrentToken("\n", false);
        else icm.commit("\n");
        state.afterCommitText("\n");
    }

    public void handlePunctuation(char p) {
        String delimiter = String.valueOf(p);
        if (composer.isComposing()) commitCurrentToken(delimiter, false);
        else icm.commit(delimiter);
        state.afterCommitText(delimiter);
    }

    public void commitSuggestion(Candidate c) {
        if (c == null) return;
        if (composer.isComposing()) {
            String raw = composer.raw();
            composer.reset();
            icm.beginBatchEdit();
            icm.commit(c.text); // replaces active composing text
            icm.finishComposing();
            icm.endBatchEdit();
            ledger.save(raw, c.text, "", false);
            state.afterCommitText(c.text);
            updateSuggestions();
        }
    }

    private void commitCurrentToken(String delimiter, boolean canReopenAfterSpace) {
        String raw = composer.raw();
        Candidate out = state.isVietnameseMode() ? converter.convert(raw) : Candidate.raw(raw);
        composer.reset();
        icm.beginBatchEdit();
        icm.commit(out.text + delimiter); // commitText replaces current composing raw
        icm.finishComposing();
        icm.endBatchEdit();
        ledger.save(raw, out.text, delimiter, canReopenAfterSpace);
        state.afterCommitText(out.text + delimiter);
        updateSuggestions();
    }

    public boolean handleBackspaceOnce() {
        return handleBackspaceOnce(true);
    }

    public boolean handleBackspaceOnce(boolean allowReopenRaw) {
        CharSequence selected = icm.selectedText();
        if (selected != null && selected.length() > 0) {
            icm.clearSelectionByCommit();
            composer.reset();
            ledger.invalidate();
            updateSuggestions();
            return true;
        }
        if (composer.isComposing()) {
            composer.deleteBeforeCursor();
            if (composer.isComposing()) {
                icm.setComposing(composer.raw());
                state.toState(BilaKeyStateMachine.ImeState.COMPOSING_RAW);
            } else {
                icm.finishComposing();
                state.toState(BilaKeyStateMachine.ImeState.IDLE);
            }
            updateSuggestions();
            return true;
        }
        if (allowReopenRaw && tryReopenLastToken()) return true;
        ledger.invalidate();
        icm.deleteBeforeCursor(1);
        return true;
    }

    private boolean tryReopenLastToken() {
        if (!ledger.valid() || ledger.ageMs() > 30000L) { ledger.invalidate(); return false; }
        CharSequence before = icm.beforeCursor(Math.max(96, ledger.unicodeUtf16Length() + ledger.delimiterUtf16Length() + 4));
        String s = UnicodeUtils.nfc(before == null ? "" : before.toString());
        if (ledger.isCommitted() && ledger.hasDelimiter() && s.endsWith(ledger.delimiter())) {
            icm.deleteBeforeCursor(ledger.delimiterUtf16Length());
            ledger.markDelimiterDeleted();
            state.toState(BilaKeyStateMachine.ImeState.AFTER_DELETE_DELIMITER);
            return true;
        }
        if (ledger.isDelimiterDeleted() && s.endsWith(ledger.unicode())) {
            icm.deleteBeforeCursor(ledger.unicodeUtf16Length());
            composer.setRawForReopen(ledger.raw());
            icm.setComposing(composer.raw());
            ledger.invalidate();
            state.toState(BilaKeyStateMachine.ImeState.REOPEN_RAW_FOR_EDIT);
            updateSuggestions();
            return true;
        }
        ledger.invalidate();
        return false;
    }

    private void updateSuggestions() {
        if (suggestionSink == null) return;
        if (!composer.isComposing()) { suggestionSink.onSuggestions(Collections.emptyList()); return; }
        suggestionSink.onSuggestions(candidateRouter.suggestions(composer.raw(), state.isVietnameseMode(), state.isSensitiveField(), 4));
    }
}
