
package gradechecker;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class GradeCalculatorTest {

    private final GradeCalculator calculator =
        new GradeCalculator();

    @Test
    void testWeightedTotal() {

        Student student = new Student(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        assertEquals(
            90.50,
            calculator.calculateWeightedTotal(student),
            0.001
        );

        assertEquals(
            "A",
            calculator.calculateLetterGrade(student)
        );
    }

    @Test
    void testMissingAssessment() {

        Student student = new Student(
            "S002",
            "Jordan Miller",
            new Double[]{95.0, null, 90.0}
        );

        assertEquals(
            65.0,
            calculator.calculateWeightedTotal(student),
            0.001
        );

        assertTrue(student.isMissing(1));
    }

    @Test
    void testAllMissingAssessments() {

        Student student = new Student(
            "S003",
            "Taylor Brown",
            new Double[]{null, null, null}
        );

        assertEquals(
            0.0,
            calculator.calculateWeightedTotal(student),
            0.001
        );

        assertEquals(
            "F",
            calculator.calculateLetterGrade(student)
        );
    }

    @Test
    void testPerfectScore() {

        Student student = new Student(
            "S004",
            "Morgan Davis",
            new Double[]{100.0, 100.0, 100.0}
        );

        assertEquals(
            100.0,
            calculator.calculateWeightedTotal(student),
            0.001
        );
    }

    @Test
    void testZeroScores() {

        Student student = new Student(
            "S005",
            "Casey Wilson",
            new Double[]{0.0, 0.0, 0.0}
        );

        assertEquals(
            0.0,
            calculator.calculateWeightedTotal(student),
            0.001
        );

        assertFalse(student.isMissing(0));
    }

    @Test
    void testLetterGradeBoundaries() {

        assertEquals("A", calculator.getLetterGrade(100));
        assertEquals("A", calculator.getLetterGrade(90));
        assertEquals("B", calculator.getLetterGrade(89.99));
        assertEquals("B", calculator.getLetterGrade(80));
        assertEquals("C", calculator.getLetterGrade(79.99));
        assertEquals("C", calculator.getLetterGrade(70));
        assertEquals("D", calculator.getLetterGrade(69.99));
        assertEquals("D", calculator.getLetterGrade(60));
        assertEquals("F", calculator.getLetterGrade(59.99));
        assertEquals("F", calculator.getLetterGrade(0));
    }

    @Test
    void testInvalidWeightTotal() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new GradeCalculator(
                new double[]{40.0, 40.0, 40.0}
            )
        );
    }

    @Test
    void testNegativeWeight() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new GradeCalculator(
                new double[]{-10.0, 50.0, 60.0}
            )
        );
    }

    @Test
    void testIncorrectNumberOfWeights() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new GradeCalculator(
                new double[]{50.0, 50.0}
            )
        );
    }

    @Test
    void testCustomWeights() {

        GradeCalculator customCalculator =
            new GradeCalculator(
                new double[]{50.0, 25.0, 25.0}
            );

        Student student = new Student(
            "S006",
            "Jamie Clark",
            new Double[]{100.0, 80.0, 60.0}
        );

        assertEquals(
            85.0,
            customCalculator.calculateWeightedTotal(student),
            0.001
        );
    }

    @Test
    void testInvalidWeightUpdatePreservesPolicy() {

        assertThrows(
            IllegalArgumentException.class,
            () -> calculator.setWeights(
                new double[]{50.0, 50.0, 50.0}
            )
        );

        assertArrayEquals(
            new double[]{40.0, 30.0, 30.0},
            calculator.getWeights(),
            0.001
        );
    }

    @Test
    void testRounding() {

        Student student = new Student(
            "S007",
            "Riley Jones",
            new Double[]{89.995, 89.995, 89.995}
        );

        assertEquals(
            90.0,
            calculator.calculateWeightedTotal(student),
            0.001
        );

        assertEquals(
            "A",
            calculator.calculateLetterGrade(student)
        );
    }
}
