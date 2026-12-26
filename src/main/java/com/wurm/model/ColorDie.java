package com.wurm.model;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * A six-sided color die with one face per {@link WormColor}.
 */
public class ColorDie implements Die {
    public static final List<WormColor> DEFAULT_FACES = List.of(WormColor.values());

    private final List<WormColor> faces;
    private final Random random;

    public ColorDie() {
        this(DEFAULT_FACES, new Random());
    }

    public ColorDie(long seed) {
        this(DEFAULT_FACES, new Random(seed));
    }

    public ColorDie(Random random) {
        this(DEFAULT_FACES, random);
    }

    public ColorDie(List<WormColor> faces, Random random) {
        Objects.requireNonNull(faces, "faces must not be null");
        if (faces.isEmpty()) {
            throw new IllegalArgumentException("A die needs at least one face");
        }
        for (WormColor face : faces) {
            if (face == null) {
                throw new IllegalArgumentException("faces must not contain null");
            }
        }
        this.faces = List.copyOf(faces);
        this.random = Objects.requireNonNull(random, "random must not be null");
    }

    @Override
    public WormColor roll() {
        return faces.get(random.nextInt(faces.size()));
    }

    public List<WormColor> getFaces() {
        return faces;
    }
}
