package com.wurm.view;

import com.wurm.controller.GameController;
import com.wurm.model.BetResult;
import com.wurm.model.BetToken;
import com.wurm.model.Game;
import com.wurm.model.Player;
import com.wurm.model.Track;
import com.wurm.model.TurnResult;
import com.wurm.model.Worm;
import com.wurm.model.WormColor;
import com.wurm.model.WormSegment;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

/**
 * Text-based console view for the worm race. Used as a fallback / debug view
 * (the JavaFX view implements the hidden soil lid).
 */
public class ConsoleView {
    private static final int NAME_COLUMN_WIDTH = 12;

    private final PrintStream out;

    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    public void showWelcome() {
        out.println("==============================================");
        out.println("   DA IST DER WURM DRIN - Worm Race (Console)");
        out.println("==============================================");
        out.println("Roll the color die and draw a block from that color's pile:");
        out.println("  Each color has 4-10 blocks of random lengths 1-6 (shuffled).");
        out.println("If a rolled color's pile is empty, the die is re-rolled.");
        out.println("If all piles are empty, the farthest worm(s) win immediately.");
        out.println("First worm to push its head through the finish line wins!");
        out.println("Before rolling you may bet a Daisy (window 1) or Strawberry");
        out.println("(window 2) token on the worm you think reaches that window first.");
        out.println("A correct Daisy bet adds a white Daisy block (length 1) to your worm;");
        out.println("a correct Strawberry bet adds a white Strawberry block (length 2).");
        out.println("(Console view shows all positions; the JavaFX view uses the soil lid.)");
        out.println();
    }

    public int askPlayerCount(Scanner scanner) {
        while (true) {
            out.print("How many players? (" + Game.MIN_PLAYERS + "-" + Game.MAX_PLAYERS + "): ");
            String line = scanner.nextLine().trim();
            try {
                int count = Integer.parseInt(line);
                if (count >= Game.MIN_PLAYERS && count <= Game.MAX_PLAYERS) {
                    return count;
                }
            } catch (NumberFormatException ignored) {
                // fall through to the error message
            }
            out.println("Please enter a number from " + Game.MIN_PLAYERS
                    + " to " + Game.MAX_PLAYERS + ".");
        }
    }

