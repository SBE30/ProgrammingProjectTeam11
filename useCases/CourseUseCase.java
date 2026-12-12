package useCases;

import system.GradingSystem;
import entities.Course;
import exceptions.CourseNotFoundException;
import enums.Grade;

public class CourseUseCase extends GradingSystem{
    public void addCourse(Course course){
        super.courses.add(course);
    }

    public void removeCourse(Course course){
        super.courses.remove(course);
    }
    
    public Course getCourse(String courseCode){
        for(Course course : courses){
            if(course.getCourseCode().equals(courseCode)){
                return course;
            }
        }
        return null;
    }

    public String getCourseStats(Course course){
        int Ap ,A ,Am, Bp, B, Bm, Cp, C, Cm, Dp, D, F;
        Ap = A = Am = Bp = B = Bm = Cp = C = Cm = Dp = D = F = 0;
        for (Grade grade : course.getGrades()){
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
                "Total Students: " + course.getGrades().size() + "\n" +
                "Pass Rate: " + (course.getGrades().size() - F) * 100.0 / course.getGrades().size() + "%\n" +
                "Fail Rate: " + F * 100.0 / course.getGrades().size() + "%\n";
    }
}