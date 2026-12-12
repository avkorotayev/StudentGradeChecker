
package gradechecker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class FileManagerTest {

    @TempDir
    Path tempDir;

    private Gradebook gradebook;
    private GradeCalculator calculator;

    @BeforeEach
    void setUp() {
        gradebook = new Gradebook();
        calculator = new GradeCalculator();
    }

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
    }

    // Test creating a CSV file
    @Test
    void testSaveFile() throws IOException {

        addSampleStudents();

        Path file = tempDir.resolve("students.csv");

        FileManager.save(file, gradebook, calculator);

        assertTrue(Files.exists(file));

        String content = Files.readString(file);

        assertTrue(content.contains("WEIGHTS,40.0,30.0,30.0"));
        assertTrue(content.contains("S001,Alex Smith"));
        assertTrue(content.contains("S002,Jordan Miller"));
        assertTrue(content.contains("S003,Taylor Brown"));
    }

    // Test saving and loading multiple records
    @Test
    void testSaveLoadRoundTrip() throws IOException {

        addSampleStudents();

        Path file = tempDir.resolve("students.csv");

        FileManager.save(file, gradebook, calculator);

        FileManager.LoadedData loaded =
            FileManager.load(file);

        assertEquals(3, loaded.gradebook().size());

        for (Student original : gradebook.getAllStudents()) {

            Student restored =
                loaded.gradebook().getStudent(
                    original.getId()
                );

            assertNotNull(restored);

            assertEquals(
                original.getName(),
                restored.getName()
            );

            assertArrayEquals(
                original.getScores(),
                restored.getScores()
            );

            assertEquals(
                calculator.calculateWeightedTotal(original),
                loaded.calculator()
                      .calculateWeightedTotal(restored),
                0.001
            );
        }
    }

    // Test saving and loading an empty gradebook
    @Test
    void testEmptyGradebook() throws IOException {

        Path file = tempDir.resolve("empty.csv");

        FileManager.save(file, gradebook, calculator);

        FileManager.LoadedData loaded =
            FileManager.load(file);

        assertTrue(loaded.gradebook().isEmpty());
        assertEquals(0, loaded.gradebook().size());
    }

    // Test saving and loading one student
    @Test
    void testSingleStudent() throws IOException {

        gradebook.addStudent(
            "S001", "Alex Smith",
            new Double[]{95.0, 85.0, 90.0}
        );

        Path file = tempDir.resolve("single.csv");

        FileManager.save(file, gradebook, calculator);

        FileManager.LoadedData loaded =
            FileManager.load(file);

        assertEquals(1, loaded.gradebook().size());

        assertEquals(
            "Alex Smith",
            loaded.gradebook().getStudent("S001").getName()
        );
    }

    // Test missing scores, including the last field
    @Test
    void testMissingAssessments() throws IOException {

        gradebook.addStudent(
            "S001", "Alex Smith",
            new Double[]{95.0, null, null}
        );

        Path file = tempDir.resolve("missing.csv");

        FileManager.save(file, gradebook, calculator);

        FileManager.LoadedData loaded =
            FileManager.load(file);

        Student student =
            loaded.gradebook().getStudent("S001");

        assertEquals(95.0, student.getScore(0), 0.001);
        assertNull(student.getScore(1));
        assertNull(student.getScore(2));
    }

    // Test that zero and missing remain different
    @Test
    void testZeroVersusMissing() throws IOException {

        gradebook.addStudent(
            "S001", "Alex Smith",
            new Double[]{0.0, null, 90.0}
        );

        Path file = tempDir.resolve("zero.csv");

        FileManager.save(file, gradebook, calculator);

        FileManager.LoadedData loaded =
            FileManager.load(file);

        Student student =
            loaded.gradebook().getStudent("S001");

        assertEquals(0.0, student.getScore(0), 0.001);
        assertFalse(student.isMissing(0));
        assertTrue(student.isMissing(1));
    }

    // Test preserving custom grading weights
    @Test
    void testCustomWeights() throws IOException {

        calculator.setWeights(
            new double[]{50.0, 25.0, 25.0}
        );

        addSampleStudents();

        Path file = tempDir.resolve("weights.csv");

        FileManager.save(file, gradebook, calculator);

        FileManager.LoadedData loaded =
            FileManager.load(file);

        assertArrayEquals(
            new double[]{50.0, 25.0, 25.0},
            loaded.calculator().getWeights(),
            0.001
        );
    }

    // Test duplicate IDs in an imported file
    @Test
    void testDuplicateIds() throws IOException {

        Path file = tempDir.resolve("duplicate.csv");

        Files.writeString(file,
            "WEIGHTS,40,30,30\n"
            + "ID,Name,Assignments,Midterm,Final Exam\n"
            + "S001,Alex Smith,95,85,90\n"
            + "S001,Jordan Miller,80,75,90\n"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> FileManager.load(file)
        );
    }

    // Test an imported score above 100
    @Test
    void testInvalidHighScore() throws IOException {

        Path file = tempDir.resolve("invalid.csv");

        Files.writeString(file,
            "WEIGHTS,40,30,30\n"
            + "ID,Name,Assignments,Midterm,Final Exam\n"
            + "S001,Alex Smith,150,85,90\n"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> FileManager.load(file)
        );
    }

    // Test an imported negative score
    @Test
    void testNegativeScore() throws IOException {

        Path file = tempDir.resolve("negative.csv");

        Files.writeString(file,
            "WEIGHTS,40,30,30\n"
            + "ID,Name,Assignments,Midterm,Final Exam\n"
            + "S001,Alex Smith,-1,85,90\n"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> FileManager.load(file)
        );
    }

    // Test invalid grading weights
    @Test
    void testInvalidWeights() throws IOException {

        Path file = tempDir.resolve("badweights.csv");

        Files.writeString(file,
            "WEIGHTS,50,50,50\n"
            + "ID,Name,Assignments,Midterm,Final Exam\n"
            + "S001,Alex Smith,95,85,90\n"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> FileManager.load(file)
        );
    }

    // Test non-numeric scores
    @Test
    void testNonNumericScore() throws IOException {

        Path file = tempDir.resolve("nonnumeric.csv");

        Files.writeString(file,
            "WEIGHTS,40,30,30\n"
            + "ID,Name,Assignments,Midterm,Final Exam\n"
            + "S001,Alex Smith,abc,85,90\n"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> FileManager.load(file)
        );
    }

    // Test malformed student records
    @Test
    void testIncorrectFieldCount() throws IOException {

        Path file = tempDir.resolve("malformed.csv");

        Files.writeString(file,
            "WEIGHTS,40,30,30\n"
            + "ID,Name,Assignments,Midterm,Final Exam\n"
            + "S001,Alex Smith,95,85\n"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> FileManager.load(file)
        );
    }

    // Test an incorrect column header
    @Test
    void testInvalidHeader() throws IOException {

        Path file = tempDir.resolve("header.csv");

        Files.writeString(file,
            "WEIGHTS,40,30,30\n"
            + "Wrong,Header\n"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> FileManager.load(file)
        );
    }

    // Test loading a nonexistent file
    @Test
    void testFileNotFound() {

        Path file = tempDir.resolve("nonexistent.csv");

        assertThrows(
            IOException.class,
            () -> FileManager.load(file)
        );
    }

    // Test overwriting an existing save file
    @Test
    void testOverwriteFile() throws IOException {

        addSampleStudents();

        Path file = tempDir.resolve("students.csv");

        FileManager.save(file, gradebook, calculator);

        gradebook.removeStudent("S002");

        FileManager.save(file, gradebook, calculator);

        FileManager.LoadedData loaded =
            FileManager.load(file);

        assertEquals(2, loaded.gradebook().size());

        assertNull(
            loaded.gradebook().getStudent("S002")
        );
    }

    // Test that a failed load does not modify
    // an existing gradebook
    @Test
    void testFailedLoadPreservesOriginal()
            throws IOException {

        addSampleStudents();

        Path file = tempDir.resolve("badimport.csv");

        Files.writeString(file,
            "WEIGHTS,40,30,30\n"
            + "ID,Name,Assignments,Midterm,Final Exam\n"
            + "S010,Jamie Clark,90,90,90\n"
            + "S011,Riley Jones,200,90,90\n"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> FileManager.load(file)
        );

        assertEquals(3, gradebook.size());
        assertNotNull(gradebook.getStudent("S001"));
        assertNull(gradebook.getStudent("S010"));
    }

    // Test deterministic file ordering
    @Test
    void testSavedIdOrder() throws IOException {

        gradebook.addStudent(
            "S003", "Taylor Brown",
            new Double[]{90.0, 90.0, 90.0}
        );

        gradebook.addStudent(
            "S001", "Alex Smith",
            new Double[]{90.0, 90.0, 90.0}
        );

        gradebook.addStudent(
            "S002", "Jordan Miller",
            new Double[]{90.0, 90.0, 90.0}
        );

        Path file = tempDir.resolve("sorted.csv");

        FileManager.save(file, gradebook, calculator);

        String content = Files.readString(file);

        assertTrue(
            content.indexOf("S001") < content.indexOf("S002")
        );

        assertTrue(
            content.indexOf("S002") < content.indexOf("S003")
        );
    }

    // Test unsupported CSV characters
    @Test
    void testUnsupportedName() {

        gradebook.addStudent(
            "S001", "Smith, Alex",
            new Double[]{95.0, 85.0, 90.0}
        );

        Path file = tempDir.resolve("unsupported.csv");

        assertThrows(
            IllegalArgumentException.class,
            () -> FileManager.save(
                file, gradebook, calculator
            )
        );

        assertFalse(Files.exists(file));
    }

    // Test creating missing parent directories
    @Test
    void testCreateDirectories() throws IOException {

        Path file = tempDir.resolve(
            "data/backup/students.csv"
        );

        FileManager.save(file, gradebook, calculator);

        assertTrue(Files.exists(file));
    }
}