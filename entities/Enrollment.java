package entities;

import enums.Grade;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

public class Enrollment {

    public static final String ACTIVE = "ACTIVE";
    public static final String WITHDRAWN = "WITHDRAWN";
    private static final int WITHDRAW_PERIOD_DAYS = 14;   // bonus: withdraw timeline

    private final UUID enrollmentId;
    private final Student student;
    private Course course;
    private LocalDate date;
    private Grade grade;                    // "grades: Grade" in the UML; null until graded
    private String enrollmentStatus;
    private LocalDate withdrawDeadline;
    private final ArrayList<Assessment> gradedAssessments = new ArrayList<>();
    private final ArrayList<Grade> assessmentGrades = new ArrayList<>();   // same positions as above

    public void setAssessmentGrade(Assessment a, Grade g) {
        if (!isActive()) {
            throw new IllegalStateException("Cannot grade a withdrawn enrollment");
        }
        int i = gradedAssessments.indexOf(a);
        if (i >= 0) {
            assessmentGrades.set(i, g);          // re-grading replaces the old grade
        } else {
            gradedAssessments.add(a);
            assessmentGrades.add(g);
        }
        recalculateGrade();
    }

    public Grade getAssessmentGrade(Assessment a) {
        int i = gradedAssessments.indexOf(a);
        return i >= 0 ? assessmentGrades.get(i) : null;     // null = not graded yet
    }

    // weighted average of grade points over the graded assessments
    private void recalculateGrade() {
        double points = 0.0;
        double weights = 0.0;
        for (int i = 0; i < gradedAssessments.size(); i++) {
            double w = gradedAssessments.get(i).getWeight();
            points += assessmentGrades.get(i).getPoints() * w;
            weights += w;
        }
        grade = weights == 0 ? null : Grade.fromPoints(points / weights);
    }

    Enrollment(Student student, Course course) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        this.enrollmentId = UUID.randomUUID();
        this.student = student;
        enrollStudentInCourse(course);
    }

    // ---------- enrolling and withdrawing ----------

    public void enrollStudentInCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        this.course = course;
        this.date = LocalDate.now();
        this.withdrawDeadline = date.plusDays(WITHDRAW_PERIOD_DAYS);
        this.enrollmentStatus = ACTIVE;
    }

    public void dropCourse(Course course) {
        if (!this.course.equals(course)) {
            throw new IllegalArgumentException("This enrollment is not for that course");
        }
        if (WITHDRAWN.equals(enrollmentStatus)) {
            throw new IllegalStateException("Already withdrawn from this course");
        }
        if (LocalDate.now().isAfter(withdrawDeadline)) {
            throw new IllegalStateException("Withdraw deadline passed: " + withdrawDeadline);
        }
        enrollmentStatus = WITHDRAWN;
    }

    // ---------- grade ----------

    // called by the grading use case
    public void setGrade(Grade grade) {
        if (WITHDRAWN.equals(enrollmentStatus)) {
            throw new IllegalStateException("Cannot grade a withdrawn enrollment");
        }
        this.grade = grade;
    }

    public Grade getGrade() {
        return grade;
    }

    // ---------- getters and setters ----------

    public UUID getEnrollmentID() { return enrollmentId; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getEnrollmentStatus() { return enrollmentStatus; }
    public void setEnrollmentStatus(String status) { this.enrollmentStatus = status; }
    public LocalDate getWithdrawDeadline() { return withdrawDeadline; }
    public Enrollment getEnrollInfo() { return this; }
    public boolean isActive() {
    return ACTIVE.equals(enrollmentStatus);   // or: enrollmentStatus == EnrollmentStatus.ACTIVE
}

    @Override
    public String toString() {
        return student.getName() + " in " + course.getCourseTitle()
             + " [" + enrollmentStatus + ", grade " + grade + "]";
    }
}