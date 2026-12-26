package com.wurm.view;

import com.wurm.controller.GameController;
import com.wurm.model.BetResult;
import com.wurm.model.BetToken;
import com.wurm.model.Game;
import com.wurm.model.Player;
import com.wurm.model.TurnResult;
import com.wurm.model.WormColor;
import com.wurm.model.WormSegment;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.List;

/**
 * Main game screen: soil-lidded board, color die, betting bar, roll button,
 * peek toggle, turn indicator and winner overlay.
 */
public class GameView extends StackPane {
    private final GameController controller;
    private final Game game;
    private final BoardView board;
    private final DieView dieView;
    private final Label statusLabel;
    private final Label turnLabel;
    private final Circle turnDot;
    private final Button rollButton;
    private final Button restartButton;
    private final ToggleButton peekToggle;
    private final HBox supplyBar;
    private final HBox bettingBar;
    private final StackPane overlay;
    private final Label winnerLabel;
    private final Label winnerSubLabel;
    private final Circle winnerDot;
    private boolean animating;

    public GameView(GameController controller, Game game,
                    Runnable onRematch, Runnable onChangePlayers) {
        this.controller = controller;
        this.game = game;
        this.board = new BoardView(game);
        this.dieView = new DieView();
        this.statusLabel = new Label();
        this.turnLabel = new Label();
        this.turnDot = new Circle(10);
        this.rollButton = new Button("Roll the die  (Space)");
        this.restartButton = new Button("Restart");
        this.peekToggle = new ToggleButton("Peek under soil");
        this.supplyBar = new HBox(10);
        this.bettingBar = new HBox(8);
        this.overlay = new StackPane();
        this.winnerLabel = new Label();
        this.winnerSubLabel = new Label();
        this.winnerDot = new Circle(14);

        setStyle("-fx-background-color: linear-gradient(to bottom, #BFE7FF 0%, #E8F7D4 45%, #C8E6A0 100%);");
        setFocusTraversable(true);

        // Header
        Label title = new Label("Da ist der Wurm drin");
        title.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 26));
        title.setTextFill(Color.web("#3E2723"));

        turnLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        turnLabel.setTextFill(Color.web("#3E2723"));
        HBox turnBox = new HBox(8, turnDot, turnLabel);
        turnBox.setAlignment(Pos.CENTER_RIGHT);
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        restartButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        restartButton.setPrefHeight(34);
        restartButton.setPrefWidth(100);
        restartButton.setFocusTraversable(false);
        restartButton.setTooltip(new Tooltip("Start a new game with the same players"));
        styleRestartButton(false);
        restartButton.setOnMouseEntered(e -> {
            if (!restartButton.isDisabled()) {
                styleRestartButton(true);
            }
        });
        restartButton.setOnMouseExited(e -> styleRestartButton(false));
        restartButton.setOnAction(e -> {
            if (!animating) {
                onRematch.run();
            }
        });

        HBox header = new HBox(12, title, headerSpacer, turnBox, restartButton);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(14, 24, 6, 24));

        // Board
        StackPane boardHolder = new StackPane(board);
        boardHolder.setPadding(new Insets(2, 20, 2, 20));

        // Supply bar: remaining segment blocks per color
        supplyBar.setAlignment(Pos.CENTER);
        supplyBar.setMinHeight(22);
        supplyBar.setPadding(new Insets(0, 20, 2, 20));

        // Betting bar (optional bets before rolling)
        bettingBar.setAlignment(Pos.CENTER);
        bettingBar.setMinHeight(36);
        bettingBar.setPadding(new Insets(2, 20, 2, 20));

        // Bottom controls
        statusLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 15));
        statusLabel.setTextFill(Color.web("#3E2723"));
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(620);
        statusLabel.setMinHeight(48);
        statusLabel.setAlignment(Pos.CENTER_LEFT);

        rollButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        rollButton.setPrefHeight(48);
        rollButton.setPrefWidth(230);
        rollButton.setFocusTraversable(false);
        styleRollButton(false);
        rollButton.setOnAction(e -> roll());
        rollButton.setOnMouseEntered(e -> {
            if (!rollButton.isDisabled()) {
                styleRollButton(true);
            }
        });
        rollButton.setOnMouseExited(e -> styleRollButton(false));

        peekToggle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        peekToggle.setPrefHeight(48);
        peekToggle.setPrefWidth(180);
        peekToggle.setFocusTraversable(false);
        stylePeekToggle(false);
        peekToggle.selectedProperty().addListener((obs, oldValue, newValue) -> {
            board.setPeek(newValue);
            stylePeekToggle(newValue);
        });

        HBox buttons = new HBox(12, rollButton, peekToggle);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox statusBox = new VBox(6, statusLabel, buttons);
        statusBox.setAlignment(Pos.CENTER_LEFT);

        HBox controls = new HBox(24, dieView, statusBox);
        controls.setAlignment(Pos.CENTER);
        controls.setPadding(new Insets(4, 24, 18, 24));

        VBox main = new VBox(header, boardHolder, supplyBar, bettingBar, controls);
        main.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(boardHolder, Priority.ALWAYS);

        // Winner overlay
        overlay.setStyle("-fx-background-color: rgba(30, 20, 10, 0.45);");
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30, 46, 30, 46));
        card.setMaxWidth(500);
        card.setStyle("-fx-background-color: #FFFDF6; -fx-background-radius: 26; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 30, 0.3, 0, 12);");

        Label winTag = new Label("WINNER!");
        winTag.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 20));
        winTag.setTextFill(Color.web("#FB8C00"));

        HBox winnerRow = new HBox(10, winnerDot, winnerLabel);
        winnerRow.setAlignment(Pos.CENTER);
        winnerLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 30));
        winnerLabel.setTextFill(Color.web("#3E2723"));

        winnerSubLabel.setFont(Font.font("Segoe UI", 14));
        winnerSubLabel.setTextFill(Color.web("#795548"));
        winnerSubLabel.setWrapText(true);
        winnerSubLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Button rematchButton = new Button("Play Again");
        styleCardButton(rematchButton, "#43A047", "#388E3C");
        rematchButton.setOnAction(e -> onRematch.run());

        Button changeButton = new Button("Change Players");
        styleCardButton(changeButton, "#8D6E63", "#6D4C41");
        changeButton.setOnAction(e -> onChangePlayers.run());

        HBox cardButtons = new HBox(12, rematchButton, changeButton);
        cardButtons.setAlignment(Pos.CENTER);
        cardButtons.setPadding(new Insets(10, 0, 0, 0));

        card.getChildren().addAll(winTag, winnerRow, winnerSubLabel, cardButtons);
        overlay.getChildren().add(card);
        overlay.setVisible(false);
        overlay.setManaged(false);

        getChildren().addAll(main, overlay);

        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) {
                roll();
                e.consume();
            }
        });

        updateTurnIndicator();
        rebuildSupplyBar();
        rebuildBettingBar();
        statusLabel.setText("It's " + game.getCurrentPlayer().getName()
                + "'s turn. Optionally place a bet, then roll the color die!");
    }

    private void rebuildSupplyBar() {
        supplyBar.getChildren().clear();
        Label title = new Label("Supply:");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        title.setTextFill(Color.web("#4E342E"));
        supplyBar.getChildren().add(title);
        for (WormColor color : WormColor.values()) {
            Circle dot = new Circle(7, UiColors.worm(color));
            dot.setStroke(UiColors.wormDark(color));
            dot.setStrokeWidth(1.2);
            Label count = new Label(String.valueOf(
                    game.getSegmentPool().getAvailableCount(color)));
            count.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            count.setTextFill(Color.web("#4E342E"));
            HBox chip = new HBox(4, dot, count);
            chip.setAlignment(Pos.CENTER);
            supplyBar.getChildren().add(chip);
        }
    }

    private void roll() {
        if (animating || game.isFinished()) {
            return;
        }
        animating = true;
        rollButton.setDisable(true);
        restartButton.setDisable(true);
        styleRollButton(false);
        styleRestartButton(false);
        rebuildBettingBar();

        Player current = game.getCurrentPlayer();
        statusLabel.setText(current.getName() + " rolls the color die...");

        TurnResult result = controller.playTurn();
        rebuildSupplyBar();
        if (result.getSegment() == null) {
            // Supply was already exhausted before this roll: finish immediately.
            finishTurn(result);
            return;
        }
        SoundEffects.playDiceRoll();
        AnimationHelper.rollDie(dieView, result.getRolledColor(), () -> {
            SoundEffects.playWormPush();
            board.animatePush(result.getPlayer(), () -> finishTurn(result));
        });
    }

    private void placeBet(BetToken token, Player target) {
        if (animating || game.isFinished()) {
            return;
        }
        Player bettor = game.getCurrentPlayer();
        controller.placeBet(token, target);
        statusLabel.setText(bettor.getName() + " placed the " + token.getDisplayName()
                + " bet on " + target.getName() + "'s worm.");
        rebuildBettingBar();
    }

    private void rebuildBettingBar() {
        bettingBar.getChildren().clear();
        if (game.isFinished()) {
            return;
        }
        boolean any = false;
        for (BetToken token : BetToken.values()) {
            if (!game.canCurrentPlayerBet(token)) {
                continue;
            }
            any = true;
            int windowIndex = token.getWindowIndex();
            Label label = new Label(token.getDisplayName() + " bet (window "
                    + game.getTrack().getWindowPosition(windowIndex) + "):");
            label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            label.setTextFill(Color.web("#4E342E"));
            bettingBar.getChildren().add(label);

            for (Player target : game.getPlayers()) {
                Button button = new Button(target.getName());
                styleBetButton(button);
                button.setDisable(animating);
                button.setOnAction(e -> placeBet(token, target));
                bettingBar.getChildren().add(button);
            }
        }
        if (!any) {
            Label hint = new Label("No bets available - roll the die!");
            hint.setFont(Font.font("Segoe UI", 12));
            hint.setTextFill(Color.web("#795548"));
            bettingBar.getChildren().add(hint);
        }
    }

    private void finishTurn(TurnResult result) {
        statusLabel.setText(describe(result));
        board.syncWorms();
        board.refreshDecor();
        if (result.isWin()) {
            SoundEffects.playGameWin();
            board.celebrate();
            animating = false;
            rollButton.setDisable(true);
            restartButton.setDisable(true);
            styleRollButton(false);
            styleRestartButton(false);
            rebuildBettingBar();
            List<Player> winners = result.getWinners();
            boolean supplyExhausted = result.isSupplyExhausted();
            PauseTransition pause = new PauseTransition(Duration.millis(700));
            pause.setOnFinished(e -> showWinner(winners, supplyExhausted));
            pause.play();
            return;
        }
        animating = false;
        rollButton.setDisable(false);
        restartButton.setDisable(false);
        styleRollButton(false);
        styleRestartButton(false);
        updateTurnIndicator();
        rebuildBettingBar();
    }

    private String describe(TurnResult result) {
        StringBuilder sb = new StringBuilder();
        if (result.getSegment() == null) {
            sb.append("All segment piles are already empty!");
        } else {
            sb.append(result.getPlayer().getName())
                    .append(" rolled ").append(result.getRolledColor().getDisplayName())
                    .append(" (").append(result.getSegment().getLength())
                    .append("): worm grows by ").append(result.getStepsMoved()).append(".");
            for (int windowIndex : result.getResolvedWindowIndices()) {
                sb.append("\nFirst to reach window ").append(windowIndex + 1).append(": ")
                        .append(result.getPlayer().getName()).append("!");
            }
            for (BetResult bet : result.getBetResults()) {
                sb.append("\n  ").append(bet.getBettor().getName()).append("'s ")
                        .append(bet.getToken().getDisplayName()).append(" bet on ")
                        .append(bet.getPredicted().getName()).append(": ");
                if (bet.isCorrect()) {
                    sb.append("correct! +1 bonus point");
                    WormSegment reward = bet.getRewardSegment();
                    if (reward != null) {
                        sb.append(", white ").append(bet.getToken().getDisplayName())
                                .append(" block (").append(reward.getLength())
                                .append(") added to ")
                                .append(bet.getBettor().getName()).append("'s worm");
                    }
                } else {
                    sb.append("missed");
                }
            }
        }
        if (result.isSupplyExhausted()) {
            sb.append("\nAll segment piles are empty! Farthest worm(s) win: ");
            List<Player> winners = result.getWinners();
            for (int i = 0; i < winners.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                Player winner = winners.get(i);
                sb.append(winner.getName()).append(" (")
                        .append(winner.getWorm().getHeadPosition()).append(")");
            }
            sb.append(".");
        } else if (result.isWin()) {
            List<Player> winners = result.getWinners();
            StringBuilder names = new StringBuilder();
            for (int i = 0; i < winners.size(); i++) {
                if (i > 0) {
                    names.append(i == winners.size() - 1 ? " and " : ", ");
                }
                names.append(winners.get(i).getName());
            }
            sb.append("\n").append(names)
                    .append(winners.size() == 1
                            ? "'s worm breaks through the finish line!"
                            : "' worms break through the finish line!");
        }
        return sb.toString();
    }

    private void updateTurnIndicator() {
        Player current = game.getCurrentPlayer();
        int index = game.getPlayers().indexOf(current);
        turnDot.setFill(UiColors.player(index));
        turnDot.setStroke(UiColors.playerDark(index));
        turnDot.setStrokeWidth(2);
        turnLabel.setText(current.getName() + "'s turn");
    }

    private void showWinner(List<Player> winners, boolean supplyExhausted) {
        Player first = winners.get(0);
        int index = game.getPlayers().indexOf(first);
        winnerDot.setFill(UiColors.player(index));
        winnerDot.setStroke(UiColors.playerDark(index));
        winnerDot.setStrokeWidth(2);

        StringBuilder names = new StringBuilder();
        for (int i = 0; i < winners.size(); i++) {
            if (i > 0) {
                names.append(i == winners.size() - 1 ? " and " : ", ");
            }
            names.append(winners.get(i).getName());
        }
        winnerLabel.setText(names + (winners.size() == 1 ? " wins!" : " win!"));

        StringBuilder bonuses = new StringBuilder();
        for (Player player : game.getPlayers()) {
            if (bonuses.length() > 0) {
                bonuses.append(", ");
            }
            bonuses.append(player.getName()).append(": ").append(player.getBonusPoints());
        }

        if (supplyExhausted) {
            StringBuilder positions = new StringBuilder();
            for (Player winner : winners) {
                if (positions.length() > 0) {
                    positions.append(", ");
                }
                positions.append(winner.getName()).append(" (")
                        .append(winner.getWorm().getHeadPosition()).append(")");
            }
            winnerSubLabel.setText("All segment piles are empty. Farthest worm(s): "
                    + positions + ".\nBonus points - " + bonuses);
        } else {
            winnerSubLabel.setText("Head reached space " + game.getTrack().getFinishLine()
                    + " in " + game.getHistory().size() + " rolls.\nBonus points - " + bonuses);
        }

        overlay.setManaged(true);
        overlay.setVisible(true);
        AnimationHelper.fadeIn(overlay);
    }

    private void styleRestartButton(boolean hover) {
        if (restartButton.isDisabled()) {
            restartButton.setStyle("-fx-background-color: #CFC7C2; -fx-text-fill: #8D6E63; "
                    + "-fx-background-radius: 17; -fx-opacity: 1;");
        } else {
            String background = hover ? "#8D6E63" : "#A1887F";
            restartButton.setStyle("-fx-background-color: " + background + "; -fx-text-fill: white; "
                    + "-fx-background-radius: 17; -fx-cursor: hand; -fx-font-weight: bold;");
        }
    }

    private void styleRollButton(boolean hover) {
        if (rollButton.isDisabled()) {
            rollButton.setStyle("-fx-background-color: #BDBDBD; -fx-text-fill: #757575; "
                    + "-fx-background-radius: 24; -fx-font-weight: bold; -fx-opacity: 1;");
        } else if (hover) {
            rollButton.setStyle("-fx-background-color: #388E3C; -fx-text-fill: white; "
                    + "-fx-background-radius: 24; -fx-cursor: hand; "
                    + "-fx-effect: dropshadow(gaussian, rgba(27,94,32,0.5), 14, 0.25, 0, 5);");
        } else {
            rollButton.setStyle("-fx-background-color: #43A047; -fx-text-fill: white; "
                    + "-fx-background-radius: 24; -fx-cursor: hand; "
                    + "-fx-effect: dropshadow(gaussian, rgba(27,94,32,0.4), 10, 0.2, 0, 4);");
        }
    }

    private void stylePeekToggle(boolean selected) {
        if (selected) {
            peekToggle.setStyle("-fx-background-color: #FFB300; -fx-text-fill: #3E2723; "
                    + "-fx-background-radius: 24; -fx-cursor: hand; -fx-font-weight: bold;");
        } else {
            peekToggle.setStyle("-fx-background-color: #EFEBE9; -fx-text-fill: #4E342E; "
                    + "-fx-background-radius: 24; -fx-border-color: #D7CCC8; "
                    + "-fx-border-radius: 24; -fx-cursor: hand;");
        }
    }

    private void styleBetButton(Button button) {
        button.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        button.setFocusTraversable(false);
        button.setStyle("-fx-background-color: #FFF3E0; -fx-text-fill: #4E342E; "
                + "-fx-background-radius: 14; -fx-border-color: #D7CCC8; "
                + "-fx-border-radius: 14; -fx-cursor: hand; -fx-padding: 5 12 5 12;");
    }

    private static void styleCardButton(Button button, String base, String hover) {
        button.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        button.setPrefHeight(44);
        button.setPrefWidth(160);
        button.setFocusTraversable(false);
        button.setStyle("-fx-background-color: " + base + "; -fx-text-fill: white; "
                + "-fx-background-radius: 22; -fx-cursor: hand;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: " + hover
                + "; -fx-text-fill: white; -fx-background-radius: 22; -fx-cursor: hand;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: " + base
                + "; -fx-text-fill: white; -fx-background-radius: 22; -fx-cursor: hand;"));
    }
}
