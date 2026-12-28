package com.gazlaws.codeboard;

import android.app.AlertDialog;
import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Build;
import android.provider.Settings;
import android.text.InputType;
import android.view.inputmethod.InputMethodManager;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SeekBarPreference;
import androidx.preference.SwitchPreferenceCompat;
import androidx.core.content.ContextCompat;

import com.github.evilbunny2008.androidmaterialcolorpickerdialog.ColorPicker;
import com.github.evilbunny2008.androidmaterialcolorpickerdialog.ColorPickerCallback;
import com.gazlaws.codeboard.theme.IOnFocusListenable;
import com.gazlaws.codeboard.theme.ThemeDefinitions;
import com.gazlaws.codeboard.theme.ThemeInfo;

import static android.provider.Settings.Secure.DEFAULT_INPUT_METHOD;

public class SettingsFragment extends PreferenceFragmentCompat implements IOnFocusListenable {

    private KeyboardPreferences keyboardPreferences;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);
        keyboardPreferences = new KeyboardPreferences(requireActivity());
        configureNumericFields();
        configureThemeControls();
        configureAppearanceControls();
        configureNotificationPermission();
        configureSummaries();

        Bundle args = getArguments();
        if (args != null && args.getInt("notification") == 1) {
            scrollToPreference("notification");
        }

        if (keyboardPreferences.isFirstStart()) {
            keyboardPreferences.setFirstStart(false);
            startActivity(new Intent(requireActivity(), IntroActivity.class));
        }
    }

    private void configureNumericFields() {
        String[] keys = {"vibrate_ms", "font_size", "size_portrait", "size_landscape",
                "sound_volume", "repeat_interval", "initial_repeat_delay", "spacebar_layout_index"};
        for (String key : keys) {
            EditTextPreference preference = findPreference(key);
            if (preference == null) continue;
            preference.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() {
                @Override
                public void onBindEditText(@NonNull EditText editText) {
                    editText.setInputType(InputType.TYPE_CLASS_NUMBER);
                    editText.setSelectAllOnFocus(true);
                }
            });
        }
    }

    private void configureThemeControls() {
        ListPreference theme = findPreference("theme");
        SwitchPreferenceCompat customTheme = findPreference("custom_theme");
        Preference bgColor = findPreference("bg_colour_picker");
        Preference fgColor = findPreference("fg_colour_picker");
        if (theme != null) {
            theme.setEnabled(customTheme == null || !customTheme.isChecked());
            theme.setOnPreferenceChangeListener((preference, value) -> {
                int index;
                try { index = Integer.parseInt(String.valueOf(value)); }
                catch (NumberFormatException ex) { return false; }
                if (index < 0 || index >= getResources().getStringArray(R.array.Themes).length) return false;
                setThemeByIndex(index);
                if (customTheme != null) customTheme.setChecked(false);
                SwitchPreferenceCompat customGradient = findPreference("custom_gradient_enabled");
                if (customGradient != null) customGradient.setChecked(false);
                return true;
            });
        }
        if (customTheme != null) {
            customTheme.setOnPreferenceChangeListener((preference, value) -> {
                if (theme != null) theme.setEnabled(!(Boolean) value);
                return true;
            });
        }
        if (bgColor != null) bgColor.setOnPreferenceClickListener(p -> { openColourPicker("bg_colour_picker"); return true; });
        if (fgColor != null) fgColor.setOnPreferenceClickListener(p -> { openColourPicker("fg_colour_picker"); return true; });

        SwitchPreferenceCompat gradient = findPreference("gradient_enabled");
        SwitchPreferenceCompat customGradient = findPreference("custom_gradient_enabled");
        Preference gradientStart = findPreference("gradient_start_color_picker");
        Preference gradientEnd = findPreference("gradient_end_color_picker");
        if (gradient != null) {
            gradient.setOnPreferenceChangeListener((preference, value) -> {
                keyboardPreferences.setGradientEnabled((Boolean) value);
                if (customGradient != null) customGradient.setEnabled((Boolean) value);
                return true;
            });
        }
        if (customGradient != null) {
            customGradient.setEnabled(gradient != null && gradient.isChecked());
        }
        if (gradientStart != null) gradientStart.setOnPreferenceClickListener(p -> { openColourPicker("gradient_start_color"); return true; });
        if (gradientEnd != null) gradientEnd.setOnPreferenceClickListener(p -> { openColourPicker("gradient_end_color"); return true; });

        SwitchPreferenceCompat customButton = findPreference("custom_button_color_enabled");
        Preference buttonColor = findPreference("button_color_picker");
        if (customButton != null && buttonColor != null) {
            buttonColor.setEnabled(customButton.isChecked());
            customButton.setOnPreferenceChangeListener((preference, value) -> {
                buttonColor.setEnabled((Boolean) value);
                return true;
            });
            buttonColor.setOnPreferenceClickListener(p -> { openColourPicker("button_color_picker"); return true; });
        }
    }

    private void configureAppearanceControls() {
        bindPercentPreference("button_transparency");
        bindPercentPreference("bg_transparency");
        bindPercentPreference("spacebar_size");

        SwitchPreferenceCompat backgroundBlur = findPreference("bg_blur_effect");
        if (backgroundBlur != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            backgroundBlur.setEnabled(false);
            backgroundBlur.setSummary("Requires Android 12 or later");
        }
    }

    private void bindPercentPreference(String key) {
        SeekBarPreference preference = findPreference(key);
        if (preference == null) return;
        preference.setShowSeekBarValue(true);
        preference.setOnPreferenceChangeListener((p, value) -> {
            int amount = (Integer) value;
            if ("button_transparency".equals(key)) keyboardPreferences.setButtonTransparency(amount / 100f);
            else if ("bg_transparency".equals(key)) keyboardPreferences.setBgTransparency(amount / 100f);
            else keyboardPreferences.setSpaceBarSize(amount);
            p.setSummary("spacebar_size".equals(key) ? amount + " / 100" : amount + "%");
            return true;
        });
        int initial = "button_transparency".equals(key) ? Math.round(keyboardPreferences.getButtonTransparency() * 100)
                : "bg_transparency".equals(key) ? Math.round(keyboardPreferences.getBgTransparency() * 100)
                : keyboardPreferences.getSpaceBarSize();
        preference.setSummary("spacebar_size".equals(key) ? initial + " / 100" : initial + "%");
    }

    private void configureNotificationPermission() {
        SwitchPreferenceCompat notification = findPreference("notification");
        if (notification == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;

        notification.setOnPreferenceChangeListener((preference, value) -> {
            if (Boolean.TRUE.equals(value)
                    && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 41);
            }
            return true;
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != 41 || !isAdded()) return;

        boolean granted = grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        if (!granted) {
            keyboardPreferences.setNotification(false);
            SwitchPreferenceCompat notification = findPreference("notification");
            if (notification != null) notification.setChecked(false);
            Toast.makeText(requireContext(),
                    "Notification permission was not granted; the shortcut is disabled.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void configureSummaries() {
        Preference changeKeyboard = findPreference("change_keyboard");
        if (changeKeyboard != null) changeKeyboard.setSummary(getCurrentImeLabel(requireContext()));
    }

    public static CharSequence getCurrentImeLabel(Context context) {
        String keyboard = Settings.Secure.getString(context.getContentResolver(), DEFAULT_INPUT_METHOD);
        if (keyboard == null) return "No keyboard selected";
        ComponentName componentName = ComponentName.unflattenFromString(keyboard);
        if (componentName == null) return "No keyboard selected";
        try {
            PackageManager pm = context.getPackageManager();
            ApplicationInfo info = pm.getApplicationInfo(componentName.getPackageName(), 0);
            return info.loadLabel(pm);
        } catch (PackageManager.NameNotFoundException exception) {
            return "Keyboard unavailable";
        }
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        if (preference == null || preference.getKey() == null) return super.onPreferenceTreeClick(preference);
        String key = preference.getKey();
        if ("change_keyboard".equals(key)) {
            InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
            preference.setSummary(getCurrentImeLabel(requireContext()));
            return true;
        }
        if ("edit_dialog".equals(key)) { showKeyboardPreview(); return true; }
        if ("restore_default".equals(key)) { confirmReset(false); return true; }
        if ("restore_old".equals(key)) { confirmReset(true); return true; }
        return super.onPreferenceTreeClick(preference);
    }

    private void showKeyboardPreview() {
        EditText input = new EditText(requireContext());
        input.setHint("Type here to test CodeBoard");
        input.setMinLines(3);
        input.setMaxLines(5);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        int padding = Math.round(18f * getResources().getDisplayMetrics().density);
        input.setPadding(padding, padding, padding, padding);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Try CodeBoard")
                .setView(input)
                .setPositiveButton("Done", null)
                .create();
        dialog.setOnShowListener(ignored -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            }
            input.requestFocus();
            input.post(() -> {
                InputMethodManager imm = (InputMethodManager) requireContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
            });
        });
        dialog.show();
    }

    private void confirmReset(boolean classic) {
        String message = classic
                ? "Restore the original CodeBoard symbol rows? Your other preferences will also return to their defaults."
                : "Reset all CodeBoard preferences and custom symbols to their defaults?";
        new AlertDialog.Builder(requireContext())
                .setTitle("Reset CodeBoard?")
                .setMessage(message)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (dialog, which) -> {
                    keyboardPreferences.resetAllToDefault();
                    if (classic) {
                        String row = "()1234567890#";
                        keyboardPreferences.setCustomSymbolsMain(row);
                        keyboardPreferences.setCustomSymbolsSym(row);
                        row = "+-=:*/{}+$[]";
                        keyboardPreferences.setCustomSymbolsMain2(row);
                        keyboardPreferences.setCustomSymbolsSym2(row);
                        row = "&|%\\<>;',.";
                        keyboardPreferences.setCustomSymbolsMainBottom(row);
                        keyboardPreferences.setCustomSymbolsSymBottom(row);
                    }
                    requireActivity().recreate();
                })
                .show();
    }

    private void setThemeByIndex(int index) {
        ThemeInfo info;
        switch (index) {
            case 1: info = ThemeDefinitions.MaterialDark(); break;
            case 2: info = ThemeDefinitions.MaterialWhite(); break;
            case 3: info = ThemeDefinitions.PureBlack(); break;
            case 4: info = ThemeDefinitions.White(); break;
            case 5: info = ThemeDefinitions.Blue(); break;
            case 6: info = ThemeDefinitions.Purple(); break;
            case 7: info = ThemeDefinitions.Red(); break;
            default: info = ThemeDefinitions.Default(); break;
        }
        keyboardPreferences.setBgColor(info.backgroundColor);
        keyboardPreferences.setFgColor(info.foregroundColor);
        keyboardPreferences.setGradientStartColor(info.buttonBodyStartColor);
        keyboardPreferences.setGradientEndColor(info.buttonBodyEndColor);
    }

    public void openColourPicker(final String key) {
        int color;
        switch (key) {
            case "bg_colour_picker": color = keyboardPreferences.getBgColor(); break;
            case "fg_colour_picker": color = keyboardPreferences.getFgColor(); break;
            case "gradient_start_color": color = keyboardPreferences.getGradientStartColor(); break;
            case "gradient_end_color": color = keyboardPreferences.getGradientEndColor(); break;
            case "button_color_picker": color = keyboardPreferences.getCustomButtonColor(); break;
            default: return;
        }
        ColorPicker picker = new ColorPicker(requireActivity(), Color.red(color), Color.green(color), Color.blue(color));
        picker.enableAutoClose();
        picker.setCallback(new ColorPickerCallback() {
            @Override public void onColorChosen(int chosenColor) {
                switch (key) {
                    case "bg_colour_picker": keyboardPreferences.setBgColor(chosenColor); break;
                    case "fg_colour_picker": keyboardPreferences.setFgColor(chosenColor); break;
                    case "gradient_start_color": keyboardPreferences.setGradientStartColor(chosenColor); break;
                    case "gradient_end_color": keyboardPreferences.setGradientEndColor(chosenColor); break;
                    case "button_color_picker": keyboardPreferences.setCustomButtonColor(chosenColor); break;
                }
                SwitchPreferenceCompat custom = findPreference("custom_theme");
                if (("bg_colour_picker".equals(key) || "fg_colour_picker".equals(key)) && custom != null) {
                    custom.setChecked(true);
                    Preference theme = findPreference("theme");
                    if (theme != null) theme.setEnabled(false);
                }
            }
        });
        picker.show();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        if (!hasFocus || !isAdded()) return;
        Preference changeKeyboard = findPreference("change_keyboard");
        if (changeKeyboard != null) changeKeyboard.setSummary(getCurrentImeLabel(requireContext()));
    }
}
