/*
 * Anthony Korotayev
 * CS 2400 - Data Structures
 * Final Project: Student Grade Checker
 */

package gradechecker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class Main {

    private static final Path DEFAULT_FILE =
        Path.of("data", "students.csv");

    private final Scanner scanner;

    private Gradebook gradebook;
    private GradeCalculator calculator;
    private ReportGenerator reporter;

    // Track unsaved changes
    private boolean dirty = false;

    // Constructor
    public Main() {

        scanner = new Scanner(System.in);

        gradebook = new Gradebook();
        calculator = new GradeCalculator();
        reporter = new ReportGenerator(calculator);
    }

    // Program entry point
    public static void main(String[] args) {

        Main application = new Main();

        application.run();
    }

    // Main application loop
    public void run() {

        System.out.println(
            "\nWelcome to the Student Grade Checker!"
        );

        try {

            while (true) {

                displayMenu();

                String choice = readLine(
                    "Enter your choice: "
                );

                try {

                    switch (choice) {

                        case "1":
                            addStudent();
                            break;

                        case "2":
                            updateStudent();
                            break;

                        case "3":
                            removeStudent();
                            break;

                        case "4":
                            viewStudentReport();
                            break;

                        case "5":
                            searchByName();
                            break;

                        case "6":
                            viewSortedGradebook();
                            break;

                        case "7":
                            viewClassSummary();
                            break;

                        case "8":
                            viewGradingWeights();
                            break;

                        case "9":
                            changeGradingWeights();
                            break;

                        case "10":
                            saveGradebook();
                            break;

                        case "11":
                            loadGradebook();
                            break;

                        case "0":

                            if (!dirty || confirm(
                                    "Unsaved changes exist. "
                                    + "Exit anyway?")) {

                                System.out.println(
                                    "\nThank you for using "
                                    + "Student Grade Checker!"
                                );

                                return;
                            }

                            break;

                        default:
                            System.out.println(
                                "Invalid menu option."
                            );
                    }

                } catch (IllegalArgumentException e) {

                    System.out.println(
                        "\nError: " + e.getMessage()
                    );

                } catch (IOException e) {

                    System.out.println(
                        "\nFile error: " + e.getMessage()
                    );
                }
            }

        } catch (EndOfInputException e) {

            System.out.println("\nInput ended.");

            if (dirty) {
                System.out.println(
                    "Warning: Unsaved changes were not saved."
                );
            }

        } finally {

            scanner.close();
        }
    }

    // Display the main menu
    private void displayMenu() {

        System.out.println(
            "\n========================================"
        );

        System.out.println(
            "         STUDENT GRADE CHECKER"
        );

        System.out.println(
            "========================================"
        );

        System.out.println(
            "Students: " + gradebook.size()
            + (dirty ? " | Unsaved changes" : "")
        );

        System.out.println(" 1. Add Student");
        System.out.println(" 2. Update Student");
        System.out.println(" 3. Remove Student");
        System.out.println(" 4. View Student Report");
        System.out.println(" 5. Search Students by Name");
        System.out.println(" 6. View Sorted Gradebook");
        System.out.println(" 7. View Class Summary");
        System.out.println(" 8. View Grading Weights");
        System.out.println(" 9. Change Grading Weights");
        System.out.println("10. Save Gradebook");
        System.out.println("11. Load Gradebook");
        System.out.println(" 0. Exit");

        System.out.println(
            "========================================"
        );
    }

    // Add a new student
    private void addStudent() {

        System.out.println("\nADD STUDENT");

        String id = readLine("Student ID: ");

        validateText(id);

        if (gradebook.containsStudent(id)) {

            throw new IllegalArgumentException(
                "Student ID already exists: " + id
            );
        }

        String name = readLine("Student name: ");

        validateText(name);

        Double[] scores =
            new Double[Student.CATEGORY_COUNT];

        String[] categories =
            calculator.getCategoryNames();

        System.out.println(
            "Enter a score from 0 to 100."
        );

        System.out.println(
            "Leave blank for a missing assessment."
        );

        for (int i = 0; i < scores.length; i++) {

            scores[i] = readScore(
                categories[i] + ": "
            );
        }

        gradebook.addStudent(id, name, scores);

        dirty = true;

        System.out.println(
            "\nStudent added successfully."
        );

        System.out.println(
            reporter.generateStudentReport(
                gradebook.getStudent(id)
            )
        );
    }

    // Update an existing student
    private void updateStudent() {

        System.out.println("\nUPDATE STUDENT");

        String id = readLine("Student ID: ");

        Student student = requireStudent(id);

        System.out.println(
            reporter.generateStudentReport(student)
        );

        System.out.println(
            "Leave a field blank to keep its current value."
        );

        System.out.println(
            "Enter M for a missing assessment."
        );

        String name = readLine(
            "New name [" + student.getName() + "]: "
        );

        if (name.isEmpty()) {
            name = student.getName();
        }

        validateText(name);

        Double[] scores = student.getScores();

        String[] categories =
            calculator.getCategoryNames();

        for (int i = 0; i < scores.length; i++) {

            String currentScore =
                scores[i] == null
                ? "MISSING"
                : scores[i].toString();

            String input = readLine(
                categories[i]
                + " [" + currentScore + "]: "
            );

            if (input.isEmpty()) {
                continue;
            }

            if (input.equalsIgnoreCase("M")) {

                scores[i] = null;

            } else {

                scores[i] = parseScore(input);
            }
        }

        // Update only after all input is valid
        gradebook.updateStudent(id, name, scores);

        dirty = true;

        System.out.println(
            "\nStudent updated successfully."
        );

        System.out.println(
            reporter.generateStudentReport(
                gradebook.getStudent(id)
            )
        );
    }

    // Remove a student
    private void removeStudent() {

        System.out.println("\nREMOVE STUDENT");

        String id = readLine("Student ID: ");

        Student student = requireStudent(id);

        System.out.println(
            "Student: " + student.getName()
        );

        if (confirm("Remove this student?")) {

            gradebook.removeStudent(id);

            dirty = true;

            System.out.println(
                "Student removed successfully."
            );

        } else {

            System.out.println("Removal canceled.");
        }
    }

    // View an individual student report
    private void viewStudentReport() {

        System.out.println("\nVIEW STUDENT REPORT");

        String id = readLine("Student ID: ");

        Student student = requireStudent(id);

        System.out.println(
            reporter.generateStudentReport(student)
        );
    }

    // Search students by name keyword
    private void searchByName() {

        System.out.println("\nSEARCH STUDENTS");

        String keyword = readLine(
            "Enter a name keyword: "
        );

        ArrayList<Student> results =
            gradebook.searchByName(keyword);

        if (results.isEmpty()) {

            System.out.println(
                "No matching students found."
            );

            return;
        }

        // Sort search results alphabetically
        results = MergeSort.sort(
            results,
            MergeSort.SortBy.NAME,
            calculator
        );

        System.out.println(
            "\nMatching students: " + results.size()
        );

        System.out.printf(
            "%-10s %-25s %10s %8s%n",
            "ID", "Name", "Total", "Grade"
        );

        System.out.println(
            "------------------------------------------------------------"
        );

        for (Student student : results) {

            double total =
                calculator.calculateWeightedTotal(student);

            String letter =
                calculator.getLetterGrade(total);

            System.out.printf(
                Locale.US,
                "%-10s %-25s %9.2f%% %8s%n",
                student.getId(),
                student.getName(),
                total,
                letter
            );
        }
    }

    // View a sorted gradebook
    private void viewSortedGradebook() {

        System.out.println("\nSORT GRADEBOOK");

        System.out.println("1. Student ID");
        System.out.println("2. Student Name");
        System.out.println("3. Weighted Total");
        System.out.println("4. Letter Grade");
        System.out.println("0. Cancel");

        String choice = readLine(
            "Select sorting criterion: "
        );

        MergeSort.SortBy sortBy;

        switch (choice) {

            case "1":
                sortBy = MergeSort.SortBy.ID;
                break;

            case "2":
                sortBy = MergeSort.SortBy.NAME;
                break;

            case "3":
                sortBy = MergeSort.SortBy.TOTAL;
                break;

            case "4":
                sortBy = MergeSort.SortBy.LETTER_GRADE;
                break;

            case "0":
                return;

            default:
                throw new IllegalArgumentException(
                    "Invalid sorting option."
                );
        }

        System.out.println(
            reporter.generateSortedReport(
                gradebook, sortBy
            )
        );
    }

    // Display class statistics
    private void viewClassSummary() {

        System.out.println(
            reporter.generateClassSummary(gradebook)
        );
    }

    // Display current grading weights
    private void viewGradingWeights() {

        System.out.println("\nGRADING POLICY");

        String[] categories =
            calculator.getCategoryNames();

        double[] weights =
            calculator.getWeights();

        double sum = 0.0;

        for (int i = 0; i < weights.length; i++) {

            System.out.printf(
                Locale.US,
                "%-16s %.2f%%%n",
                categories[i],
                weights[i]
            );

            sum += weights[i];
        }

        System.out.printf(
            Locale.US,
            "Total Weight: %.2f%%%n",
            sum
        );

        System.out.println("\nLetter Grade Scale:");

        System.out.println("A: 90 - 100");
        System.out.println("B: 80 - 89.99");
        System.out.println("C: 70 - 79.99");
        System.out.println("D: 60 - 69.99");
        System.out.println("F: Below 60");

        System.out.println(
            "\nMissing assessments contribute zero points."
        );

        System.out.println(
            "Weighted totals are rounded to two decimal places."
        );
    }

    // Change the grading policy
    private void changeGradingWeights() {

        viewGradingWeights();

        System.out.println(
            "\nEnter new grading weights."
        );

        System.out.println(
            "The weights must total 100%."
        );

        String[] categories =
            calculator.getCategoryNames();

        double[] weights =
            new double[Student.CATEGORY_COUNT];

        for (int i = 0; i < weights.length; i++) {

            String input = readLine(
                categories[i] + " weight: "
            );

            weights[i] = parseNumber(input);
        }

        // Existing weights remain unchanged if invalid
        calculator.setWeights(weights);

        dirty = true;

        System.out.println(
            "\nGrading weights updated successfully."
        );

        viewGradingWeights();
    }

    // Save the current gradebook
    private void saveGradebook() throws IOException {

        System.out.println("\nSAVE GRADEBOOK");

        Path path = readFilePath();

        if (Files.exists(path)
                && !confirm("Overwrite existing file?")) {

            System.out.println("Save canceled.");

            return;
        }

        FileManager.save(
            path,
            gradebook,
            calculator
        );

        dirty = false;

        System.out.println(
            "Gradebook saved successfully."
        );

        System.out.println(
            "File: " + path.toAbsolutePath()
        );

        System.out.println(
            "Students saved: " + gradebook.size()
        );
    }

    // Load a saved gradebook
    private void loadGradebook() throws IOException {

        System.out.println("\nLOAD GRADEBOOK");

        Path path = readFilePath();

        if (dirty && !confirm(
                "Loading will replace unsaved changes. "
                + "Continue?")) {

            System.out.println("Load canceled.");

            return;
        }

        // Load and validate the complete file first
        FileManager.LoadedData loaded =
            FileManager.load(path);

        // Replace current data only after successful loading
        gradebook = loaded.gradebook();
        calculator = loaded.calculator();

        reporter = new ReportGenerator(calculator);

        dirty = false;

        System.out.println(
            "Gradebook loaded successfully."
        );

        System.out.println(
            "Students loaded: " + gradebook.size()
        );

        System.out.println(
            "File: " + path.toAbsolutePath()
        );
    }

    // Retrieve a student or report an error
    private Student requireStudent(String id) {

        Student student = gradebook.getStudent(id);

        if (student == null) {

            throw new IllegalArgumentException(
                "Student not found: " + id
            );
        }

        return student;
    }

    // Read a score, allowing missing assessments
    private Double readScore(String prompt) {

        String input = readLine(prompt);

        if (input.isEmpty()
                || input.equalsIgnoreCase("M")) {

            return null;
        }

        return parseScore(input);
    }

    // Validate an assessment score
    private double parseScore(String input) {

        double score = parseNumber(input);

        if (score < 0 || score > 100) {

            throw new IllegalArgumentException(
                "Score must be between 0 and 100."
            );
        }

        return score;
    }

    // Parse a finite numeric value
    private double parseNumber(String input) {

        try {

            double value = Double.parseDouble(input);

            if (!Double.isFinite(value)) {

                throw new IllegalArgumentException(
                    "Value must be a finite number."
                );
            }

            return value;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                "Please enter a valid number."
            );
        }
    }

    // Validate text for compatibility with CSV
    private void validateText(String text) {

        if (text.isEmpty()) {

            throw new IllegalArgumentException(
                "ID or name cannot be empty."
            );
        }

        if (text.contains(",")
                || text.contains("\"")
                || text.contains("\n")
                || text.contains("\r")) {

            throw new IllegalArgumentException(
                "IDs and names cannot contain commas, "
                + "quotation marks, or line breaks."
            );
        }
    }

    // Read a file path or use the default path
    private Path readFilePath() {

        String input = readLine(
            "File path [" + DEFAULT_FILE + "]: "
        );

        if (input.isEmpty()) {
            return DEFAULT_FILE;
        }

        return Path.of(input);
    }

    // Read a yes/no confirmation
    private boolean confirm(String prompt) {

        while (true) {

            String answer = readLine(
                prompt + " (y/n): "
            );

            if (answer.equalsIgnoreCase("y")
                    || answer.equalsIgnoreCase("yes")) {

                return true;
            }

            if (answer.equalsIgnoreCase("n")
                    || answer.equalsIgnoreCase("no")) {

                return false;
            }

            System.out.println(
                "Please enter y or n."
            );
        }
    }

    // Read a complete line of user input
    private String readLine(String prompt) {

        System.out.print(prompt);

        if (!scanner.hasNextLine()) {
            throw new EndOfInputException();
        }

        return scanner.nextLine().trim();
    }

    // Handle the input stream closing unexpectedly
    private static class EndOfInputException
            extends RuntimeException {
    }
}