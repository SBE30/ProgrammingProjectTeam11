package entities;
import enums.AcademicTitle;
import enums.Grade;
import enums.Role;
import exceptions.StudentNotFoundException;
import java.util.ArrayList;
import java.util.UUID;

public class Instructor extends Person {

    private AcademicTitle title;
    private String dept;
    private ArrayList<Course> courses;


    public Instructor(String name, String email, String phone, String password,
                      AcademicTitle title, String dept) {
        
        super(name, email, phone, Role.INSTRUCTOR, password);

        this.title = title;
        this.dept = dept;
        this.courses = new ArrayList<>();
    }

    public AcademicTitle getTitle() {
        return title;
    }

    public void setTitle(AcademicTitle title) {
        this.title = title;
    }

    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    public ArrayList<Course> addCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }
        if (!courses.contains(course)) {     
            courses.add(course);
        }
        return new ArrayList<>(courses);
    }

    public void removeCourse(Course course) {
        courses.remove(course);
    }

    public ArrayList<Course> getCoursesTaughtBy() {
        return new ArrayList<>(courses);
    }

    public ArrayList<Student> getStudentsByCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }
        return new ArrayList<>(course.getStudentsInCourse());
    }

    public Grade getGrade(UUID studentId, Course course) throws StudentNotFoundException {
        for (Student student : getStudentsByCourse(course)) {
            if (student.getId().equals(studentId)) {
                return student.getGrade(course);
            }
        }
        throw new StudentNotFoundException(
                "No student with ID " + studentId + " is registered in course "
                        + course.getCourseCode() + ".");
    }

    @Override
    public String toString() {
        return getName() + " (" + title + ", " + dept + ")";
    }
}
