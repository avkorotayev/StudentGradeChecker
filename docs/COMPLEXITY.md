
# Student Grade Checker - Complexity Analysis

Author: Anthony Korotayev
Course: CS 2400 - Data Structures

## 1. Variable Definitions

Let:

- n = number of student records.
- a = number of assessment categories.
- k = number of matching name search results.
- c = capacity of the underlying HashMap.

The current application uses three assessment categories,
so a = 3 is constant in practice.

The analysis includes a as a variable to describe how
the algorithms would scale if additional assessment
categories were supported.

Unless otherwise stated, string lengths and numerical
precision are assumed to be bounded.

HashMap operation estimates assume normal hash distribution.

Traversal estimates assume c = O(n). A HashMap that was
previously much larger may retain excess capacity, making
iteration O(n + c).

## 2. Complexity Summary

| Operation | Time | Auxiliary Space |
|---|---|---|
| Exact ID lookup | Expected O(1) | O(1) |
| Check duplicate ID | Expected O(1) | O(1) |
| Insert existing Student | Amortized expected O(1) | O(1) amortized |
| Construct and add Student | Amortized expected O(a) | O(a) |
| Update student record | Expected O(a) | O(a) |
| Update one score | Expected O(1) | O(1) |
| Remove student | Expected O(1) | O(1) |
| Retrieve student count | O(1) | O(1) |
| Calculate weighted total | O(a) | O(1) |
| Determine letter grade | O(1) | O(1) |
| Change grading weights | O(a) | O(a) |
| Name keyword search | O(n) | O(k) |
| Create report list | O(n) | O(n) |
| Merge Sort by ID/name | O(n log n) | O(n) |
| Merge Sort by total/letter | O(an log n) | O(n) |
| Individual student report | O(a) | O(a) |
| Class aggregation | O(na) | O(n) |
| Sorted ID/name report | O(n log n + na) | O(n) |
| Sorted grade report | O(an log n + na) | O(n) |
| Save gradebook | O(n log n + na + a) | O(n + a) |
| Load gradebook | Expected O(na + a) | O(a)* |

*Loading requires O(na + a) storage for the newly
constructed gradebook and grading policy. O(a) describes
the additional parsing workspace, excluding loaded data.

HashMap insertion may require O(n) work during an
individual resize. Its expected amortized insertion
cost remains O(1).

## 3. HashMap Lookup and Record Management

The Gradebook class uses a HashMap keyed by student ID.

Exact lookup uses:

    students.get(id)

Expected time complexity:

    O(1)

The lookup does not need to inspect every student
under normal hashing conditions.

An ArrayList-based lookup would require O(n) time
because records would need to be checked sequentially.

Adding and removing records also have expected
constant-time performance.

However, HashMap performance depends on hashing,
collisions, and resizing. Constant-time performance
is not an unconditional worst-case guarantee.

## 4. Record Updates

Updating an entire student record involves:

1. Locating the student by ID.
2. Validating the new name and scores.
3. Copying the assessment score array.
4. Replacing the student's mutable fields.

Expected time:

    O(1) + O(a) = O(a)

Auxiliary space:

    O(a)

Updating one assessment score requires expected O(1)
time because array elements are accessed directly
by index.

The student's immutable ID ensures that updating
a record does not invalidate the HashMap key.

## 5. Weighted Grade Calculation

The GradeCalculator visits each assessment category
once.

For every category, it calculates:

    score * weight / 100

The total is accumulated and rounded.

Time complexity:

    O(a)

Auxiliary space:

    O(1)

The auxiliary-space estimate assumes bounded numeric
precision for BigDecimal operations.

Because a = 3 in the current implementation, weighted
grade calculation is effectively constant-time
with respect to the number of students.

## 6. Name Keyword Search

Name searching requires examining every student.

Time complexity:

    O(n)

The more precise traversal cost includes HashMap
capacity and is O(n + c) under bounded string lengths.

If k students match the keyword, the result list
requires:

    O(k) auxiliary space

