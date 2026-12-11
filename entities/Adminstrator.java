package ProgrammingProjectTeam11.entities;
import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;
import ProgrammingProjectTeam11.system.GradingSystem;

public class Adminstrator extends Person {
    private final GradingSystem gradingSystem;

    public Adminstrator(GradingSystem gradingSystem) {
        this.gradingSystem = Objects.requireNonNull(gradingSystem, "gradingSystem is null");
    }

    public void setInstructor(Instructor instructor, Course course) {
        Objects.requireNonNull(instructor, "instructor is null");
        Objects.requireNonNull(course, "course is null");
        course.setInstructor(instructor);
        instructor.addCourse(course);
    }

    public String[] getInstructorInfo(Instructor instructor) {
        Objects.requireNonNull(instructor, "instructor is null");
        return new String[]{
                "Name: " + instructor.getName(),
                "ID: " + instructor.getId(),
                "Email: " + instructor.getEmail(),
                "Phone: " + instructor.getPhone(),
                "Role: " + instructor.getRole(),
                "Title: " + instructor.getTitle(),
                "Department: " + instructor.getDept(),
                "Courses taught: " + instructor.getCoursesTaughtBy().stream()
                        .map(course -> course.getCourseCode() + " - " + course.getCourseTitle())
                        .collect(Collectors.joining(", "))
        };
    }

    public void withdrawInstructor(Instructor instructor) {
        Objects.requireNonNull(instructor, "instructor is null");
        for (Course course : new ArrayList<>(instructor.getCourses())) {
            course.setInstructor(null);
        }
        gradingSystem.removeInstructor(instructor);
    }

    public String[] getCourseInfo(Course course) {
        Objects.requireNonNull(course, "course is null");
        return new String[]{
                "Course code: " + course.getCourseCode(),
                "Course title: " + course.getCourseTitle(),
                "Instructor: " + (course.getInstructor() == null ? "None" : course.getInstructor().getName()),
                "Students: " + course.getStudentsInCourse(course).stream()
                        .map(student -> student.getName() + " (" + student.getId() + ")")
                        .collect(Collectors.joining(", ")),
                "Credit hours: " + course.getHours(),
                "Grade: " + course.getGrade(),
                "Assessments: " + course.getAllAssessments().stream()
                        .map(assessment -> assessment.getTitle() + " (weight: " + assessment.getWeight() + ", deadline: " + assessment.getDeadline() + ")")
                        .collect(Collectors.joining(", "))
        };
    }
    public ArrayList<Course> getAllCoursesInfo() {
        return gradingSystem.getAllCourses();
    }
    public void deleteCourse(Course course) {
        Objects.requireNonNull(course, "course is null");
        gradingSystem.removeCourse(course);
    }
}
