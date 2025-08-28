package com.projects.sms;

import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

public class SMSApp {
private static final Pattern EMAIL_RE = 
    Pattern.compile("^[^@\n]+@[^@\n]+\\.[^@\n]+$");

    private static final Pattern PHONE_RE = Pattern.compile("^[0-9]{7,15}$");

    public static void main(String[] args) {
        System.out.println("=== STUDENT MANAGEMENT SYSTEM ===");
        try (Scanner sc = new Scanner(System.in)) {
            StudentRepository repo = new StudentRepository("students.csv");

            boolean exit = false;
            while (!exit) {
                printMenu();
                int choice = readInt(sc, "Choose an option: ", 1, 7);
                switch (choice) {
                    case 1 -> addStudent(sc, repo);
                    case 2 -> editStudent(sc, repo);
                    case 3 -> removeStudent(sc, repo);
                    case 4 -> searchStudent(sc, repo);
                    case 5 -> displayAll(repo);
                    case 6 -> System.out.println("Data file: students.csv");
                    case 7 -> exit = true;
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1) Add Student");
        System.out.println("2) Edit Student");
        System.out.println("3) Remove Student");
        System.out.println("4) Search by Name");
        System.out.println("5) Display All");
        System.out.println("6) Show Data File Path");
        System.out.println("7) Exit");
    }

    private static void addStudent(Scanner sc, StudentRepository repo) {
        String name = readNonEmpty(sc, "Name: ", 60);
        String roll = readNonEmpty(sc, "Roll Number: ", 30);
        String grade = readNonEmpty(sc, "Grade: ", 5);
        String email = readPattern(sc, "Email: ", EMAIL_RE, "Invalid email format.");
        String phone = readPattern(sc, "Phone (digits only, 7-15): ", PHONE_RE, "Invalid phone.");

        Student s = new Student(0, name, roll, grade, email, phone);
        repo.add(s);
        System.out.println("✅ Student added.");
    }

    private static void editStudent(Scanner sc, StudentRepository repo) {
        long id = readLong(sc, "Enter ID to edit: ", 1, Long.MAX_VALUE);
        var opt = repo.get(id);
        if (opt.isEmpty()) {
            System.out.println("Not found.");
            return;
        }
        Student s = opt.get();
        System.out.println("Editing: " + s);

        String name = readOptional(sc, "New name (leave blank to keep): ", 60);
        if (name != null) s.setName(name);

        String roll = readOptional(sc, "New roll number (blank to keep): ", 30);
        if (roll != null) s.setRollNumber(roll);

        String grade = readOptional(sc, "New grade (blank to keep): ", 5);
        if (grade != null) s.setGrade(grade);

        String email = readOptionalPattern(sc, "New email (blank to keep): ", EMAIL_RE, "Invalid email.");
        if (email != null) s.setEmail(email);

        String phone = readOptionalPattern(sc, "New phone (blank to keep): ", PHONE_RE, "Invalid phone.");
        if (phone != null) s.setPhone(phone);

        repo.update(id,t -> {});
        System.out.println("✅ Updated.");
    }

    private static void removeStudent(Scanner sc, StudentRepository repo) {
        long id = readLong(sc, "Enter ID to remove: ", 1, Long.MAX_VALUE);
        if (repo.remove(id)) System.out.println("✅ Removed.");
        else System.out.println("Not found.");
    }

    private static void searchStudent(Scanner sc, StudentRepository repo) {
        String q = readNonEmpty(sc, "Search name contains: ", 60);
        List<Student> list = repo.searchByName(q);
        if (list.isEmpty()) System.out.println("No matches.");
        else list.forEach(System.out::println);
    }

    private static void displayAll(StudentRepository repo) {
        var list = repo.all();
        if (list.isEmpty()) System.out.println("No students yet.");
        else list.forEach(System.out::println);
    }

    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) System.out.printf("Enter between %d and %d.%n", min, max);
                else return v;
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer.");
            }
        }
    }

    private static long readLong(Scanner sc, String prompt, long min, long max) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                long v = Long.parseLong(s);
                if (v < min || v > max) System.out.printf("Enter between %d and %d.%n", min, max);
                else return v;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number.");
            }
        }
    }

    private static String readNonEmpty(Scanner sc, String prompt, int maxLen) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (s.isEmpty()) System.out.println("Cannot be empty.");
            else if (s.length() > maxLen) System.out.println("Too long.");
            else return s;
        }
    }

    private static String readPattern(Scanner sc, String prompt, java.util.regex.Pattern p, String err) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (p.matcher(s).matches()) return s;
            System.out.println(err);
        }
    }

    private static String readOptional(Scanner sc, String prompt, int maxLen) {
        System.out.print(prompt);
        String s = sc.nextLine().trim();
        if (s.isEmpty()) return null;
        if (s.length() > maxLen) {
            System.out.println("Too long, ignoring.");
            return null;
        }
        return s;
    }

    private static String readOptionalPattern(Scanner sc, String prompt, java.util.regex.Pattern p, String err) {
        System.out.print(prompt);
        String s = sc.nextLine().trim();
        if (s.isEmpty()) return null;
        if (p.matcher(s).matches()) return s;
        System.out.println(err + " Keeping old value.");
        return null;
    }
}
