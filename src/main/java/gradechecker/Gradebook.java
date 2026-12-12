/*
 * Anthony Korotayev
 * CS 2400 - Data Structures
 * Final Project: Student Grade Checker
 */

package gradechecker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class Gradebook {
    
    private final HashMap<String, Student> students;

    // Constructor
    public Gradebook() {
        students = new HashMap<>();
    }

    // Add a new student
    public void addStudent(Student student) {

        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }

        String id = student.getId();

        if (students.containsKey(id)) {
            throw new IllegalArgumentException("Student ID already exists: " + id);
        }

        students.put(id, student);
    }

    // Add a student using individual values
    public void addStudent(String id, String name, Double[] scores) {

        Student student = new Student(id, name, scores);

        addStudent(student);
    }

    // Retrieve a student by exact ID
    public Student getStudent(String id) {

        validateId(id);

        return students.get(id.trim());
    }

    // Check whether a student exists
    public boolean containsStudent(String id) {

        validateId(id);

        return students.containsKey(id.trim());
    }

    // Update an existing student
    public void updateStudent(
            String id, String name, Double[] scores) {

        Student student = getStudent(id);

        if (student == null) {
            throw new IllegalArgumentException(
                "Student not found: " + id
            );
        }

        student.update(name, scores);
    }

    // Update an individual assessment score
    public void updateScore(
            String id, int categoryIndex, Double score) {

        Student student = getStudent(id);

        if (student == null) {
            throw new IllegalArgumentException(
                "Student not found: " + id
            );
        }

        student.setScore(categoryIndex, score);
    }

    // Remove a student by ID
    public boolean removeStudent(String id) {

        validateId(id);

        return students.remove(id.trim()) != null;
    }

    // Search students by name keyword
    public ArrayList<Student> searchByName(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Search keyword cannot be empty."
            );
        }

        ArrayList<Student> results = new ArrayList<>();

        String searchTerm =
            keyword.trim().toLowerCase(Locale.ROOT);

        for (Student student : students.values()) {

            String studentName =
                student.getName().toLowerCase(Locale.ROOT);

            if (studentName.contains(searchTerm)) {
                results.add(student);
            }
        }

        return results;
    }

    // Return a separate list of student records
    public ArrayList<Student> getAllStudents() {

        return new ArrayList<>(students.values());
    }

    // Return the number of students
    public int size() {
        return students.size();
    }

    // Check whether the gradebook is empty
    public boolean isEmpty() {
        return students.isEmpty();
    }

    // Remove all student records
    public void clear() {
        students.clear();
    }

    // Validate a student ID
    private static void validateId(String id) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Student ID cannot be empty."
            );
        }
    }
}
