package com.wurm.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BetTokenTest {

    @Test
    void tokensMapToTheirViewingWindows() {
        assertEquals("Daisy", BetToken.DAISY.getDisplayName());
        assertEquals(0, BetToken.DAISY.getWindowIndex());
        assertEquals("Strawberry", BetToken.STRAWBERRY.getDisplayName());
        assertEquals(1, BetToken.STRAWBERRY.getWindowIndex());
    }
}
