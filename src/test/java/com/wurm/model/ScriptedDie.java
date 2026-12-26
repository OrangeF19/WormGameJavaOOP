package com.wurm.model;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Test double that returns pre-configured colors in order.
 */
final class ScriptedDie implements Die {
    private final Deque<WormColor> colors = new ArrayDeque<>();

    ScriptedDie(WormColor... colors) {
        for (WormColor color : colors) {
            this.colors.addLast(color);
        }
    }

    @Override
    public WormColor roll() {
        if (colors.isEmpty()) {
            throw new IllegalStateException("ScriptedDie has no colors left");
        }
        return colors.removeFirst();
    }
}
