package com.connect4.connectfourgamenew;

import com.connect4.mavenproject10.User;
import com.connect4.mavenproject10.UserManager;
import oop.project.*;

import java.util.InputMismatchException;
import java.util.Scanner;

public class ConnectFourGameNew {

    // 🔥 SINGLE SCANNER FOR ENTIRE APPLICATION
    public static final Scanner scanner = new Scanner(System.in);
    private static final UserManager userManager = new UserManager();

    public static void main(String[] args) {
        try {
            System.out.println("=== Welcome to Connect Four ===");

            User player1User = handleUserLoginSignup("Player 1");
            showGameModeMenu(player1User);

        } catch (Exception e) {
            System.err.println("Critical error:");
            e.printStackTrace();

        } finally {
            userManager.saveUsers();
            System.out.println("\nApplication terminated. User data saved.");
        }
    }

    private static User handleUserLoginSignup(String playerLabel) {
        User playerUser = null;

        while (playerUser == null) {
            try {
                System.out.println("\n--- " + playerLabel + " Menu ---");
                System.out.println("1. Login");
                System.out.println("2. Signup");
                System.out.print("Choice: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // ✅ clear buffer

                System.out.print("Username: ");
                String username = scanner.nextLine();

                System.out.print("Password: ");
                String password = scanner.nextLine();

                if (choice == 1) {
                    playerUser = userManager.login(username, password);
                    if (playerUser == null)
                        System.out.println("Login failed. Try again.");
                } else if (choice == 2) {
                    playerUser = userManager.signup(username, password);
                    if (playerUser == null)
                        System.out.println("Signup failed. Username may exist.");
                } else {
                    System.out.println("Invalid choice.");
                }

            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter numbers only.");
                scanner.nextLine(); // ✅ prevent infinite loop
            }
        }
        return playerUser;
    }

    private static void showGameModeMenu(User player1User) {
        try {
            System.out.println("\n--- Game Mode Menu ---");
            System.out.println("1. Human vs. Human");
            System.out.println("2. Human vs. AI (Easy)");
            System.out.println("3. Human vs. AI (Hard)");
            System.out.print("Choose mode (1–3): ");

            int modeChoice = scanner.nextInt();
            scanner.nextLine(); // ✅ clear buffer

            Player player1 = new HumanPlayer(player1User, 'X');
            Player player2;

            switch (modeChoice) {
                case 1 -> {
                    User player2User = handleUserLoginSignup("Player 2");
                    player2 = new HumanPlayer(player2User, 'O');
                    System.out.println("Mode: Human vs Human");
                }
                case 2 -> {
                    player2 = new AIPlayer(new EasyStrategy('O'), 'O');
                    System.out.println("Mode: Human vs AI (Easy)");
                }
                case 3 -> {
                    player2 = new AIPlayer(new HardStrategy('O'), 'O');
                    System.out.println("Mode: Human vs AI (Hard)");
                }
                default -> {
                    System.out.println("Invalid mode selection.");
                    return;
                }
            }

            Game game = new Game(player1, player2);
            game.startGame();

            // ✅ update scores after game
            if (player1 instanceof HumanPlayer hp1) {
                userManager.updateScore(hp1.getUser(), hp1.getUser().getScore());
            }
            if (player2 instanceof HumanPlayer hp2) {
                userManager.updateScore(hp2.getUser(), hp2.getUser().getScore());
            }

        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Numbers only.");
            scanner.nextLine();
        }
    }
}
