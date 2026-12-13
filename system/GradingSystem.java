package system;

import entities.Adminstrator;
import entities.Course;
import entities.Instructor;
import entities.Student;
import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;
import useCases.CourseUseCase;
import useCases.GradingUseCase;
import useCases.InstructorUseCase;
import useCases.StatisticsUseCase;
import useCases.StudentUseCase;

/** Holds the in-memory collections managed by the grading system. */
public class GradingSystem {
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Instructor> instructors = new ArrayList<>();
    private final ArrayList<Adminstrator> administrators = new ArrayList<>();
    private final ArrayList<Course> courses = new ArrayList<>();
    private final StudentUseCase studentUseCase;
    private final CourseUseCase courseUseCase;
    private final InstructorUseCase instructorUseCase;
    private final StatisticsUseCase statisticsUseCase;
    private final GradingUseCase gradingUseCase;

    public GradingSystem() {
        studentUseCase = new StudentUseCase(students);
        courseUseCase = new CourseUseCase(courses);
        instructorUseCase = new InstructorUseCase(instructors);
        statisticsUseCase = new StatisticsUseCase(students, courses);
        gradingUseCase = new GradingUseCase();
    }
    public ArrayList<Adminstrator> getAdministrators() {
        return new ArrayList<>(administrators);
    }
    public ArrayList<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public ArrayList<Instructor> getInstructors() {
        return new ArrayList<>(instructors);
    }

    public ArrayList<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    public void addAdministrator(Adminstrator administrator) {
        addUnique(administrators, administrator, "administrator");
    }

    private static <PersonType> void addUnique(ArrayList<PersonType> collection, PersonType value, String name) {
        Objects.requireNonNull(value, name + " cannot be null");
        if (!collection.contains(value)) collection.add(value);
    }
    //methods that mutate the system directly through the usecases
    public Student getStudentById(UUID id) { return studentUseCase.getStudentById(id); }
    public void addStudent(Student student) { studentUseCase.addStudent(student); }
    public void editStudent(Student student) { studentUseCase.editStudent(student); }
}
