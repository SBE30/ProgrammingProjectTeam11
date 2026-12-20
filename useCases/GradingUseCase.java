package useCases;

import entities.Assessment;
import entities.Course;
import entities.Enrollment;
import entities.Instructor;
import enums.AssessmentType;
import enums.Grade;
import exceptions.InvalidMarkException;

import java.time.LocalDate;

public class GradingUseCase {

    public Assessment createAssessment(Instructor instructor, Course course, String title,
            AssessmentType type, double weight, LocalDate deadline) {
        checkInstructorCourse(instructor, course);
        if (title == null || title.trim().isEmpty() || type == null || deadline == null) {
            throw new IllegalArgumentException("Enter a title, type, and deadline.");
        }
        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException("Weight must be a positive number.");
        }
        for (Assessment assessment : course.getAllAssessments()) {
            if (assessment.getTitle().equalsIgnoreCase(title.trim())) {
                throw new IllegalArgumentException("An assessment with this title already exists.");
            }
        }
        Assessment assessment = new Assessment(title.trim(), weight, deadline, type);
        course.addAssessment(assessment);
        return assessment;
    }

    public void removeAssessment(Instructor instructor, Course course, Assessment assessment) {
        checkInstructorCourse(instructor, course);
        if (assessment == null || !course.getAllAssessments().contains(assessment)) {
            throw new IllegalArgumentException("Select an assessment from this course.");
        }
        course.removeAssessment(assessment);
    }

    private void checkInstructorCourse(Instructor instructor, Course course) {
        if (instructor == null || course == null || course.getInstructor() == null
                || !course.getInstructor().getId().equals(instructor.getId())
                || !instructor.getCoursesTaughtBy().contains(course)) {
            throw new IllegalArgumentException("Select one of your own courses.");
        }
    }

    // Direct course grades are supported for enrollments without assessment scores.
    public void recordGrade(Enrollment enrollment, Grade grade) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null");
        }
        if (grade == null) {
            throw new InvalidMarkException("Grade cannot be null");
        }
        enrollment.setGrade(grade);
    }

    public void recordGrade(Enrollment enrollment, Assessment assessment, Grade grade) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null");
        }
        if (assessment == null || !enrollment.getCourse().getAllAssessments().contains(assessment)) {
            throw new InvalidMarkException("Select an assessment belonging to this course.");
        }
        if (grade == null) {
            throw new InvalidMarkException("Grade cannot be null");
        }
        enrollment.setAssessmentGrade(assessment, grade);
    }
}
