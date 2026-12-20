package entities;

import enums.Role;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Adminstrator extends Person {

    public Adminstrator(String name, String email, String phone, String password) {
        super(name, email, phone, Role.ADMINISTRATOR, password);
    }

    public void setInstructor(Instructor instructor, Course course) {
        Objects.requireNonNull(instructor, "instructor is null");
        Objects.requireNonNull(course, "course is null");
        Instructor previous = course.getInstructor();
        if (previous != null && previous != instructor) {
            previous.removeCourse(course);
        }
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

    // unlinks the instructor from his courses; InstructorUseCase removes him from the list
    public void withdrawInstructor(Instructor instructor) {
        Objects.requireNonNull(instructor, "instructor is null");
        for (Course course : instructor.getCoursesTaughtBy()) {
            course.setInstructor(null);
            instructor.removeCourse(course);
        }
    }

    public String[] getCourseInfo(Course course) {
        Objects.requireNonNull(course, "course is null");
        return new String[]{
                "Course code: " + course.getCourseCode(),
                "Course title: " + course.getCourseTitle(),
                "Instructor: " + course.getInstructorName(),
                "Students: " + course.getStudentsInCourse().stream()
                        .map(student -> student.getName() + " (" + student.getId() + ")")
                        .collect(Collectors.joining(", ")),
                "Credit hours: " + course.getCreditHours(),
                "Assessments: " + course.getAllAssessments().stream()
                        .map(a -> a.getTitle() + " (weight: " + a.getWeight() + ", deadline: " + a.getDeadline() + ")")
                        .collect(Collectors.joining(", "))
        };
    }

    // the caller passes the list (CourseUseCase has it); the admin only formats it
    public List<String[]> getAllCoursesInfo(List<Course> courses) {
        Objects.requireNonNull(courses, "courses is null");
        List<String[]> info = new ArrayList<>();
        for (Course course : courses) {
            info.add(getCourseInfo(course));
        }
        return info;
    }

    // unlinks the course from its instructor
    public void deleteCourse(Course course) {
        Objects.requireNonNull(course, "course is null");
        Instructor instructor = course.getInstructor();
        if (instructor != null) {
            instructor.removeCourse(course);
        }
        course.setInstructor(null);
    }
}