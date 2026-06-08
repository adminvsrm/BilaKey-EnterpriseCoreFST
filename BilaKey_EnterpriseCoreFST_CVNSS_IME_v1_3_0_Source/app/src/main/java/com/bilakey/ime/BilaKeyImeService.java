package com.bilakey.ime;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import com.bilakey.engine.CvnssOneWayConverter;
import com.bilakey.keyboard.BilaKeyKeyboardView;
import com.bilakey.keyboard.BilaKeyKey;
import com.bilakey.suggest.Candidate;
import com.bilakey.suggest.SuggestionStripController;
import com.bilakey.theme.ThemeManager;
import java.util.List;

/** Android-facing hub only. Business logic lives below this layer. */
public final class BilaKeyImeService extends InputMethodService implements BilaKeyKeyboardView.Listener {
    private BilaKeyKeyboardView keyboardView;
    private BilaKeyStateMachine state;
    private BilaKeyComposer composer;
    private LastCommitLedger ledger;
    private BilaKeyCommitController commitController;
    private BilaKeyBackspaceController backspaceController;
    private BilaKeyInputLogic inputLogic;
    private SuggestionStripController suggestionStripController;
    private ThemeManager themeManager;

    @Override public void onCreate() {
        super.onCreate();
        state = new BilaKeyStateMachine();
        composer = new BilaKeyComposer();
        ledger = new LastCommitLedger();
        themeManager = new ThemeManager(this);
        CvnssOneWayConverter.getInstance().load(getApplicationContext());
    }

    @Override public View onCreateInputView() {
        keyboardView = new BilaKeyKeyboardView(this);
        keyboardView.setListener(this);
        keyboardView.setStateMachine(state);
        keyboardView.setThemeModel(themeManager.current());
        suggestionStripController = new SuggestionStripController(keyboardView);
        BilaKeyInputConnectionManager icm = new BilaKeyInputConnectionManager(this);
        commitController = new BilaKeyCommitController(icm, state, composer, ledger);
        commitController.setSuggestionSink(new BilaKeyCommitController.SuggestionSink() {
            @Override public void onSuggestions(List<Candidate> candidates) {
                suggestionStripController.show(candidates);
            }
        });
        backspaceController = new BilaKeyBackspaceController(commitController, keyboardView);
        inputLogic = new BilaKeyInputLogic(state, commitController);
        return keyboardView;
    }

    @Override public void onStartInput(EditorInfo attribute, boolean restarting) {
        super.onStartInput(attribute, restarting);
        state.onStartInput(attribute);
        composer.reset();
        ledger.invalidate();
        if (commitController != null) commitController.onStartInput(attribute);
        if (keyboardView != null) keyboardView.invalidateKeyboard();
    }

    @Override public void onFinishInput() {
        super.onFinishInput();
        if (composer != null) composer.reset();
        if (ledger != null) ledger.invalidate();
        if (commitController != null) commitController.onStartInput(null);
    }


    @Override public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd, int candidatesStart, int candidatesEnd) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
        if (commitController != null) {
            commitController.onExternalSelectionChanged(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
        }
        if (keyboardView != null) keyboardView.invalidateKeyboard();
    }

    @Override public void onKey(BilaKeyKey key) {
        if (key != null && key.type == BilaKeyKey.Type.THEME) {
            themeManager.toggle();
            keyboardView.setThemeModel(themeManager.current());
            keyboardView.invalidateKeyboard();
            return;
        }
        if (inputLogic != null) inputLogic.handleKey(key);
        if (keyboardView != null) keyboardView.invalidateKeyboard();
    }

    @Override public void onBackspaceDown() { if (backspaceController != null) backspaceController.pressStart(); }
    @Override public void onBackspaceUp() { if (backspaceController != null) backspaceController.pressEnd(); }
}
