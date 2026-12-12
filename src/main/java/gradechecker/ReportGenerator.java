
/*
 * Anthony Korotayev
 * CS 2400 - Data Structures
 * Final Project: Student Grade Checker
 */

package gradechecker;

import java.util.ArrayList;
import java.util.Locale;

public class ReportGenerator {

    private final GradeCalculator calculator;

    // Constructor
    public ReportGenerator(GradeCalculator calculator) {

        if (calculator == null) {
            throw new IllegalArgumentException(
                "Grade calculator cannot be null."
            );
        }

        this.calculator = calculator;
    }

    // Store the results of class aggregation
    public record ClassSummary(
        int count,
        Double average,
        Double minimum,
        Double maximum
    ) {}

    // Calculate class statistics
    public ClassSummary calculateClassSummary(
            Gradebook gradebook) {

        if (gradebook == null) {
            throw new IllegalArgumentException(
                "Gradebook cannot be null."
            );
        }

        if (gradebook.isEmpty()) {
            return new ClassSummary(
                0, null, null, null
            );
        }

        ArrayList<Student> students =
            gradebook.getAllStudents();

        double sum = 0.0;
        double minimum = Double.POSITIVE_INFINITY;
        double maximum = Double.NEGATIVE_INFINITY;

        for (Student student : students) {

            double total =
                calculator.calculateWeightedTotal(student);

            sum += total;

            if (total < minimum) {
                minimum = total;
            }

            if (total > maximum) {
                maximum = total;
            }
        }

        int count = students.size();
        double average = sum / count;

        return new ClassSummary(
            count, average, minimum, maximum
        );
    }

    // Generate a detailed individual student report
    public String generateStudentReport(Student student) {

        if (student == null) {
            throw new IllegalArgumentException(
                "Student cannot be null."
            );
        }

        StringBuilder report = new StringBuilder();

        String[] categories =
            calculator.getCategoryNames();

        double[] weights =
            calculator.getWeights();

        int missingCount = 0;

        report.append("\nSTUDENT GRADE REPORT\n");
        report.append("------------------------------------------\n");

        report.append("Student ID: ")
              .append(student.getId())
              .append("\n");

        report.append("Name: ")
              .append(student.getName())
              .append("\n\n");

        report.append(String.format(
            Locale.US,
            "%-16s %10s %8s %10s%n",
            "Category", "Score", "Weight", "Points"
        ));

        report.append(
            "------------------------------------------------\n"
        );

        for (int i = 0; i < Student.CATEGORY_COUNT; i++) {

            Double score = student.getScore(i);

            String scoreText;
            double contribution;

            if (score == null) {

                scoreText = "MISSING";
                contribution = 0.0;
                missingCount++;

            } else {

                scoreText = String.format(
                    Locale.US, "%.2f", score
                );

                contribution =
                    score * weights[i] / 100.0;
            }

            report.append(String.format(
                Locale.US,
                "%-16s %10s %7.2f%% %10.2f%n",
                categories[i],
                scoreText,
                weights[i],
                contribution
            ));
        }

        double total =
            calculator.calculateWeightedTotal(student);

        String letter =
            calculator.getLetterGrade(total);

        report.append(
            "------------------------------------------------\n"
        );

        report.append(String.format(
            Locale.US,
            "Weighted Total: %.2f%%%n",
            total
        ));

        report.append("Letter Grade: ")
              .append(letter)
              .append("\n");

        report.append("Missing Assessments: ")
              .append(missingCount)
              .append("\n");

        return report.toString();
    }

    // Generate a class summary report
    public String generateClassSummary(
            Gradebook gradebook) {

        ClassSummary summary =
            calculateClassSummary(gradebook);

        StringBuilder report = new StringBuilder();

        report.append("\nCLASS SUMMARY\n");
        report.append("------------------------------------------\n");

        report.append("Student Count: ")
              .append(summary.count())
              .append("\n");

        if (summary.count() == 0) {

            report.append("Class Average: N/A\n");
            report.append("Minimum Grade: N/A\n");
            report.append("Maximum Grade: N/A\n");

        } else {

            report.append(String.format(
                Locale.US,
                "Class Average: %.2f%%%n",
                summary.average()
            ));

            report.append(String.format(
                Locale.US,
                "Minimum Grade: %.2f%%%n",
                summary.minimum()
            ));

            report.append(String.format(
                Locale.US,
                "Maximum Grade: %.2f%%%n",
                summary.maximum()
            ));
        }

        return report.toString();
    }

    // Generate a sorted report of all students
    public String generateSortedReport(
            Gradebook gradebook,
            MergeSort.SortBy sortBy) {

        if (gradebook == null || sortBy == null) {
            throw new IllegalArgumentException(
                "Report arguments cannot be null."
            );
        }

        ArrayList<Student> sorted = MergeSort.sort(
            gradebook.getAllStudents(),
            sortBy,
            calculator
        );

        StringBuilder report = new StringBuilder();

        report.append("\nSTUDENT GRADEBOOK\n");

        report.append("Sorted by: ")
              .append(sortBy)
              .append("\n");

        report.append(
            "------------------------------------------------------------\n"
        );

        if (sorted.isEmpty()) {
            report.append("No students found.\n");
            return report.toString();
        }

        report.append(String.format(
            Locale.US,
            "%-10s %-25s %10s %8s%n",
            "ID", "Name", "Total", "Grade"
        ));

        report.append(
            "------------------------------------------------------------\n"
        );

        for (Student student : sorted) {

            double total =
                calculator.calculateWeightedTotal(student);

            String letter =
                calculator.getLetterGrade(total);

            report.append(String.format(
                Locale.US,
                "%-10s %-25s %9.2f%% %8s%n",
                student.getId(),
                student.getName(),
                total,
                letter
            ));
        }

        report.append(
            "------------------------------------------------------------\n"
        );

        report.append("Total Students: ")
              .append(sorted.size())
              .append("\n");

        return report.toString();
    }
}