    public List<String> askPlayerNames(Scanner scanner, int playerCount) {
        List<String> names = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 1; i <= playerCount; i++) {
            while (true) {
                out.print("Name for player " + i + ": ");
                String name = scanner.nextLine().trim();
                if (name.isEmpty()) {
                    out.println("The name must not be empty.");
                    continue;
                }
                if (name.length() > Player.MAX_NAME_LENGTH) {
                    out.println("Name must be at most " + Player.MAX_NAME_LENGTH + " characters.");
                    continue;
                }
                String key = name.toLowerCase(Locale.ROOT);
                if (!seen.add(key)) {
                    out.println("That name is already taken.");
                    continue;
                }
                names.add(name);
                break;
            }
        }
        return names;
    }

    /**
     * Offers the current player their still-available betting tokens before
     * they roll the die.
     */
    public void promptBets(Scanner scanner, GameController controller, Game game) {
        Player current = game.getCurrentPlayer();
        for (BetToken token : BetToken.values()) {
            if (!game.canCurrentPlayerBet(token)) {
                continue;
            }
            int windowIndex = token.getWindowIndex();
            int windowPosition = game.getTrack().getWindowPosition(windowIndex);
            out.print(current.getName() + ", place " + token.getDisplayName()
                    + " bet for window " + (windowIndex + 1) + " (space " + windowPosition
                    + ")? (y/N): ");
            String answer = scanner.nextLine().trim();
            if (!answer.equalsIgnoreCase("y") && !answer.equalsIgnoreCase("yes")) {
                continue;
            }

            List<Player> players = game.getPlayers();
            out.println("Bet on which worm?");
            for (int i = 0; i < players.size(); i++) {
                out.println("  " + (i + 1) + ") " + players.get(i).getName());
            }
            while (true) {
                out.print("Choose 1-" + players.size() + ": ");
                String choice = scanner.nextLine().trim();
                try {
                    int index = Integer.parseInt(choice);
                    if (index >= 1 && index <= players.size()) {
                        Player target = players.get(index - 1);
                        controller.placeBet(token, target);
                        out.println("Bet placed: " + current.getName() + " bets the "
                                + token.getDisplayName() + " on " + target.getName() + "'s worm.");
                        break;
                    }
                } catch (NumberFormatException ignored) {
                    // fall through to the error message
                }
                out.println("Invalid choice.");
            }
        }
    }

    public void pressEnterToRoll(Scanner scanner, Player player) {
        out.println();
        out.print(player.getName() + ", press Enter to roll the color die...");
        scanner.nextLine();
    }

    public void printTurnResult(TurnResult result) {
        Player player = result.getPlayer();
        if (result.getSegment() == null) {
            out.println(player.getName() + " cannot roll: all segment piles are already empty.");
        } else {
            out.println(player.getName() + " rolled "
                    + result.getRolledColor().getDisplayName()
                    + " (" + result.getSegment().getLength() + ").");
            out.println("  Worm grows by " + result.getStepsMoved() + ": head "
                    + result.getFromPosition() + " -> " + result.getToPosition() + ".");
            for (int windowIndex : result.getResolvedWindowIndices()) {
                out.println("  First to reach viewing window " + (windowIndex + 1) + ": "
                        + player.getName() + "!");
            }
            for (BetResult bet : result.getBetResults()) {
                StringBuilder line = new StringBuilder("  Bet: ")
                        .append(bet.getBettor().getName()).append("'s ")
                        .append(bet.getToken().getDisplayName()).append(" on ")
                        .append(bet.getPredicted().getName())
                        .append(bet.isCorrect() ? " -> CORRECT (+1 bonus point" : " -> missed");
                if (bet.isCorrect() && bet.getRewardSegment() != null) {
                    line.append(", white ").append(bet.getToken().getDisplayName())
                            .append(" block (").append(bet.getRewardSegment().getLength())
                            .append(") added");
                }
                if (bet.isCorrect()) {
                    line.append(")");
                }
                out.println(line);
            }
        }
        if (result.isSupplyExhausted()) {
            StringBuilder winners = new StringBuilder();
            for (Player winner : result.getWinners()) {
                if (winners.length() > 0) {
                    winners.append(", ");
                }
                winners.append(winner.getName()).append(" (head ")
                        .append(winner.getWorm().getHeadPosition()).append(")");
            }
            out.println("  All segment piles are empty! Farthest worm(s) win: " + winners + ".");
        } else if (result.isWin()) {
            StringBuilder names = new StringBuilder();
            for (Player winner : result.getWinners()) {
                if (names.length() > 0) {
                    names.append(", ");
                }
                names.append(winner.getName());
            }
            out.println("  " + names + " reached the finish line!");
        }
    }

    public void printBoard(Game game) {
        Track track = game.getTrack();
        out.println();
        out.println("Track (finish " + track.getFinishLine() + ", windows "
                + track.getWindowPositions() + ") - console view shows all positions:");
        for (Player player : game.getPlayers()) {
            Worm worm = player.getWorm();
            StringBuilder segments = new StringBuilder();
            for (WormSegment segment : worm.getSegments()) {
                segments.append('[').append(segment.getSymbol())
                        .append(segment.getLength()).append(']');
            }
            if (segments.length() == 0) {
                segments.append("(no segments)");
            }
            out.println(String.format("%-" + NAME_COLUMN_WIDTH + "s head %2d/%-2d | %s | bonus %d",
                    truncate(player.getName(), NAME_COLUMN_WIDTH),
                    worm.getHeadPosition(), track.getFinishLine(),
                    segments, player.getBonusPoints()));
        }
        StringBuilder supply = new StringBuilder("Supply:");
        for (WormColor color : WormColor.values()) {
            supply.append(' ').append(color.getSymbol()).append(':')
                    .append(game.getSegmentPool().getAvailableCount(color));
        }
        out.println(supply);
        out.println();
    }

    public void printWinner(Game game) {
        List<Player> winners = game.getWinners();
        out.println("==============================================");
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < winners.size(); i++) {
            if (i > 0) {
                names.append(i == winners.size() - 1 ? " and " : ", ");
            }
            names.append(winners.get(i).getName());
        }
        out.println((winners.size() == 1 ? "WINNER: " : "WINNERS: ") + names + "!");
        if (game.getSegmentPool().isExhausted()) {
            out.println("All segment piles are empty - farthest worm(s) win.");
        }
        for (Player winner : winners) {
            out.println(winner.getName() + ": head reached space "
                    + winner.getWorm().getHeadPosition());
        }
        out.println("Rolls played: " + game.getHistory().size());
        StringBuilder bonuses = new StringBuilder();
        for (Player player : game.getPlayers()) {
            if (bonuses.length() > 0) {
                bonuses.append(", ");
            }
            bonuses.append(player.getName()).append(": ").append(player.getBonusPoints());
        }
        out.println("Bonus points - " + bonuses);
        out.println("==============================================");
    }

    public void printGoodbye() {
        out.println("Thanks for playing!");
    }

    private static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 1) + "~";
    }
}
