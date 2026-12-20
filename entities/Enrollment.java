package entities;

import enums.Grade;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class Enrollment {

    public static final String ACTIVE = "ACTIVE";
    public static final String WITHDRAWN = "WITHDRAWN";
    private static final int WITHDRAW_PERIOD_DAYS = 14;   

    private UUID enrollmentId;
    private final Student student;
    private Course course;
    private LocalDate date;
    private Grade grade;                    // null until graded
    private String enrollmentStatus;
    private LocalDate withdrawDeadline;
    private final Map<Assessment, Grade> assessmentGrades = new LinkedHashMap<>();

    public void setAssessmentGrade(Assessment assessment, Grade grade) {
        if (!isActive()) {
            throw new IllegalStateException("Cannot grade a withdrawn enrollment");
        }
        if (assessment == null || grade == null || !course.getAllAssessments().contains(assessment)) {
            throw new IllegalArgumentException("Assessment and grade must belong to this course.");
        }
        assessmentGrades.put(assessment, grade);
        recalculateGrade();
    }

    void removeAssessmentGrade(Assessment assessment) {
        if (assessmentGrades.remove(assessment) != null) {
            recalculateGrade();
        }
    }

    public Grade getAssessmentGrade(Assessment assessment) {
        return assessmentGrades.get(assessment);
    }

    // Calculate the overall grade from the graded assessments.
    private void recalculateGrade() {
        double points = 0;
        double weights = 0;
        Grade commonGrade = null;
        boolean sameGrade = true;
        for (Map.Entry<Assessment, Grade> entry : assessmentGrades.entrySet()) {
            if (commonGrade == null) {
                commonGrade = entry.getValue();
            } else if (commonGrade != entry.getValue()) {
                sameGrade = false;
            }
            double weight = entry.getKey().getWeight();
            points += entry.getValue().getPoints() * weight;
            weights += weight;
        }
        if (weights <= 0 || !Double.isFinite(weights) || !Double.isFinite(points)) {
            grade = null;
        } else {
            grade = sameGrade ? commonGrade : Grade.fromPoints(points / weights);
        }
    }

    Enrollment(Student student, Course course) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        this.enrollmentId = UUID.randomUUID();
        this.student = student;
        enrollStudentInCourse(course);
    }

    Enrollment(Student student, Course course, UUID id, LocalDate date, LocalDate deadline, String status) {
        this(student, course);
        this.enrollmentId = Objects.requireNonNull(id);
        this.date = Objects.requireNonNull(date);
        this.withdrawDeadline = Objects.requireNonNull(deadline);
        this.enrollmentStatus = status;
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
        if (!assessmentGrades.isEmpty()) {
            throw new IllegalStateException("Final grade is calculated from assessment grades.");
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
    public LocalDate getDate() { return date; }
    public String getEnrollmentStatus() { return enrollmentStatus; }
    public void setEnrollmentStatus(String status) { this.enrollmentStatus = status; }
    public LocalDate getWithdrawDeadline() { return withdrawDeadline; }
    public boolean isActive() {
        return ACTIVE.equals(enrollmentStatus);
    }

    @Override
    public String toString() {
        return student.getName() + " in " + course.getCourseTitle()
             + " [" + enrollmentStatus + ", grade " + grade + "]";
    }
}