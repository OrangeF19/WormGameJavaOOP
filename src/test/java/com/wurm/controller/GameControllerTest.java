package com.wurm.controller;

import com.wurm.model.Bet;
import com.wurm.model.BetToken;
import com.wurm.model.Die;
import com.wurm.model.Game;
import com.wurm.model.GamePhase;
import com.wurm.model.Player;
import com.wurm.model.SegmentPool;
import com.wurm.model.Track;
import com.wurm.model.Worm;
import com.wurm.model.WormColor;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameControllerTest {

    private static final class QueueDie implements Die {
        private final Deque<WormColor> colors = new ArrayDeque<>();

        QueueDie(WormColor... colors) {
            for (WormColor color : colors) {
                this.colors.addLast(color);
            }
        }

        @Override
        public WormColor roll() {
            if (colors.isEmpty()) {
                throw new IllegalStateException("QueueDie is empty");
            }
            return colors.removeFirst();
        }
    }

    @Test
    void createGameCreatesOneFreshWormPerPlayer() {
        GameController controller = new GameController(new Track(), new QueueDie());
        Game game = controller.createGame(List.of("Alice", "Bob", "Cara", "Dan"));

        assertEquals(4, game.getPlayers().size());
        assertEquals("Alice", game.getPlayers().get(0).getName());
        assertEquals("Dan", game.getPlayers().get(3).getName());
        for (Player player : game.getPlayers()) {
            assertEquals(0, player.getWorm().getHeadPosition());
            assertEquals(0, player.getWorm().getSegmentCount());
            assertTrue(player.hasToken(BetToken.DAISY));
            assertTrue(player.hasToken(BetToken.STRAWBERRY));
        }
        assertEquals(GamePhase.SETUP, game.getPhase());
    }

    @Test
    void createGameRejectsInvalidPlayerCounts() {
        GameController controller = new GameController(new Track(), new QueueDie());
        assertThrows(IllegalArgumentException.class, () -> controller.createGame(List.of("Alice")));
        assertThrows(IllegalArgumentException.class, () -> controller.createGame(List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> controller.createGame(List.of("A", "B", "C", "D", "E")));
    }

    @Test
    void createGameRejectsDuplicateNamesCaseInsensitively() {
        GameController controller = new GameController(new Track(), new QueueDie());
        assertThrows(IllegalArgumentException.class,
                () -> controller.createGame(List.of("Alice", "alice")));
    }

    @Test
    void createGameRejectsBlankName() {
        GameController controller = new GameController(new Track(), new QueueDie());
        assertThrows(IllegalArgumentException.class,
                () -> controller.createGame(List.of("Alice", "   ")));
    }

    @Test
    void createGameRejectsNullNameList() {
        GameController controller = new GameController(new Track(), new QueueDie());
        assertThrows(NullPointerException.class, () -> controller.createGame(null));
    }

    @Test
    void methodsBeforeCreateGameThrow() {
        GameController controller = new GameController(new Track(), new QueueDie());
        assertThrows(IllegalStateException.class, controller::startGame);
        assertThrows(IllegalStateException.class, controller::playTurn);
        assertThrows(IllegalStateException.class, controller::playToEnd);
        assertThrows(IllegalStateException.class, controller::getGame);
        assertThrows(IllegalStateException.class,
                () -> controller.placeBet(BetToken.DAISY, new Player("Alice", new Worm())));
    }

    @Test
    void createGameStartsWithFreshFullSegmentPoolEachTime() {
        GameController controller = new GameController(new Track(10, List.of()),
                new QueueDie(WormColor.BLUE));
        Game first = controller.createGame(List.of("Alice", "Bob"));
        int blueBefore = first.getSegmentPool().getAvailableCount(WormColor.BLUE);
        assertTrue(blueBefore >= SegmentPool.MIN_SEGMENTS_PER_COLOR
                && blueBefore <= SegmentPool.MAX_SEGMENTS_PER_COLOR);
        controller.startGame();
        controller.playTurn();
        assertEquals(blueBefore - 1,
                first.getSegmentPool().getAvailableCount(WormColor.BLUE));

        Game second = controller.createGame(List.of("Alice", "Bob"));
        int blueAfter = second.getSegmentPool().getAvailableCount(WormColor.BLUE);
        assertTrue(blueAfter >= SegmentPool.MIN_SEGMENTS_PER_COLOR
                && blueAfter <= SegmentPool.MAX_SEGMENTS_PER_COLOR);
        assertNotSame(first.getSegmentPool(), second.getSegmentPool());
    }

    @Test
    void createGameAppliesMinimumSupplyCheck() {
        GameController controller = new GameController(new Track(30, List.of()),
                new QueueDie(WormColor.BLUE));
        Game game = controller.createGame(List.of("Alice", "Bob", "Cara", "Dan"));
        int minimum = 4 * (30 - 1) + 1;
        assertTrue(game.getSegmentPool().getRemainingLength() >= minimum);
    }

    @Test
    void customSegmentPoolFactoryIsUsed() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.BLUE, List.of(1, 2, 3));
        GameController controller = new GameController(new Track(100, List.of()),
                new QueueDie(WormColor.BLUE),
                (players, finishLine) -> new SegmentPool(distribution, new Random(1)));

        Game game = controller.createGame(List.of("Alice", "Bob"));

        assertEquals(3, game.getSegmentPool().getAvailableCount(WormColor.BLUE));
        assertEquals(0, game.getSegmentPool().getAvailableCount(WormColor.RED));
    }

    @Test
    void constructorRejectsNullSegmentPoolFactory() {
        assertThrows(NullPointerException.class,
                () -> new GameController(new Track(), new QueueDie(), null));
    }

    @Test
    void playTurnBeforeStartThrows() {
        GameController controller = new GameController(new Track(), new QueueDie(WormColor.BLUE));
        controller.createGame(List.of("Alice", "Bob"));
        assertThrows(IllegalStateException.class, controller::playTurn);
    }

    @Test
    void startGameAndPlayTurnWork() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.YELLOW, List.of(2, 2));
        GameController controller = new GameController(new Track(),
                new QueueDie(WormColor.YELLOW),
                (players, finishLine) -> new SegmentPool(distribution, new Random(1)));
        Game game = controller.createGame(List.of("Alice", "Bob"));
        controller.startGame();

        assertSame(game, controller.getGame());
        var result = controller.playTurn();
        assertEquals(2, result.getToPosition());
        assertEquals(WormColor.YELLOW, result.getRolledColor());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void placeBetDelegatesToGame() {
        GameController controller = new GameController(new Track(), new QueueDie(WormColor.BLUE));
        Game game = controller.createGame(List.of("Alice", "Bob"));
        controller.startGame();
        Player bob = game.getPlayers().get(1);

        Bet bet = controller.placeBet(BetToken.DAISY, bob);

        assertSame(game.getPlayers().get(0), bet.getBettor());
        assertSame(bob, bet.getTarget());
        assertEquals(1, game.getBets().size());
    }

    @Test
    void playToEndFinishesGameAndReturnsWinner() {
        Map<WormColor, List<Integer>> distribution = new EnumMap<>(WormColor.class);
        distribution.put(WormColor.YELLOW, List.of(2, 2));
        distribution.put(WormColor.BLUE, List.of(2, 2));
        GameController controller = new GameController(new Track(3, List.of()),
                new QueueDie(WormColor.YELLOW, WormColor.YELLOW, WormColor.BLUE, WormColor.BLUE),
                (players, finishLine) -> new SegmentPool(distribution, new Random(1)));
        Game game = controller.createGame(List.of("Alice", "Bob"));
        controller.startGame();

        Optional<Player> winner = controller.playToEnd();

        assertTrue(winner.isPresent());
        assertTrue(game.isFinished());
        assertSame(game.getWinner().orElseThrow(), winner.orElseThrow());
        assertFalse(game.getHistory().isEmpty());
    }

    @Test
    void playToEndFinishesWithFarthestWormsWhenSupplyExhausted() {
        SegmentPool emptyPool = new SegmentPool(new EnumMap<>(WormColor.class), new Random(1));
        GameController controller = new GameController(new Track(30, List.of()),
                new QueueDie(WormColor.BLUE), (players, finishLine) -> emptyPool);
        Game game = controller.createGame(List.of("Alice", "Bob"));
        controller.startGame();

        Optional<Player> winner = controller.playToEnd();

        assertTrue(winner.isPresent());
        assertTrue(game.isFinished());
        assertEquals(2, game.getWinners().size());
    }
}
