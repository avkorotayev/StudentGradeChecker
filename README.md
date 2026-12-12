
# Student Grade Checker

## Project Information

- Author: Anthony Korotayev
- Course: CS 2400 - Data Structures
- Project: Final Project 4 - Student Grade Checker
- Semester: Fall 2026
- Team Size: 1 (Individual Project)
- Language: Java 17
- Build System: Maven
- Testing Framework: JUnit 5

## Project Overview

The Student Grade Checker is a command-line application
that allows an instructor to manage synthetic student
records, calculate weighted course grades, search for
students, generate reports, and save or load gradebooks.

The project demonstrates the practical application of
hash-based storage, arrays, ArrayLists, recursive sorting,
linear searching, aggregation, validation, and file I/O.

The application separates its core algorithms and data
structures from the command-line interface so that the
underlying functionality can be tested independently.

## Features

- Add, update, view, and remove student records.
- Identify students using unique student IDs.
- Calculate weighted totals using three assessment categories.
- Convert weighted totals into letter grades.
- Distinguish missing assessments from legitimate zero scores.
- Search for students by exact ID or partial name.
- Generate detailed individual student reports.
- Calculate class average, minimum, maximum, and count.
- Sort students by ID, name, weighted total, or letter grade.
- Save and load student records using CSV files.
- Customize grading weights.
- Reject duplicate IDs, invalid scores, and invalid weights.
- Warn users about unsaved changes.

## Requirements

- Java Development Kit (JDK) 17 or a compatible newer JDK
- Apache Maven 3.8 or newer
- A command-line terminal

No database, external service, or graphical user interface
is required.

## Build Instructions

Open a terminal in the project root directory containing
pom.xml.

Compile the application:

    mvn clean compile

## Run Instructions

Compile and launch the application:

    mvn compile exec:java

The application starts with an empty gradebook.

To load the provided sample dataset:

1. Select option 11 (Load Gradebook).
2. Press Enter to use the default data/students.csv file.
3. The application will load ten synthetic student records.

## Application Menu

    1. Add Student
    2. Update Student
    3. Remove Student
    4. View Student Report
    5. Search Students by Name
    6. View Sorted Gradebook
    7. View Class Summary
    8. View Grading Weights
    9. Change Grading Weights
    10. Save Gradebook
    11. Load Gradebook
    0. Exit

## Grading Policy

The default grading weights are:

| Category | Weight |
|---|---:|
| Assignments | 40% |
| Midterm | 30% |
| Final Exam | 30% |
| Total | 100% |

The weighted total is calculated as:

    Total = (Assignments * 0.40)
          + (Midterm * 0.30)
          + (Final Exam * 0.30)

Scores must be between 0 and 100, inclusive.

Missing assessments are stored as null and contribute
zero points to the weighted total. A missing assessment
is displayed differently from a legitimate zero score.

Weighted totals are rounded to two decimal places using
HALF_UP rounding before determining the letter grade.

| Letter Grade | Weighted Total |
|---|---|
| A | 90.00 - 100.00 |
| B | 80.00 - 89.99 |
| C | 70.00 - 79.99 |
| D | 60.00 - 69.99 |
| F | Below 60.00 |

Custom grading weights must be finite, nonnegative,
and total 100%, subject to a small floating-point
validation tolerance.

## Example Calculation

Student: Alex Smith
Student ID: S001

    Assignments: 95 * 0.40 = 38.00
    Midterm:     85 * 0.30 = 25.50
    Final Exam:  90 * 0.30 = 27.00

    Weighted Total = 90.50%
    Letter Grade = A

## Data Structures and Algorithms

| Component | Implementation |
|---|---|
| Primary record storage | Java HashMap |
| Assessment scores | Double array |
| Grading weights | double array |
| Report views | ArrayList |
| Sorting | Custom recursive Merge Sort |
| ID lookup | Hash-based lookup |
| Name search | Linear keyword search |
| Class statistics | Single-pass aggregation |
| Persistence | Buffered CSV file I/O |

Java collections are used for record storage and report
containers. Merge Sort, weighted grade calculation,
name searching, class aggregation, and CSV processing
are implemented explicitly in the project.

The application does not use Java's built-in sorting
methods for production sorting operations.

## CSV File Format

The first line contains grading weights.

The second line contains the required column headers.

Each remaining line contains one student record.

