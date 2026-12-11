package ProgrammingProjectTeam11.system;

import java.util.ArrayList;
import java.util.Objects;
import ProgrammingProjectTeam11.entities.Adminstrator;
import ProgrammingProjectTeam11.entities.Course;
import ProgrammingProjectTeam11.entities.Instructor;
import ProgrammingProjectTeam11.entities.Student;

/** Holds the in-memory collections managed by the grading system. */
public class GradingSystem {
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Instructor> instructors = new ArrayList<>();
    private final ArrayList<Adminstrator> administrators = new ArrayList<>();
    private final ArrayList<Course> courses = new ArrayList<>();

    public ArrayList<Adminstrator> getAdministrators() {
        return new ArrayList<>(administrators);
    }

    public void addAdministrator(Adminstrator administrator) {
        addUnique(administrators, administrator, "administrator");
    }

    private static <PersonType> void addUnique(ArrayList<PersonType> collection, PersonType value, String name) {
        Objects.requireNonNull(value, name + " cannot be null");
        if (!collection.contains(value)) collection.add(value);
    }
}
