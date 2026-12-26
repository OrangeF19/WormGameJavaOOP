package com.wurm.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerTest {

    @Test
    void validPlayerKeepsTrimmedNameAndWorm() {
        Worm worm = new Worm();
        Player player = new Player("  Alice  ", worm);
        assertEquals("Alice", player.getName());
        assertEquals(worm, player.getWorm());
    }

    @Test
    void newPlayerHasBothTokensAndZeroBonusPoints() {
        Player player = new Player("Alice", new Worm());
        assertTrue(player.hasToken(BetToken.DAISY));
        assertTrue(player.hasToken(BetToken.STRAWBERRY));
        assertEquals(Set.of(BetToken.DAISY, BetToken.STRAWBERRY), player.getAvailableTokens());
        assertEquals(0, player.getBonusPoints());
    }

    @Test
    void consumeTokenRemovesItAndSecondConsumeThrows() {
        Player player = new Player("Alice", new Worm());
        player.consumeToken(BetToken.DAISY);
        assertFalse(player.hasToken(BetToken.DAISY));
        assertTrue(player.hasToken(BetToken.STRAWBERRY));
        assertThrows(IllegalStateException.class, () -> player.consumeToken(BetToken.DAISY));
    }

    @Test
    void availableTokensIsUnmodifiableAndWorksWhenEmpty() {
        Player player = new Player("Alice", new Worm());
        assertThrows(UnsupportedOperationException.class,
                () -> player.getAvailableTokens().add(BetToken.DAISY));
        player.consumeToken(BetToken.DAISY);
        player.consumeToken(BetToken.STRAWBERRY);
        assertTrue(player.getAvailableTokens().isEmpty());
    }

    @Test
    void bonusPointsAccumulate() {
        Player player = new Player("Alice", new Worm());
        player.addBonusPoint();
        player.addBonusPoint();
        assertEquals(2, player.getBonusPoints());
    }

    @Test
    void nullNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Player(null, new Worm()));
    }

    @Test
    void blankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Player("   ", new Worm()));
    }

    @Test
    void tooLongNameIsRejected() {
        String tooLong = "a".repeat(Player.MAX_NAME_LENGTH + 1);
        assertThrows(IllegalArgumentException.class, () -> new Player(tooLong, new Worm()));
    }

    @Test
    void nullWormIsRejected() {
        assertThrows(NullPointerException.class, () -> new Player("Alice", null));
    }
}
