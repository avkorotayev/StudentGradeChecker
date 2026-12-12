/*
 * Anthony Korotayev
 * CS 2400 - Data Structures
 * Final Project: Student Grade Checker
 */

package gradechecker;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class GradeCalculator {
    
    public static final String[] CATEGORY_NAMES = {"Assignments", "Midterm", "Final Exam"};

    private double[] weights;

    // Constructor with default grading weights
    public GradeCalculator() {
        this(new double[]{40.0, 30.0, 30.0});
    }

    // Constructor with custom grading weights
    public GradeCalculator(double[] weights) {
        setWeights(weights);
    }

    // Return a copy of the category names
    public String[] getCategoryNames() {
        return CATEGORY_NAMES.clone();
    }

    // Return a copy of the grading weights
    public double[] getWeights() {
        return weights.clone();
    }

    // Update grading weights
    public void setWeights(double[] weights) {
        validateWeights(weights);
        this.weights = weights.clone();
    }

    // Validate grading weights
    public static void validateWeights(double[] weights) {

        if (weights == null || weights.length != Student.CATEGORY_COUNT) {

            throw new IllegalArgumentException("Exactly three grading weights are required.");
        }

        double sum = 0.0;

        for (double weight : weights) {

            if (!Double.isFinite(weight) || weight < 0 || weight > 100) {

                throw new IllegalArgumentException("Each weight must be between 0 and 100.");
            }

            sum += weight;
        }

        if (Math.abs(sum - 100.0) > 0.000001) {

            throw new IllegalArgumentException("Grading weights must total 100%.");
        }
    }

    // Calculate a student's weighted total
    public double calculateWeightedTotal(Student student) {

        if (student == null) {

            throw new IllegalArgumentException("Student cannot be null.");
        }
        
        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < Student.CATEGORY_COUNT; i++) {

            Double score = student.getScore(i);

            // Missing assessments contribute zero
            if (score != null) {

                BigDecimal contribution = 
                    BigDecimal.valueOf(score)
                        .multiply(BigDecimal.valueOf(weights[i]))
                        .movePointLeft(2);

                total = total.add(contribution);
            }
        }

        return total.setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
    }

    // Convert a numerical grade into a letter grade
    public String getLetterGrade(double total) {

        if (!Double.isFinite(total) || total < 0 || total > 100) {

            throw new IllegalArgumentException("Total must be between 0 and 100.");
        }

        if (total >= 90) {
            return "A";
        } else if (total >= 80) {
            return "B";
        } else if (total >= 70) {
            return "C";
        } else if (total >= 60) {
            return "D";
        } else {
            return "F";
        }
    }

    // Calculate a student's letter grade directly
    public String calculateLetterGrade(Student student) {
        return getLetterGrade(calculateWeightedTotal(student));
    }
}
