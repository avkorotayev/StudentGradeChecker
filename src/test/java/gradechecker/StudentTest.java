
package gradechecker;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class StudentTest {

    private Student student;

    @BeforeEach
    void setUp() {

        student = new Student(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );
    }

    @Test
    void testConstructorAndGetters() {

        assertEquals("S001", student.getId());
        assertEquals("Alex Smith", student.getName());

        assertArrayEquals(
            new Double[]{95.0, 85.0, 90.0},
            student.getScores()
        );
    }

    @Test
    void testEmptyId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Student(
                "", "Alex Smith",
                new Double[]{95.0, 85.0, 90.0}
            )
        );
    }

    @Test
    void testEmptyName() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Student(
                "S001", "",
                new Double[]{95.0, 85.0, 90.0}
            )
        );
    }

    @Test
    void testNullIdAndName() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Student(
                null, "Alex Smith",
                new Double[]{95.0, 85.0, 90.0}
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Student(
                "S001", null,
                new Double[]{95.0, 85.0, 90.0}
            )
        );
    }

    @Test
    void testNegativeScore() {

        assertThrows(
            IllegalArgumentException.class,
            () -> student.setScore(0, -1.0)
        );

        assertEquals(
            95.0, student.getScore(0), 0.001
        );
    }

    @Test
    void testScoreAbove100() {

        assertThrows(
            IllegalArgumentException.class,
            () -> student.setScore(0, 101.0)
        );

        assertEquals(
            95.0, student.getScore(0), 0.001
        );
    }

    @Test
    void testNonFiniteScores() {

        assertThrows(
            IllegalArgumentException.class,
            () -> student.setScore(0, Double.NaN)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> student.setScore(
                0, Double.POSITIVE_INFINITY
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> student.setScore(
                0, Double.NEGATIVE_INFINITY
            )
        );
    }

    @Test
    void testInvalidCategoryIndex() {

        assertThrows(
            IllegalArgumentException.class,
            () -> student.getScore(-1)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> student.setScore(3, 90.0)
        );
    }

    @Test
    void testIncorrectNumberOfScores() {

        assertThrows(
            IllegalArgumentException.class,
            () -> student.setScores(
                new Double[]{95.0, 85.0}
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> student.setScores(null)
        );
    }

    @Test
    void testMissingAssessment() {

        student.setScore(1, null);

        assertNull(student.getScore(1));
        assertTrue(student.isMissing(1));
    }

    @Test
    void testZeroIsNotMissing() {

        student.setScore(1, 0.0);

        assertFalse(student.isMissing(1));
        assertEquals(
            0.0, student.getScore(1), 0.001
        );
    }

    @Test
    void testConstructorDefensiveCopy() {

        Double[] scores = {95.0, 85.0, 90.0};

        Student record = new Student(
            "S002", "Jordan Miller", scores
        );

        scores[0] = 0.0;

        assertEquals(
            95.0, record.getScore(0), 0.001
        );
    }

    @Test
    void testGetterDefensiveCopy() {

        Double[] scores = student.getScores();

        scores[0] = 0.0;

        assertEquals(
            95.0, student.getScore(0), 0.001
        );
    }

    @Test
    void testSetterDefensiveCopy() {

        Double[] scores = {100.0, 90.0, 95.0};

        student.setScores(scores);

        scores[0] = 0.0;

        assertEquals(
            100.0, student.getScore(0), 0.001
        );
    }

    @Test
    void testValidUpdate() {

        student.update(
            "Alex Johnson",
            new Double[]{100.0, 90.0, 95.0}
        );

        assertEquals("S001", student.getId());
        assertEquals("Alex Johnson", student.getName());

        assertArrayEquals(
            new Double[]{100.0, 90.0, 95.0},
            student.getScores()
        );
    }

    @Test
    void testInvalidUpdatePreservesOriginal() {

        assertThrows(
            IllegalArgumentException.class,
            () -> student.update(
                "Changed Name",
                new Double[]{100.0, 150.0, 95.0}
            )
        );

        assertEquals("Alex Smith", student.getName());

        assertArrayEquals(
            new Double[]{95.0, 85.0, 90.0},
            student.getScores()
        );
    }

    @Test
    void testTrimmedText() {

        Student record = new Student(
            "  S002  ",
            "  Jordan Miller  ",
            new Double[]{90.0, 90.0, 90.0}
        );

        assertEquals("S002", record.getId());
        assertEquals("Jordan Miller", record.getName());
    }

    @Test
    void testScoreBoundaries() {

        student.setScore(0, 0.0);
        student.setScore(1, 100.0);

        assertEquals(
            0.0, student.getScore(0), 0.001
        );

        assertEquals(
            100.0, student.getScore(1), 0.001
        );
    }
}