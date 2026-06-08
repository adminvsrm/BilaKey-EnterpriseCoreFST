package com.bilakey.keyboard;

import android.content.Context;
import com.bilakey.ime.BilaKeyStateMachine;
import com.bilakey.suggest.Candidate;
import com.bilakey.util.DeviceProfile;
import java.util.ArrayList;
import java.util.List;

public final class BilaKeyLayoutEngine {
    public static final int SUGGESTION_ROW = 0;
    private final Context context;
    private final BilaKeySafeInsets safeInsets = new BilaKeySafeInsets();
    private final ArrayList<BilaKeyKey> keys = new ArrayList<>();
    private int measuredHeight;

    public BilaKeyLayoutEngine(Context context) { this.context = context; }
    public List<BilaKeyKey> keys() { return keys; }
    public int measuredHeight() { return measuredHeight; }

    public void build(int width, int height, android.view.View view, BilaKeyStateMachine state, List<Candidate> suggestions) {
        keys.clear();
        DeviceProfile dp = DeviceProfile.from(context);
        int side = dp.dp(dp.samsung ? 7 : 5);
        int gap = dp.dp(dp.compact ? 3 : 4);
        int bottom = safeInsets.bottomInset(view) + dp.dp(dp.samsung ? 14 : 10);
        int suggestionH = dp.dp(dp.compact ? 32 : 36);
        int keyH = dp.dp(dp.landscape ? 38 : (dp.compact ? 42 : 46));
        int top = dp.dp(4);

        addSuggestionRow(suggestions, side, top, width - side * 2, suggestionH, gap);
        int y = top + suggestionH + gap;
        addRow("1234567890", BilaKeyKey.Type.NUMBER, side, y, width - side * 2, keyH, gap);
        y += keyH + gap;
        addRow("qwertyuiop", BilaKeyKey.Type.CHAR, side, y, width - side * 2, keyH, gap);
        y += keyH + gap;
        addRow("asdfghjkl", BilaKeyKey.Type.CHAR, side + (width / 22), y, width - side * 2 - (width / 11), keyH, gap);
        y += keyH + gap;
        addShiftRow(state, side, y, width - side * 2, keyH, gap);
        y += keyH + gap;
        addBottomRow(state, side, y, width - side * 2, keyH, gap);
        measuredHeight = y + keyH + bottom;
    }

    private void addSuggestionRow(List<Candidate> suggestions, int x, int y, int w, int h, int gap) {
        if (suggestions == null || suggestions.isEmpty()) return;
        int count = Math.min(4, suggestions.size());
        int cw = (w - gap * (count - 1)) / count;
        for (int i = 0; i < count; i++) {
            BilaKeyKey k = new BilaKeyKey(suggestions.get(i).text, BilaKeyKey.Type.SUGGESTION);
            k.payload = suggestions.get(i);
            k.bounds.set(x + i * (cw + gap), y, x + i * (cw + gap) + cw, y + h);
            keys.add(k);
        }
    }

    private void addRow(String labels, BilaKeyKey.Type type, int x, int y, int w, int h, int gap) {
        int n = labels.length();
        int kw = (w - gap * (n - 1)) / n;
        for (int i = 0; i < n; i++) {
            BilaKeyKey k = new BilaKeyKey(String.valueOf(labels.charAt(i)), type);
            k.bounds.set(x + i * (kw + gap), y, x + i * (kw + gap) + kw, y + h);
            keys.add(k);
        }
    }

    private void addShiftRow(BilaKeyStateMachine state, int x, int y, int w, int h, int gap) {
        String letters = "zxcvbnm";
        float shiftW = 1.35f, backW = 1.55f;
        float totalWeight = shiftW + backW + letters.length();
        int unit = Math.round((w - gap * (letters.length() + 1)) / totalWeight);
        int cx = x;
        BilaKeyKey shift = new BilaKeyKey(state.shiftState() == BilaKeyStateMachine.ShiftState.CAPS_LOCK ? "⇪" : "⇧", BilaKeyKey.Type.SHIFT);
        shift.bounds.set(cx, y, cx + unit * shiftW, y + h); keys.add(shift); cx += unit * shiftW + gap;
        for (int i = 0; i < letters.length(); i++) {
            String label = String.valueOf(letters.charAt(i));
            if (state.shouldUppercase()) label = label.toUpperCase();
            BilaKeyKey k = new BilaKeyKey(label, BilaKeyKey.Type.CHAR);
            k.bounds.set(cx, y, cx + unit, y + h); keys.add(k); cx += unit + gap;
        }
        BilaKeyKey bk = new BilaKeyKey("⌫", BilaKeyKey.Type.BACKSPACE);
        bk.bounds.set(cx, y, x + w, y + h); keys.add(bk);
    }

    private void addBottomRow(BilaKeyStateMachine state, int x, int y, int w, int h, int gap) {
        String[] labels = {"123", "☺", state.modeLabel(), "CVNSS→VI", ".", "↵", "☾"};
        BilaKeyKey.Type[] types = {BilaKeyKey.Type.SYMBOLS, BilaKeyKey.Type.EMOJI, BilaKeyKey.Type.MODE, BilaKeyKey.Type.SPACE, BilaKeyKey.Type.PUNCT, BilaKeyKey.Type.ENTER, BilaKeyKey.Type.THEME};
        float[] weights = {1.0f, .9f, 1.05f, 3.6f, .75f, 1.05f, .9f};
        float total = 0; for (float f : weights) total += f;
        int available = w - gap * (labels.length - 1);
        int cx = x;
        for (int i = 0; i < labels.length; i++) {
            int kw = i == labels.length - 1 ? x + w - cx : Math.round(available * (weights[i] / total));
            BilaKeyKey k = new BilaKeyKey(labels[i], types[i]);
            k.bounds.set(cx, y, cx + kw, y + h); keys.add(k); cx += kw + gap;
        }
    }
}
