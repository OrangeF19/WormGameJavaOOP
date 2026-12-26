package com.wurm.view;

import javafx.scene.media.AudioClip;

import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Short sound effects for game events: dice roll, worm push and game win.
 *
 * <p>Uses JavaFX {@link AudioClip} for low-latency playback. When a resource is
 * packaged inside a jar, it is extracted to a temporary file first. Audio
 * failures are logged and never crash the game.</p>
 */
public final class SoundEffects {
    private static final String DICE_ROLL_RESOURCE = "/sounds/dice_roll.wav";
    private static final String WORM_PUSH_RESOURCE = "/sounds/worm_push.wav";
    private static final String GAME_WIN_RESOURCE = "/sounds/game_win.wav";

    private static final double DICE_ROLL_VOLUME = 0.70;
    private static final double WORM_PUSH_VOLUME = 0.56;
    private static final double GAME_WIN_VOLUME = 0.85;

    private static AudioClip diceRoll;
    private static AudioClip wormPush;
    private static AudioClip gameWin;
    private static boolean initialized;

    private SoundEffects() {
    }

    /**
     * Loads all clips up front so the first play has no delay.
     */
    public static void preload() {
        init();
    }

    private static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        diceRoll = load(DICE_ROLL_RESOURCE);
        wormPush = load(WORM_PUSH_RESOURCE);
        gameWin = load(GAME_WIN_RESOURCE);
    }

    private static AudioClip load(String resourcePath) {
        try {
            URL resource = SoundEffects.class.getResource(resourcePath);
            if (resource == null) {
                System.err.println("Sound effect not found: " + resourcePath);
                return null;
            }
            String source;
            if ("file".equals(resource.getProtocol())) {
                source = resource.toExternalForm();
            } else {
                Path tempFile = Files.createTempFile("wormgame-sfx-", ".wav");
                tempFile.toFile().deleteOnExit();
                try (InputStream in = SoundEffects.class.getResourceAsStream(resourcePath)) {
                    if (in == null) {
                        System.err.println("Could not open sound effect resource: " + resourcePath);
                        return null;
                    }
                    Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
                }
                source = tempFile.toUri().toString();
            }
            return new AudioClip(source);
        } catch (Exception e) {
            System.err.println("Could not load sound effect " + resourcePath + ": " + e.getMessage());
            return null;
        }
    }

    public static void playDiceRoll() {
        play(diceRoll, DICE_ROLL_VOLUME);
    }

    public static void playWormPush() {
        play(wormPush, WORM_PUSH_VOLUME);
    }

    public static void playGameWin() {
        play(gameWin, GAME_WIN_VOLUME);
    }

    private static void play(AudioClip clip, double volume) {
        if (clip == null) {
            return;
        }
        try {
            clip.play(volume);
        } catch (Exception e) {
            System.err.println("Could not play sound effect: " + e.getMessage());
        }
    }

    public static boolean areLoaded() {
        init();
        return diceRoll != null && wormPush != null && gameWin != null;
    }
}
