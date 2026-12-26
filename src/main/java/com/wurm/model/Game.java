package com.wurm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Core game state and rules of the worm race.
 *
 * <p>2-4 players take turns rolling the color die. The rolled color determines
 * the length of the segment added to the active player's worm. The first worm
 * whose head reaches the finish line wins. Before rolling, a player may place
 * their Daisy or Strawberry betting token on any worm; the first worm to reach
 * the corresponding viewing window resolves all bets on that window, and
 * correct bettors gain one bonus point.</p>
 */
public class Game {
    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;

    private final Track track;
    private final Die die;
    private final SegmentPool segmentPool;
    private final List<Player> players;
    private final List<TurnResult> history = new ArrayList<>();
    private final List<Bet> bets = new ArrayList<>();
    private final boolean[] windowResolved;

    private int currentPlayerIndex;
    private GamePhase phase = GamePhase.SETUP;
    private List<Player> winners = Collections.emptyList();

    public Game(Track track, Die die, List<Player> players) {
        this(track, die, new SegmentPool(), players);
    }

    public Game(Track track, Die die, SegmentPool segmentPool, List<Player> players) {
        this.track = Objects.requireNonNull(track, "track must not be null");
        this.die = Objects.requireNonNull(die, "die must not be null");
        this.segmentPool = Objects.requireNonNull(segmentPool, "segmentPool must not be null");
        Objects.requireNonNull(players, "players must not be null");

        if (players.size() < MIN_PLAYERS || players.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "Game needs between " + MIN_PLAYERS + " and " + MAX_PLAYERS
                            + " players, got " + players.size());
        }
        for (Player player : players) {
            if (player == null) {
                throw new IllegalArgumentException("players must not contain null");
            }
        }

