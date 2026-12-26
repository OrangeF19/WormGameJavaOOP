package com.wurm.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BetTest {

    private static Player player(String name) {
        return new Player(name, new Worm());
    }

    @Test
    void newBetIsUnresolved() {
        Player alice = player("Alice");
        Player bob = player("Bob");
        Bet bet = new Bet(alice, BetToken.DAISY, bob, 0, 10);

        assertEquals(alice, bet.getBettor());
        assertEquals(BetToken.DAISY, bet.getToken());
        assertEquals(bob, bet.getTarget());
        assertEquals(0, bet.getWindowIndex());
        assertEquals(10, bet.getWindowPosition());
        assertFalse(bet.isResolved());
        assertFalse(bet.isCorrect());
        assertTrue(bet.getActualFirst().isEmpty());
    }

    @Test
    void resolvingWithTargetIsCorrect() {
        Player alice = player("Alice");
        Player bob = player("Bob");
        Bet bet = new Bet(alice, BetToken.DAISY, bob, 0, 10);

        bet.resolve(bob);

        assertTrue(bet.isResolved());
        assertTrue(bet.isCorrect());
        assertEquals(bob, bet.getActualFirst().orElseThrow());
    }

    @Test
    void resolvingWithOtherPlayerIsIncorrect() {
        Player alice = player("Alice");
        Player bob = player("Bob");
        Bet bet = new Bet(alice, BetToken.DAISY, bob, 0, 10);

        bet.resolve(alice);

        assertTrue(bet.isResolved());
        assertFalse(bet.isCorrect());
        assertEquals(alice, bet.getActualFirst().orElseThrow());
    }

    @Test
    void resolvingTwiceThrows() {
        Player alice = player("Alice");
        Bet bet = new Bet(alice, BetToken.DAISY, alice, 0, 10);
        bet.resolve(alice);
        assertThrows(IllegalStateException.class, () -> bet.resolve(alice));
    }

    @Test
    void invalidArgumentsAreRejected() {
        Player alice = player("Alice");
        assertThrows(NullPointerException.class,
                () -> new Bet(null, BetToken.DAISY, alice, 0, 10));
        assertThrows(NullPointerException.class,
                () -> new Bet(alice, null, alice, 0, 10));
        assertThrows(NullPointerException.class,
                () -> new Bet(alice, BetToken.DAISY, null, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new Bet(alice, BetToken.DAISY, alice, -1, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new Bet(alice, BetToken.DAISY, alice, 0, 0));
    }
}
