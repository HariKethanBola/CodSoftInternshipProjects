package com.projects.numbergame;

//import java.util.InputMismatchException;
import java.util.Random;
import java.util.Scanner;

public class NumberGameApp {
    private static final int DEFAULT_MIN = 1;
    private static final int DEFAULT_MAX = 100;
    private static final int DEFAULT_ATTEMPTS = 7;

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("=== NUMBER GAME ===");
            int min = DEFAULT_MIN;
            int max = DEFAULT_MAX;
            int attempts = DEFAULT_ATTEMPTS;

            System.out.printf("Default range is %d to %d with %d attempts per round.%n", min, max, attempts);
            if (yesNo(sc, "Do you want to customize settings? (y/n): ")) {
                min = readInt(sc, "Enter minimum (>= -1_000_000): ", -1_000_000, 1_000_000);
                max = readInt(sc, "Enter maximum (greater than min, <= 1_000_000): ", min+1, 1_000_000);
                attempts = readInt(sc, "Attempts per round (1-50): ", 1, 50);
            }

            int roundsPlayed = 0;
            int roundsWon = 0;

            do {
                roundsPlayed++;
                System.out.printf("%n-- Round %d --%n", roundsPlayed);
                boolean won = playRound(sc, min, max, attempts);
                if (won) roundsWon++;

            } while (yesNo(sc, "Play another round? (y/n): "));

            System.out.printf("%n=== Final Score ===%nRounds played: %d%nRounds won: %d%nWin rate: %.2f%%%n",
                    roundsPlayed, roundsWon, roundsPlayed == 0 ? 0.0 : (roundsWon * 100.0 / roundsPlayed));
            System.out.println("Thanks for playing!");
        }
    }

    private static boolean playRound(Scanner sc, int min, int max, int attempts) {
        int secret = new Random().nextInt(max - min + 1) + min;
        // System.out.println("(debug) secret=" + secret);
        for (int i = 1; i <= attempts; i++) {
            int guess = readInt(sc, String.format("Attempt %d/%d - Enter your guess (%d-%d): ", i, attempts, min, max), min, max);
            if (guess == secret) {
                System.out.printf("🎉 Correct! You guessed it in %d attempt%s.%n", i, i==1?"":"s");
                return true;
            } else if (guess < secret) {
                System.out.println("Too low!");
            } else {
                System.out.println("Too high!");
            }
        }
        System.out.printf("❌ Out of attempts. The number was %d.%n", secret);
        return false;
    }

    private static boolean yesNo(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim().toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            System.out.println("Please enter 'y' or 'n'.");
        }
    }

    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v < min || v > max) {
                    System.out.printf("Enter a value between %d and %d.%n", min, max);
                } else {
                    return v;
                }
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }
}
