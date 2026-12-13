package useCases;

import entities.Assessment;
import entities.Enrollment;
import enums.Grade;
import exceptions.InvalidMarkException;

public class GradingUseCase {

    // sets the enrollment's overall grade
    public void recordGrade(Enrollment enrollment, Grade grade) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null");
        }
        if (grade == null) {
            throw new InvalidMarkException("Grade cannot be null");
        }
        enrollment.setGrade(grade);     // throws if the enrollment is withdrawn
    }

    // same, but first checks that the assessment belongs to the enrollment's course
    public void recordGrade(Enrollment enrollment, Assessment a, Grade grade) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null");
        }
        if (a == null) {
            throw new InvalidMarkException("Assessment cannot be null");
        }
        if (grade == null) {
            throw new InvalidMarkException("Grade cannot be null");
        }
        if (!enrollment.getCourse().getAllAssessments().contains(a)) {
            throw new InvalidMarkException(
                "Assessment '" + a.getTitle() + "' is not part of "
                + enrollment.getCourse().getCourseTitle());
        }
        enrollment.setAssessmentGrade(a, grade);   // stores it and recomputes the overall grade
    }
}