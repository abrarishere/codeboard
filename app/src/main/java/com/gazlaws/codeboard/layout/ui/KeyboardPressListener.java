package com.gazlaws.codeboard.layout.ui;

import android.inputmethodservice.KeyboardView;

/** Keyboard action listener with an explicit cancellation callback. */
public interface KeyboardPressListener extends KeyboardView.OnKeyboardActionListener {
    void onCancel(int primaryCode);
}
