package oop.project;

import com.connect4.mavenproject10.User;
import java.util.Scanner;

public class HumanPlayer extends Player {

    private final User user;
    private static final Scanner scanner = new Scanner(System.in);

    public HumanPlayer(User user, char symbol) {
        super(symbol);
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    @Override
    public int chooseColumn(Board board) {
        while (true) {
            try {
                System.out.print(
                    user.getUsername() + " (" + symbol + ") - choose column (1-7): "
                );

                int col = scanner.nextInt();
                scanner.nextLine(); // clear buffer

                col--; // convert 1-7 → 0-6

                if (col >= 0 && col < board.getCols() && !board.isColumnFull(col)) {
                    return col;
                }

                System.out.println("Invalid column. Try again.");

            } catch (Exception e) {
                System.out.println("Please enter a number.");
                scanner.nextLine();
            }
        }
    }
}
