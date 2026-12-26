package com.wurm.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    private static List<Player> players(int count) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(new Player("Player " + (i + 1), new Worm()));
        }
        return players;
    }

    /**
     * Deterministic pool used by tests that rely on the classic lengths
     * (Blue 1, Yellow 2, Red 5, Green 3, Orange 4, Purple 6).
     */
    private static SegmentPool classicPool() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.BLUE, Collections.nCopies(30, 1));
        distribution.put(WormColor.YELLOW, Collections.nCopies(30, 2));
        distribution.put(WormColor.RED, Collections.nCopies(30, 5));
        distribution.put(WormColor.GREEN, Collections.nCopies(30, 3));
        distribution.put(WormColor.ORANGE, Collections.nCopies(30, 4));
        distribution.put(WormColor.PURPLE, Collections.nCopies(30, 6));
        return new SegmentPool(distribution, new Random(1));
    }

    private static Game newStartedGame(Track track, Die die, int playerCount) {
        Game game = new Game(track, die, classicPool(), players(playerCount));
        game.start();
        return game;
    }

    private static Game newStartedGameWithPool(Track track, Die die,
                                               SegmentPool pool, int playerCount) {
        Game game = new Game(track, die, pool, players(playerCount));
        game.start();
        return game;
    }

    private static Track trackWithoutWindows(int finishLine) {
        return new Track(finishLine, List.of());
    }

    // --- Construction & lifecycle ---

    @Test
    void constructorRejectsTooFewPlayers() {
        assertThrows(IllegalArgumentException.class,
                () -> new Game(new Track(), new ScriptedDie(), players(1)));
    }

    @Test
    void constructorRejectsTooManyPlayers() {
        assertThrows(IllegalArgumentException.class,
                () -> new Game(new Track(), new ScriptedDie(), players(5)));
    }

    @Test
    void constructorRejectsNullArgumentsAndNullPlayers() {
        assertThrows(NullPointerException.class,
                () -> new Game(null, new ScriptedDie(), players(2)));
        assertThrows(NullPointerException.class,
                () -> new Game(new Track(), null, players(2)));
        assertThrows(NullPointerException.class,
                () -> new Game(new Track(), new ScriptedDie(), null));

        List<Player> withNull = new ArrayList<>(players(2));
        withNull.add(null);
        assertThrows(IllegalArgumentException.class,
                () -> new Game(new Track(), new ScriptedDie(), withNull));
    }

    @Test
    void constructorRejectsNullSegmentPool() {
        assertThrows(NullPointerException.class,
                () -> new Game(new Track(), new ScriptedDie(), null, players(2)));
    }

    @Test
    void rollDrawsSegmentFromPoolAndDecrementsCount() {
        Game game = newStartedGame(trackWithoutWindows(30),
                new ScriptedDie(WormColor.BLUE), 2);
        int before = game.getSegmentPool().getAvailableCount(WormColor.BLUE);

        game.roll();

        assertEquals(before - 1, game.getSegmentPool().getAvailableCount(WormColor.BLUE));
        assertEquals(1, game.getPlayers().get(0).getWorm().getSegmentCount());
    }

    @Test
    void customPoolLengthsAreUsedByRoll() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.BLUE, List.of(4));
        SegmentPool pool = new SegmentPool(distribution, new Random(1));
        Game game = newStartedGameWithPool(trackWithoutWindows(30),
                new ScriptedDie(WormColor.BLUE), pool, 2);

        TurnResult result = game.roll();

        assertEquals(WormColor.BLUE, result.getRolledColor());
        assertEquals(4, result.getSegment().getLength());
        assertEquals(4, result.getToPosition());
        assertEquals(0, game.getSegmentPool().getAvailableCount(WormColor.BLUE));
    }

    @Test
    void emptyRolledColorIsRerolled() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.YELLOW, List.of(7, 7));
        SegmentPool pool = new SegmentPool(distribution, new Random(1));
        Game game = newStartedGameWithPool(trackWithoutWindows(30),
                new ScriptedDie(WormColor.BLUE, WormColor.YELLOW), pool, 2);

        TurnResult result = game.roll();

        assertFalse(result.isSupplyExhausted());
        assertEquals(WormColor.YELLOW, result.getRolledColor());
        assertEquals(7, result.getSegment().getLength());
        assertEquals(7, result.getToPosition());
        assertEquals(1, game.getSegmentPool().getAvailableCount(WormColor.YELLOW));
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void emptyRolledColorsAreSkippedUntilANonEmptyColorIsRolled() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.GREEN, List.of(3));
        SegmentPool pool = new SegmentPool(distribution, new Random(1));
        Game game = newStartedGameWithPool(trackWithoutWindows(30),
                new ScriptedDie(WormColor.BLUE, WormColor.YELLOW, WormColor.GREEN), pool, 2);

        TurnResult result = game.roll();

        assertEquals(WormColor.GREEN, result.getRolledColor());
        assertEquals(3, result.getToPosition());
        assertEquals(0, game.getSegmentPool().getAvailableCount(WormColor.GREEN));
    }

    @Test
    void lastSegmentExhaustingSupplyFinishesWithFarthestWormWinning() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.BLUE, List.of(2));
        SegmentPool pool = new SegmentPool(distribution, new Random(1));
        Game game = newStartedGameWithPool(trackWithoutWindows(30),
                new ScriptedDie(WormColor.BLUE), pool, 2);

        TurnResult result = game.roll();

        assertTrue(result.isWin());
        assertTrue(result.isSupplyExhausted());
        assertEquals(List.of(game.getPlayers().get(0)), result.getWinners());
        assertEquals(List.of(game.getPlayers().get(0)), game.getWinners());
        assertTrue(game.isFinished());
        assertEquals(GamePhase.FINISHED, game.getPhase());
    }

    @Test
    void exhaustionTieDeclaresAllFarthestWormsAsWinners() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.BLUE, List.of(2, 2));
        SegmentPool pool = new SegmentPool(distribution, new Random(1));
        Game game = newStartedGameWithPool(trackWithoutWindows(30),
                new ScriptedDie(WormColor.BLUE, WormColor.BLUE), pool, 2);

        TurnResult first = game.roll();
        assertFalse(first.isWin());
        assertEquals(2, game.getPlayers().get(0).getWorm().getHeadPosition());

        TurnResult second = game.roll();

        assertTrue(second.isWin());
        assertTrue(second.isSupplyExhausted());
        assertEquals(2, second.getWinners().size());
        assertEquals(2, game.getWinners().size());
        assertTrue(game.isFinished());
        assertEquals(2, game.getPlayers().get(1).getWorm().getHeadPosition());
    }

    @Test
    void exhaustedPoolBeforeRollFinishesWithFarthestWorms() {
        SegmentPool emptyPool = new SegmentPool(
                new EnumMap<>(WormColor.class), new Random(1));
        Game game = newStartedGameWithPool(trackWithoutWindows(30),
                new ScriptedDie(), emptyPool, 2);

        TurnResult result = game.roll();

        assertTrue(result.isWin());
        assertTrue(result.isSupplyExhausted());
        assertNull(result.getRolledColor());
        assertNull(result.getSegment());
        assertEquals(0, result.getFromPosition());
        assertEquals(0, result.getToPosition());
        assertEquals(2, game.getWinners().size());
        assertTrue(game.isFinished());
    }

    @Test
    void reachingFinishOnLastSegmentWinsNormallyNotByExhaustion() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.BLUE, List.of(5));
        SegmentPool pool = new SegmentPool(distribution, new Random(1));
        Game game = newStartedGameWithPool(trackWithoutWindows(5),
                new ScriptedDie(WormColor.BLUE), pool, 2);

        TurnResult result = game.roll();

        assertTrue(result.isWin());
        assertFalse(result.isSupplyExhausted());
        assertEquals(List.of(game.getPlayers().get(0)), result.getWinners());
        assertEquals(List.of(game.getPlayers().get(0)), game.getWinners());
        assertTrue(game.isFinished());
    }

    @Test
    void segmentPoolIsExposedThroughGetter() {
        SegmentPool pool = new SegmentPool(1L);
        Game game = newStartedGameWithPool(new Track(), new ScriptedDie(), pool, 2);
        assertSame(pool, game.getSegmentPool());
    }

    @Test
    void newGameStartsInSetupPhaseWithoutWinner() {
        Game game = new Game(new Track(), new ScriptedDie(), players(2));
        assertEquals(GamePhase.SETUP, game.getPhase());
        assertFalse(game.isFinished());
        assertTrue(game.getWinner().isEmpty());
        assertFalse(game.isWindowResolved(0));
        assertFalse(game.isWindowResolved(1));
        assertFalse(game.canCurrentPlayerBet(BetToken.DAISY));
        assertFalse(game.canCurrentPlayerBet(BetToken.STRAWBERRY));
    }

    @Test
    void startMovesGameToInProgress() {
        Game game = new Game(new Track(), new ScriptedDie(), players(2));
        game.start();
        assertEquals(GamePhase.IN_PROGRESS, game.getPhase());
        assertTrue(game.canCurrentPlayerBet(BetToken.DAISY));
        assertTrue(game.canCurrentPlayerBet(BetToken.STRAWBERRY));
    }

    @Test
    void startTwiceThrows() {
        Game game = new Game(new Track(), new ScriptedDie(), players(2));
        game.start();
        assertThrows(IllegalStateException.class, game::start);
    }

    @Test
    void rollBeforeStartThrows() {
        Game game = new Game(new Track(), new ScriptedDie(WormColor.BLUE), players(2));
        assertThrows(IllegalStateException.class, game::roll);
    }

    @Test
    void isWindowResolvedRejectsInvalidIndex() {
        Game game = new Game(new Track(), new ScriptedDie(), players(2));
        assertThrows(IndexOutOfBoundsException.class, () -> game.isWindowResolved(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> game.isWindowResolved(2));
    }

    // --- Rolling & growing ---

    @Test
    void firstRollAddsSegmentAndPassesTurn() {
        Game game = newStartedGame(trackWithoutWindows(30),
                new ScriptedDie(WormColor.BLUE), 2);

        TurnResult result = game.roll();

        assertSame(game.getPlayers().get(0), result.getPlayer());
        assertEquals(WormColor.BLUE, result.getRolledColor());
        assertEquals(WormColor.BLUE, result.getSegment().getColor());
        assertEquals(1, result.getSegment().getLength());
        assertEquals(0, result.getFromPosition());
        assertEquals(1, result.getToPosition());
        assertEquals(1, result.getStepsMoved());
        assertTrue(result.getResolvedWindowIndices().isEmpty());
        assertTrue(result.getBetResults().isEmpty());
        assertFalse(result.isWin());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());

        Worm worm = game.getPlayers().get(0).getWorm();
        assertEquals(1, worm.getHeadPosition());
        assertEquals(1, worm.getSegmentCount());
        assertEquals(WormColor.BLUE, worm.getNewestSegment().getColor());
    }

    @Test
    void eachColorDrawsFromItsOwnPile() {
        for (WormColor color : WormColor.values()) {
            Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
            distribution.put(color, List.of(4));
            SegmentPool pool = new SegmentPool(distribution, new Random(1));
            Game game = newStartedGameWithPool(trackWithoutWindows(100),
                    new ScriptedDie(color), pool, 2);

            TurnResult result = game.roll();

            assertEquals(color, result.getRolledColor());
            assertEquals(4, result.getStepsMoved());
            assertEquals(4, result.getToPosition());
            assertEquals(0, pool.getAvailableCount(color));
        }
    }

    @Test
    void multipleRollsAccumulateHeadPositionAndSegments() {
        Game game = newStartedGame(trackWithoutWindows(100),
                new ScriptedDie(WormColor.BLUE, WormColor.RED, WormColor.GREEN), 2);

        game.roll(); // Player 1: BLUE -> 1
        game.roll(); // Player 2: RED -> 5
        TurnResult third = game.roll(); // Player 1: GREEN -> 4

        assertSame(game.getPlayers().get(0), third.getPlayer());
        assertEquals(1, third.getFromPosition());
        assertEquals(4, third.getToPosition());
        Worm p1 = game.getPlayers().get(0).getWorm();
        assertEquals(4, p1.getHeadPosition());
        assertEquals(2, p1.getSegmentCount());
        assertEquals(WormColor.GREEN, p1.getSegments().get(0).getColor());
        assertEquals(WormColor.BLUE, p1.getSegments().get(1).getColor());
        assertEquals(5, game.getPlayers().get(1).getWorm().getHeadPosition());
    }

    @Test
    void turnsRotateThroughAllPlayers() {
        Game game = newStartedGame(trackWithoutWindows(100),
                new ScriptedDie(WormColor.BLUE, WormColor.BLUE, WormColor.BLUE, WormColor.BLUE), 3);

        assertSame(game.getPlayers().get(0), game.roll().getPlayer());
        assertSame(game.getPlayers().get(1), game.roll().getPlayer());
        assertSame(game.getPlayers().get(2), game.roll().getPlayer());
        assertSame(game.getPlayers().get(0), game.roll().getPlayer());
    }

    // --- Winning ---

    @Test
    void reachingFinishWinsAndFinishesGame() {
        Game game = newStartedGame(trackWithoutWindows(5),
                new ScriptedDie(WormColor.RED), 2);

        TurnResult result = game.roll();

        assertTrue(result.isWin());
        assertSame(game.getPlayers().get(0), result.getWinner().orElseThrow());
        assertEquals(5, result.getToPosition());
        assertTrue(game.isFinished());
        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertSame(game.getPlayers().get(0), game.getWinner().orElseThrow());
    }

    @Test
    void overshootingFinishStillWinsAndKeepsFullHeadPosition() {
        Game game = newStartedGame(trackWithoutWindows(4),
                new ScriptedDie(WormColor.RED), 2);

        TurnResult result = game.roll();

        assertTrue(result.isWin());
        assertEquals(5, result.getToPosition());
        assertEquals(5, game.getPlayers().get(0).getWorm().getHeadPosition());
    }

    @Test
    void rollingAfterGameFinishedThrows() {
        Game game = newStartedGame(trackWithoutWindows(1),
                new ScriptedDie(WormColor.BLUE), 2);
        game.roll();
        assertThrows(IllegalStateException.class, game::roll);
    }

    // --- Viewing windows ---

    @Test
    void reachingWindowResolvesIt() {
        Game game = newStartedGame(new Track(30, List.of(10, 20)),
                new ScriptedDie(WormColor.PURPLE, WormColor.PURPLE, WormColor.PURPLE), 2);

        game.roll(); // Player 1: 6
        game.roll(); // Player 2: 6
        TurnResult result = game.roll(); // Player 1: 12 -> crosses window 10

        assertEquals(6, result.getFromPosition());
        assertEquals(12, result.getToPosition());
        assertEquals(List.of(0), result.getResolvedWindowIndices());
        assertTrue(game.isWindowResolved(0));
        assertFalse(game.isWindowResolved(1));
    }

    @Test
    void jumpingPastWindowStillCountsAsReached() {
        Game game = newStartedGame(new Track(30, List.of(10, 20)),
                new ScriptedDie(WormColor.PURPLE, WormColor.BLUE, WormColor.GREEN,
                        WormColor.BLUE, WormColor.RED), 2);

        game.roll(); // P1: 6
        game.roll(); // P2: 1
        game.roll(); // P1: 9
        game.roll(); // P2: 2
        TurnResult result = game.roll(); // P1: 9 -> 14 crosses 10

        assertEquals(9, result.getFromPosition());
        assertEquals(14, result.getToPosition());
        assertEquals(List.of(0), result.getResolvedWindowIndices());
        assertTrue(game.isWindowResolved(0));
    }

    // --- Betting ---

    @Test
    void placeBetConsumesTokenAndRecordsBet() {
        Game game = newStartedGame(new Track(30, List.of(2, 10)),
                new ScriptedDie(WormColor.BLUE), 2);
        Player alice = game.getPlayers().get(0);
        Player bob = game.getPlayers().get(1);

        Bet bet = game.placeBet(BetToken.DAISY, bob);

        assertSame(alice, bet.getBettor());
        assertEquals(BetToken.DAISY, bet.getToken());
        assertSame(bob, bet.getTarget());
        assertEquals(0, bet.getWindowIndex());
        assertEquals(2, bet.getWindowPosition());
        assertFalse(bet.isResolved());
        assertFalse(alice.hasToken(BetToken.DAISY));
        assertTrue(alice.hasToken(BetToken.STRAWBERRY));
        assertFalse(game.canCurrentPlayerBet(BetToken.DAISY));
        assertTrue(game.canCurrentPlayerBet(BetToken.STRAWBERRY));
        assertEquals(1, game.getBets().size());
    }

    @Test
    void correctBetAwardsBonusPointAndWhiteDaisyBlock() {
        Game game = newStartedGame(new Track(30, List.of(2, 10)),
                new ScriptedDie(WormColor.YELLOW), 2);
        Player alice = game.getPlayers().get(0);
        game.placeBet(BetToken.DAISY, alice);

        TurnResult result = game.roll();

        assertEquals(List.of(0), result.getResolvedWindowIndices());
        assertEquals(1, result.getBetResults().size());
        BetResult betResult = result.getBetResults().get(0);
        assertSame(alice, betResult.getBettor());
        assertEquals(BetToken.DAISY, betResult.getToken());
        assertSame(alice, betResult.getPredicted());
        assertSame(alice, betResult.getActualFirst());
        assertTrue(betResult.isCorrect());
        assertEquals(2, betResult.getWindowPosition());
        assertEquals(1, alice.getBonusPoints());
        assertTrue(game.getBets().get(0).isResolved());
        assertTrue(game.getBets().get(0).isCorrect());

        WormSegment reward = betResult.getRewardSegment();
        assertNotNull(reward);
        assertEquals(SegmentPattern.DAISY, reward.getPattern());
        assertEquals(1, reward.getLength());
        assertNull(reward.getColor());
        assertEquals(3, alice.getWorm().getHeadPosition());
        assertEquals(2, alice.getWorm().getSegmentCount());
        assertEquals(SegmentPattern.DAISY, alice.getWorm().getNewestSegment().getPattern());
    }

    @Test
    void winningStrawberryBetAddsWhiteStrawberryBlockOfLengthTwo() {
        Game game = newStartedGame(new Track(30, List.of(2, 4)),
                new ScriptedDie(WormColor.YELLOW, WormColor.YELLOW, WormColor.YELLOW), 2);
        Player alice = game.getPlayers().get(0);
        game.placeBet(BetToken.STRAWBERRY, alice);

        TurnResult first = game.roll(); // P1: 2 -> window 2 (index 0), no strawberry bets
        assertEquals(List.of(0), first.getResolvedWindowIndices());
        assertTrue(first.getBetResults().isEmpty());
        assertTrue(game.isWindowResolved(0));
        assertFalse(game.isWindowResolved(1));

        game.roll(); // P2: 2
        TurnResult third = game.roll(); // P1: 4 -> window 4 (index 1)

        assertEquals(List.of(1), third.getResolvedWindowIndices());
        assertEquals(1, third.getBetResults().size());
        BetResult betResult = third.getBetResults().get(0);
        assertTrue(betResult.isCorrect());
        assertEquals(BetToken.STRAWBERRY, betResult.getToken());
        assertEquals(1, alice.getBonusPoints());

        WormSegment reward = betResult.getRewardSegment();
        assertNotNull(reward);
        assertEquals(SegmentPattern.STRAWBERRY, reward.getPattern());
        assertEquals(2, reward.getLength());
        assertNull(reward.getColor());
        assertEquals(6, alice.getWorm().getHeadPosition());
        assertEquals(SegmentPattern.STRAWBERRY, alice.getWorm().getNewestSegment().getPattern());
    }

    @Test
    void rewardBlockGoesToTheBettorNotThePredictedWorm() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.BLUE, List.of(1, 1));
        distribution.put(WormColor.YELLOW, List.of(2, 2));
        SegmentPool pool = new SegmentPool(distribution, new Random(1));
        Game game = newStartedGameWithPool(new Track(30, List.of(2, 10)),
                new ScriptedDie(WormColor.BLUE, WormColor.YELLOW), pool, 2);
        Player alice = game.getPlayers().get(0);
        Player bob = game.getPlayers().get(1);
        game.placeBet(BetToken.DAISY, bob);

        game.roll(); // P1: BLUE 1 -> head 1
        TurnResult result = game.roll(); // P2: YELLOW 2 -> head 2, first to window 2

        assertEquals(1, result.getBetResults().size());
        BetResult betResult = result.getBetResults().get(0);
        assertTrue(betResult.isCorrect());
        assertSame(alice, betResult.getBettor());
        assertSame(bob, betResult.getPredicted());
        assertSame(bob, betResult.getActualFirst());
        assertNotNull(betResult.getRewardSegment());

        // Alice (bettor) gets the Daisy block, not Bob (the winning worm).
        assertEquals(2, alice.getWorm().getHeadPosition());
        assertEquals(2, alice.getWorm().getSegmentCount());
        assertEquals(SegmentPattern.DAISY, alice.getWorm().getNewestSegment().getPattern());
        assertEquals(2, bob.getWorm().getHeadPosition());
        assertEquals(1, bob.getWorm().getSegmentCount());
    }

    @Test
    void rewardBlockCanPushBettorThroughFinishLineToWin() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.BLUE, List.of(1, 1));
        SegmentPool pool = new SegmentPool(distribution, new Random(1));
        Game game = newStartedGameWithPool(new Track(2, List.of(1)),
                new ScriptedDie(WormColor.BLUE), pool, 2);
        Player alice = game.getPlayers().get(0);
        game.placeBet(BetToken.DAISY, alice);

        TurnResult result = game.roll(); // BLUE 1 -> window 1 -> Daisy block 1 -> head 2 = finish

        assertTrue(result.isWin());
        assertFalse(result.isSupplyExhausted());
        assertEquals(List.of(alice), result.getWinners());
        assertTrue(game.isFinished());
        assertEquals(2, alice.getWorm().getHeadPosition());
        assertEquals(SegmentPattern.DAISY, alice.getWorm().getNewestSegment().getPattern());
    }

    @Test
    void wrongBetAwardsNoBonusPoint() {
        Game game = newStartedGame(new Track(30, List.of(2, 10)),
                new ScriptedDie(WormColor.YELLOW), 2);
        Player alice = game.getPlayers().get(0);
        Player bob = game.getPlayers().get(1);
        game.placeBet(BetToken.DAISY, bob);

        TurnResult result = game.roll();

        assertEquals(1, result.getBetResults().size());
        BetResult betResult = result.getBetResults().get(0);
        assertFalse(betResult.isCorrect());
        assertSame(alice, betResult.getActualFirst());
        assertSame(bob, betResult.getPredicted());
        assertEquals(0, alice.getBonusPoints());
        assertEquals(0, bob.getBonusPoints());
        assertTrue(game.getBets().get(0).isResolved());
        assertFalse(game.getBets().get(0).isCorrect());
    }

    @Test
    void allBetsOnWindowResolveTogether() {
        Game game = newStartedGame(new Track(30, List.of(2, 10)),
                new ScriptedDie(WormColor.BLUE, WormColor.BLUE, WormColor.YELLOW), 2);
        Player alice = game.getPlayers().get(0);
        Player bob = game.getPlayers().get(1);

        game.placeBet(BetToken.DAISY, alice);
        game.roll(); // P1: 1

        game.placeBet(BetToken.DAISY, alice); // P2 bets on Alice
        game.roll(); // P2: 1

        TurnResult result = game.roll(); // P1: 3 -> window 2

        assertEquals(2, result.getBetResults().size());
        assertTrue(result.getBetResults().stream().allMatch(BetResult::isCorrect));
        assertEquals(1, alice.getBonusPoints());
        assertEquals(1, bob.getBonusPoints());
    }

    @Test
    void onlyFirstWormToWindowResolvesBets() {
        Game game = newStartedGame(new Track(30, List.of(2, 10)),
                new ScriptedDie(WormColor.YELLOW, WormColor.YELLOW), 2);
        Player alice = game.getPlayers().get(0);
        Player bob = game.getPlayers().get(1);
        game.placeBet(BetToken.DAISY, alice);

        TurnResult first = game.roll(); // P1 reaches window 2
        assertEquals(1, first.getBetResults().size());
        assertTrue(game.isWindowResolved(0));

        // Bob can no longer place a bet on the resolved window.
        assertFalse(game.canCurrentPlayerBet(BetToken.DAISY));
        assertThrows(IllegalStateException.class,
                () -> game.placeBet(BetToken.DAISY, bob));

        TurnResult second = game.roll(); // P2 also reaches 2, but window already resolved
        assertTrue(second.getResolvedWindowIndices().isEmpty());
        assertTrue(second.getBetResults().isEmpty());
        assertEquals(1, alice.getBonusPoints());
        assertEquals(0, bob.getBonusPoints());
    }

    @Test
    void placingSameTokenTwiceThrows() {
        Game game = newStartedGame(new Track(30, List.of(2, 10)),
                new ScriptedDie(WormColor.BLUE), 2);
        Player alice = game.getPlayers().get(0);
        Player bob = game.getPlayers().get(1);
        game.placeBet(BetToken.DAISY, alice);
        assertThrows(IllegalStateException.class, () -> game.placeBet(BetToken.DAISY, bob));
        assertEquals(1, game.getBets().size());
    }

    @Test
    void placingBetBeforeStartThrows() {
        Game game = new Game(new Track(), new ScriptedDie(), players(2));
        Player alice = game.getPlayers().get(0);
        assertThrows(IllegalStateException.class, () -> game.placeBet(BetToken.DAISY, alice));
    }

    @Test
    void placingBetOnForeignPlayerThrows() {
        Game game = newStartedGame(new Track(), new ScriptedDie(), 2);
        Player stranger = new Player("Stranger", new Worm());
        assertThrows(IllegalArgumentException.class, () -> game.placeBet(BetToken.DAISY, stranger));
        assertTrue(game.getPlayers().get(0).hasToken(BetToken.DAISY));
    }

    @Test
    void placingBetWithNullArgumentsThrows() {
        Game game = newStartedGame(new Track(), new ScriptedDie(), 2);
        Player alice = game.getPlayers().get(0);
        assertThrows(NullPointerException.class, () -> game.placeBet(null, alice));
        assertThrows(NullPointerException.class, () -> game.placeBet(BetToken.DAISY, null));
    }

    @Test
    void placingBetForMissingWindowThrows() {
        Game game = newStartedGame(new Track(5, List.of(2)), new ScriptedDie(WormColor.BLUE), 2);
        Player alice = game.getPlayers().get(0);
        assertThrows(IllegalStateException.class,
                () -> game.placeBet(BetToken.STRAWBERRY, alice));
        assertTrue(alice.hasToken(BetToken.STRAWBERRY));
    }

    @Test
    void bonusPointsDoNotDecideTheWinner() {
        Game game = newStartedGame(new Track(4, List.of(2)),
                new ScriptedDie(WormColor.BLUE, WormColor.YELLOW, WormColor.BLUE,
                        WormColor.YELLOW), 2);
        Player alice = game.getPlayers().get(0);
        Player bob = game.getPlayers().get(1);
        game.placeBet(BetToken.DAISY, alice);

        game.roll(); // P1: 1
        game.roll(); // P2: 2 -> window 2, Alice's bet misses
        game.roll(); // P1: 2
        TurnResult last = game.roll(); // P2: 4 -> finish

        assertTrue(last.isWin());
        assertSame(bob, last.getWinner().orElseThrow());
        assertEquals(0, alice.getBonusPoints());
        assertEquals(0, bob.getBonusPoints());
    }

    // --- History & collections ---

    @Test
    void historyRecordsEveryRoll() {
        Game game = newStartedGame(trackWithoutWindows(30),
                new ScriptedDie(WormColor.BLUE, WormColor.RED), 2);
        game.roll();
        game.roll();

        List<TurnResult> history = game.getHistory();
        assertEquals(2, history.size());
        assertEquals(WormColor.BLUE, history.get(0).getRolledColor());
        assertEquals(WormColor.RED, history.get(1).getRolledColor());
        assertThrows(UnsupportedOperationException.class, () -> history.add(null));
    }

    @Test
    void playerAndBetListsAreUnmodifiable() {
        Game game = newStartedGame(new Track(), new ScriptedDie(WormColor.BLUE), 2);
        assertThrows(UnsupportedOperationException.class,
                () -> game.getPlayers().add(new Player("Extra", new Worm())));
        assertThrows(UnsupportedOperationException.class,
                () -> game.getBets().add(null));
    }
}