        this.players = Collections.unmodifiableList(new ArrayList<>(players));
        this.windowResolved = new boolean[track.getWindowCount()];
    }

    /**
     * Moves the game from SETUP into IN_PROGRESS.
     */
    public void start() {
        if (phase != GamePhase.SETUP) {
            throw new IllegalStateException("Game has already been started");
        }
        phase = GamePhase.IN_PROGRESS;
    }

    /**
     * Places one of the current player's betting tokens on a target worm,
     * before the player rolls the die.
     */
    public Bet placeBet(BetToken token, Player target) {
        if (phase != GamePhase.IN_PROGRESS) {
            throw new IllegalStateException("Bets can only be placed during the game");
        }
        Objects.requireNonNull(token, "token must not be null");
        Objects.requireNonNull(target, "target must not be null");
        if (!players.contains(target)) {
            throw new IllegalArgumentException("Target player is not part of this game");
        }

        int windowIndex = token.getWindowIndex();
        if (windowIndex >= track.getWindowCount()) {
            throw new IllegalStateException(
                    "The track has no viewing window for the " + token.getDisplayName() + " token");
        }
        if (windowResolved[windowIndex]) {
            throw new IllegalStateException(
                    "The " + token.getDisplayName() + " window has already been passed");
        }

        Player current = getCurrentPlayer();
        if (!current.hasToken(token)) {
            throw new IllegalStateException(
                    current.getName() + " has already placed the " + token.getDisplayName() + " token");
        }

        current.consumeToken(token);
        Bet bet = new Bet(current, token, target, windowIndex,
                track.getWindowPosition(windowIndex));
        bets.add(bet);
        return bet;
    }

    /**
     * Whether the current player may still place the given betting token.
     */
    public boolean canCurrentPlayerBet(BetToken token) {
        if (phase != GamePhase.IN_PROGRESS) {
            return false;
        }
        int windowIndex = token.getWindowIndex();
        return windowIndex < track.getWindowCount()
                && !windowResolved[windowIndex]
                && getCurrentPlayer().hasToken(token);
    }

    /**
     * Performs one roll for the current player, grows the player's worm and
     * resolves any viewing windows and bets that are reached.
     *
     * @return an immutable description of what happened
     */
    public TurnResult roll() {
        if (phase != GamePhase.IN_PROGRESS) {
            throw new IllegalStateException("Cannot roll the die in phase " + phase);
        }

        Player current = getCurrentPlayer();
        Worm worm = current.getWorm();
        int fromPosition = worm.getHeadPosition();

        if (segmentPool.isExhausted()) {
            // All piles are already empty: farthest worm(s) win immediately.
            List<Player> farthest = finishWithFarthestWorms();
            TurnResult result = TurnResult.exhaustedBeforeRoll(current, fromPosition, farthest);
            history.add(result);
            return result;
        }

        WormColor rolledColor = die.roll();
        Optional<WormSegment> drawn = segmentPool.drawRandomSegment(rolledColor);
        // Empty pile rule: re-roll from the remaining non-empty colors.
        while (drawn.isEmpty()) {
            rolledColor = die.roll();
            drawn = segmentPool.drawRandomSegment(rolledColor);
        }

        WormSegment segment = drawn.get();
        rolledColor = segment.getColor();
        worm.addSegment(segment);

        List<Integer> newlyResolvedWindows = new ArrayList<>();
        List<BetResult> betResults = new ArrayList<>();

        // Resolve viewing windows. The first worm at or past an unresolved window
        // resolves it; correct bets award special blocks, which may push a worm
        // past a later window in the same roll.
        boolean resolvedAny = true;
        while (resolvedAny) {
            resolvedAny = false;
            for (int i = 0; i < track.getWindowCount(); i++) {
                if (windowResolved[i]) {
                    continue;
                }
                Player firstAtWindow = findFirstAtWindow(i);
                if (firstAtWindow != null) {
                    windowResolved[i] = true;
                    newlyResolvedWindows.add(i);
                    resolveBetsForWindow(i, firstAtWindow, betResults);
                    resolvedAny = true;
                }
            }
        }

        int toPosition = worm.getHeadPosition();

        List<Player> finishers = new ArrayList<>();
        for (Player player : players) {
            if (track.isFinishReached(player.getWorm().getHeadPosition())) {
                finishers.add(player);
            }
        }

        List<Player> turnWinners;
        boolean supplyExhausted = false;
        if (!finishers.isEmpty()) {
            winners = Collections.unmodifiableList(finishers);
            phase = GamePhase.FINISHED;
            turnWinners = winners;
        } else if (segmentPool.isExhausted()) {
            // All piles are empty before any worm reached the finish line:
            // the worm(s) farthest along the track win immediately.
            turnWinners = finishWithFarthestWorms();
            supplyExhausted = true;
        } else {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            turnWinners = Collections.emptyList();
        }

        TurnResult result = new TurnResult(
                current, rolledColor, segment, fromPosition, toPosition,
                newlyResolvedWindows, betResults, turnWinners, supplyExhausted);
        history.add(result);
        return result;
    }

    /**
     * Finds the worm that is farthest at or past the given window, or null if
     * no worm has reached it yet.
     */
    private Player findFirstAtWindow(int windowIndex) {
        int windowPosition = track.getWindowPosition(windowIndex);
        Player first = null;
        int bestHead = -1;
        for (Player player : players) {
            int head = player.getWorm().getHeadPosition();
            if (head >= windowPosition && head > bestHead) {
                first = player;
                bestHead = head;
            }
        }
        return first;
    }

    /**
     * Resolves all unresolved bets on the given window and awards correct
     * bettors their special white pattern block.
     */
    private void resolveBetsForWindow(int windowIndex, Player firstPlayer,
                                      List<BetResult> betResults) {
        for (Bet bet : bets) {
            if (bet.isResolved() || bet.getWindowIndex() != windowIndex) {
                continue;
            }
            bet.resolve(firstPlayer);
            WormSegment reward = null;
            if (bet.isCorrect()) {
                bet.getBettor().addBonusPoint();
                reward = WormSegment.special(
                        bet.getToken().getRewardPattern(), bet.getToken().getRewardLength());
                bet.getBettor().getWorm().addSegment(reward);
            }
            betResults.add(new BetResult(
                    bet.getBettor(), bet.getToken(), bet.getTarget(),
                    firstPlayer, bet.isCorrect(), bet.getWindowPosition(), reward));
        }
    }

    /**
     * Ends the game immediately with every worm tied for the farthest head
     * position as winner.
     */
    private List<Player> finishWithFarthestWorms() {
        int farthest = -1;
        for (Player player : players) {
            farthest = Math.max(farthest, player.getWorm().getHeadPosition());
        }
        List<Player> topWorms = new ArrayList<>();
        for (Player player : players) {
            if (player.getWorm().getHeadPosition() == farthest) {
                topWorms.add(player);
            }
        }
        winners = Collections.unmodifiableList(topWorms);
        phase = GamePhase.FINISHED;
        return winners;
    }

    public boolean isWindowResolved(int windowIndex) {
        if (windowIndex < 0 || windowIndex >= windowResolved.length) {
            throw new IndexOutOfBoundsException("windowIndex out of range: " + windowIndex);
        }
        return windowResolved[windowIndex];
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public GamePhase getPhase() {
        return phase;
    }

    public boolean isFinished() {
        return phase == GamePhase.FINISHED;
    }

    public Optional<Player> getWinner() {
        return winners.isEmpty() ? Optional.empty() : Optional.of(winners.get(0));
    }

    /**
     * All winners of the game (more than one when the supply is exhausted and
     * several worms tie for the farthest position).
     */
    public List<Player> getWinners() {
        return winners;
    }

    public Track getTrack() {
        return track;
    }

    public SegmentPool getSegmentPool() {
        return segmentPool;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public List<TurnResult> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public List<Bet> getBets() {
        return Collections.unmodifiableList(bets);
    }
}
