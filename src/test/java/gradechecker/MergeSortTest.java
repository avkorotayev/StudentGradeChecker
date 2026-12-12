
package gradechecker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MergeSortTest {

    private GradeCalculator calculator;
    private ArrayList<Student> students;

    @BeforeEach
    void setUp() {

        calculator = new GradeCalculator();
        students = new ArrayList<>();

        students.add(new Student(
            "S003",
            "Taylor Brown",
            new Double[]{90.0, 95.0, 100.0}
        ));

        students.add(new Student(
            "S001",
            "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        ));

        students.add(new Student(
            "S004",
            "Morgan Davis",
            new Double[]{70.0, 80.0, 75.0}
        ));

        students.add(new Student(
            "S002",
            "Jordan Miller",
            new Double[]{80.0, 75.0, 90.0}
        ));
    }

    // Test sorting an empty list
    @Test
    void testEmptyList() {

        ArrayList<Student> sorted = MergeSort.sort(
            new ArrayList<>(),
            MergeSort.SortBy.ID,
            calculator
        );

        assertTrue(sorted.isEmpty());
    }

    // Test sorting one student
    @Test
    void testSingleStudent() {

        ArrayList<Student> single = new ArrayList<>();

        single.add(students.get(0));

        ArrayList<Student> sorted = MergeSort.sort(
            single,
            MergeSort.SortBy.ID,
            calculator
        );

        assertEquals(1, sorted.size());
        assertEquals("S003", sorted.get(0).getId());
    }

    // Test sorting by student ID
    @Test
    void testSortById() {

        ArrayList<Student> sorted = MergeSort.sort(
            students,
            MergeSort.SortBy.ID,
            calculator
        );

        assertEquals("S001", sorted.get(0).getId());
        assertEquals("S002", sorted.get(1).getId());
        assertEquals("S003", sorted.get(2).getId());
        assertEquals("S004", sorted.get(3).getId());
    }

    // Test alphabetical name sorting
    @Test
    void testSortByName() {

        ArrayList<Student> sorted = MergeSort.sort(
            students,
            MergeSort.SortBy.NAME,
            calculator
        );

        assertEquals(
            "Alex Smith", sorted.get(0).getName()
        );

        assertEquals(
            "Jordan Miller", sorted.get(1).getName()
        );

        assertEquals(
            "Morgan Davis", sorted.get(2).getName()
        );

        assertEquals(
            "Taylor Brown", sorted.get(3).getName()
        );
    }

    // Test sorting by weighted total
    @Test
    void testSortByTotal() {

        ArrayList<Student> sorted = MergeSort.sort(
            students,
            MergeSort.SortBy.TOTAL,
            calculator
        );

        assertEquals("S003", sorted.get(0).getId());
        assertEquals("S001", sorted.get(1).getId());
        assertEquals("S002", sorted.get(2).getId());
        assertEquals("S004", sorted.get(3).getId());

        for (int i = 0; i < sorted.size() - 1; i++) {

            double current =
                calculator.calculateWeightedTotal(
                    sorted.get(i)
                );

            double next =
                calculator.calculateWeightedTotal(
                    sorted.get(i + 1)
                );

            assertTrue(current >= next);
        }
    }

    // Test sorting by letter grade
    @Test
    void testSortByLetterGrade() {

        ArrayList<Student> sorted = MergeSort.sort(
            students,
            MergeSort.SortBy.LETTER_GRADE,
            calculator
        );

        assertEquals("S001", sorted.get(0).getId());
        assertEquals("S003", sorted.get(1).getId());
        assertEquals("S002", sorted.get(2).getId());
        assertEquals("S004", sorted.get(3).getId());

        assertEquals(
            "A",
            calculator.calculateLetterGrade(sorted.get(0))
        );

        assertEquals(
            "C",
            calculator.calculateLetterGrade(sorted.get(3))
        );
    }

    // Test equal weighted grades
    @Test
    void testEqualWeightedTotals() {

        ArrayList<Student> tied = new ArrayList<>();

        tied.add(new Student(
            "S003", "Taylor Brown",
            new Double[]{90.0, 90.0, 90.0}
        ));

        tied.add(new Student(
            "S001", "Alex Smith",
            new Double[]{90.0, 90.0, 90.0}
        ));

        tied.add(new Student(
            "S002", "Jordan Miller",
            new Double[]{90.0, 90.0, 90.0}
        ));

        ArrayList<Student> sorted = MergeSort.sort(
            tied,
            MergeSort.SortBy.TOTAL,
            calculator
        );

        assertEquals("S001", sorted.get(0).getId());
        assertEquals("S002", sorted.get(1).getId());
        assertEquals("S003", sorted.get(2).getId());
    }

    // Test case-insensitive name sorting and name ties
    @Test
    void testCaseInsensitiveNames() {

        ArrayList<Student> names = new ArrayList<>();

        names.add(new Student(
            "S003", "charlie",
            new Double[]{90.0, 90.0, 90.0}
        ));

        names.add(new Student(
            "S002", "Alex",
            new Double[]{90.0, 90.0, 90.0}
        ));

        names.add(new Student(
            "S001", "alex",
            new Double[]{90.0, 90.0, 90.0}
        ));

        ArrayList<Student> sorted = MergeSort.sort(
            names,
            MergeSort.SortBy.NAME,
            calculator
        );

        assertEquals("S001", sorted.get(0).getId());
        assertEquals("S002", sorted.get(1).getId());
        assertEquals("S003", sorted.get(2).getId());
    }

    // Test that the original list is not modified
    @Test
    void testOriginalListUnchanged() {

        ArrayList<Student> original =
            new ArrayList<>(students);

        ArrayList<Student> sorted = MergeSort.sort(
            students,
            MergeSort.SortBy.ID,
            calculator
        );

        assertEquals(original, students);
        assertNotSame(students, sorted);
    }

    // Test sorting an already sorted list
    @Test
    void testAlreadySortedList() {

        ArrayList<Student> sorted = MergeSort.sort(
            students,
            MergeSort.SortBy.ID,
            calculator
        );

        ArrayList<Student> sortedAgain = MergeSort.sort(
            sorted,
            MergeSort.SortBy.ID,
            calculator
        );

        assertEquals(sorted, sortedAgain);
    }

    // Test sorting a reverse-ordered list
    @Test
    void testReverseOrderedList() {

        ArrayList<Student> reversed = new ArrayList<>();

        reversed.add(students.get(2)); // S004
        reversed.add(students.get(0)); // S003
        reversed.add(students.get(3)); // S002
        reversed.add(students.get(1)); // S001

        ArrayList<Student> sorted = MergeSort.sort(
            reversed,
            MergeSort.SortBy.ID,
            calculator
        );

        assertEquals("S001", sorted.get(0).getId());
        assertEquals("S002", sorted.get(1).getId());
        assertEquals("S003", sorted.get(2).getId());
        assertEquals("S004", sorted.get(3).getId());
    }

    // Test sorting with missing assessments
    @Test
    void testMissingAssessments() {

        ArrayList<Student> records = new ArrayList<>();

        records.add(new Student(
            "S001", "Alex Smith",
            new Double[]{95.0, null, 90.0}
        ));

        records.add(new Student(
            "S002", "Jordan Miller",
            new Double[]{80.0, 80.0, 80.0}
        ));

        ArrayList<Student> sorted = MergeSort.sort(
            records,
            MergeSort.SortBy.TOTAL,
            calculator
        );

        assertEquals("S002", sorted.get(0).getId());
        assertEquals("S001", sorted.get(1).getId());
    }

    // Test a larger dataset against Java's library sort
    @Test
    void testLargeDataset() {

        ArrayList<Student> records = new ArrayList<>();

        Random random = new Random(42);

        for (int i = 0; i < 100; i++) {

            records.add(new Student(
                String.format("S%03d", i),
                "Student " + i,
                new Double[]{
                    (double) random.nextInt(101),
                    (double) random.nextInt(101),
                    (double) random.nextInt(101)
                }
            ));
        }

        ArrayList<Student> actual = MergeSort.sort(
            records,
            MergeSort.SortBy.TOTAL,
            calculator
        );

        List<Student> expected =
            new ArrayList<>(records);

        expected.sort(
            Comparator.comparingDouble(
                calculator::calculateWeightedTotal
            ).reversed()
             .thenComparing(Student::getId)
        );

        assertEquals(expected, actual);
    }

    // Test invalid sorting arguments
    @Test
    void testInvalidArguments() {

        assertThrows(
            IllegalArgumentException.class,
            () -> MergeSort.sort(
                null,
                MergeSort.SortBy.ID,
                calculator
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> MergeSort.sort(
                students,
                null,
                calculator
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> MergeSort.sort(
                students,
                MergeSort.SortBy.ID,
                null
            )
        );
    }
}