The CLI then sorts the matching records alphabetically
and calculates their grades.

The complete CLI search operation therefore requires:

    O(n + k log k + ka)

A secondary name index could improve certain search
operations but would introduce additional storage and
index-maintenance costs.

## 7. Merge Sort Analysis

Merge Sort recursively divides the input into two
approximately equal halves.

The recurrence is:

    T(n) = 2T(n/2) + O(n)

There are approximately log2(n) recursive division
levels.

At each merging level, the algorithm processes O(n)
elements.

Therefore:

    T(n) = O(n log n)

For ID and name sorting, comparisons are treated as
constant-time under bounded string lengths.

### Grade-Based Sorting

When sorting by weighted total or letter grade, each
comparison may calculate weighted grades.

A grade calculation requires O(a) time.

The resulting sorting complexity is:

    O(an log n)

With a fixed assessment count of three, this simplifies
to O(n log n).

An alternative implementation could calculate each
student's total once before sorting, reducing the
generalized time to:

    O(na + n log n)

This optimization is not implemented in the current
version.

### Auxiliary Space

The implementation allocates:

- A copied ArrayList: O(n).
- A reusable temporary array: O(n).
- Recursive call stack: O(log n).

Overall auxiliary space:

    O(n)

### Sorting Algorithm Comparison

| Algorithm | Average Time | Worst Time | Extra Space |
|---|---|---|---|
| Bubble Sort | O(n^2) | O(n^2) | O(1) |
| Selection Sort | O(n^2) | O(n^2) | O(1) |
| Insertion Sort | O(n^2) | O(n^2) | O(1) |
| Quick Sort | O(n log n) | O(n^2) | O(log n) average stack |
| Merge Sort | O(n log n) | O(n log n) | O(n) |

These sorting comparisons assume constant-time
element comparisons.

Merge Sort was selected because of its predictable
performance and straightforward stable merging.

Its primary disadvantage is additional memory usage.

## 8. Class Aggregation

The class summary algorithm calculates the count,
sum, minimum, and maximum in one traversal.

Each student requires one weighted grade calculation.

Time complexity:

    O(n * a) = O(na)

With three fixed categories:

    O(n)

The aggregation loop itself requires only O(1)
additional variables.

However, the implementation obtains a separate list
of student references from the Gradebook.

The complete method therefore requires O(n)
auxiliary space.

Sorting the records before determining the minimum
and maximum would introduce unnecessary O(n log n)
sorting work.

## 9. File Persistence

### Saving

Saving involves:

1. Creating a student list.
2. Sorting records by ID.
3. Validating CSV-compatible text.
4. Writing grading weights.
5. Writing all student records.

Time complexity:

    O(n log n + na + a)

For fixed assessment categories:

    O(n log n)

Sorting is performed to produce deterministic file
ordering.

Without sorting, saving could be performed in
expected O(na + a) time.

Auxiliary space:

    O(n + a)

### Loading

Loading reads and validates one student record at
a time.

Each record requires O(a) parsing and validation
work, followed by expected constant-time insertion.

Expected time complexity:

    O(na + a)

The loaded records require:

    O(na + a)

Additional parsing workspace is O(a), excluding
the newly constructed gradebook.

HashMap resizing may temporarily require additional
storage during loading.

## 10. Overall Storage Complexity

Each student stores:

- One ID.
- One name.
- An array of a assessment scores.

The Gradebook stores n student records.

Total persistent in-memory storage:

    O(na + n + c + a)

Under proportional HashMap capacity and a >= 1,
this simplifies to:

    O(na + a)

With three fixed assessment categories:

    O(n)

## 11. Theoretical Growth Analysis

The following table compares representative growth
functions as the number of student records increases.

These values are theoretical operation-growth estimates,
not measured execution times or exact comparison counts.

| n | Constant | Linear | n log2(n) | Quadratic |
|---:|---:|---:|---:|---:|
| 100 | 1 | 100 | 664 | 10,000 |
| 200 | 1 | 200 | 1,529 | 40,000 |
| 400 | 1 | 400 | 3,458 | 160,000 |
| 800 | 1 | 800 | 7,715 | 640,000 |
| 1,600 | 1 | 1,600 | 17,030 | 2,560,000 |

