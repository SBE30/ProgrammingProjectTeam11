package useCases;

import entities.Course;
import enums.Grade;
import exceptions.CourseNotFoundException;
import java.util.ArrayList;
import java.util.EnumMap;

public class CourseUseCase {
    private final ArrayList<Course> courses;   // the same list object GradingSystem owns

    public CourseUseCase(ArrayList<Course> courses) {
        this.courses = courses;
    }

    public void addCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (getCourse(course.getCourseCode()) != null) {
            throw new IllegalArgumentException("Course already exists: " + course.getCourseCode());
        }
        courses.add(course);
    }

    // editCourse(course) - replaces the stored course that has the same code
    public void editCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCourseCode().equals(course.getCourseCode())) {
                courses.set(i, course);
                return;
            }
        }
        throw new CourseNotFoundException("Course not found: " + course.getCourseCode());
    }

    public void removeCourse(Course course) {
        if (!courses.remove(course)) {
            throw new CourseNotFoundException("Course not found: " + course.getCourseCode());
        }
    }

    public Course getCourse(String courseCode) {
        for (Course course : courses) {
            if (course.getCourseCode().equals(courseCode)) {
                return course;
            }
        }
        return null;
    }

    // UML: getCourseStatistics(courseCode: String): String
    public String getCourseStatistics(String courseCode) {
        Course course = getCourse(courseCode);
        if (course == null) {
            throw new CourseNotFoundException("Course not found: " + courseCode);
        }
        return getCourseStats(course);
    }

    public String getCourseStats(Course course) {
        int Ap, A, Am, Bp, B, Bm, Cp, C, Cm, Dp, D, F;
        Ap = A = Am = Bp = B = Bm = Cp = C = Cm = Dp = D = F = 0;
        int graded = 0;
        for (Grade grade : course.getGrades()) {
            if (grade == null) continue;            // not graded yet: don't count it as F
            graded++;
            if (grade == Grade.AP) Ap++;
            else if (grade == Grade.A) A++;
            else if (grade == Grade.AM) Am++;
            else if (grade == Grade.BP) Bp++;
            else if (grade == Grade.B) B++;
            else if (grade == Grade.BM) Bm++;
            else if (grade == Grade.CP) Cp++;
            else if (grade == Grade.C) C++;
            else if (grade == Grade.CM) Cm++;
            else if (grade == Grade.DP) Dp++;
            else if (grade == Grade.D) D++;
            else F++;
        }

        if (graded == 0) {
            return "Course Statistics for " + course.getCourseTitle() + ":\nNo graded students yet.\n";
        }

        return "Course Statistics for " + course.getCourseTitle() + ":\n" +
                "A+: " + Ap + "\n" +
                "A: " + A + "\n" +
                "A-: " + Am + "\n" +
                "B+: " + Bp + "\n" +
                "B: " + B + "\n" +
                "B-: " + Bm + "\n" +
                "C+: " + Cp + "\n" +
                "C: " + C + "\n" +
                "C-: " + Cm + "\n" +
                "D+: " + Dp + "\n" +
                "D: " + D + "\n" +
                "F: " + F + "\n" +
                "Total Students: " + graded + "\n" +
                "Pass Rate: " + (graded - F) * 100.0 / graded + "%\n" +
                "Fail Rate: " + F * 100.0 / graded + "%\n";
    }
    public String getGradeHistogram(Course course) {
        EnumMap<Grade, Integer> counts = new EnumMap<>(Grade.class);
        for (Grade grade : Grade.values()) {
            counts.put(grade, 0);
        }
        for (Grade grade : course.getGrades()) {
            if (grade != null) {
                counts.merge(grade, 1, Integer::sum);
            }
        }
        StringBuilder result = new StringBuilder("Grade distribution\n");
        for (Grade grade : Grade.values()) {
            int count = counts.get(grade);
            result.append(grade).append(" | ").append("#".repeat(count))
                    .append(" (").append(count).append(")\n");
        }
        return result.toString();
    }
}