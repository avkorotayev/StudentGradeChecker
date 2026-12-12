/*
 * Anthony Korotayev
 * CS 2400 - Data Structures
 * Final Project: Student Grade Checker
 */

package gradechecker;

public class Student {
    
    public static final int CATEGORY_COUNT = 3;

    private final String id;
    private String name;
    private Double[] scores;

    // Constructor
    public Student(String id, String name, Double[] scores) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }

        validateName(name);
        validateScores(scores);

        this.id = id.trim();
        this.name = name.trim();
        this.scores = scores.clone();
    }

    // Return the student's unique ID
    public String getId() {
        return id;
    }

    // Return the student's name
    public String getName() {
        return name;
    }

    // Return a copy of the assessment scores
    public Double[] getScores() {
        return scores.clone();
    }

    // Return an individual assessment score
    public Double getScore(int index) {
        validateIndex(index);
        return scores[index];
    }

    // Update the student's name
    public void setName(String name) {
        validateName(name);
        this.name = name.trim();
    }

    // Update an individual assessment score
    public void setScore(int index, Double score) {
        validateIndex(index);
        validateScore(score);

        scores[index] = score;
    }

    // Update all assessment scores
    public void setScores(Double[] scores) {
        validateScores(scores);
        this.scores = scores.clone();
    }

    // Update the student's name and scores together
    public void update(String name, Double[] scores) {
        validateName(name);
        validateScores(scores);

        this.name = name.trim();
        this.scores = scores.clone();
    }

    // Check whether an assessment is missing
    public boolean isMissing(int index) {
        validateIndex(index);
        return scores[index] == null;
    }

    // Validate a student's name
    private static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
    }

    // Validate an individual score
    private static void validateScore(Double score) {

        // Null represents a missing assessment
        if (score == null) {
            return;
        }

        if (!Double.isFinite(score) || score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100.");
        }
    }

    // Validate the entire scores array
    private static void validateScores(Double[] scores) {

        if (scores == null || scores.length != CATEGORY_COUNT) {
            throw new IllegalArgumentException("Exactly three assessment categories are required.");
        }

        for (Double score : scores) {
            validateScore(score);
        }
    }

    // Validate an assessment index
    private static void validateIndex(int index) {
        if (index < 0 || index >= CATEGORY_COUNT) {
            throw new IllegalArgumentException("Invalid aassessment category index.");
        }
    }

    // Basic student information
    @Override
    public String toString() {
        return id + "-" + name;
    }
}
