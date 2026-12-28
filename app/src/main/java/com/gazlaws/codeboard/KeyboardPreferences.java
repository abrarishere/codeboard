package com.gazlaws.codeboard;

import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.util.TypedValue;

import androidx.preference.PreferenceManager;

public class KeyboardPreferences {
  private SharedPreferences preferences;
  private Resources res;

  private static final String KEY_BUTTON_TRANSPARENCY = "button_transparency";
  private static final String KEY_BG_TRANSPARENCY = "bg_transparency";
  private static final String KEY_BUTTON_BLUR_ENABLED = "button_blur_effect";
  private static final String KEY_BG_BLUR_ENABLED = "bg_blur_effect";
  private static final String KEY_CUSTOM_BUTTON_COLOR = "custom_button_color";
  private static final String KEY_CUSTOM_BUTTON_COLOR_ENABLED = "custom_button_color_enabled";
  private static final String KEY_GRADIENT_ENABLED = "gradient_enabled";
  private static final String KEY_GRADIENT_START_COLOR = "gradient_start_color";
  private static final String KEY_GRADIENT_END_COLOR = "gradient_end_color";
  private static final String KEY_SPACEBAR_SIZE = "spacebar_size";

  public KeyboardPreferences(ContextWrapper contextWrapper) {
    res = contextWrapper.getResources();
    this.preferences = PreferenceManager.getDefaultSharedPreferences(contextWrapper);
  }

  public boolean isFirstStart() {
    return read("FIRST_START", true);
  }

  public void setFirstStart(boolean value) {
    write("FIRST_START", value);
  }

  public boolean isSoundEnabled() {
    return read("sound", res.getBoolean(R.bool.sound));
  }

  public void setSoundEnabled(boolean bool) {
    write("sound", bool);
  }

  public boolean isVibrateEnabled() {
    return read("vibrate", res.getBoolean(R.bool.vibrate));
  }

  public int getVibrateLength() {
    return readIntPreference("vibrate_ms", R.integer.vibrate_length, 0, 1000);
  }

  public void setVibrateLength(int length) {
    write("vibrate_ms", String.valueOf(length));
  }

  public int getSoundVolume() {
    return readIntPreference("sound_volume", R.integer.sound_volume, 0, 100);
  }

  public void setSoundVolume(int volume) {
    write("sound_volume", String.valueOf(volume));
  }

  public int getSpacebarLayoutIndex() {
    return readIntPreference("spacebar_layout_index", R.integer.spacebar_layout_index, 0, 4);
  }

  public void setSpacebarLayoutIndex(int index) {
    write("spacebar_layout_index", String.valueOf(index));
  }

  public int getRepeatInterval() {
    return readIntPreference("repeat_interval", R.integer.repeat_interval, 10, 1000);
  }

  public void setRepeatInterval(int interval) {
    write("repeat_interval", String.valueOf(interval));
  }

  public int getInitialRepeatDelay() {
    return readIntPreference("initial_repeat_delay", R.integer.initial_repeat_delay, 50, 2000);
  }

  public void setInitialRepeatDelay(int delay) {
    write("initial_repeat_delay", String.valueOf(delay));
  }

  public void setBgColor(int color) {
    preferences.edit().putInt("bgColor", color).apply();
  }

  public int getBgColor() {
    return preferences.getInt("bgColor", res.getInteger(R.integer.bg_color));
  }

  public void setFgColor(int color) {
    preferences.edit().putInt("fgColor", color).apply();
  }

  public int getFgColor() {
    return preferences.getInt("fgColor", res.getInteger(R.integer.fg_color));
  }

  public boolean isGradientEnabled() {
    return preferences.getBoolean(KEY_GRADIENT_ENABLED, res.getBoolean(R.bool.gradient_enabled));
  }

  public void setGradientEnabled(boolean enabled) {
    preferences.edit().putBoolean(KEY_GRADIENT_ENABLED, enabled).apply();
  }

  public boolean isCustomGradientEnabled() {
    return preferences.getBoolean("custom_gradient_enabled", false);
  }


  public int getGradientStartColor() {
    return preferences.getInt(KEY_GRADIENT_START_COLOR, res.getInteger(R.integer.gradient_start_color));
  }

  public void setGradientStartColor(int color) {
    preferences.edit().putInt(KEY_GRADIENT_START_COLOR, color).apply();
  }

