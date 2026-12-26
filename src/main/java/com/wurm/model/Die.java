package com.wurm.model;

/**
 * Abstraction for the color die. Implementations decide which color is rolled,
 * which makes the game engine easy to test with scripted rolls.
 */
public interface Die {
    WormColor roll();
}
