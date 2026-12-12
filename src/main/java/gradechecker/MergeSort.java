/*
 * Anthony Korotayev
 * CS 2400 - Data Structures
 * Final Project: Student Grade Checker
 */

package gradechecker;

import java.util.ArrayList;
import java.util.Comparator;

public class MergeSort {

    // Available sorting criteria
    public enum SortBy {
        ID,
        NAME,
        TOTAL,
        LETTER_GRADE
    }

    // Sort a copy of the student list
    public static ArrayList<Student> sort(
            ArrayList<Student> students,
            SortBy sortBy,
            GradeCalculator calculator) {

        if (students == null
                || sortBy == null
                || calculator == null) {

            throw new IllegalArgumentException(
                "Sorting arguments cannot be null."
            );
        }

        // Copy the original list
        ArrayList<Student> sorted =
            new ArrayList<>(students);

        // Create temporary storage
        Student[] temp = new Student[sorted.size()];

        // Select the comparison criteria
        Comparator<Student> comparator =
            getComparator(sortBy, calculator);

        // Perform Merge Sort
        mergeSort(
            sorted,
            temp,
            0,
            sorted.size() - 1,
            comparator
        );

        return sorted;
    }

    // Select the appropriate comparison criteria
    private static Comparator<Student> getComparator(
            SortBy sortBy,
            GradeCalculator calculator) {

        switch (sortBy) {

            case ID:
                return Comparator.comparing(
                    Student::getId
                );

            case NAME:
                return Comparator.comparing(
                    Student::getName,
                    String.CASE_INSENSITIVE_ORDER
                ).thenComparing(Student::getId);

            case TOTAL:
                return Comparator.comparingDouble(
                    calculator::calculateWeightedTotal
                ).reversed()
                 .thenComparing(Student::getId);

            case LETTER_GRADE:
                return Comparator.comparing(
                    calculator::calculateLetterGrade
                ).thenComparing(Student::getId);

            default:
                throw new IllegalArgumentException(
                    "Invalid sorting criterion."
                );
        }
    }

    // Recursively divide the list
    private static void mergeSort(
            ArrayList<Student> students,
            Student[] temp,
            int left,
            int right,
            Comparator<Student> comparator) {

        // Base case
        if (left >= right) {
            return;
        }

        // Find the middle index
        int mid = left + (right - left) / 2;

        // Sort the left half
        mergeSort(
            students, temp, left, mid, comparator
        );

        // Sort the right half
        mergeSort(
            students, temp, mid + 1, right, comparator
        );

        // Merge both sorted halves
        merge(
            students, temp, left, mid, right, comparator
        );
    }

    // Merge two sorted halves
    private static void merge(
            ArrayList<Student> students,
            Student[] temp,
            int left,
            int mid,
            int right,
            Comparator<Student> comparator) {

        // Copy the current section into temporary storage
        for (int i = left; i <= right; i++) {
            temp[i] = students.get(i);
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        // Compare elements from both halves
        while (i <= mid && j <= right) {

            if (comparator.compare(temp[i], temp[j]) <= 0) {

                students.set(k, temp[i]);
                i++;

            } else {

                students.set(k, temp[j]);
                j++;
            }

            k++;
        }

        // Copy remaining elements from the left half
        while (i <= mid) {
            students.set(k, temp[i]);
            i++;
            k++;
        }

        // Copy remaining elements from the right half
        while (j <= right) {
            students.set(k, temp[j]);
            j++;
            k++;
        }
    }
}