package entities;

import enums.AssessmentType;
import enums.Grade;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class Course {
    private String courseCode;
    private String courseTitle;
    private Instructor instructor;
    private final ArrayList<Enrollment> enrollments = new ArrayList<Enrollment>();
    private int creditHours;
    private final ArrayList<Assessment> assessments = new ArrayList<Assessment>();

    public Course(String courseCode, String courseTitle, Instructor instructor, int creditHours) {
        setCourseCode(courseCode);
        setCourseTitle(courseTitle);
        setInstructor(instructor);
        setCreditHours(creditHours);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public String getInstructorName() {
        return instructor == null ? "Unassigned" : instructor.getName();
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    public ArrayList<Enrollment> getEnrollments() {
        return enrollments;
    }

    public ArrayList<Student> getStudentsInCourse() {
        ArrayList<Student> result = new ArrayList<Student>();
        for (Enrollment enrollment : enrollments) {
            if (!result.contains(enrollment.getStudent()) && enrollment.isActive()) {
                result.add(enrollment.getStudent());
            }
        }
        return result;
    }

    public Enrollment getEnrollment(UUID studentId) {
        for (int i = enrollments.size() - 1; i >= 0; i--) {
            Enrollment enrollment = enrollments.get(i);
            if (enrollment.getStudent().getId().equals(studentId) && enrollment.isActive()) {
                return enrollment;
            }
        }
        return null;
    }

    public Grade getGrade(UUID studentId) {
        Enrollment enrollment = getEnrollment(studentId);
        return enrollment.getGrade();
    }

    public Map<UUID, Grade> getGradesPerStudent() {
        Map<UUID, Grade> result = new LinkedHashMap<UUID, Grade>();
        for (Enrollment enrollment : enrollments) {
            Grade grade = enrollment.getGrade();
            if (enrollment.isActive()) {
                result.put(enrollment.getStudent().getId(), grade);
            }
        }
        return result;
    }
    
    public ArrayList<Grade> getGrades() {
        ArrayList<Grade> grades = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            Grade grade = enrollment.getGrade();
            if (enrollment.isActive()) {
                grades.add(grade);
            }
        }
        return grades;
    }

    public ArrayList<Assessment> getAllAssessments() {
        return assessments;
    }

    public Assessment getAssessment(String assessmentTitle) {
        for (Assessment assessment : assessments) {
            if (assessment.getTitle().equals(assessmentTitle)) {
                return assessment;
            }
        }
        return null;
    }

    public ArrayList<Assessment> getAssessments(AssessmentType type) {
        ArrayList<Assessment> result = new ArrayList<Assessment>();
        for (Assessment assessment : assessments) {
            if (assessment.getType() == type) {
                result.add(assessment);
            }
        }
        return result;
    }

    public void addAssessment(Assessment assessment) {
        assessments.add(assessment);
    }

    public double getTotalAssessmentWeight() {
        double total = 0.0;
        for (Assessment assessment : assessments) {
            total += assessment.getWeight();
        }
        return total;
    }

    public void removeEnrollment(Enrollment enrollment) {
        enrollments.remove(enrollment);
    }
    // package-private: only Student.takeCourse (same package) should call this
    void addEnrollment(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null");
        }
        if (!this.equals(enrollment.getCourse())) {
            throw new IllegalArgumentException("Enrollment belongs to a different course");
        }
        if (enrollments.contains(enrollment)) {
            throw new IllegalStateException("Enrollment already added to " + courseTitle);
        }
        enrollments.add(enrollment);
    }
}