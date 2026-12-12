/*
 * Anthony Korotayev
 * CS 2400 - Data Structures
 * Final Project: Student Grade Checker
 */

package gradechecker;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class FileManager {

    private static final String HEADER =
        "ID,Name,Assignments,Midterm,Final Exam";

    // Store a successfully loaded gradebook and grading policy
    public record LoadedData(
        Gradebook gradebook,
        GradeCalculator calculator
    ) {}

    // Save the gradebook to a CSV file
    public static void save(
            Path path,
            Gradebook gradebook,
            GradeCalculator calculator)
            throws IOException {

        if (path == null
                || gradebook == null
                || calculator == null) {

            throw new IllegalArgumentException(
                "Save arguments cannot be null."
            );
        }

        // Sort records by ID for consistent file ordering
        ArrayList<Student> students = MergeSort.sort(
            gradebook.getAllStudents(),
            MergeSort.SortBy.ID,
            calculator
        );

        // Validate text before opening the output file
        for (Student student : students) {
            validateCsvText(student.getId());
            validateCsvText(student.getName());
        }

        // Create the parent directory if necessary
        Path parent = path.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer =
                Files.newBufferedWriter(
                    path,
                    StandardCharsets.UTF_8
                )) {

            // Save grading weights
            double[] weights = calculator.getWeights();

            writer.write("WEIGHTS");

            for (double weight : weights) {
                writer.write("," + weight);
            }

            writer.newLine();

            // Save the column header
            writer.write(HEADER);
            writer.newLine();

            // Save each student record
            for (Student student : students) {

                StringBuilder row = new StringBuilder();

                row.append(student.getId());
                row.append(",");
                row.append(student.getName());

                for (int i = 0;
                        i < Student.CATEGORY_COUNT; i++) {

                    row.append(",");

                    Double score = student.getScore(i);

                    // Missing scores remain empty
                    if (score != null) {
                        row.append(score);
                    }
                }

                writer.write(row.toString());
                writer.newLine();
            }
        }
    }

    // Load a gradebook from a CSV file
    public static LoadedData load(Path path)
            throws IOException {

        if (path == null) {
            throw new IllegalArgumentException(
                "File path cannot be null."
            );
        }

        // Use a temporary gradebook during loading
        Gradebook loadedGradebook = new Gradebook();

        try (BufferedReader reader =
                Files.newBufferedReader(
                    path,
                    StandardCharsets.UTF_8
                )) {

            // Read and validate the grading weights
            String weightsLine = reader.readLine();

            GradeCalculator loadedCalculator =
                parseWeights(weightsLine);

            // Read and validate the column header
            String headerLine = reader.readLine();

            if (!HEADER.equals(headerLine)) {
                throw new IllegalArgumentException(
                    "Invalid CSV column header."
                );
            }

            String line;
            int lineNumber = 2;

            // Read student records one line at a time
            while ((line = reader.readLine()) != null) {

                lineNumber++;

                // Ignore blank lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                try {

                    Student student = parseStudent(line);

                    loadedGradebook.addStudent(student);

                } catch (IllegalArgumentException e) {

                    throw new IllegalArgumentException(
                        "Invalid record on line "
                        + lineNumber + ": "
                        + e.getMessage(),
                        e
                    );
                }
            }

            // Return data only after the entire file is valid
            return new LoadedData(
                loadedGradebook,
                loadedCalculator
            );
        }
    }

    // Parse the grading weights
    private static GradeCalculator parseWeights(
            String line) {

        if (line == null) {
            throw new IllegalArgumentException(
                "Missing grading weights."
            );
        }

        String[] fields = line.split(",", -1);

        if (fields.length != Student.CATEGORY_COUNT + 1
                || !fields[0].equals("WEIGHTS")) {

            throw new IllegalArgumentException(
                "Invalid grading weights format."
            );
        }

        double[] weights =
            new double[Student.CATEGORY_COUNT];

        for (int i = 0; i < weights.length; i++) {

            try {

                weights[i] = Double.parseDouble(
                    fields[i + 1].trim()
                );

            } catch (NumberFormatException e) {

                throw new IllegalArgumentException(
                    "Grading weights must be numeric.",
                    e
                );
            }
        }

        // GradeCalculator validates the weights
        return new GradeCalculator(weights);
    }

    // Parse a single student record
    private static Student parseStudent(String line) {

        String[] fields = line.split(",", -1);

        if (fields.length != Student.CATEGORY_COUNT + 2) {

            throw new IllegalArgumentException(
                "Incorrect number of student fields."
            );
        }

        String id = fields[0].trim();
        String name = fields[1].trim();

        validateCsvText(id);
        validateCsvText(name);

        Double[] scores =
            new Double[Student.CATEGORY_COUNT];

        for (int i = 0; i < scores.length; i++) {

            String value = fields[i + 2].trim();

            if (value.isEmpty()) {

                // Empty fields represent missing scores
                scores[i] = null;

            } else {

                try {

                    scores[i] = Double.parseDouble(value);

                } catch (NumberFormatException e) {

                    throw new IllegalArgumentException(
                        "Assessment scores must be numeric.",
                        e
                    );
                }
            }
        }

        // Student validates the ID, name, and scores
        return new Student(id, name, scores);
    }

    // Validate text for our simplified CSV format
    private static void validateCsvText(String value) {

        if (value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r")) {

            throw new IllegalArgumentException(
                "IDs and names cannot contain commas, "
                + "quotation marks, or line breaks."
            );
        }
    }
}