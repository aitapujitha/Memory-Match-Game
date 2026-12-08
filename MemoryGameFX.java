
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.util.*;

public class MemoryGameFX extends Application {

   private final String BG = "#151329";
private final String CARD = "#30245C";
private final String GREEN = "#22C55E";

private final String PURPLE = "#8B5CF6";
private final String CYAN = "#22D3EE";
private final String PINK = "#F472B6";

    private final String[] symbols = {
        "🍎","🍌","🍇","🍒","🍓","🍉",
        "🍑","🍍","🥝","🍊","🐶","🐱",
        "🐰","🦊","🌟","✨","🌙","❤️"
    };

    private Stage stage;
    private Scene scene;

    private int boardSize;
    private int moves = 0;
    private int seconds = 0;
    private int matchedPairs = 0;

    private int firstCard = -1;
    private int secondCard = -1;

    private boolean canClick = false;

    private String[] gameSymbols;
    private Button[] cards;
    private boolean[] matched;

    private Label movesLabel;
    private Label timerLabel;
    private Label scoreLabel;

    private Timeline gameTimer;
    private PauseTransition previewTimer;
    private PauseTransition compareTimer;
    private PauseTransition winTimer;

    private Properties highScores = new Properties();

    private File scoreFile =
        new File("highscores.properties");

    private VBox gameScreen;
    private GridPane board;

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        stage.setTitle("Memory Match Game");
        stage.setWidth(950);
        stage.setHeight(750);
        stage.setResizable(false);

        loadHighScores();

        scene = new Scene(homeScreen(), 950, 750);

        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    // ---------------- COMMON DESIGN ----------------

