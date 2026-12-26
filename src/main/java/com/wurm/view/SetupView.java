package com.wurm.view;

import com.wurm.model.Game;
import com.wurm.model.Player;
import com.wurm.model.WormColor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Setup screen: choose the number of players and enter their names.
 */
public class SetupView extends StackPane {
    private final Consumer<List<String>> onStart;
    private final TextField[] nameFields = new TextField[Game.MAX_PLAYERS];
    private final HBox[] playerRows = new HBox[Game.MAX_PLAYERS];
    private final Label errorLabel = new Label();
    private final List<ToggleButton> countButtons = new ArrayList<>();
    private int playerCount = 2;

    public SetupView(Consumer<List<String>> onStart) {
        this.onStart = onStart;
        setStyle("-fx-background-color: linear-gradient(to bottom, #BFE7FF 0%, #E8F7D4 45%, #C8E6A0 100%);");

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28, 42, 32, 42));
        card.setMaxWidth(600);
        card.setStyle("-fx-background-color: rgba(255,253,246,0.95); -fx-background-radius: 28; "
                + "-fx-effect: dropshadow(gaussian, rgba(62,39,35,0.35), 28, 0.25, 0, 10);");

        Label title = new Label("Da ist der Wurm drin");
        title.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 36));
        title.setTextFill(Color.web("#3E2723"));

        Label subtitle = new Label("A hidden worm race for 2-4 players on one device");
        subtitle.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 15));
        subtitle.setTextFill(Color.web("#6D4C41"));

        Label rules = new Label(
                "Roll the color die and draw a block from that color's pile "
                        + "(4-10 blocks per color, random lengths 1-6).\n"
                        + "If the rolled color's pile is empty, the die is re-rolled.\n"
                        + "If all piles are empty, the farthest worm(s) win immediately.\n"
                        + "The soil lid hides the track - peek through the viewing windows at 10 and 20.\n"
                        + "First worm to push its head through space 30 wins! "
                        + "Optionally bet Daisy/Strawberry tokens on who reaches a window first: "
                        + "a correct bet adds a white Daisy block (length 1) or Strawberry block "
                        + "(length 2) to your worm.");
        rules.setWrapText(true);
        rules.setTextAlignment(TextAlignment.CENTER);
        rules.setFont(Font.font("Segoe UI", 12));
        rules.setTextFill(Color.web("#795548"));
        rules.setStyle("-fx-background-color: #F1F8E9; -fx-background-radius: 14; -fx-padding: 10 16 10 16;");

        // Color die legend
        FlowPane legend = new FlowPane(12, 4);
        legend.setAlignment(Pos.CENTER);
        legend.setPrefWrapLength(480);
        for (WormColor color : WormColor.values()) {
            Circle dot = new Circle(8, UiColors.worm(color));
            dot.setStroke(UiColors.wormDark(color));
            dot.setStrokeWidth(1.5);
            Label item = new Label(color.getDisplayName());
            item.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            item.setTextFill(Color.web("#4E342E"));
            HBox chip = new HBox(5, dot, item);
            chip.setAlignment(Pos.CENTER);
            legend.getChildren().add(chip);
        }

        // Player count selector
        ToggleGroup group = new ToggleGroup();
        HBox countBox = new HBox(10);
        countBox.setAlignment(Pos.CENTER);
        Label countLabel = new Label("Players:");
        countLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        countLabel.setTextFill(Color.web("#4E342E"));
        countBox.getChildren().add(countLabel);
        for (int count = Game.MIN_PLAYERS; count <= Game.MAX_PLAYERS; count++) {
            ToggleButton button = new ToggleButton(String.valueOf(count));
            button.setToggleGroup(group);
            button.setUserData(count);
            button.setFocusTraversable(false);
            button.setPrefWidth(48);
            button.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            if (count == playerCount) {
                button.setSelected(true);
            }
            countButtons.add(button);
            countBox.getChildren().add(button);
        }
        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                if (oldToggle != null) {
                    oldToggle.setSelected(true);
                }
                return;
            }
            playerCount = (Integer) newToggle.getUserData();
            updateToggleStyles();
            updateVisibleRows();
            errorLabel.setText("");
        });
        updateToggleStyles();

        // Player rows
        VBox rows = new VBox(10);
        rows.setAlignment(Pos.CENTER);
        for (int i = 0; i < Game.MAX_PLAYERS; i++) {
            Circle chip = new Circle(12, UiColors.player(i));
            chip.setStroke(UiColors.playerDark(i));
            chip.setStrokeWidth(2);

            TextField field = new TextField("Player " + (i + 1));
            field.setPrefWidth(280);
            field.setFont(Font.font("Segoe UI", 14));
            field.setStyle("-fx-background-radius: 10; -fx-border-radius: 10; "
                    + "-fx-border-color: #D7CCC8; -fx-background-color: white; -fx-padding: 8 12 8 12;");
            field.textProperty().addListener((o, a, b) -> errorLabel.setText(""));
            field.setOnAction(e -> tryStart());
            nameFields[i] = field;

            HBox row = new HBox(10, chip, field);
            row.setAlignment(Pos.CENTER);
            playerRows[i] = row;
            rows.getChildren().add(row);
        }

        errorLabel.setTextFill(Color.web("#C62828"));
        errorLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        errorLabel.setMinHeight(18);

        Button startButton = new Button("Start Game");
        startButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        startButton.setPrefWidth(230);
        startButton.setPrefHeight(50);
        startButton.setFocusTraversable(false);
        styleStartButton(startButton, false);
        startButton.setOnMouseEntered(e -> styleStartButton(startButton, true));
        startButton.setOnMouseExited(e -> styleStartButton(startButton, false));
        startButton.setOnAction(e -> tryStart());

        card.getChildren().addAll(title, subtitle, rules, legend, countBox, rows,
                errorLabel, startButton);
        getChildren().add(card);
        setAlignment(Pos.CENTER);
        updateVisibleRows();
    }

    private void updateToggleStyles() {
        for (ToggleButton button : countButtons) {
            if (button.isSelected()) {
                button.setStyle("-fx-background-color: #43A047; -fx-text-fill: white; "
                        + "-fx-background-radius: 14; -fx-font-weight: bold; -fx-cursor: hand;");
            } else {
                button.setStyle("-fx-background-color: #EFEBE9; -fx-text-fill: #4E342E; "
                        + "-fx-background-radius: 14; -fx-border-color: #D7CCC8; "
                        + "-fx-border-radius: 14; -fx-cursor: hand;");
            }
        }
    }

    private void styleStartButton(Button button, boolean hover) {
        String color = hover ? "#388E3C" : "#43A047";
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; "
                + "-fx-background-radius: 25; -fx-cursor: hand; "
                + "-fx-effect: dropshadow(gaussian, rgba(27,94,32,0.45), 12, 0.2, 0, 4);");
    }

    private void updateVisibleRows() {
        for (int i = 0; i < Game.MAX_PLAYERS; i++) {
            boolean visible = i < playerCount;
            playerRows[i].setVisible(visible);
            playerRows[i].setManaged(visible);
        }
    }

    private void tryStart() {
        List<String> names = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < playerCount; i++) {
            String raw = nameFields[i].getText();
            String name = raw == null ? "" : raw.trim();
            if (name.isEmpty()) {
                errorLabel.setText("Please enter a name for player " + (i + 1) + ".");
                nameFields[i].requestFocus();
                return;
            }
            if (name.length() > Player.MAX_NAME_LENGTH) {
                errorLabel.setText("Names can be at most " + Player.MAX_NAME_LENGTH + " characters.");
                nameFields[i].requestFocus();
                return;
            }
            String key = name.toLowerCase(Locale.ROOT);
            if (!seen.add(key)) {
                errorLabel.setText("Every player needs a different name.");
                nameFields[i].requestFocus();
                return;
            }
            names.add(name);
        }
        onStart.accept(names);
    }
}
