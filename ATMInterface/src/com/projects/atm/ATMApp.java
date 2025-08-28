package com.projects.atm;

import java.math.BigDecimal;
import java.util.Scanner;

public class ATMApp {
    public static void main(String[] args) {
        System.out.println("=== ATM INTERFACE ===");
        try (Scanner sc = new Scanner(System.in)) {
            BigDecimal initial = new BigDecimal("1000.00"); // demo balance
            BankAccount account = new BankAccount(initial);
            ATM atm = new ATM(account, sc);
            atm.run();
        }
    }
}
