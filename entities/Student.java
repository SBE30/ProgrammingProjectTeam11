package entities;

import java.util.ArrayList;
import java.util.UUID;

import enums.Role;
import enums.Grade;

public class Student extends Person {
    private int gradYear;
    private double GPA;
    private final UUID payCode;
    private ArrayList<Course> courses = new ArrayList<>();
    private int creditHoursEnrolled;
    private ArrayList<Enrollment> enrollments = new ArrayList<>();

    public Student(String name, String email, String phone, String password, int gradYear) {
        super(name, email, phone, Role.STUDENT, password);
        this.gradYear = gradYear;
        this.payCode = UUID.randomUUID();
    }

    @Override
    public Role getRole() { return Role.STUDENT; }

    public int getGradYear() { return gradYear; }
    public UUID getPayCode() { return payCode; }

    // grades of the active, graded enrollments
    public ArrayList<Grade> getGradesAll() {
        ArrayList<Grade> grades = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if (e.isActive() && e.getGrade() != null) {
                grades.add(e.getGrade());
            }
        }
        return grades;
    }

    public Grade getGrade(Course course) {
        Enrollment e = getEnrollmentByCourse(course);
        return e == null ? null : e.getGrade();
    }

    public ArrayList<Course> getCourses() { return courses; }
    public int getRegisteredCH() { return creditHoursEnrolled; }
    public int getAllTakenCH() { return creditHoursEnrolled; }
    public ArrayList<Enrollment> getEnrollments() { return enrollments; }

    // GPA: points x credit hours over the graded, active enrollments
    public double getGPA() {
        double totalPoints = 0.0;
        int totalHours = 0;
        for (Enrollment e : enrollments) {
            Grade g = e.getGrade();
            if (e.isActive() && g != null) {
                int hours = e.getCourse().getHours();
                totalPoints += g.getPoints() * hours;
                totalHours += hours;
            }
        }
        GPA = totalHours == 0 ? 0.0 : totalPoints / totalHours;
        return GPA;
    }

    public void takeCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }

        // safeguard: block a second active enrollment in the same course
        Enrollment current = getEnrollmentByCourse(course);
        if (current != null && current.isActive()) {
            throw new IllegalStateException("Already registered in " + course.getCourseTitle());
        }

        Enrollment enrollment = new Enrollment(this, course);   // created here
        enrollments.add(enrollment);
        courses.add(course);
        creditHoursEnrolled += course.getHours();
        course.addStudentInternal(this);
    }

    public void dropCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }

        Enrollment enrollment = getEnrollmentByCourse(course);
        if (enrollment == null || !enrollment.isActive()) {
            throw new IllegalArgumentException("Not registered in " + course.getCourseTitle());
        }

        enrollment.dropCourse(course);   // throws if the deadline passed

        courses.remove(course);
        creditHoursEnrolled = Math.max(0, creditHoursEnrolled - course.getHours());
        course.removeStudentInternal(this);
    }

    // returns the most recent enrollment for the course, or null
    public Enrollment getEnrollmentByCourse(Course course) {
        for (int i = enrollments.size() - 1; i >= 0; i--) {
            if (enrollments.get(i).getCourse().equals(course)) {
                return enrollments.get(i);
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("%s [%s] | GPA: %.2f | Courses: %d",
                name, id.toString().substring(0, 8), getGPA(), courses.size());
    }
}