package system;

import entities.Adminstrator;
import entities.Course;
import entities.Instructor;
import entities.Student;
import entities.Person;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;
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
    // Getters for use cases
    public StatisticsUseCase getStatisticsUseCase() { return statisticsUseCase; }
    public StudentUseCase getStudentUseCase() { return studentUseCase; }
    public InstructorUseCase getInstructorUseCase() { return instructorUseCase; }
    public CourseUseCase getCourseUseCase() { return courseUseCase; }
    public GradingUseCase getGradingUseCase() { return gradingUseCase; }

    // Save changes made through the application to the current data file.
    public void save() throws IOException {
        GradingStore.save(this, GradingStore.defaultPath());
    }

    public Person login(String email, String password) {
        ArrayList<Person> everyone = new ArrayList<>();
        everyone.addAll(students);
        everyone.addAll(instructors);
        everyone.addAll(administrators);

        for (Person p : everyone) {
            if (p.getEmail().equalsIgnoreCase(email) && p.checkPassword(password)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Invalid email or password");
    }

    public void addAdministrator(Adminstrator administrator) {
        addUnique(administrators, administrator, "administrator");
    }

    private static <PersonType> void addUnique(ArrayList<PersonType> collection, PersonType value, String name) {
        Objects.requireNonNull(value, name + " cannot be null");
        if (!collection.contains(value)) collection.add(value);
    }
}
