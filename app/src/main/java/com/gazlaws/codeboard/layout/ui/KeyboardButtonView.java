package com.gazlaws.codeboard.layout.ui;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.util.TypedValue;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;

import com.gazlaws.codeboard.KeyboardPreferences;
import com.gazlaws.codeboard.layout.Box;
import com.gazlaws.codeboard.layout.Key;
import com.gazlaws.codeboard.theme.UiTheme;

public class KeyboardButtonView extends View {

    private static final float PRESSED_SCALE = 0.97f;
    private static final float PRESSED_TRANSLATION_DP = 1.5f;
    private static final long PRESS_ANIMATION_MS = 75L;

    private final Key key;
    private final KeyboardPressListener inputService;
    private final KeyboardPreferences keyboardPreferences;
    private final UiTheme uiTheme;

    private final Handler repeatHandler = new Handler(Looper.getMainLooper());

    private final Runnable repeatRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isPressed || !key.info.isRepeatable
                    || !isAttachedToWindow()) {
                return;
            }

            submitKeyEvent();

            repeatHandler.postDelayed(
                    this,
                    keyboardPreferences.getRepeatInterval());
        }
    };

    private final Paint buttonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint pressedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint roleOverlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int roleOverlayColor = android.graphics.Color.TRANSPARENT;

    private final boolean gradientEnabled;
    private final int gradientStartColor;
    private final int gradientEndColor;

    private final boolean customButtonColorEnabled;
    private final int customButtonColor;

    private final float buttonTransparency;

    private final boolean buttonBlurEnabled;
    private final BlurMaskFilter buttonBlurFilter;

    private LinearGradient cachedGradient;

    private int cachedGradientWidth = -1;
    private int cachedGradientHeight = -1;

    private String currentLabel;

    private boolean isPressed = false;

    private PopupWindow previewPopup;

    public KeyboardButtonView(
            Context context,
            Key key,
            KeyboardPressListener inputService,
            UiTheme uiTheme,
            KeyboardPreferences keyboardPreferences) {
        super(context);

        this.inputService = inputService;
        this.key = key;
        this.uiTheme = uiTheme;
        this.currentLabel = key.info.label;
        this.keyboardPreferences = keyboardPreferences;
        this.textPaint.set(uiTheme.foregroundPaint);

        setOutlineProvider(ViewOutlineProvider.BOUNDS);

        // Cache visual preferences.
        gradientEnabled = keyboardPreferences.isGradientEnabled();
        boolean customGradient = keyboardPreferences.isCustomGradientEnabled();
        gradientStartColor = customGradient
                ? keyboardPreferences.getGradientStartColor()
                : uiTheme.buttonBodyStartColor;
        gradientEndColor = customGradient
                ? keyboardPreferences.getGradientEndColor()
                : uiTheme.buttonBodyEndColor;

        customButtonColorEnabled = keyboardPreferences.isCustomButtonColorEnabled();

        customButtonColor = keyboardPreferences.getCustomButtonColor();

        buttonTransparency = keyboardPreferences.getButtonTransparency();

        buttonBlurEnabled = keyboardPreferences.isButtonBlurEffectEnabled();

        buttonBlurFilter = buttonBlurEnabled
                ? new BlurMaskFilter(
                        uiTheme.defaultBlurRadius,
                        BlurMaskFilter.Blur.NORMAL)
                : null;

        // Key background.
        buttonPaint.setStyle(Paint.Style.FILL);

        buttonPaint.setColor(
                customButtonColorEnabled
                        ? customButtonColor
                        : uiTheme.buttonBodyPaint.getColor());

        buttonPaint.setAlpha(
                Math.round(255 * buttonTransparency));

        // Key outline.
        float density = getResources().getDisplayMetrics().density;

        borderPaint.setStyle(Paint.Style.STROKE);

        borderPaint.setStrokeWidth(
                Math.max(0.6f, 0.65f * density));

        int edgeColor = ColorUtils.blendARGB(
                buttonPaint.getColor(),
                uiTheme.foregroundPaint.getColor(),
                0.12f);

        borderPaint.setColor(
                ColorUtils.setAlphaComponent(edgeColor, 92));

        // Press overlay.
        pressedPaint.setStyle(Paint.Style.FILL);

        pressedPaint.setColor(
                ColorUtils.setAlphaComponent(
                        uiTheme.foregroundPaint.getColor(),
                        22));

        configureKeyStyle();

        if (buttonBlurEnabled) {
            setLayerType(LAYER_TYPE_SOFTWARE, null);
            buttonPaint.setMaskFilter(buttonBlurFilter);
        } else {
            // Let the window's normal hardware acceleration handle drawing.
            // A per-key hardware layer wastes memory on large keyboard layouts.
            setLayerType(LAYER_TYPE_NONE, null);
        }
    }

    // --------------------------------------------------
    // Touch handling
    // --------------------------------------------------

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:

                if (!isPressed) {
                    onPress();
                }

                return true;

            case MotionEvent.ACTION_UP:
                onRelease();
                return true;

            case MotionEvent.ACTION_CANCEL:
                cancelPress();
                return true;

            default:
                return true;
        }
    }

    @Override
    public void layout(int l, int t, int r, int b) {

        Box box = key.box;

        int width = r - l;
        int height = b - t;

        int left = (int) (l + width * box.getLeft());
        int right = (int) (l + width * box.getRight());

        int top = (int) (t + height * box.getTop());
        int bottom = (int) (t + height * box.getBottom());

        super.layout(left, top, right, bottom);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawButtonBody(canvas);
        drawButtonContent(canvas);
    }

    // --------------------------------------------------
    // Lifecycle
    // --------------------------------------------------

    @Override
    protected void onDetachedFromWindow() {
        if (isPressed) {
            cancelPress();
        }

        dismissKeyPreview();
        stopRepeating();

        animate().cancel();
        setScaleX(1f);
        setScaleY(1f);
        setTranslationY(0f);

        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(
            @NonNull View changedView,
            int visibility) {

        super.onVisibilityChanged(changedView, visibility);

        if (visibility != VISIBLE) {
            cancelPress();
        }
    }

    // --------------------------------------------------
    // Key drawing
    // --------------------------------------------------

    private void drawButtonContent(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0f || height <= 0f) return;

        boolean hasLabel = currentLabel != null && !currentLabel.trim().isEmpty();
        Drawable drawable = key.info.icon;
        boolean hasIcon = drawable != null;
        if (!hasLabel && !hasIcon) return;

        float centerX = width * 0.5f;
        float centerY = height * 0.5f;
        float horizontalPadding = Math.max(dp(3), uiTheme.buttonBodyPadding * 1.5f);

        if (hasIcon) {
            float maxIconWidth = Math.max(0f, width - horizontalPadding * 2f);
            float maxIconHeight = hasLabel ? height * 0.48f : height - dp(8);
            float iconSize = Math.max(0f, Math.min(maxIconWidth, maxIconHeight));
            float iconCenterY = hasLabel ? height * 0.29f : centerY;
            int left = Math.round(centerX - iconSize / 2f);
            int top = Math.round(iconCenterY - iconSize / 2f);
            drawable = drawable.mutate();
            drawable.setTint(uiTheme.foregroundPaint.getColor());
            drawable.setBounds(left, top, Math.round(centerX + iconSize / 2f), Math.round(iconCenterY + iconSize / 2f));
            drawable.draw(canvas);
        }

        if (hasLabel) {
            textPaint.setTextSize(uiTheme.foregroundPaint.getTextSize());
            float availableWidth = Math.max(dp(8), width - horizontalPadding * 2f);
            float originalSize = textPaint.getTextSize();
            float measured = textPaint.measureText(currentLabel);
            float minimumSize = dp(8);
            float fittedSize = measured > availableWidth && measured > 0f
                    ? originalSize * availableWidth / measured : originalSize;
            textPaint.setTextSize(Math.max(minimumSize, Math.min(originalSize, fittedSize)));

            String labelToDraw = currentLabel;
            if (textPaint.measureText(labelToDraw) > availableWidth) {
                String ellipsis = "…";
                int keep = textPaint.breakText(labelToDraw, true,
                        Math.max(0f, availableWidth - textPaint.measureText(ellipsis)), null);
                labelToDraw = labelToDraw.substring(0, Math.max(0, keep)) + ellipsis;
            }

            Paint.FontMetrics metrics = textPaint.getFontMetrics();
            float labelCenterY = hasIcon ? height * 0.79f : centerY;
            float baseline = labelCenterY - (metrics.ascent + metrics.descent) * 0.5f;
            canvas.save();
            canvas.clipRect(horizontalPadding, 0f, width - horizontalPadding, height);
            canvas.drawText(labelToDraw, centerX, baseline, textPaint);
            canvas.restore();
        }
    }

    private void configureKeyStyle() {
        String label = key.info.label == null
                ? ""
                : key.info.label.trim().toUpperCase(
                        java.util.Locale.ROOT);

        int foreground = uiTheme.foregroundPaint.getColor();

        int accent = ColorUtils.blendARGB(
                foreground,
                0xFF4F9CFF,
                0.65f);

        if (key.info.isModifier) {
            roleOverlayColor = ColorUtils.setAlphaComponent(
                    accent, 48);

        } else if (label.equals("TAB")
                || label.equals("ESC")
                || label.equals("SYM")
                || label.equals("CTRL")
                || label.equals("CLIP")) {
            roleOverlayColor = ColorUtils.setAlphaComponent(
                    foreground, 20);
        }

        roleOverlayPaint.setStyle(Paint.Style.FILL);
        roleOverlayPaint.setColor(roleOverlayColor);
    }

    private void drawButtonBody(Canvas canvas) {

        float left = uiTheme.buttonBodyPadding;
        float top = uiTheme.buttonBodyPadding;

        float right = getWidth() - uiTheme.buttonBodyPadding;

        float bottom = getHeight() - uiTheme.buttonBodyPadding;

        if (gradientEnabled && !customButtonColorEnabled) {

            int width = getWidth();
            int height = getHeight();

            if (cachedGradient == null
                    || width != cachedGradientWidth
                    || height != cachedGradientHeight) {

                cachedGradient = new LinearGradient(
                        left,
                        top,
                        Math.max(left + 1f, right),
                        Math.max(top + 1f, bottom),
                        gradientStartColor,
                        gradientEndColor,
                        Shader.TileMode.CLAMP);

                cachedGradientWidth = width;
                cachedGradientHeight = height;
            }

            buttonPaint.setShader(cachedGradient);

        } else {

            buttonPaint.setShader(null);
        }

        float radius = uiTheme.buttonBodyBorderRadius;

        canvas.drawRoundRect(
                left,
                top,
                right,
                bottom,
                radius,
                radius,
                buttonPaint);

        if (isPressed) {

            canvas.drawRoundRect(
                    left,
                    top,
                    right,
                    bottom,
                    radius,
                    radius,
                    pressedPaint);
        }

        if (roleOverlayColor != android.graphics.Color.TRANSPARENT
                && !customButtonColorEnabled) {

            canvas.drawRoundRect(
                    left,
                    top,
                    right,
                    bottom,
                    radius,
                    radius,
                    roleOverlayPaint);
        }

        if (uiTheme.enableBorder) {
            float halfStroke = borderPaint.getStrokeWidth() / 2f;
            canvas.drawRoundRect(
                    left + halfStroke,
                    top + halfStroke,
                    right - halfStroke,
                    bottom - halfStroke,
                    Math.max(0f, radius - halfStroke),
                    Math.max(0f, radius - halfStroke),
                    borderPaint);
        }
    }

    // --------------------------------------------------
    // Press and release
    // --------------------------------------------------

    private void onPress() {

        isPressed = true;

        animate().cancel();
        if (isAttachedToWindow() && getVisibility() == VISIBLE) {
            animate()
                .scaleX(PRESSED_SCALE)
                .scaleY(PRESSED_SCALE)
                .translationY(
                        PRESSED_TRANSLATION_DP
                                * getResources().getDisplayMetrics().density)
                .setDuration(PRESS_ANIMATION_MS)
                .start();
        }

        invalidate();

        if (key.info.code != 0) {
            inputService.onPress(key.info.code);
        }

        if (uiTheme.enablePreview) {
            showKeyPreview();
        }

        if (key.info.isRepeatable) {
            startRepeating();
        }

        submitKeyEvent();
    }

    private void onRelease() {

        if (!isPressed) {
            return;
        }

        isPressed = false;

        dismissKeyPreview();

        animate().cancel();
        if (isAttachedToWindow() && getVisibility() == VISIBLE) {
            animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .translationY(0f)
                    .setDuration(PRESS_ANIMATION_MS)
                    .start();
        } else {
            setScaleX(1f);
            setScaleY(1f);
            setTranslationY(0f);
        }

        invalidate();

        if (key.info.code != 0) {
            inputService.onRelease(key.info.code);
        }

        if (key.info.isRepeatable) {
            stopRepeating();
        }
    }

    private void submitKeyEvent() {

        if (key.info.code != 0) {
            inputService.onKey(key.info.code, null);
        }

        if (key.info.outputText != null) {
            inputService.onText(key.info.outputText);
        }
    }

    private void cancelPress() {
        if (!isPressed) return;

        isPressed = false;
        dismissKeyPreview();
        stopRepeating();
        clearAnimation();
        setScaleX(1f);
        setScaleY(1f);
        setTranslationY(0f);
        invalidate();

        if (key.info.code != 0) {
            inputService.onCancel(key.info.code);
        }
    }

    // --------------------------------------------------
    // Key repeat
    // --------------------------------------------------

    private void stopRepeating() {

        repeatHandler.removeCallbacks(repeatRunnable);
    }

    private void startRepeating() {

        stopRepeating();

        repeatHandler.postDelayed(
                repeatRunnable,
                keyboardPreferences.getInitialRepeatDelay());
    }

    // --------------------------------------------------
    // Character preview popup
    // --------------------------------------------------

    private void showKeyPreview() {

        if (!uiTheme.enablePreview
                || currentLabel == null
                || currentLabel.trim().isEmpty()
                || !isAttachedToWindow()) {

            return;
        }

        dismissKeyPreview();

        int popupWidth = Math.max(
                dp(48),
                Math.min(getWidth() + dp(8), dp(88)));

        int popupHeight = dp(54);

        TextView preview = new TextView(getContext());

        preview.setText(currentLabel);

        preview.setTextColor(
                uiTheme.foregroundPaint.getColor());

        preview.setGravity(Gravity.CENTER);

        preview.setSingleLine(true);

        preview.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                Math.max(dp(20), uiTheme.fontHeight * 1.25f));

        preview.setIncludeFontPadding(false);

        int popupColor = customButtonColorEnabled
                ? customButtonColor
                : uiTheme.buttonBodyPaint.getColor();

        GradientDrawable background = new GradientDrawable();

        background.setColor(
                ColorUtils.setAlphaComponent(popupColor, 255));

        background.setCornerRadius(dp(12));

        background.setStroke(
                Math.max(1, dp(1)),
                ColorUtils.setAlphaComponent(
                        uiTheme.foregroundPaint.getColor(),
                        70));

        preview.setBackground(background);

        preview.setElevation(dp(6));

        previewPopup = new PopupWindow(
                preview,
                popupWidth,
                popupHeight,
                false);

        previewPopup.setBackgroundDrawable(background);

        previewPopup.setTouchable(false);
        previewPopup.setFocusable(false);
        previewPopup.setOutsideTouchable(false);
        previewPopup.setClippingEnabled(false);

        int[] location = new int[2];

        getLocationInWindow(location);

        int x = location[0]
                + (getWidth() - popupWidth) / 2;

        int y = location[1]
                - popupHeight
                - dp(5);

        try {

            previewPopup.showAtLocation(
                    getRootView(),
                    Gravity.TOP | Gravity.LEFT,
                    x,
                    y);

        } catch (RuntimeException ignored) {

            previewPopup = null;
        }
    }

    private void dismissKeyPreview() {

        if (previewPopup != null) {

            if (previewPopup.isShowing()) {
                previewPopup.dismiss();
            }

            previewPopup = null;
        }
    }

    private int dp(float value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density);
    }

    // --------------------------------------------------
    // Modifier methods
    // --------------------------------------------------

    public void applyShiftModifier(boolean shiftPressed) {

        if (key.info.onShiftLabel != null) {

            String nextLabel = shiftPressed
                    ? key.info.onShiftLabel
                    : key.info.label;

            setCurrentLabel(nextLabel);
        }
    }

    public void applyCtrlModifier(boolean ctrlPressed) {

        if (key.info.onCtrlLabel != null) {

            String nextLabel = ctrlPressed
                    ? key.info.onCtrlLabel
                    : key.info.label;

            setCurrentLabel(nextLabel);
        }
    }

    public void setCurrentLabel(String label) {

        currentLabel = label;

        invalidate();
    }
}
