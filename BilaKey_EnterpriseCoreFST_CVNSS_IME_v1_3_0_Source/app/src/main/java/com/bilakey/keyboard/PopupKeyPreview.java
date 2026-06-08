package com.bilakey.keyboard;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import com.bilakey.theme.ThemeModel;

/**
 * Popup key preview drawn as Canvas overlay inside BilaKeyKeyboardView.
 *
 * Status: Scaffolded
 * Default: ON
 *
 * Shows a magnified key label above the pressed key during ACTION_DOWN.
 * Dismissed on ACTION_UP or ACTION_CANCEL.
 * Does not create an Android system popup window.
 * No allocation in draw path (reuses fields).
 */
public final class PopupKeyPreview {

    private static final float POPUP_SCALE = 1.4f;
    private static final float POPUP_CORNER_RADIUS = 16f;
    private static final float POPUP_OFFSET_Y = -12f;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF popupRect = new RectF();

    private boolean visible;
    private BilaKeyKey activeKey;
    private boolean enabled = true;

    public PopupKeyPreview() {
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }

    /**
     * Show popup for the given key.
     */
    public void show(BilaKeyKey key) {
        if (!enabled || key == null) return;
        // Don't popup for utility keys
        if (key.type == BilaKeyKey.Type.SPACE
                || key.type == BilaKeyKey.Type.BACKSPACE
                || key.type == BilaKeyKey.Type.SHIFT
                || key.type == BilaKeyKey.Type.ENTER
                || key.type == BilaKeyKey.Type.MODE
                || key.type == BilaKeyKey.Type.THEME) {
            return;
        }
        activeKey = key;
        visible = true;
    }

    /**
     * Hide popup.
     */
    public void hide() {
        visible = false;
        activeKey = null;
    }

    /**
     * Draw popup overlay on the keyboard canvas.
     * Call this AFTER drawing all keys.
     */
    public void draw(Canvas canvas, ThemeModel theme) {
        if (!visible || activeKey == null || canvas == null || theme == null) return;

        RectF keyBounds = activeKey.bounds;
        float popupW = keyBounds.width() * POPUP_SCALE;
        float popupH = keyBounds.height() * POPUP_SCALE;
        float cx = keyBounds.centerX();
        float top = keyBounds.top - popupH + POPUP_OFFSET_Y;

        // Clamp to canvas bounds
        if (top < 0) top = 0;
        float left = cx - popupW / 2f;
        if (left < 0) left = 0;
        float right = left + popupW;
        if (right > canvas.getWidth()) {
            right = canvas.getWidth();
            left = right - popupW;
        }

        popupRect.set(left, top, right, top + popupH);

        // Draw background
        bgPaint.setColor(theme.keyBackground);
        bgPaint.setShadowLayer(8f, 0f, 4f, 0x44000000);
        canvas.drawRoundRect(popupRect, POPUP_CORNER_RADIUS, POPUP_CORNER_RADIUS, bgPaint);

        // Draw label
        textPaint.setColor(theme.textColor);
        textPaint.setTextSize(popupH * 0.5f);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textY = popupRect.centerY() - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(activeKey.label, popupRect.centerX(), textY, textPaint);
    }

    public boolean isVisible() { return visible; }
}
