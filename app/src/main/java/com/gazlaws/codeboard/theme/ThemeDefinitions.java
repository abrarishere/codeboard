package com.gazlaws.codeboard.theme;

public final class ThemeDefinitions {

    private ThemeDefinitions() {
        // Utility class
    }

    // Base colors
    private static final int WHITE = 0xFFFFFFFF;
    private static final int BLACK = 0xFF000000;

    // Modern dark palette
    private static final int DARK_BACKGROUND = 0xFF27313D;
    private static final int DARK_FOREGROUND = 0xFFE8EDF5;
    private static final int DARK_GRADIENT_START = 0xFF344355;
    private static final int DARK_GRADIENT_END = 0xFF263442;

    // Blue palette
    private static final int BLUE = 0xFF1E88E5;
    private static final int LIGHT_BLUE = 0xFF90CAF9;

    // Purple palette
    private static final int PURPLE = 0xFF6A1B9A;
    private static final int LIGHT_PURPLE = 0xFFAB47BC;

    // Pink palette
    private static final int PINK = 0xFFE91E63;
    private static final int LIGHT_PINK = 0xFFF8BBD0;

    // Other colors
    private static final int CYAN = 0xFF00ACC1;
    private static final int RED = 0xFFD32F2F;
    private static final int LIGHT_RED = 0xFFE57373;
    private static final int DARK_GRAY = 0xFF263238;

    public static ThemeInfo Default() {
        return MaterialDark();
    }

    /**
     * Default modern dark theme.
     */
    public static ThemeInfo MaterialDark() {
        return new ThemeInfo(
                DARK_FOREGROUND,
                DARK_BACKGROUND,
                true,
                true,
                14.0f,
                16.0f,
                18.0f,
                DARK_GRADIENT_START,
                DARK_GRADIENT_END);
    }

    /**
     * Light theme with soft blue-grey surfaces.
     */
    public static ThemeInfo MaterialWhite() {
        return new ThemeInfo(
                0xFF263238,
                0xFFF1F4F8,
                true,
                true,
                14.0f,
                16.0f,
                18.0f,
                0xFFFFFFFF,
                0xFFE5ECF5);
    }

    /**
     * Deep black theme.
     */
    public static ThemeInfo PureBlack() {
        return new ThemeInfo(
                WHITE,
                0xFF121212,
                true,
                true,
                14.0f,
                16.0f,
                18.0f,
                0xFF20242C,
                0xFF111820);
    }

    /**
     * Soft white theme.
     */
    public static ThemeInfo White() {
        return new ThemeInfo(
                CYAN,
                0xFFF5F5F5,
                true,
                true,
                14.0f,
                16.0f,
                18.0f,
                LIGHT_BLUE,
                LIGHT_PURPLE);
    }

    /**
     * Blue theme.
     */
    public static ThemeInfo Blue() {
        return new ThemeInfo(
                WHITE,
                0xFF1565C0,
                true,
                true,
                14.0f,
                16.0f,
                18.0f,
                BLUE,
                LIGHT_BLUE);
    }

    /**
     * Purple theme.
     */
    public static ThemeInfo Purple() {
        return new ThemeInfo(
                WHITE,
                PURPLE,
                true,
                true,
                14.0f,
                16.0f,
                18.0f,
                PURPLE,
                LIGHT_PURPLE);
    }

    /**
     * Red theme.
     */
    public static ThemeInfo Red() {
        return new ThemeInfo(
                WHITE,
                RED,
                true,
                true,
                14.0f,
                16.0f,
                18.0f,
                RED,
                LIGHT_RED);
    }
}