/*
 * Anthony Korotayev
 * CS 2400 - Data Structures
 * Final Project: Student Grade Checker
 */

package gradechecker;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

public class PerformanceBenchmark {

    private static final int[] DATASET_SIZES = {
        100, 500, 1000, 5000, 10000, 20000
    };

    private static final int WARMUP_RUNS = 5;
    private static final int MEASURED_RUNS = 10;
    private static final int LOOKUP_OPERATIONS = 100000;

    // Prevent benchmark results from being discarded
    private static volatile Object resultSink;

    public static void main(String[] args) {

        System.out.println(
            "\nSTUDENT GRADE CHECKER - PERFORMANCE BENCHMARK"
        );

        System.out.println(
            "Java Version: " + System.getProperty("java.version")
        );

        System.out.println(
            "Operating System: " + System.getProperty("os.name")
        );

        System.out.println(
            "Available Processors: "
            + Runtime.getRuntime().availableProcessors()
        );

        System.out.println("Warmup Runs: " + WARMUP_RUNS);
        System.out.println("Measured Runs: " + MEASURED_RUNS);

        System.out.println(
            "\nAll execution times are reported in milliseconds,"
            + "\nexcept ID lookup, which is reported in nanoseconds"
            + "\nper operation."
        );

        System.out.println(
            "\n------------------------------------------------"
            + "--------------------------------"
        );

        System.out.printf(
            "%10s %15s %15s %15s %15s%n",
            "Students",
            "Lookup (ns)",
            "Search (ms)",
            "Summary (ms)",
            "Sort (ms)"
        );

        System.out.println(
            "------------------------------------------------"
            + "--------------------------------"
        );

        for (int size : DATASET_SIZES) {

            runBenchmark(size);
        }

        System.out.println(
            "------------------------------------------------"
            + "--------------------------------"
        );

        System.out.println("\nBenchmark completed.");
    }

    private static void runBenchmark(int size) {

        Gradebook gradebook = generateGradebook(size);

        GradeCalculator calculator =
            new GradeCalculator();

        ReportGenerator reporter =
            new ReportGenerator(calculator);

        // Prepare the input list outside the timed sorting
        // operation.
        ArrayList<Student> students =
            gradebook.getAllStudents();

        // Prepare reproducible lookup targets.
        String[] lookupIds = new String[LOOKUP_OPERATIONS];

        Random random = new Random(42);

        for (int i = 0; i < lookupIds.length; i++) {

            lookupIds[i] =
                "S" + random.nextInt(size);
        }

        // Benchmark exact ID lookup
        double lookupTime = measureAverage(() -> {

            long checksum = 0;

            for (String id : lookupIds) {

                Student student =
                    gradebook.getStudent(id);

                if (student != null) {

                    checksum += student.getId().length();
                }
            }

            resultSink = checksum;

        });

        // Convert milliseconds per batch into
        // nanoseconds per lookup.
        double lookupNanoseconds =
            lookupTime * 1000000.0 / LOOKUP_OPERATIONS;

        // Benchmark name keyword search
        double searchTime = measureAverage(() -> {

            resultSink =
                gradebook.searchByName("Group 5");
        });

        // Benchmark class statistics
        double summaryTime = measureAverage(() -> {

            resultSink =
                reporter.calculateClassSummary(gradebook);
        });

        // Benchmark custom Merge Sort
        double sortTime = measureAverage(() -> {

            resultSink = MergeSort.sort(
                students,
                MergeSort.SortBy.TOTAL,
                calculator
            );
        });

        System.out.printf(
            Locale.US,
            "%10d %15.2f %15.4f %15.4f %15.4f%n",
            size,
            lookupNanoseconds,
            searchTime,
            summaryTime,
            sortTime
        );
    }

    // Generate reproducible synthetic student records
    private static Gradebook generateGradebook(int size) {

        Gradebook gradebook = new Gradebook();

        Random random = new Random(42);

        for (int i = 0; i < size; i++) {

            String id = "S" + i;

            String name =
                "Student " + i
                + " Group " + (i % 10);

            Double[] scores =
                new Double[Student.CATEGORY_COUNT];

            for (int j = 0; j < scores.length; j++) {

                scores[j] =
                    (double) random.nextInt(101);
            }

            gradebook.addStudent(id, name, scores);
        }

        return gradebook;
    }

    // Measure average execution time in milliseconds
    private static double measureAverage(Runnable operation) {

        // Warm up the JVM before collecting measurements
        for (int i = 0; i < WARMUP_RUNS; i++) {

            operation.run();
        }

        long totalNanoseconds = 0;

        for (int i = 0; i < MEASURED_RUNS; i++) {

            long start = System.nanoTime();

            operation.run();

            long end = System.nanoTime();

            totalNanoseconds += end - start;
        }

        return totalNanoseconds
            / (double) MEASURED_RUNS
            / 1000000.0;
    }
}