
package com.gazlaws.codeboard.layout.ui;

import android.content.Context;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;

import com.gazlaws.codeboard.theme.UiTheme;

public class KeyboardLayoutView extends ViewGroup {

    private final UiTheme uiTheme;

    public KeyboardLayoutView(Context context, UiTheme uiTheme) {
        super(context);

        this.uiTheme = uiTheme;

        setBackgroundColor(uiTheme.backgroundColor);
        setClipChildren(false);
        setClipToPadding(false);
        setWillNotDraw(false);
    }

    @Override
    protected void onMeasure(
            int widthMeasureSpec,
            int heightMeasureSpec) {

        DisplayMetrics metrics = getResources().getDisplayMetrics();

        int screenWidth = metrics.widthPixels;
        int screenHeight = metrics.heightPixels;

        boolean portrait = screenHeight >= screenWidth;

        float keyboardSize = portrait
                ? uiTheme.portraitSize
                : uiTheme.landscapeSize;

        int desiredWidth = screenWidth;

        int desiredHeight = Math.round(
                screenHeight * keyboardSize);

        int width = resolveDimension(
                desiredWidth,
                widthMeasureSpec);

        int height = resolveDimension(
                desiredHeight,
                heightMeasureSpec);

        setMeasuredDimension(width, height);

        int childWidthSpec = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY);
        int childHeightSpec = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY);
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(childWidthSpec, childHeightSpec);
        }
    }

    private int resolveDimension(
            int desiredSize,
            int measureSpec) {

        int mode = MeasureSpec.getMode(measureSpec);
        int size = MeasureSpec.getSize(measureSpec);

        if (mode == MeasureSpec.EXACTLY) {
            return size;
        }

        if (mode == MeasureSpec.AT_MOST) {
            return Math.min(desiredSize, size);
        }

        return desiredSize;
    }

    @Override
    protected void onLayout(
            boolean changed,
            int l,
            int t,
            int r,
            int b) {

        int contentWidth = r - l
                - getPaddingLeft()
                - getPaddingRight();

        int contentHeight = b - t
                - getPaddingTop()
                - getPaddingBottom();

        int childLeft = getPaddingLeft();
        int childTop = getPaddingTop();

        int childRight = childLeft + contentWidth;
        int childBottom = childTop + contentHeight;

        final int count = getChildCount();

        for (int i = 0; i < count; i++) {

            View child = getChildAt(i);

            child.layout(
                    childLeft,
                    childTop,
                    childRight,
                    childBottom);
        }
    }

    public void applyShiftModifier(boolean shiftPressed) {

        final int count = getChildCount();

        for (int i = 0; i < count; i++) {

            View child = getChildAt(i);

            if (child instanceof KeyboardButtonView) {

                ((KeyboardButtonView) child)
                        .applyShiftModifier(shiftPressed);
            }
        }
    }

    public void applyCtrlModifier(boolean ctrlPressed) {

        final int count = getChildCount();

        for (int i = 0; i < count; i++) {

            View child = getChildAt(i);

            if (child instanceof KeyboardButtonView) {

                ((KeyboardButtonView) child)
                        .applyCtrlModifier(ctrlPressed);
            }
        }
    }
}
