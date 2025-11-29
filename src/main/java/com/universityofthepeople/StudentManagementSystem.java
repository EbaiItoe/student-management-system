package com.universityofthepeople;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * StudentManagementSystem
 * A robust, menu-driven Student Record Management System that:
 *  - Stores student data using parallel lists (name, ID, age, grade).
 *  - Uses static variables and static methods (no Student class).
 *  - Provides operations to add, update, and view student details.
 *  - Includes input validation and error handling.
 * How data is stored (classless structure requirement):
 *  - names:  List<String>
 *  - ids:    List<String>
 *  - ages:   List<Integer>
 *  - grades: List<String>
 *  Index i in each list refers to the same student.
 * Run:
 *   java StudentManagementSystem.java
 */
public class StudentManagementSystem {

    // ====== Storage (static) ======
    private static final List<String> names  = new ArrayList<>();
    private static final List<String> ids    = new ArrayList<>();
    private static final List<Integer> ages  = new ArrayList<>();
    private static final List<String> grades = new ArrayList<>();

    // ====== IO ======
    private static final Scanner SCANNER = new Scanner(System.in);

    // ====== Validation constants ======
    /** ID must be 3–20 chars: letters, digits, underscore, or dash */
    private static final String ID_REGEX = "^[A-Za-z0-9_-]{3,20}$";
    /** Letter grade formats allowed: A/A+/A-, B/B+/B-, C/C+/C-, D/D+/D-, F */
    private static final String GRADE_REGEX =
            "^(A\\+|A-|A|B\\+|B-|B|C\\+|C-|C|D\\+|D-|D|F)$";

    /** Age constraints (adjust if needed) */
    private static final int MIN_AGE = 5;
    private static final int MAX_AGE = 120;

    // ====== Entry point / Admin Menu ======
    public static void main(String[] args) {
        showWelcome();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = promptLine("Enter option (1-4): ").trim();
            switch (choice) {
                case "1" -> addStudent();
                case "2" -> updateStudent();
                case "3" -> viewStudent();
                case "4" -> {
                    System.out.println("\nExiting... Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please choose 1, 2, 3, or 4.");
            }
        }
        SCANNER.close();
    }

    // ====== Menu & UI helpers ======
    private static void showWelcome() {
        System.out.println("===============================================");
        System.out.println("  Student Record Management System (Java)");
        System.out.println("  Classless structure using static methods/lists");
        System.out.println("===============================================\n");
    }

    private static void printMenu() {
        System.out.println("\nAdministrator Menu:");
        System.out.println("  1) Add New Student");
        System.out.println("  2) Update Student Information");
        System.out.println("  3) View Student Details");
        System.out.println("  4) Exit");
    }

    // ====== Core Operations ======

    /**
     * Adds a new student after validating inputs:
     * - Unique ID that matches ID_REGEX
     * - Non-empty name
     * - Age in MIN_AGE.MAX_AGE
     * - Grade that matches GRADE_REGEX (case-insensitive accepted)
     */
    private static void addStudent() {
        System.out.println("\n=== Add New Student ===");

        String id = promptValidId(); // true => must be unique
        String name = promptNonEmpty();
        int age = promptValidAge();
        String grade = promptValidGrade();

        // Persist in parallel lists
        ids.add(id);
        names.add(name);
        ages.add(age);
        grades.add(grade);

        var totalStudents = ids.size(); // keep consistent
        System.out.printf("Student added successfully. Total students: %d%n", totalStudents);
    }

    /**
     * Updates information for an existing student by ID.
     * Prompts to replace fields; pressing Enter keeps the old value.
     * Validates new values (if provided).
     */
    private static void updateStudent() {
        System.out.println("\n=== Update Student Information ===");
        String id = promptLine("Enter student ID to update: ").trim();

        int idx = findIndexById(id);
        if (idx == -1) {
            System.out.printf("Error: ID '%s' not found.%n", id);
            return;
        }

        // Show current details
        System.out.println("Current Details:");
        printStudentAtIndex(idx);

        System.out.println("\nEnter new values (press Enter to keep existing):");

        // Name
        String newName = promptLine("New name [" + names.get(idx) + "]: ");
        if (!newName.trim().isEmpty()) {
            names.set(idx, newName.trim());
        }

        // Age
        String newAgeStr = promptLine("New age [" + ages.get(idx) + "]: ");
        if (!newAgeStr.trim().isEmpty()) {
            try {
                int candidateAge = Integer.parseInt(newAgeStr.trim());
                if (candidateAge < MIN_AGE || candidateAge > MAX_AGE) {
                    System.out.printf("Invalid age. Must be between %d and %d. Keeping old value.%n",
                            MIN_AGE, MAX_AGE);
                } else {
                    ages.set(idx, candidateAge);
                }
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid age input. Keeping old value.");
            }
        }

        // Grade
        String newGradeStr = promptLine("New grade [" + grades.get(idx) + "]: ");
        if (!newGradeStr.trim().isEmpty()) {
            String candidateGrade = normalizeGrade(newGradeStr);
            if (isValidGrade(candidateGrade)) {
                grades.set(idx, candidateGrade);
            } else {
                System.out.println("Invalid grade format. Keeping old value.");
            }
        }

        System.out.println("Update complete.");
    }

