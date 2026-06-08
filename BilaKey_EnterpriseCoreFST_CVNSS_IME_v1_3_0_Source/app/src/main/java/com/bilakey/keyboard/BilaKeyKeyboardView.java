package com.bilakey.keyboard;

import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import com.bilakey.ime.BilaKeyStateMachine;
import com.bilakey.suggest.Candidate;
import com.bilakey.theme.BuiltinThemes;
import com.bilakey.theme.ThemeModel;
import java.util.ArrayList;
import java.util.List;

public final class BilaKeyKeyboardView extends View implements BilaKeyTouchProcessor.Listener {
    public interface Listener { void onKey(BilaKeyKey key); void onBackspaceDown(); void onBackspaceUp(); }
    private final BilaKeyLayoutEngine layoutEngine;
    private final BilaKeyCanvasRenderer renderer = new BilaKeyCanvasRenderer();
    private final BilaKeyTouchProcessor touch = new BilaKeyTouchProcessor();
    private Listener listener;
    private BilaKeyStateMachine state;
    private ThemeModel theme = BuiltinThemes.light();
    private List<Candidate> suggestions = new ArrayList<>();

    public BilaKeyKeyboardView(Context context) {
        super(context);
        layoutEngine = new BilaKeyLayoutEngine(context);
        setFocusable(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }
    public void setListener(Listener listener) { this.listener = listener; }
    public void setStateMachine(BilaKeyStateMachine state) { this.state = state; }
    public void setThemeModel(ThemeModel theme) { this.theme = theme; }
    public void setSuggestions(List<Candidate> suggestions) { this.suggestions = suggestions == null ? new ArrayList<Candidate>() : suggestions; invalidateKeyboard(); }
    public void invalidateKeyboard() { requestLayout(); invalidate(); }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        layoutEngine.build(w, MeasureSpec.getSize(heightSpec), this, state, suggestions);
        setMeasuredDimension(w, layoutEngine.measuredHeight());
    }
    @Override protected void onDraw(Canvas canvas) { renderer.draw(canvas, layoutEngine.keys(), theme); }
    @Override public boolean onTouchEvent(MotionEvent event) { return touch.onTouch(event, layoutEngine.keys(), this); }

    @Override public void onKey(BilaKeyKey key) { if (listener != null) listener.onKey(key); }
    @Override public void onBackspaceDown() { if (listener != null) listener.onBackspaceDown(); }
    @Override public void onBackspaceUp() { if (listener != null) listener.onBackspaceUp(); }
}
