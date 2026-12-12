
package gradechecker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ReportGeneratorTest {

    private Gradebook gradebook;
    private GradeCalculator calculator;
    private ReportGenerator reporter;

    @BeforeEach
    void setUp() {

        gradebook = new Gradebook();
        calculator = new GradeCalculator();
        reporter = new ReportGenerator(calculator);
    }

    // Add four synthetic student records
    private void addSampleStudents() {

        gradebook.addStudent(
            "S001", "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        gradebook.addStudent(
            "S002", "Jordan Miller",
            new Double[]{80.0, 75.0, 90.0}
        );

        gradebook.addStudent(
            "S003", "Taylor Brown",
            new Double[]{90.0, 95.0, 100.0}
        );

        gradebook.addStudent(
            "S004", "Morgan Davis",
            new Double[]{70.0, 80.0, 75.0}
        );
    }

    @Test
    void testEmptyClassSummary() {

        ReportGenerator.ClassSummary summary =
            reporter.calculateClassSummary(gradebook);

        assertEquals(0, summary.count());
        assertNull(summary.average());
        assertNull(summary.minimum());
        assertNull(summary.maximum());
    }

    @Test
    void testSingleStudentSummary() {

        gradebook.addStudent(
            "S001", "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        ReportGenerator.ClassSummary summary =
            reporter.calculateClassSummary(gradebook);

        assertEquals(1, summary.count());
        assertEquals(90.50, summary.average(), 0.001);
        assertEquals(90.50, summary.minimum(), 0.001);
        assertEquals(90.50, summary.maximum(), 0.001);
    }

    @Test
    void testMultipleStudentSummary() {

        addSampleStudents();

        ReportGenerator.ClassSummary summary =
            reporter.calculateClassSummary(gradebook);

        assertEquals(4, summary.count());
        assertEquals(85.25, summary.average(), 0.001);
        assertEquals(74.50, summary.minimum(), 0.001);
        assertEquals(94.50, summary.maximum(), 0.001);
    }

    @Test
    void testAllZeroGrades() {

        gradebook.addStudent(
            "S001", "Alex Smith",
            new Double[]{0.0, 0.0, 0.0}
        );

        gradebook.addStudent(
            "S002", "Jordan Miller",
            new Double[]{0.0, 0.0, 0.0}
        );

        ReportGenerator.ClassSummary summary =
            reporter.calculateClassSummary(gradebook);

        assertEquals(2, summary.count());
        assertEquals(0.0, summary.average(), 0.001);
        assertEquals(0.0, summary.minimum(), 0.001);
        assertEquals(0.0, summary.maximum(), 0.001);
    }

    @Test
    void testAllPerfectGrades() {

        gradebook.addStudent(
            "S001", "Alex Smith",
            new Double[]{100.0, 100.0, 100.0}
        );

        gradebook.addStudent(
            "S002", "Jordan Miller",
            new Double[]{100.0, 100.0, 100.0}
        );

        ReportGenerator.ClassSummary summary =
            reporter.calculateClassSummary(gradebook);

        assertEquals(100.0, summary.average(), 0.001);
        assertEquals(100.0, summary.minimum(), 0.001);
        assertEquals(100.0, summary.maximum(), 0.001);
    }

    @Test
    void testStudentReport() {

        Student student = new Student(
            "S001", "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        String report =
            reporter.generateStudentReport(student);

        assertTrue(report.contains("S001"));
        assertTrue(report.contains("Alex Smith"));
        assertTrue(report.contains("Assignments"));
        assertTrue(report.contains("Midterm"));
        assertTrue(report.contains("Final Exam"));
        assertTrue(report.contains("90.50%"));
        assertTrue(report.contains("Letter Grade: A"));
        assertTrue(
            report.contains("Missing Assessments: 0")
        );
    }

    @Test
    void testMissingAssessmentReport() {

        Student student = new Student(
            "S001", "Alex Smith",
            new Double[]{95.0, null, 90.0}
        );

        String report =
            reporter.generateStudentReport(student);

        assertTrue(report.contains("MISSING"));
        assertTrue(report.contains("65.00%"));
        assertTrue(report.contains("Letter Grade: D"));
        assertTrue(
            report.contains("Missing Assessments: 1")
        );
    }

    @Test
    void testEmptySummaryReport() {

        String report =
            reporter.generateClassSummary(gradebook);

        assertTrue(report.contains("Student Count: 0"));
        assertTrue(report.contains("Class Average: N/A"));
        assertTrue(report.contains("Minimum Grade: N/A"));
        assertTrue(report.contains("Maximum Grade: N/A"));
    }

    @Test
    void testFormattedClassSummary() {

        addSampleStudents();

        String report =
            reporter.generateClassSummary(gradebook);

        assertTrue(report.contains("Student Count: 4"));
        assertTrue(report.contains("Class Average: 85.25%"));
        assertTrue(report.contains("Minimum Grade: 74.50%"));
        assertTrue(report.contains("Maximum Grade: 94.50%"));
    }

    @Test
    void testSortedReportByTotal() {

        addSampleStudents();

        String report = reporter.generateSortedReport(
            gradebook,
            MergeSort.SortBy.TOTAL
        );

        int taylor = report.indexOf("Taylor Brown");
        int alex = report.indexOf("Alex Smith");
        int jordan = report.indexOf("Jordan Miller");
        int morgan = report.indexOf("Morgan Davis");

        assertTrue(taylor >= 0);
        assertTrue(taylor < alex);
        assertTrue(alex < jordan);
        assertTrue(jordan < morgan);
    }

    @Test
    void testSortedReportByName() {

        addSampleStudents();

        String report = reporter.generateSortedReport(
            gradebook,
            MergeSort.SortBy.NAME
        );

        int alex = report.indexOf("Alex Smith");
        int jordan = report.indexOf("Jordan Miller");
        int morgan = report.indexOf("Morgan Davis");
        int taylor = report.indexOf("Taylor Brown");

        assertTrue(alex >= 0);
        assertTrue(alex < jordan);
        assertTrue(jordan < morgan);
        assertTrue(morgan < taylor);
    }

    @Test
    void testEmptySortedReport() {

        String report = reporter.generateSortedReport(
            gradebook,
            MergeSort.SortBy.TOTAL
        );

        assertTrue(report.contains("No students found."));
    }

    @Test
    void testSummaryAfterUpdate() {

        addSampleStudents();

        gradebook.updateStudent(
            "S001", "Alex Smith",
            new Double[]{100.0, 100.0, 100.0}
        );

        ReportGenerator.ClassSummary summary =
            reporter.calculateClassSummary(gradebook);

        assertEquals(4, summary.count());
        assertEquals(87.625, summary.average(), 0.001);
        assertEquals(100.0, summary.maximum(), 0.001);
        assertEquals(74.50, summary.minimum(), 0.001);
    }

    @Test
    void testSummaryAfterRemoval() {

        addSampleStudents();

        gradebook.removeStudent("S004");

        ReportGenerator.ClassSummary summary =
            reporter.calculateClassSummary(gradebook);

        assertEquals(3, summary.count());
        assertEquals(
            266.50 / 3,
            summary.average(),
            0.001
        );

        assertEquals(81.50, summary.minimum(), 0.001);
        assertEquals(94.50, summary.maximum(), 0.001);
    }

    @Test
    void testSummaryWithMissingAssessments() {

        gradebook.addStudent(
            "S001", "Alex Smith",
            new Double[]{95.0, null, 90.0}
        );

        gradebook.addStudent(
            "S002", "Jordan Miller",
            new Double[]{100.0, 100.0, 100.0}
        );

        ReportGenerator.ClassSummary summary =
            reporter.calculateClassSummary(gradebook);

        assertEquals(2, summary.count());
        assertEquals(82.50, summary.average(), 0.001);
        assertEquals(65.0, summary.minimum(), 0.001);
        assertEquals(100.0, summary.maximum(), 0.001);
    }

    @Test
    void testInvalidArguments() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new ReportGenerator(null)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> reporter.calculateClassSummary(null)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> reporter.generateStudentReport(null)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> reporter.generateSortedReport(
                gradebook, null
            )
        );
    }
}