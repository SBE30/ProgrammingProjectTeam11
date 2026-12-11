package ProgrammingProjectTeam11.useCases;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Collectors;
import ProgrammingProjectTeam11.entities.Course;
import ProgrammingProjectTeam11.entities.Student;
import ProgrammingProjectTeam11.enums.Grade;
import ProgrammingProjectTeam11.system.GradingSystem;

/** Queries student and course performance from a grading system. */
public class StatisticsUseCase {
    private final GradingSystem gradingSystem;

    public StatisticsUseCase(GradingSystem gradingSystem) {
        this.gradingSystem = Objects.requireNonNull(gradingSystem, "gradingSystem is null");
    }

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
        return gradingSystem.getStudents().stream()
                .filter(student -> student.getGPA() < 2.0)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Student> getTopStudents(Course course, int n) {
        if (n <= 0 || course == null) {
            return new ArrayList<>();
        }
        return course.getStudentsInCourse(course).stream()
                .sorted(Comparator.comparingDouble(Student::getGPA).reversed())
                .limit(n)
                .collect(Collectors.toCollection(ArrayList::new));
        }
    }

    public double getGPA(Student student) {
        Objects.requireNonNull(student, "student cannot be null");
        return student.getGPA();
    }

    public String getStatsByCourse(Course course) {
        Objects.requireNonNull(course, "course cannot be null");
        ArrayList<Student> students = course.getStudentsInCourse(course);
        double averageGpa = students.stream().mapToDouble(Student::getGPA).average().orElse(0.0);
        return String.format("%s (%s): %d students, average GPA %.2f",
                course.getCourseTitle(), course.getCourseCode(), students.size(), averageGpa);
    }
}