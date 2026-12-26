package com.wurm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * The underground race track: a finish line and one or more viewing windows
 * (checkpoints) at fixed positions.
 */
public class Track {
    public static final int DEFAULT_FINISH_LINE = 30;
    public static final List<Integer> DEFAULT_WINDOW_POSITIONS = List.of(10, 20);

    private final int finishLine;
    private final List<Integer> windowPositions;

    public Track() {
        this(DEFAULT_FINISH_LINE, DEFAULT_WINDOW_POSITIONS);
    }

    public Track(int finishLine, List<Integer> windowPositions) {
        if (finishLine < 1) {
            throw new IllegalArgumentException(
                    "finishLine must be at least 1: " + finishLine);
        }
        Objects.requireNonNull(windowPositions, "windowPositions must not be null");

        List<Integer> windows = new ArrayList<>();
        int previous = 0;
        for (Integer window : windowPositions) {
            if (window == null) {
                throw new IllegalArgumentException("windowPositions must not contain null");
            }
            if (window <= 0 || window >= finishLine) {
                throw new IllegalArgumentException(
                        "Window position must be between 1 and finishLine - 1: " + window);
            }
            if (window <= previous) {
                throw new IllegalArgumentException(
                        "Window positions must be strictly ascending: " + windowPositions);
            }
            windows.add(window);
            previous = window;
        }

        this.finishLine = finishLine;
        this.windowPositions = Collections.unmodifiableList(windows);
    }

    public int getFinishLine() {
        return finishLine;
    }

    public List<Integer> getWindowPositions() {
        return windowPositions;
    }

    public int getWindowCount() {
        return windowPositions.size();
    }

    public int getWindowPosition(int windowIndex) {
        return windowPositions.get(windowIndex);
    }

    /**
     * A worm has reached a viewing window when its head position is at or past
     * the window position.
     */
    public boolean isWindowReached(int windowIndex, int headPosition) {
        return headPosition >= windowPositions.get(windowIndex);
    }

    public boolean isFinishReached(int headPosition) {
        return headPosition >= finishLine;
    }

    /**
     * Keeps a position inside the playable range [0, finishLine].
     */
    public int clamp(int position) {
        return Math.max(0, Math.min(position, finishLine));
    }
}
