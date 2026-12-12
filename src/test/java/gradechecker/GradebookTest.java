
package gradechecker;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GradebookTest {

    private Gradebook gradebook;

    @BeforeEach
    void setUp() {
        gradebook = new Gradebook();
    }

    // Test an empty gradebook
    @Test
    void testEmptyGradebook() {

        assertTrue(gradebook.isEmpty());
        assertEquals(0, gradebook.size());
        assertTrue(gradebook.getAllStudents().isEmpty());
    }

    // Test adding a student
    @Test
    void testAddStudent() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        assertEquals(1, gradebook.size());
        assertFalse(gradebook.isEmpty());
        assertTrue(gradebook.containsStudent("S001"));
    }

    // Test retrieving a student
    @Test
    void testGetStudent() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        Student student = gradebook.getStudent("S001");

        assertNotNull(student);
        assertEquals("S001", student.getId());
        assertEquals("Alex Smith", student.getName());
    }

    // Test searching for a nonexistent student
    @Test
    void testStudentNotFound() {

        assertNull(gradebook.getStudent("S999"));
        assertFalse(gradebook.containsStudent("S999"));
    }

    // Test duplicate ID prevention
    @Test
    void testDuplicateStudentId() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> gradebook.addStudent(
                "S001",
                "Different Student",
                new Double[]{100.0, 100.0, 100.0}
            )
        );

        assertEquals(1, gradebook.size());

        assertEquals(
            "Alex Smith",
            gradebook.getStudent("S001").getName()
        );
    }

    // Test updating an existing student
    @Test
    void testUpdateStudent() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        gradebook.updateStudent(
            "S001",
            "Alex Johnson",
            new Double[]{100.0, 90.0, 95.0}
        );

        Student student = gradebook.getStudent("S001");

        assertEquals("S001", student.getId());
        assertEquals("Alex Johnson", student.getName());

        assertArrayEquals(
            new Double[]{100.0, 90.0, 95.0},
            student.getScores()
        );

        assertEquals(1, gradebook.size());
    }

    // Test updating an individual score
    @Test
    void testUpdateScore() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        gradebook.updateScore("S001", 1, 100.0);

        assertEquals(
            100.0,
            gradebook.getStudent("S001").getScore(1),
            0.001
        );
    }

    // Test invalid updates preserve existing records
    @Test
    void testInvalidUpdate() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> gradebook.updateStudent(
                "S001",
                "Changed Name",
                new Double[]{100.0, -1.0, 90.0}
            )
        );

        Student student = gradebook.getStudent("S001");

        assertEquals("Alex Smith", student.getName());

        assertArrayEquals(
            new Double[]{95.0, 85.0, 90.0},
            student.getScores()
        );
    }

    // Test updating a nonexistent student
    @Test
    void testUpdateNonexistentStudent() {

        assertThrows(
            IllegalArgumentException.class,
            () -> gradebook.updateStudent(
                "S999",
                "Unknown Student",
                new Double[]{90.0, 90.0, 90.0}
            )
        );

        assertTrue(gradebook.isEmpty());
    }

    // Test removing a student
    @Test
    void testRemoveStudent() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        assertTrue(gradebook.removeStudent("S001"));

        assertNull(gradebook.getStudent("S001"));
        assertEquals(0, gradebook.size());
    }

    // Test removing a nonexistent student
    @Test
    void testRemoveNonexistentStudent() {

        assertFalse(gradebook.removeStudent("S999"));
        assertTrue(gradebook.isEmpty());
    }

    // Test case-insensitive name searching
    @Test
    void testSearchByName() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        gradebook.addStudent(
            "S002",
            "Jordan Miller",
            new Double[]{80.0, 75.0, 90.0}
        );

        gradebook.addStudent(
            "S003",
            "Morgan Smith",
            new Double[]{90.0, 90.0, 90.0}
        );

        ArrayList<Student> results =
            gradebook.searchByName("SMITH");

        assertEquals(2, results.size());

        assertTrue(
            results.stream().anyMatch(
                student -> student.getId().equals("S001")
            )
        );

        assertTrue(
            results.stream().anyMatch(
                student -> student.getId().equals("S003")
            )
        );
    }

    // Test name search with no matches
    @Test
    void testSearchNoMatches() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        assertTrue(
            gradebook.searchByName("Williams").isEmpty()
        );
    }

    // Test an invalid search keyword
    @Test
    void testInvalidSearchKeyword() {

        assertThrows(
            IllegalArgumentException.class,
            () -> gradebook.searchByName("")
        );
    }

    // Test that modifying the report list
    // does not remove records from the HashMap
    @Test
    void testIndependentReportList() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        ArrayList<Student> report =
            gradebook.getAllStudents();

        report.clear();

        assertEquals(1, gradebook.size());
        assertNotNull(gradebook.getStudent("S001"));
    }

    // Test clearing the gradebook
    @Test
    void testClearGradebook() {

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        gradebook.addStudent(
            "S002",
            "Jordan Miller",
            new Double[]{80.0, 75.0, 90.0}
        );

        gradebook.clear();

        assertTrue(gradebook.isEmpty());
        assertEquals(0, gradebook.size());
    }

    // Test that grade calculations reflect updates
    @Test
    void testGradeAfterUpdate() {

        GradeCalculator calculator =
            new GradeCalculator();

        gradebook.addStudent(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        assertEquals(
            90.50,
            calculator.calculateWeightedTotal(
                gradebook.getStudent("S001")
            ),
            0.001
        );

        gradebook.updateStudent(
            "S001",
            "Alex Smith",
            new Double[]{100.0, 90.0, 95.0}
        );

        assertEquals(
            95.50,
            calculator.calculateWeightedTotal(
                gradebook.getStudent("S001")
            ),
            0.001
        );

        assertEquals(1, gradebook.size());
    }
}