package usecases;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import entities.Course;
import entities.Student;
import enums.Grade;
import exceptions.CourseNotFoundException;
import exceptions.StudentNotFoundException;

/** Queries student and course performance from the lists GradingSystem owns. */
public class StatisticsUseCase {
    private final ArrayList<Student> students;   // same list objects GradingSystem owns
    private final ArrayList<Course> courses;

    public StatisticsUseCase(ArrayList<Student> students, ArrayList<Course> courses) {
        this.students = Objects.requireNonNull(students, "students is null");
        this.courses = Objects.requireNonNull(courses, "courses is null");
    }

    // ---------- UML signatures (look up by id or code, then delegate) ----------

    public String getStudentTranscript(UUID studentId) {
        return getStudentTranscript(findStudent(studentId));
    }

    public ArrayList<Student> getTopStudents(String courseCode, int n) {
        return getTopStudents(findCourse(courseCode), n);
    }

    public double getGPA(UUID studentId) {
        return getGPA(findStudent(studentId));
    }

    // ---------- methods ----------

    public String getStudentTranscript(Student student) {
        Objects.requireNonNull(student, "student is null");

        StringBuilder transcript = new StringBuilder();
        transcript.append("Transcript for ").append(student.getName()).append(" (")
                .append(student.getId()).append(")");
        for (Course course : student.getCourses()) {
            Grade grade = student.getGrade(course);
            transcript.append(System.lineSeparator())
                    .append(course.getCourseCode()).append(" - ")
                    .append(course.getCourseTitle()).append(": ")
                    .append(grade == null ? "In progress" : grade);
        }
        return transcript.toString();
    }

    public ArrayList<Student> getStudentsAtRisk() {
        return students.stream()
                .filter(student -> student.getGPA() < 2.0)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Student> getTopStudents(Course course, int n) {
        if (n <= 0 || course == null) {
            return new ArrayList<>();
        }
        return course.getStudentsInCourse().stream()
                .sorted(Comparator.comparingDouble(Student::getGPA).reversed())
                .limit(n)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public double getGPA(Student student) {
        Objects.requireNonNull(student, "student cannot be null");
        return student.getGPA();
    }

    public String getStatsByCourse(Course course) {
        Objects.requireNonNull(course, "course cannot be null");
        ArrayList<Student> enrolled = course.getStudentsInCourse();
        double averageGpa = enrolled.stream().mapToDouble(Student::getGPA).average().orElse(0.0);
        return String.format("%s (%s): %d students, average GPA %.2f",
                course.getCourseTitle(), course.getCourseCode(), enrolled.size(), averageGpa);
    }

    // ---------- lookups ----------

    private Student findStudent(UUID id) {
        for (Student s : students) {
            if (s.getId().equals(id)) return s;
        }
        throw new StudentNotFoundException("Student not found: " + id);
    }

    private Course findCourse(String code) {
        for (Course c : courses) {
            if (c.getCourseCode().equals(code)) return c;
        }
        throw new CourseNotFoundException("Course not found: " + code);
    }
}