package com.student.smartexpense.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import com.student.smartexpense.logic.Money;

import java.util.LinkedHashMap;
import java.util.Map;

/** Horizontal bar chart drawn on a Canvas (no chart library). */
public class CategoryChartView extends View {
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<String, Long> data = new LinkedHashMap<>();
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float row;
    private static final int[] PALETTE = {
            0xFF00897B, 0xFFF57C00, 0xFF5C6BC0, 0xFFEC407A,
            0xFF26A69A, 0xFF8D6E63, 0xFFAB47BC, 0xFF78909C};

    public CategoryChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        row = 56 * density;
        text.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14,
                getResources().getDisplayMetrics()));
        text.setColor(themeColor(context, android.R.attr.textColorPrimary));
        bar.setColor(themeColor(context, android.R.attr.colorPrimary));
        track.setColor(0x22808080);
    }

    private static int themeColor(Context context, int attr) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(attr, value, true);
        return value.resourceId != 0 ? context.getColor(value.resourceId) : value.data;
    }

    public void setData(Map<String, Long> totals) {
        data.clear();
        data.putAll(totals);
        StringBuilder spoken = new StringBuilder("Spending by category. ");
        for (Map.Entry<String, Long> e : totals.entrySet()) {
            spoken.append(e.getKey()).append(' ').append(Money.format(e.getValue())).append(". ");
        }
        setContentDescription(spoken.toString());
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), (int) (row * data.size()));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long max = 1;
        for (long value : data.values()) max = Math.max(max, value);
        float y = 0;
        int index = 0;
        for (Map.Entry<String, Long> e : data.entrySet()) {
            text.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(e.getKey(), 0, y + row * 0.35f, text);
            text.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(Money.format(e.getValue()), getWidth(), y + row * 0.35f, text);
            float width = Math.max(row * 0.1f, getWidth() * (e.getValue() / (float) max));
            canvas.drawRoundRect(0, y + row * 0.5f, getWidth(), y + row * 0.75f,
                    row * 0.12f, row * 0.12f, track);
            bar.setColor(PALETTE[index % PALETTE.length]);
            canvas.drawRoundRect(0, y + row * 0.5f, width, y + row * 0.75f,
                    row * 0.12f, row * 0.12f, bar);
            index++;
            y += row;
        }
    }
}