When the number of records doubles:

- Expected constant-time lookup remains approximately
  constant in its growth model.
- Linear traversal work approximately doubles.
- Merge Sort work grows slightly more than twice.
- Quadratic sorting work approximately quadruples.

## 12. Correctness Evidence

The automated test suite contains 97 passing tests.

Correctness evidence includes:

- Known weighted-grade calculations.
- Empty and single-student class summaries.
- Multi-record class statistics.
- Duplicate ID rejection.
- Invalid score and weight rejection.
- Preservation of existing data after invalid updates.
- Deterministic sorting ties.
- Sorting comparison against a reference implementation.
- Missing assessment preservation.
- CSV save/load round trips.

The 100-record sorting test uses a fixed random seed
to make the generated dataset reproducible.

## 13. Design Trade-offs

The primary design decisions were:

- HashMap instead of a list for exact ID lookup.
- Fixed arrays instead of dynamic assessment collections.
- Merge Sort instead of quadratic sorting algorithms.
- Linear name search instead of a secondary index.
- Single-pass aggregation instead of sorting for statistics.
- CSV persistence instead of a database.
- On-demand grade calculation instead of persistent caching.

These choices prioritize correctness, simplicity,
testability, and predictable performance.

## 14. Conclusion

The application demonstrates how selecting appropriate
data structures can improve common operations.

Hash-based lookup provides efficient student record
access, Merge Sort provides predictable report sorting,
and linear aggregation avoids unnecessary sorting work.

The current design is appropriate for a small or
medium-sized local gradebook application.

The theoretical complexity analysis identifies both
the benefits and limitations of the implementation.

## 15. Empirical Performance Benchmark

### Objective

The purpose of the benchmark is to observe how the
execution time of the implemented algorithms changes
as the number of student records increases.

### Methodology

Six synthetic dataset sizes were selected:

- 100 students.
- 500 students.
- 1,000 students.
- 5,000 students.
- 10,000 students.
- 20,000 students.

Synthetic scores are generated using a fixed random
seed of 42.

The following operations are measured independently:

1. Exact student ID lookup.
2. Name keyword search.
3. Class statistics aggregation.
4. Merge Sort by weighted total.

Each operation is executed five times for JVM warmup
and ten times for measurement.

Average execution time is calculated from the ten
measured executions using System.nanoTime().

ID lookup uses batches of 100,000 successful lookups
and reports average nanoseconds per lookup.

Other operations report average milliseconds per
execution.

Dataset generation and lookup target preparation are
excluded from the measured execution times.

The sorting benchmark includes the list copy and
temporary array allocation performed by MergeSort.

### Benchmark Limitations

This is a lightweight empirical benchmark rather
than a formal Java microbenchmark.

The results may be influenced by:

- JVM just-in-time compilation.
- Garbage collection.
- CPU scheduling.
- Available system memory.
- CPU cache behavior.
- Background applications.
- Timing and loop overhead.

The measurements provide supporting observations
but do not independently establish Big-O complexity.

The theoretical analysis remains the primary basis
for determining asymptotic complexity.

### Measured Results

Results are recorded in docs/benchmark-results.txt.

### Results Interpretation

The performance benchmark was successfully executed
using six synthetic dataset sizes ranging from 100
to 20,000 student records.

The actual execution times are recorded in
docs/benchmark-results.txt.

The theoretical expectations for each operation are:

- Exact ID lookup: expected O(1).
- Name keyword search: O(n).
- Class statistics aggregation: O(n).
- Merge Sort by weighted total: O(n log n).

These complexity estimates assume a fixed number
of assessment categories.

Execution times may fluctuate due to JVM optimization,
garbage collection, memory allocation, CPU caching,
and operating system scheduling.

The empirical measurements supplement the theoretical
complexity analysis rather than replacing it.