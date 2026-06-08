package com.bilakey.ime;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;

/**
 * Pipeline state machine for BilaKey v1.2.3.
 * Three streams are explicit and isolated:
 * VI = CVNSS4.0 one-way to Unicode, EN = strict ASCII/raw, TE = Telex/VNI reserved stream.
 */
public final class BilaKeyStateMachine {
    public enum InputMode { VI, EN, TE }
    public enum ShiftState { LOWER, SHIFT_ONCE, CAPS_LOCK }
    public enum ImeState {
        IDLE,
        COMPOSING_RAW,
        SHOWING_CANDIDATES,
        COMMITTED_UNICODE,
        AFTER_DELETE_DELIMITER,
        REOPEN_RAW_FOR_EDIT,
        ENG_COMPOSING,
        TE_COMPOSING,
        RAW_CVNSS_COMPOSING
    }

    private InputMode inputMode = InputMode.VI;
    private ShiftState shiftState = ShiftState.LOWER;
    private ImeState imeState = ImeState.IDLE;
    private boolean autoCapsPending = true;
    private boolean sensitiveField;
    private boolean rawAsciiField;
    private long lastShiftTapMs;

    public void onStartInput(EditorInfo info) {
        int type = info == null ? 0 : info.inputType;
        int cls = type & InputType.TYPE_MASK_CLASS;
        int variation = type & InputType.TYPE_MASK_VARIATION;
        sensitiveField = variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                || variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        rawAsciiField = sensitiveField
                || variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                || variation == InputType.TYPE_TEXT_VARIATION_URI
                || cls == InputType.TYPE_CLASS_NUMBER
                || cls == InputType.TYPE_CLASS_PHONE
                || cls == InputType.TYPE_CLASS_DATETIME;
        inputMode = rawAsciiField ? InputMode.EN : InputMode.VI;
        shiftState = ShiftState.LOWER;
        autoCapsPending = !rawAsciiField;
        imeState = ImeState.IDLE;
    }

    public boolean isVietnameseMode() { return inputMode == InputMode.VI && !rawAsciiField; }
    public boolean isEnglishMode() { return inputMode == InputMode.EN || rawAsciiField; }
    public boolean isTeMode() { return inputMode == InputMode.TE && !rawAsciiField; }
    public boolean isSensitiveField() { return sensitiveField; }
    public boolean isRawAsciiField() { return rawAsciiField; }
    public InputMode inputMode() { return inputMode; }
    public ShiftState shiftState() { return shiftState; }
    public ImeState imeState() { return imeState; }
    public void toState(ImeState state) { imeState = state == null ? ImeState.IDLE : state; }

    /** Cycle VI -> EN -> TE -> VI, while protected fields are forced to EN. */
    public void toggleMode() {
        if (rawAsciiField) { inputMode = InputMode.EN; imeState = ImeState.ENG_COMPOSING; return; }
        switch (inputMode) {
            case VI: inputMode = InputMode.EN; imeState = ImeState.ENG_COMPOSING; break;
            case EN: inputMode = InputMode.TE; imeState = ImeState.TE_COMPOSING; break;
            case TE: default: inputMode = InputMode.VI; imeState = ImeState.IDLE; break;
        }
    }

    public String modeLabel() {
        if (rawAsciiField || inputMode == InputMode.EN) return "EN";
        if (inputMode == InputMode.TE) return "TE";
        return "VI";
    }

    public void onShiftTap() {
        long now = System.currentTimeMillis();
        if (now - lastShiftTapMs < 430) {
            shiftState = ShiftState.CAPS_LOCK;
        } else if (shiftState == ShiftState.CAPS_LOCK) {
            shiftState = ShiftState.LOWER;
        } else {
            shiftState = ShiftState.SHIFT_ONCE;
        }
        lastShiftTapMs = now;
    }

    public boolean shouldUppercase() {
        return shiftState == ShiftState.SHIFT_ONCE || shiftState == ShiftState.CAPS_LOCK || autoCapsPending;
    }

    public char applyShift(char c) {
        if (shouldUppercase() && Character.isLetter(c)) return Character.toUpperCase(c);
        return c;
    }

    public void afterLetter() {
        if (shiftState == ShiftState.SHIFT_ONCE) shiftState = ShiftState.LOWER;
        autoCapsPending = false;
    }

    public void afterCommitText(String text) {
        if (text == null || text.isEmpty() || rawAsciiField) return;
        char last = text.charAt(text.length() - 1);
        autoCapsPending = last == '.' || last == '?' || last == '!' || last == '\n';
        imeState = ImeState.COMMITTED_UNICODE;
    }
}