    /**
     * Views student details by ID.
     */
    private static void viewStudent() {
        System.out.println("\n=== View Student Details ===");
        String id = promptLine("Enter student ID to view: ").trim();

        int idx = findIndexById(id);
        if (idx == -1) {
            System.out.printf("Error: ID '%s' not found.%n", id);
            return;
        }

        printStudentAtIndex(idx);
    }

    // ====== Utility / Validation ======

    /**
     * Finds the index of a student by ID or returns -1 if not found.
     */
    private static int findIndexById(String id) {
        for (int i = 0; i < ids.size(); i++) {
            if (ids.get(i).equals(id)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Prompts for ID and validates it against the ID regex.
     * If requireUnique == true, also checks for uniqueness.
     */
    private static String promptValidId() {
        while (true) {
            String id = promptLine("Enter student ID (3-20 chars: letters/digits/_/-): ").trim();
            if (!id.matches(ID_REGEX)) {
                System.out.println("Invalid ID format. Try again.");
                continue;
            }
            if (findIndexById(id) != -1) {
                System.out.printf("ID '%s' already exists. Please use a different ID.%n", id);
                continue;
            }
            return id;
        }
    }

    /**
     * Prompts for a non-empty string.
     */
    private static String promptNonEmpty() {
        while (true) {
            String value = promptLine("Enter student name: ").trim();
            if (value.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
                continue;
            }
            return value;
        }
    }

    /**
     * Prompts for a valid age in range MIN_AGE.MAX_AGE.
     */
    private static int promptValidAge() {
        while (true) {
            String ageStr = promptLine("Enter age (" + MIN_AGE + "-" + MAX_AGE + "): ").trim();
            try {
                int candidate = Integer.parseInt(ageStr);
                if (candidate < MIN_AGE || candidate > MAX_AGE) {
                    System.out.printf("Age must be between %d and %d.%n", MIN_AGE, MAX_AGE);
                    continue;
                }
                return candidate;
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid age. Please enter a whole number.");
            }
        }
    }

    /**
     * Prompts for a valid letter grade (A/A+/A-, ..., F).
     * Accepts lower/upper case and normalizes to uppercase.
     */
    private static String promptValidGrade() {
        while (true) {
            String gradeRaw = promptLine("Enter grade (A, A+, A-, B, B+, B-, C, C+, C-, D, D+, D-, F): ");
            String grade = normalizeGrade(gradeRaw);
            if (!isValidGrade(grade)) {
                System.out.println("Invalid grade format. Try again.");
                continue;
            }
            return grade;
        }
    }

    /**
     * Returns true if grade matches allowed letter formats.
     */
    private static boolean isValidGrade(String grade) {
        return grade.matches(GRADE_REGEX);
    }

    /**
     * Normalizes grade string to uppercase and trims whitespace.
     */
    private static String normalizeGrade(String g) {
        return g == null ? "" : g.trim().toUpperCase();
    }

    /**
     * Prints details for a student at the given index in a readable format.
     */
    private static void printStudentAtIndex(int idx) {
        System.out.println("-----------------------------------------------");
        System.out.printf("ID:    %s%n", ids.get(idx));
        System.out.printf("Name:  %s%n", names.get(idx));
        System.out.printf("Age:   %d%n", ages.get(idx));
        System.out.printf("Grade: %s%n", grades.get(idx));
        System.out.println("-----------------------------------------------");
    }

    /**
     * Prompt wrapper using Scanner nextLine to avoid InputMismatch exceptions.
     */
    private static String promptLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine();
    }
}