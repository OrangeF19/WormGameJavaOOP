package com.wurm.view;

import com.wurm.model.WormColor;
import javafx.scene.paint.Color;

/**
 * Shared JavaFX colors for worm segments and player accents.
 */
final class UiColors {
    private static final Color[] PLAYER_COLORS = {
            Color.web("#00897B"), Color.web("#8E24AA"),
            Color.web("#F4511E"), Color.web("#3949AB")};
    private static final Color[] PLAYER_DARK = {
            Color.web("#00695C"), Color.web("#6A1B9A"),
            Color.web("#BF360C"), Color.web("#1A237E")};

    private UiColors() {
    }

    static Color worm(WormColor color) {
        return switch (color) {
            case BLUE -> Color.web("#1E88E5");
            case YELLOW -> Color.web("#FDD835");
            case GREEN -> Color.web("#43A047");
            case ORANGE -> Color.web("#FB8C00");
            case RED -> Color.web("#E53935");
            case PURPLE -> Color.web("#8E24AA");
        };
    }

    static Color wormDark(WormColor color) {
        return switch (color) {
            case BLUE -> Color.web("#0D47A1");
            case YELLOW -> Color.web("#C6A700");
            case GREEN -> Color.web("#1B5E20");
            case ORANGE -> Color.web("#E65100");
            case RED -> Color.web("#B71C1C");
            case PURPLE -> Color.web("#4A148C");
        };
    }

    static Color contrastText(WormColor color) {
        return switch (color) {
            case YELLOW, ORANGE -> Color.web("#3E2723");
            default -> Color.WHITE;
        };
    }

    static Color player(int index) {
        return PLAYER_COLORS[Math.floorMod(index, PLAYER_COLORS.length)];
    }

    static Color playerDark(int index) {
        return PLAYER_DARK[Math.floorMod(index, PLAYER_DARK.length)];
    }
}
