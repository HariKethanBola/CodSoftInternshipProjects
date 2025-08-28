package com.projects.atm;

import java.math.BigDecimal;
import java.util.Scanner;

public class ATM {
    private final BankAccount account;
    private final Scanner scanner;

    public ATM(BankAccount account, Scanner scanner) {
        this.account = account;
        this.scanner = scanner;
    }

    public void run() {
        boolean exit = false;
        while (!exit) {
            printMenu();
            int choice = readInt("Choose an option: ", 1, 4);
            switch (choice) {
                case 1 -> doDeposit();
                case 2 -> doWithdraw();
                case 3 -> System.out.printf("Current Balance: %s%n", account.getBalance().toPlainString());
                case 4 -> exit = true;
                default -> System.out.println("Invalid option.");
            }
        }
        System.out.println("Thank you for using the ATM.");
    }

    private void printMenu() {
        System.out.println("=== ATM MENU ===");
        System.out.println("1) Deposit");
        System.out.println("2) Withdraw");
        System.out.println("3) Check Balance");
        System.out.println("4) Exit");
    }

    private void doDeposit() {
        BigDecimal amount = readMoney("Enter deposit amount: ");
        try {
            account.deposit(amount);
            System.out.println("✅ Deposit successful.");
        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    private void doWithdraw() {
        BigDecimal amount = readMoney("Enter withdrawal amount: ");
        try {
            account.withdraw(amount);
            System.out.println("✅ Withdrawal successful.");
        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) {
                    System.out.printf("Enter a number between %d and %d.%n", min, max);
                } else return v;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number.");
            }
        }
    }

    private java.math.BigDecimal readMoney(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                java.math.BigDecimal v = new java.math.BigDecimal(s);
                if (v.scale() > 2) {
                    System.out.println("Too many decimal places (max 2).");
                } else if (v.compareTo(java.math.BigDecimal.ZERO) <= 0) {
                    System.out.println("Amount must be positive.");
                } else {
                    return v.setScale(2, java.math.RoundingMode.HALF_UP);
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount, try again.");
            }
        }
    }
}