  public int getGradientEndColor() {
    return preferences.getInt(KEY_GRADIENT_END_COLOR, res.getInteger(R.integer.gradient_end_color));
  }

  public void setGradientEndColor(int color) {
    preferences.edit().putInt(KEY_GRADIENT_END_COLOR, color).apply();
  }

  public void setCustomButtonColor(int color) {
    preferences.edit().putInt(KEY_CUSTOM_BUTTON_COLOR, color).apply();
  }

  public int getCustomButtonColor() {
    return preferences.getInt(KEY_CUSTOM_BUTTON_COLOR, res.getInteger(R.integer.custom_button_color));
  }

  public boolean isCustomButtonColorEnabled() {
    return preferences.getBoolean(KEY_CUSTOM_BUTTON_COLOR_ENABLED, res.getBoolean(R.bool.custom_button_color_enabled));
  }

  public float getButtonTransparency() {
    int transparencyInt = preferences.getInt(KEY_BUTTON_TRANSPARENCY, res.getInteger(R.integer.button_transparency)); // Default value 100 (fully opaque)
    return Math.max(0, Math.min(100, transparencyInt)) / 100f;
  }

  public float getBgTransparency() {
    int transparencyInt = preferences.getInt(KEY_BG_TRANSPARENCY, res.getInteger(R.integer.bg_transparency));
    return Math.max(0, Math.min(100, transparencyInt)) / 100f;
  }

  public void setButtonTransparency(float transparency) {
    int transparencyInt = Math.round(Math.max(0f, Math.min(1f, transparency)) * 100f);
    preferences.edit().putInt(KEY_BUTTON_TRANSPARENCY, transparencyInt).apply();
  }

  public void setBgTransparency(float transparency) {
    int transparencyInt = Math.round(Math.max(0f, Math.min(1f, transparency)) * 100f);
    preferences.edit().putInt(KEY_BG_TRANSPARENCY, transparencyInt).apply();
  }

  public void setButtonBlurEffectEnabled(boolean enabled) {
    preferences.edit().putBoolean(KEY_BUTTON_BLUR_ENABLED, enabled).apply();
  }

  public void setBgBlurEffectEnabled(boolean enabled) {
    preferences.edit().putBoolean(KEY_BG_BLUR_ENABLED, enabled).apply();
  }

  public boolean isButtonBlurEffectEnabled() {
    return preferences.getBoolean(KEY_BUTTON_BLUR_ENABLED, res.getBoolean(R.bool.button_blur_effect));
  }

  public boolean isBgBlurEffectEnabled() {
    return preferences.getBoolean(KEY_BG_BLUR_ENABLED, res.getBoolean(R.bool.bg_blur_effect));
  }

  public int getPortraitSize() {
    return readIntPreference("size_portrait", R.integer.size_portrait, 15, 90);
  }

  public int getLandscapeSize() {
    return readIntPreference("size_landscape", R.integer.size_landscape, 15, 90);
  }

  public int getSpaceBarSize() {
    return Math.max(10, Math.min(100, preferences.getInt(KEY_SPACEBAR_SIZE, res.getInteger(R.integer.spacebar_size))));
  }

  public void setSpaceBarSize(int size) {
    preferences.edit().putInt(KEY_SPACEBAR_SIZE, Math.max(10, Math.min(100, size))).apply();
  }

