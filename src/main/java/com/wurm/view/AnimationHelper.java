package com.wurm.view;

import com.wurm.model.WormColor;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.shape.Shape;
import javafx.util.Duration;

import java.util.Random;

/**
 * Central place for the JavaFX animations used by the game views.
 */
public final class AnimationHelper {
    private AnimationHelper() {
    }

    /**
     * Wobbles the die with a RotateTransition while a Timeline cycles through
     * random colors, then settles on the rolled color.
     */
    public static void rollDie(DieView dieView, WormColor finalColor, Runnable onFinished) {
        RotateTransition wobble = new RotateTransition(Duration.millis(90), dieView);
        wobble.setFromAngle(-12);
        wobble.setToAngle(12);
        wobble.setAutoReverse(true);
        wobble.setCycleCount(3);
        wobble.play();

        WormColor[] colors = WormColor.values();
        Random random = new Random();
        int frames = 9;
        Timeline cycle = new Timeline();
        for (int i = 0; i < frames; i++) {
            final int frame = i;
            cycle.getKeyFrames().add(new KeyFrame(Duration.millis(i * 60), e -> {
                dieView.setDisplayedColor(colors[random.nextInt(colors.length)]);
                dieView.setScaleX(frame % 2 == 0 ? 1.06 : 0.96);
                dieView.setScaleY(frame % 2 == 0 ? 1.06 : 0.96);
            }));
        }
        cycle.getKeyFrames().add(new KeyFrame(Duration.millis(frames * 60), e -> {
            dieView.setDisplayedColor(finalColor);
            dieView.setRotate(0);
            dieView.setScaleX(1.0);
            dieView.setScaleY(1.0);
            if (onFinished != null) {
                onFinished.run();
            }
        }));
        cycle.play();
    }

    /**
     * Slides a worm segment container right by the given number of pixels with
     * an EASE_OUT curve.
     */
    public static void pushWorm(Node node, double pixels, Runnable onFinished) {
        TranslateTransition push = new TranslateTransition(
                Duration.millis(Math.min(1200, Math.max(350, pixels * 6))), node);
        push.setFromX(-pixels);
        push.setToX(0);
        push.setInterpolator(Interpolator.EASE_OUT);
        if (onFinished != null) {
            push.setOnFinished(e -> onFinished.run());
        }
        push.play();
    }

    /**
     * Fades the soil lid out to peek under the soil, or back in.
     */
    public static void fadeLid(Shape lid, boolean peek) {
        FadeTransition fade = new FadeTransition(Duration.millis(300), lid);
        fade.setToValue(peek ? 0.0 : 1.0);
        fade.setInterpolator(Interpolator.EASE_BOTH);
        fade.play();
    }

    public static void fadeIn(Node node) {
        node.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(300), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
}
