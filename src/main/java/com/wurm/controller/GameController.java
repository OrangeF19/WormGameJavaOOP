package com.wurm.controller;

import com.wurm.model.Bet;
import com.wurm.model.BetToken;
import com.wurm.model.ColorDie;
import com.wurm.model.Die;
import com.wurm.model.Game;
import com.wurm.model.Player;
import com.wurm.model.SegmentPool;
import com.wurm.model.Track;
import com.wurm.model.TurnResult;
import com.wurm.model.Worm;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * Orchestrates game creation, betting and turn execution. The view talks to
 * the game through this controller instead of manipulating the model directly.
 */
public class GameController {
    private final Track track;
    private final Die die;
    private final BiFunction<Integer, Integer, SegmentPool> segmentPoolFactory;
    private Game game;

    public GameController() {
        this(new Track(), new ColorDie());
    }

    public GameController(Track track, Die die) {
        this(track, die, (playerCount, trackLength) -> new SegmentPool(playerCount, trackLength));
    }

    /**
     * @param segmentPoolFactory creates a fresh shuffled supply for each new
     *                           game; receives the player count and track
     *                           length so the minimum-supply check can be applied
     */
    public GameController(Track track, Die die,
                          BiFunction<Integer, Integer, SegmentPool> segmentPoolFactory) {
        this.track = Objects.requireNonNull(track, "track must not be null");
        this.die = Objects.requireNonNull(die, "die must not be null");
        this.segmentPoolFactory = Objects.requireNonNull(
                segmentPoolFactory, "segmentPoolFactory must not be null");
    }

    /**
     * Creates a new game with one fresh worm per player.
     */
    public Game createGame(List<String> playerNames) {
        Objects.requireNonNull(playerNames, "playerNames must not be null");
        int count = playerNames.size();
        if (count < Game.MIN_PLAYERS || count > Game.MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "Need between " + Game.MIN_PLAYERS + " and " + Game.MAX_PLAYERS
                            + " players, got " + count);
        }

        List<Player> players = new ArrayList<>();
        Set<String> seenNames = new HashSet<>();
        for (int i = 0; i < count; i++) {
            Player player = new Player(playerNames.get(i), new Worm());
            String key = player.getName().toLowerCase(Locale.ROOT);
            if (!seenNames.add(key)) {
                throw new IllegalArgumentException(
                        "Player names must be unique: " + player.getName());
            }
            players.add(player);
        }

        SegmentPool pool = segmentPoolFactory.apply(count, track.getFinishLine());
        game = new Game(track, die, pool, players);
        return game;
    }

    public void startGame() {
        requireGame();
        game.start();
    }

    /**
     * Places one of the current player's betting tokens on a target worm.
     */
    public Bet placeBet(BetToken token, Player target) {
        requireGame();
        return game.placeBet(token, target);
    }

    public TurnResult playTurn() {
        requireGame();
        return game.roll();
    }

    /**
     * Plays turns until the game is finished. Intended for simulations and tests.
     */
    public Optional<Player> playToEnd() {
        requireGame();
        while (!game.isFinished()) {
            game.roll();
        }
        return game.getWinner();
    }

    public Game getGame() {
        requireGame();
        return game;
    }

    private void requireGame() {
        if (game == null) {
            throw new IllegalStateException("No game has been created yet");
        }
    }
}
