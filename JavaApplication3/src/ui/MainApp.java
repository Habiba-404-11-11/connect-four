package ui;

import com.connect4.mavenproject10.User;
import com.connect4.mavenproject10.UserManager;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import oop.project.*;

public class MainApp extends Application {

    private Stage stage;
    private final UserManager userManager = new UserManager();
    private User loggedUser;

    private Game game;
    private Board board;
    private GridPane grid;

    private Player player1;
    private Player player2;

    @Override
    public void start(Stage primaryStage) {
        try {
            stage = primaryStage;
            stage.setTitle("Connect 4");
            showLogin();
            stage.show();
        } catch (Exception e) {
            showError("Startup Error", e.getMessage());
        }
    }

    // ================= LOGIN / SIGN UP =================
    private void showLogin() {
        VBox root = new VBox(10);
        root.setAlignment(Pos.CENTER);

        Label title = new Label("Connect 4");

        TextField username = new TextField();
        PasswordField password = new PasswordField();
        Label msg = new Label();

        Button loginBtn = new Button("Login");
        Button signupBtn = new Button("Sign Up");

        loginBtn.setOnAction(e -> {
            try {
                User u = userManager.login(username.getText(), password.getText());
                if (u != null) {
                    loggedUser = u;
                    showMode();
                } else {
                    msg.setText("Invalid username or password");
                }
            } catch (Exception ex) {
                showError("Login Error", ex.getMessage());
            }
        });

        signupBtn.setOnAction(e -> {
            try {
                User u = userManager.signup(username.getText(), password.getText());
                if (u != null) {
                    loggedUser = u;
                    showMode();
                } else {
                    msg.setText("User already exists");
                }
            } catch (Exception ex) {
                showError("Signup Error", ex.getMessage());
            }
        });

        root.getChildren().addAll(title, username, password, loginBtn, signupBtn, msg);
        stage.setScene(new Scene(root, 320, 300));
    }

    // ================= MODE SELECTION =================
    private void showMode() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);

        Button pvp = new Button("Player vs Player");
        Button pve = new Button("Player vs AI");

        pvp.setOnAction(e -> showSecondPlayerLogin());
        pve.setOnAction(e -> showAIDifficultyChoice());

        root.getChildren().addAll(new Label("Select Mode"), pvp, pve);
        stage.setScene(new Scene(root, 300, 250));
    }

    // ================= SECOND PLAYER LOGIN =================
    private void showSecondPlayerLogin() {
        VBox root = new VBox(10);
        root.setAlignment(Pos.CENTER);

        TextField username = new TextField();
        PasswordField password = new PasswordField();
        Label msg = new Label();

        Button loginBtn = new Button("Login");
        Button signupBtn = new Button("Sign Up");

        loginBtn.setOnAction(e -> {
            try {
                User u = userManager.login(username.getText(), password.getText());
                if (u != null) startGame(false, u);
                else msg.setText("Invalid credentials");
            } catch (Exception ex) {
                showError("Second Player Login Error", ex.getMessage());
            }
        });

        signupBtn.setOnAction(e -> {
            try {
                User u = userManager.signup(username.getText(), password.getText());
                if (u != null) startGame(false, u);
                else msg.setText("User already exists");
            } catch (Exception ex) {
                showError("Second Player Signup Error", ex.getMessage());
            }
        });

        root.getChildren().addAll(new Label("Second Player"), username, password, loginBtn, signupBtn, msg);
        stage.setScene(new Scene(root, 320, 300));
    }

    // ================= AI DIFFICULTY =================
    private void showAIDifficultyChoice() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);

        Button easy = new Button("Easy");
        Button hard = new Button("Hard");

        easy.setOnAction(e -> startGame(true, new EasyStrategy('O')));
        hard.setOnAction(e -> startGame(true, new HardStrategy('O')));

        root.getChildren().addAll(new Label("AI Difficulty"), easy, hard);
        stage.setScene(new Scene(root, 300, 250));
    }

    // ================= START GAME =================
    private void startGame(boolean vsAI, Object second) {
        try {
            player1 = new HumanPlayer(loggedUser, 'X');

            if (vsAI)
                player2 = new AIPlayer((MoveStrategy) second, 'O');
            else
                player2 = new HumanPlayer((User) second, 'O');

            game = new Game(player1, player2);
            board = game.getBoard();

            grid = new GridPane();
            grid.setAlignment(Pos.CENTER);
            grid.setHgap(5);
            grid.setVgap(5);

            drawBoard();
            stage.setScene(new Scene(grid, 520, 450));

        } catch (ClassCastException e) {
            showError("Game Setup Error", "Invalid player configuration");
        } catch (Exception e) {
            showError("Game Setup Error", e.getMessage());
        }
    }

    // ================= DRAW BOARD =================
    private void drawBoard() {
        try {
            grid.getChildren().clear();

            for (int r = 0; r < board.getRows(); r++) {
                for (int c = 0; c < board.getCols(); c++) {
                    Circle cell = new Circle(30, Color.LIGHTGRAY);
                    int col = c;
                    cell.setOnMouseClicked(e -> handleMove(col));
                    grid.add(cell, c, r);
                }
            }
        } catch (Exception e) {
            showError("Board Draw Error", e.getMessage());
        }
    }

    // ================= HANDLE MOVE =================
    private void handleMove(int col) {
        try {
            Player current = game.getCurrentPlayer();
            int row = board.dropPiece(col, current.getSymbol());
            if (row == -1) return;

            updateBoard();

            if (board.checkWin(current.getSymbol())) {
                if (current instanceof HumanPlayer hp)
                    userManager.updateScore(hp.getUser(), 1);

                showAlert("Game Over", "Winner: " +
                        (current instanceof HumanPlayer hp ? hp.getUser().getUsername() : "AI"));
                showMode();
                return;
            }

            if (board.isFull()) {
                showAlert("Game Over", "Draw!");
                showMode();
                return;
            }

            game.switchPlayer();

            if (game.getCurrentPlayer() instanceof AIPlayer ai)
                handleMove(ai.chooseColumn(board));

        } catch (Exception e) {
            showError("Move Error", e.getMessage());
        }
    }

    private void updateBoard() {
        try {
            char[][] g = board.getGrid();

            for (int r = 0; r < board.getRows(); r++) {
                for (int c = 0; c < board.getCols(); c++) {
                    Circle cell = (Circle) grid.getChildren()
                            .get(r * board.getCols() + c);

                    cell.setFill(
                            g[r][c] == 'X' ? Color.RED :
                            g[r][c] == 'O' ? Color.YELLOW :
                            Color.LIGHTGRAY
                    );
                }
            }
        } catch (Exception e) {
            showError("UI Update Error", e.getMessage());
        }
    }

    // ================= ALERTS =================
    private void showAlert(String header, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(header);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showError(String header, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(header);
        a.setContentText(msg);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
