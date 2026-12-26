package com.wurm.view;

import com.wurm.controller.GameController;
import com.wurm.model.ColorDie;
import com.wurm.model.Game;
import com.wurm.model.Player;
import com.wurm.model.Track;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.List;
import java.util.stream.Collectors;

/**
 * JavaFX application entry point. Manages switching between the setup screen
 * and the game screen.
 */
public class MainApp extends Application {
    private static final double WINDOW_WIDTH = 1000;
    private static final double WINDOW_HEIGHT = 780;

    private GameController controller;
    private Scene scene;

    public static void launchApp(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        BackgroundMusic.start();
        SoundEffects.preload();
        controller = new GameController(new Track(), new ColorDie());
        scene = new Scene(new StackPane(), WINDOW_WIDTH, WINDOW_HEIGHT);

        primaryStage.setTitle("Da ist der Wurm drin");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        showSetup();
    }

    @Override
    public void stop() {
        BackgroundMusic.stop();
    }

    private void showSetup() {
        scene.setRoot(new SetupView(this::startGame));
    }

    private void startGame(List<String> names) {
        Game game = controller.createGame(names);
        controller.startGame();
        GameView gameView = new GameView(controller, game, this::rematch, this::showSetup);
        scene.setRoot(gameView);
        Platform.runLater(gameView::requestFocus);
    }

    private void rematch() {
        List<String> names = controller.getGame().getPlayers().stream()
                .map(Player::getName)
                .collect(Collectors.toList());
        startGame(names);
    }
}