    private Label createLabel(String text, int size) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: " + size + "px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        return label;
    }

    private Button createButton(String text, String color) {

    Button button = new Button(text);

    button.setPrefSize(230, 65);

    button.setStyle(
        "-fx-background-color: " + color + ";" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 18px;" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 15;" +
        "-fx-border-radius: 15;" +
        "-fx-cursor: hand;"
    );

    button.setOnMouseEntered(e ->
        button.setOpacity(0.75)
    );

    button.setOnMouseExited(e ->
        button.setOpacity(1.0)
    );

    return button;
}

    private VBox createScreen() {

        VBox box = new VBox(25);

        box.setAlignment(Pos.CENTER);

        box.setPadding(new Insets(25));

        box.setStyle("-fx-background-color: " + BG + ";");

        return box;
    }

    // ---------------- HOME SCREEN ----------------

    private VBox homeScreen() {

        VBox root = createScreen();

        Label title = createLabel("🧠 MEMORY MATCH", 38);

        Label subtitle = createLabel(
            "Test your memory by matching all the pairs!",
            20
        );

        Button start = createButton("▶ START", CARD);

        start.setOnAction(e ->
            scene.setRoot(difficultyScreen())
        );

        root.getChildren().addAll(
            title, subtitle, start
        );

        return root;
    }

    // ---------------- DIFFICULTY SCREEN ----------------

    private VBox difficultyScreen() {

        VBox root = createScreen();

        Label title = createLabel("Choose Difficulty", 32);

        Button easy = createButton("EASY  2 × 2", "#22C55E");

Button medium = createButton("MEDIUM  4 × 4", "#8B5CF6");

Button hard = createButton("HARD  6 × 6", "#EC4899");

        easy.setOnAction(e -> startGame(2));

        medium.setOnAction(e -> startGame(4));

        hard.setOnAction(e -> startGame(6));

        root.getChildren().addAll(
            title, easy, medium, hard
        );

        return root;
    }

    // ---------------- GAME SCREEN ----------------

    private void createGameScreen() {

        gameScreen = new VBox(25);

        gameScreen.setPadding(new Insets(25));

        gameScreen.setAlignment(Pos.CENTER);

        gameScreen.setStyle(
            "-fx-background-color: " + BG + ";"
        );

        // TOP INFORMATION

        HBox top = new HBox(35);

        top.setAlignment(Pos.CENTER);

        movesLabel = createLabel("🎯 Moves : 0", 17);

        timerLabel = createLabel("⏱ Time : 00:00", 17);

        scoreLabel = createLabel("🏆 High Score : --", 17);

        top.getChildren().addAll(
            movesLabel, timerLabel, scoreLabel
        );

        // GAME BOARD

        board = new GridPane();

        board.setAlignment(Pos.CENTER);

        board.setHgap(12);
        board.setVgap(12);

        // BOTTOM BUTTONS

        HBox bottom = new HBox(35);

        bottom.setAlignment(Pos.CENTER);

        Button back = createButton(
            "⬅ Back", "#4F6D7A"
        );

        Button reset = createButton(
            "🔄 Reset", CARD
        );

        Button exit = createButton(
            "❌ Exit", "#C1524B"
        );

        back.setOnAction(e -> backToMenu());

        reset.setOnAction(e -> startGame(boardSize));

        exit.setOnAction(e -> {
            stopTimers();
            stage.close();
        });

        bottom.getChildren().addAll(
            back, reset, exit
        );

        gameScreen.getChildren().addAll(
            top, board, bottom
        );
    }

    // ---------------- START GAME ----------------

    private void startGame(int size) {

        stopTimers();

        boardSize = size;

        moves = 0;
        seconds = 0;
        matchedPairs = 0;

        firstCard = -1;
        secondCard = -1;

        canClick = false;

        int totalCards = size * size;

        int totalPairs = totalCards / 2;

        ArrayList<String> list = new ArrayList<>();

        for (int i = 0; i < totalPairs; i++) {

            list.add(symbols[i]);

            list.add(symbols[i]);
        }

        Collections.shuffle(list);

        gameSymbols = list.toArray(new String[0]);

        cards = new Button[totalCards];

        matched = new boolean[totalCards];

        createGameScreen();

        updateHighScore();

        movesLabel.setText("🎯 Moves : 0");

        timerLabel.setText("⏱ Time : 00:00");

        int fontSize = size == 2 ? 42 : size == 4 ? 30 : 23;

        for (int i = 0; i < totalCards; i++) {

            final int index = i;

            Button card = new Button(gameSymbols[i]);

            card.setPrefSize(
                size == 2 ? 160 : size == 4 ? 110 : 80,
                size == 2 ? 160 : size == 4 ? 110 : 80
            );

            card.setStyle(
    "-fx-background-color: linear-gradient(" +
    "to bottom right, #493080, #30245C);" +
    "-fx-text-fill: white;" +
    "-fx-font-size: " + fontSize + "px;" +
    "-fx-background-radius: 15;" +
    "-fx-border-color: #8B5CF6;" +
    "-fx-border-width: 2;" +
    "-fx-border-radius: 15;"
);

            card.setOnAction(e -> cardClicked(index));

            cards[i] = card;

            board.add(card, i % size, i / size);
        }

        scene.setRoot(gameScreen);

        // Show all cards for 800 milliseconds.

        previewTimer = new PauseTransition(
            Duration.millis(800)
        );

        previewTimer.setOnFinished(e -> {

            for (Button card : cards) {

                card.setText("");
            }

            canClick = true;

            startTimer();
        });

        previewTimer.play();
    }

    // ---------------- CARD CLICK ----------------

    private void cardClicked(int index) {

        if (!canClick || matched[index]) {
            return;
        }

        if (!cards[index].getText().isEmpty()) {
            return;
        }

        cards[index].setText(gameSymbols[index]);

        if (firstCard == -1) {

            firstCard = index;

        } else {

            secondCard = index;

            canClick = false;

            compareTimer = new PauseTransition(
                Duration.millis(700)
            );

            compareTimer.setOnFinished(e ->
                compareCards()
            );

            compareTimer.play();
        }
    }

    // ---------------- COMPARE CARDS ----------------

    private void compareCards() {

        moves++;

        movesLabel.setText(
            "🎯 Moves : " + moves
        );

        if (gameSymbols[firstCard].equals(
            gameSymbols[secondCard])) {

            matched[firstCard] = true;

            matched[secondCard] = true;

            for (int index : new int[]{
                firstCard, secondCard
            }) {

                cards[index].setText("");

                cards[index].setStyle(
    "-fx-background-color: #166534;" +
    "-fx-background-radius: 15;" +
    "-fx-border-color: #22C55E;" +
    "-fx-border-width: 2;"
);

                cards[index].setDisable(true);
            }

            matchedPairs++;

        } else {

            cards[firstCard].setText("");

            cards[secondCard].setText("");
        }

        firstCard = -1;

        secondCard = -1;

        canClick = true;

        checkWin();
    }

    // ---------------- TIMER ----------------

    private void startTimer() {

        gameTimer = new Timeline(

            new KeyFrame(Duration.seconds(1), e -> {

                seconds++;

                int minutes = seconds / 60;

                int remaining = seconds % 60;

                timerLabel.setText(
                    String.format(
                        "⏱ Time : %02d:%02d",
                        minutes, remaining
                    )
                );
            })
        );

        gameTimer.setCycleCount(
            Timeline.INDEFINITE
        );

        gameTimer.play();
    }

    // ---------------- CHECK WIN ----------------

    private void checkWin() {

        if (matchedPairs == gameSymbols.length / 2) {

            stopTimerOnly();

            winTimer = new PauseTransition(
                Duration.millis(500)
            );

            winTimer.setOnFinished(e -> showWinScreen());

            winTimer.play();
        }
    }

    // ---------------- WIN SCREEN ----------------

    private void showWinScreen() {

        updateHighScore();

        VBox root = createScreen();

        Label title = createLabel(
            "🎉 CONGRATULATIONS!", 32
        );

        Label stats = createLabel(
            "You are amazing! 🌟\n\n" +
            "Completed in " + moves + " moves\n" +
            "Time: " + String.format(
                "%02d:%02d",
                seconds / 60, seconds % 60
            ),
            20
        );

        stats.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        stats.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 20px;"
        );

        Button again = createButton(
            "🔄 Play Again", CARD
        );

        Button exit = createButton(
            "❌ Exit", "#C1524B"
        );

        again.setOnAction(e -> {
            stopTimers();
            scene.setRoot(difficultyScreen());
        });

        exit.setOnAction(e -> {
            stopTimers();
            stage.close();
        });

        root.getChildren().addAll(
            title, stats, again, exit
        );

        scene.setRoot(root);
    }

    // ---------------- HIGH SCORE ----------------

    private void updateHighScore() {

        String key = String.valueOf(boardSize);

        String oldScore = highScores.getProperty(key);

        if (oldScore == null ||
            moves < Integer.parseInt(oldScore)) {

            highScores.setProperty(
                key, String.valueOf(moves)
            );

            saveHighScores();
        }

        String best = highScores.getProperty(key);

        scoreLabel.setText(
            best == null
                ? "🏆 High Score : --"
                : "🏆 High Score : " + best + " moves"
        );
    }

    private void loadHighScores() {

        if (!scoreFile.exists()) {
            return;
        }

        try (FileInputStream in =
            new FileInputStream(scoreFile)) {

            highScores.load(in);

        } catch (IOException e) {

            System.out.println(
                "Could not load scores: " + e.getMessage()
            );
        }
    }

    private void saveHighScores() {

        try (FileOutputStream out =
            new FileOutputStream(scoreFile)) {

            highScores.store(
                out, "Memory Match High Scores"
            );

        } catch (IOException e) {

            System.out.println(
                "Could not save scores: " + e.getMessage()
            );
        }
    }

    // ---------------- BACK TO MENU ----------------

    private void backToMenu() {

        stopTimers();

        scene.setRoot(difficultyScreen());
    }

    // ---------------- STOP TIMERS ----------------

    private void stopTimerOnly() {

        if (gameTimer != null) {
            gameTimer.stop();
        }
    }

    private void stopTimers() {

        if (gameTimer != null) {
            gameTimer.stop();
        }

        if (previewTimer != null) {
            previewTimer.stop();
        }

        if (compareTimer != null) {
            compareTimer.stop();
        }

        if (winTimer != null) {
            winTimer.stop();
        }
    }

    public static void main(String[] args) {

        launch(args);
    }
}
