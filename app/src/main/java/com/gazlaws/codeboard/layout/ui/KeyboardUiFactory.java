package com.gazlaws.codeboard.layout.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import com.gazlaws.codeboard.layout.Key;
import com.gazlaws.codeboard.theme.ThemeDefinitions;
import com.gazlaws.codeboard.theme.ThemeInfo;
import com.gazlaws.codeboard.theme.UiTheme;
import com.gazlaws.codeboard.KeyboardPreferences;

import java.util.Collection;

public class KeyboardUiFactory {

    private final KeyboardPressListener inputService;
    private final KeyboardPreferences keyboardPreferences;
    public ThemeInfo theme = ThemeDefinitions.Default();

    public KeyboardUiFactory(KeyboardPressListener inputService, KeyboardPreferences keyboardPreferences) { // Modify constructor
        this.inputService = inputService;
        this.keyboardPreferences = keyboardPreferences; 
    }

    public KeyboardLayoutView createKeyboardView(Context context, Collection<Key> keys){
        UiTheme uiTheme = UiTheme.buildFromInfo(this.theme, this.keyboardPreferences); // Pass keyboardPreferences
        KeyboardLayoutView layout = createKeyGroupView(context, uiTheme);
        for (Key key : keys){
            View view = createKeyView(context, key, uiTheme);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            layout.addView(view, params);
        }
        return layout;
    }

    private KeyboardLayoutView createKeyGroupView(Context context, UiTheme uiTheme){
        return new KeyboardLayoutView(context, uiTheme);
    }

    private KeyboardButtonView createKeyView(Context context, Key key, UiTheme uiTheme) {
        KeyboardButtonView view = new KeyboardButtonView(context, key, inputService, uiTheme, keyboardPreferences);
        return view;
    }
}
