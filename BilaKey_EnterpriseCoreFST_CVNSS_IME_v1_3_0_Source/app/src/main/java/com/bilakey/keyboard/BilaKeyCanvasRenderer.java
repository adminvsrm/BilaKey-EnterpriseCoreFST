package com.bilakey.keyboard;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import com.bilakey.theme.ThemeModel;
import java.util.List;

public final class BilaKeyCanvasRenderer {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint.FontMetrics fm = new Paint.FontMetrics();

    public void draw(Canvas canvas, List<BilaKeyKey> keys, ThemeModel theme) {
        canvas.drawColor(theme.background);
        for (BilaKeyKey k : keys) drawKey(canvas, k, theme);
    }
    private void drawKey(Canvas c, BilaKeyKey k, ThemeModel theme) {
        RectF b = k.bounds;
        paint.setColor(k.type == BilaKeyKey.Type.SUGGESTION ? theme.suggestionBackground : theme.keyBackground);
        c.drawRoundRect(b, 14, 14, paint);
        text.setColor(theme.textColor);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(k.type == BilaKeyKey.Type.SPACE ? 30f : (k.type == BilaKeyKey.Type.SUGGESTION ? 31f : 35f));
        text.getFontMetrics(fm);
        float cy = b.centerY() - (fm.ascent + fm.descent) / 2f;
        c.drawText(k.label, b.centerX(), cy, text);
    }
}
