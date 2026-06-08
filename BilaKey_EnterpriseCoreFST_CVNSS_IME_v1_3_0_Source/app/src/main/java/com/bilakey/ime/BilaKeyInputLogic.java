package com.bilakey.ime;

import com.bilakey.keyboard.BilaKeyKey;
import com.bilakey.suggest.Candidate;

/** Small dispatcher: it does not convert and does not commit by itself. */
public final class BilaKeyInputLogic {
    private final BilaKeyStateMachine state;
    private final BilaKeyCommitController commit;

    public BilaKeyInputLogic(BilaKeyStateMachine state, BilaKeyCommitController commit) {
        this.state = state;
        this.commit = commit;
    }

    public void handleKey(BilaKeyKey key) {
        if (key == null) return;
        switch (key.type) {
            case CHAR: commit.handleCharacter(key.outputChar()); break;
            case NUMBER: commit.handleDirectText(String.valueOf(key.outputChar())); break;
            case SPACE: commit.handleSpace(); break;
            case PUNCT: commit.handlePunctuation(key.label.charAt(0)); break;
            case ENTER: commit.handleEnter(); break;
            case SHIFT: state.onShiftTap(); break;
            case MODE:
                commit.prepareForModeSwitch();
                state.toggleMode();
                commit.refreshSuggestions();
                break;
            case SUGGESTION: commit.commitSuggestion((Candidate) key.payload); break;
            case SYMBOLS: commit.handleDirectText(" "); break; // v1.2.3 keeps symbol panel disabled; no-op-safe.
            case EMOJI: commit.handleDirectText("☺"); break;
            case THEME: break;
            default: break;
        }
    }
}
