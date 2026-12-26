package com.wurm.view;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Loops the background song from {@code /sounds/RandomDice.mp3}.
 *
 * <p>JavaFX Media may not play directly from {@code jar:} URLs, so when the
 * resource is packaged inside a jar it is extracted to a temporary file first.
 * Audio failures are logged and never crash the game.</p>
 */
public final class BackgroundMusic {
    private static final String RESOURCE = "/sounds/RandomDice.mp3";
    private static final double VOLUME = 0.45;

    private static MediaPlayer player;

    private BackgroundMusic() {
    }

    /**
     * Starts looping the background music. Safe to call more than once.
     */
    public static void start() {
        if (player != null) {
            if (player.getStatus() != MediaPlayer.Status.PLAYING) {
                player.play();
            }
            return;
        }
        try {
            URL resource = BackgroundMusic.class.getResource(RESOURCE);
            if (resource == null) {
                System.err.println("Background music not found on classpath: " + RESOURCE);
                return;
            }

            Media media;
            if ("file".equals(resource.getProtocol())) {
                media = new Media(resource.toExternalForm());
            } else {
                Path tempFile = Files.createTempFile("wormgame-bgm-", ".mp3");
                tempFile.toFile().deleteOnExit();
                try (InputStream in = BackgroundMusic.class.getResourceAsStream(RESOURCE)) {
                    if (in == null) {
                        System.err.println("Could not open background music resource: " + RESOURCE);
                        return;
                    }
                    Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
                }
                media = new Media(tempFile.toUri().toString());
            }

            MediaPlayer created = new MediaPlayer(media);
            created.setCycleCount(MediaPlayer.INDEFINITE);
            created.setVolume(VOLUME);
            created.setOnError(() ->
                    System.err.println("Background music error: " + created.getError()));
            player = created;
            player.play();
        } catch (Exception e) {
            System.err.println("Could not start background music: " + e.getMessage());
        }
    }

    public static void stop() {
        if (player != null) {
            try {
                player.stop();
                player.dispose();
            } catch (Exception ignored) {
                // ignore shutdown errors
            }
            player = null;
        }
    }

    public static boolean isPlaying() {
        return player != null && player.getStatus() == MediaPlayer.Status.PLAYING;
    }
}