  public float getFontSizeAsSp() {
    float fontSize;
    try {
      fontSize = Float.parseFloat(safeRead("font_size", String.valueOf(res.getInteger(R.integer.font_size))));
    } catch (NumberFormatException exception) {
      fontSize = res.getInteger(R.integer.font_size);
    }
    fontSize = Math.max(8f, Math.min(36f, fontSize));
    DisplayMetrics dm = res.getDisplayMetrics();
    return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, fontSize, dm);
  }

  public boolean isPreviewEnabled() {
    return read("preview", res.getBoolean(R.bool.preview));
  }

  public boolean isBorderEnabled() {
    return read("borders", res.getBoolean(R.bool.borders));
  }

  public String getCustomSymbolsMain() {
    return read("input_symbols_main", res.getString(R.string.input_symbols_main));
  }

  public void setCustomSymbolsMain(String symbols) {
    write("input_symbols_main", symbols);
  }

  public String getCustomSymbolsMain2() {
    return read("input_symbols_main_2", res.getString(R.string.input_symbols_main_2));
  }

  public void setCustomSymbolsMain2(String symbols) {
    write("input_symbols_main_2", symbols);
  }

  public String getCustomSymbolsMainBottom() {
    return read("input_symbols_main_bottom", res.getString(R.string.input_symbols_main_bottom));
  }

  public void setCustomSymbolsMainBottom(String symbols) {
    write("input_symbols_main_bottom", symbols);
  }

  public String getCustomSymbolsSym() {
    return read("input_symbols_sym", res.getString(R.string.input_symbols_sym));
  }

  public void setCustomSymbolsSym(String symbols) {
    write("input_symbols_sym", symbols);
  }

  public String getCustomSymbolsSym2() {
    return read("input_symbols_sym_2", res.getString(R.string.input_symbols_sym_2));
  }

  public String getCustomSymbolsSym3() {
    return read("input_symbols_sym_3", res.getString(R.string.input_symbols_sym_3));
  }

  public String getCustomSymbolsSym4() {
    return read("input_symbols_sym_4", res.getString(R.string.input_symbols_sym_4));
  }

  public void setCustomSymbolsSym2(String symbols) {
    write("input_symbols_sym_2", symbols);
  }

  public void setCustomSymbolsSym3(String symbols) {
    write("input_symbols_sym_3", symbols);
  }

  public void setCustomSymbolsSym4(String symbols) {
    write("input_symbols_sym_4", symbols);
  }

  public void setCustomSymbolsSymBottom(String symbols) {
    write("input_symbols_sym_bottom", symbols);
  }

  public boolean getNavBar() {
    return read("navbar", res.getBoolean(R.bool.navbar));
  }

  public boolean getNavBarDark() {
    return read("navbar_dark", res.getBoolean(R.bool.navbar_dark));
  }

  public int getLayoutIndex() {
    return readIntPreference("layout", R.integer.keyboard_normal, 0, 4);
  }

  public int getThemeIndex() {
    return readIntPreference("theme", R.integer.theme, 0, 7);
  }

  public boolean getCustomTheme() {
    return read("custom_theme", res.getBoolean(R.bool.custom_theme));
  }

  public String getPin1() {
    return read("pin1", res.getString(R.string.pin1));
  }

  public String getPin2() {
    return read("pin2", res.getString(R.string.pin2));
  }

  public String getPin3() {
    return read("pin3", res.getString(R.string.pin3));
  }

  public String getPin4() {
    return read("pin4", res.getString(R.string.pin4));
  }

  public String getPin5() {
    return read("pin5", res.getString(R.string.pin5));
  }

  public String getPin6() {
    return read("pin6", res.getString(R.string.pin6));
  }

  public String getPin7() {
    return read("pin7", res.getString(R.string.pin7));
  }

  public boolean getNotification() {
    return read("notification", res.getBoolean(R.bool.notification));
  }

  public void setNotification(boolean enabled) {
    write("notification", enabled);
  }

  public Boolean getTopRowActions() {
    return read("top_row_actions", res.getBoolean(R.bool.top_row_actions));
  }

  public void resetAllToDefault() {
    SharedPreferences.Editor editor = preferences.edit();
    editor.clear();
    editor.apply();
    setFirstStart(false);
  }

  private boolean read(String key, boolean defaultValue) {
    return preferences.getBoolean(key, defaultValue);
  }

  private void write(String key, boolean value) {
    SharedPreferences.Editor editor = preferences.edit();
    editor.putBoolean(key, value);
    editor.apply();
  }

  private int read(String key, int defaultValue) {
    return preferences.getInt(key, defaultValue);
  }

  private String read(String key, String defaultValue) {
    return preferences.getString(key, defaultValue);
  }

  private int readIntPreference(String key, int defaultResource, int min, int max) {
    String value = safeRead(key, String.valueOf(res.getInteger(defaultResource)));
    int parsed;
    try {
      parsed = Integer.parseInt(value);
    } catch (NumberFormatException exception) {
      parsed = res.getInteger(defaultResource);
    }
    return Math.max(min, Math.min(max, parsed));
  }

  private String safeRead(String key, String defaultValue) {
    String s = read(key, defaultValue);
    if (s == null) {
      return defaultValue;
    }
    return s;
  }

  private void write(String key, String value) {
    SharedPreferences.Editor editor = preferences.edit();
    editor.putString(key, value);
    editor.apply();
  }
}
