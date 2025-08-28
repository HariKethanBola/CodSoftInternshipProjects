package com.projects.gradecalc;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GradeCalculatorApp {

    private record Subject(String name, double marks) {}

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("=== STUDENT GRADE CALCULATOR ===");
            int count = readInt(sc, "How many subjects? (1-20): ", 1, 20);
            List<Subject> subjects = new ArrayList<>();
            for (int i = 1; i <= count; i++) {
                String name = readNonEmpty(sc, "Enter subject " + i + " name: ", 40);
                double marks = readDouble(sc, "Marks for " + name + " (0-100): ", 0, 100);
                subjects.add(new Subject(name, marks));
            }

            double total = subjects.stream().mapToDouble(Subject::marks).sum();
            double average = total / subjects.size();
            String grade = gradeFromAverage(average);

            System.out.println("--- Result ---");
            System.out.printf("Total Marks: %.2f / %.2f%n", total, subjects.size() * 100.0);
            System.out.printf("Average Percentage: %.2f%%%n", average);
            System.out.println("Grade: " + grade);
        }
    }

    private static String gradeFromAverage(double avg) {
        if (avg >= 90) return "A+";
        if (avg >= 80) return "A";
        if (avg >= 70) return "B";
        if (avg >= 60) return "C";
        if (avg >= 50) return "D";
        return "F";
    }

    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v < min || v > max) {
                    System.out.printf("Enter an integer between %d and %d.%n", min, max);
                } else {
                    return v;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Try again.");
            }
        }
    }

    private static double readDouble(Scanner sc, String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            try {
                double v = Double.parseDouble(sc.nextLine().trim());
                if (v < min || v > max) {
                    System.out.printf("Enter a number between %.2f and %.2f.%n", min, max);
                } else {
                    return v;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private static String readNonEmpty(Scanner sc, String prompt, int maxLen) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                System.out.println("Value cannot be empty.");
            } else if (s.length() > maxLen) {
                System.out.println("Value too long.");
            } else {
                return s;
            }
        }
    }
}