Example:

    WEIGHTS,40.0,30.0,30.0
    ID,Name,Assignments,Midterm,Final Exam
    S001,Alex Smith,95.0,85.0,90.0
    S002,Jordan Miller,80.0,75.0,90.0
    S005,Casey Wilson,85.0,,95.0

An empty score field represents a missing assessment.

The application uses a simplified CSV format. Student
IDs and names cannot contain commas, quotation marks,
or line breaks.

All provided student records are synthetic.

## Testing

Run the complete automated test suite:

    mvn clean test

The project contains 97 JUnit 5 tests.

| Test Class | Number of Tests |
|---|---:|
| StudentTest | 18 |
| GradeCalculatorTest | 12 |
| GradebookTest | 17 |
| MergeSortTest | 14 |
| ReportGeneratorTest | 16 |
| FileManagerTest | 20 |
| Total | 97 |

The test suite covers:

- Empty and single-element datasets.
- Realistic multi-record datasets.
- Duplicate student IDs.
- Invalid and non-finite scores.
- Invalid grading weights.
- Missing assessments.
- Defensive copying.
- Sorting correctness and ties.
- Class statistics.
- Record updates and removals.
- CSV save/load round trips.
- Malformed input files.

All 97 automated tests passed during local verification.
The command-line application was also manually tested.

## Performance Benchmark

The project includes a standalone performance benchmark
that measures the execution time of four core operations:

- Exact student ID lookup.
- Name keyword search.
- Class statistics aggregation.
- Custom Merge Sort by weighted total.

The benchmark generates synthetic datasets containing
100, 500, 1,000, 5,000, 10,000, and 20,000 students.

A fixed random seed is used to make the generated
datasets reproducible.

Compile the project:

    mvn clean compile

Run the benchmark:

    java -cp target/classes gradechecker.PerformanceBenchmark

The benchmark performs five warmup runs and ten measured
runs for each operation and dataset size.

Exact ID lookup is measured using batches of 100,000
successful lookups.

Actual benchmark results are available in:

    docs/benchmark-results.txt

Execution times depend on hardware, JVM optimization,
memory allocation, garbage collection, and system load.

The benchmark provides empirical observations rather
than mathematical proof of asymptotic complexity.

## Clean-Clone Verification

The project was cloned into a separate directory
to verify that it can be built and executed without
depending on files from the original development
environment.

Verification included:

- Cloning the GitHub repository.
- Compiling the project using Maven.
- Running all 97 automated JUnit tests.
- Launching the command-line application.
- Loading the provided synthetic dataset.
- Generating individual and class reports.
- Verifying sorting and persistence.

The application successfully completed the
clean-clone verification process.

No additional project-specific configuration
or external services were required.

## Project Structure

    StudentGradeChecker/
    |-- pom.xml
    |-- README.md
    |-- .gitignore
    |-- data/
    |   `-- students.csv
    |-- docs/
    |   |-- DESIGN.md
    |   |-- COMPLEXITY.md
    |   `-- CONTRIBUTIONS.md
    `-- src/
        |-- main/java/gradechecker/
        |   |-- Main.java
        |   |-- Student.java
        |   |-- GradeCalculator.java
        |   |-- Gradebook.java
        |   |-- MergeSort.java
        |   |-- ReportGenerator.java
        |   `-- FileManager.java
        `-- test/java/gradechecker/
            |-- StudentTest.java
            |-- GradeCalculatorTest.java
            |-- GradebookTest.java
            |-- MergeSortTest.java
            |-- ReportGeneratorTest.java
            `-- FileManagerTest.java

## Known Limitations

- The application supports three fixed assessment categories.
- All students share the same grading policy.
- Student IDs are case-sensitive.
- Name searches require a linear traversal.
- The CSV format does not support quoted or multiline fields.
- Saving directly overwrites the selected destination file.
- Grade-based sorting recalculates totals during comparisons.
- The application is designed for a single local user.
- Records must fit in available memory.

## Documentation

Additional documentation is available in:

- docs/DESIGN.md
- docs/COMPLEXITY.md
- docs/CONTRIBUTIONS.md

## Contributions

This project was completed as an individual project by
Anthony Korotayev.

AI assistance was used during planning, implementation,
test development, debugging guidance, and documentation.
The project was assembled and tested locally by the author.

See docs/CONTRIBUTIONS.md for additional details.