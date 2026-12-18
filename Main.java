import java.time.LocalDate;

import javafx.application.Application;
import javafx.stage.Stage;

import entities.Adminstrator;
import entities.Assessment;
import entities.Course;
import entities.Enrollment;
import entities.Instructor;
import entities.Student;
import enums.AcademicTitle;
import enums.AssessmentType;
import enums.Grade;
import system.GradingSystem;
import ui.LoginView;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        GradingSystem system = new GradingSystem();   // the one shared instance
        loadSampleData(system);

        stage.setTitle("Student Grading System");
        stage.setWidth(900);
        stage.setHeight(600);
        new LoginView(system, stage).show();          // first screen; it passes system on
        stage.show();
    }

    // 1 admin, 3 instructors, 3 courses (exam + assignment + project each), 10 students
    private static void loadSampleData(GradingSystem system) {
        Adminstrator admin = new Adminstrator("Admin", "admin@uni.edu", "0100000000", "admin123");
        system.addAdministrator(admin);

        Instructor[] instructors = {
            new Instructor("Dr. Mona Hassan", "mona@uni.edu", "0101111111", "pass1", AcademicTitle.PROFESSOR, "SBME"),
            new Instructor("Dr. Omar Khaled", "omar@uni.edu", "0102222222", "pass2", AcademicTitle.LECTURER, "SBME"),
            new Instructor("Sara Nabil", "sara@uni.edu", "0103333333", "pass3", AcademicTitle.TEACHING_ASSISTANT, "SBME")
        };
        for (Instructor i : instructors) {
            system.getInstructorUseCase().addInstructor(i);
        }

        String[] codes = {"SBEG107", "SBEG105", "SBEG103"};
        String[] titles = {"Object-Oriented Programming", "Anatomy-based Imaging", "Medical Imaging Basics"};
        for (int c = 0; c < 3; c++) {
            Course course = new Course(codes[c], titles[c], null, 3);
            course.addAssessment(new Assessment("Midterm Exam", 40, LocalDate.now().plusDays(30), AssessmentType.EXAM));
            course.addAssessment(new Assessment("Assignment 1", 20, LocalDate.now().plusDays(14), AssessmentType.ASSIGNMENT));
            course.addAssessment(new Assessment("Final Project", 40, LocalDate.now().plusDays(60), AssessmentType.PROJECT));
            system.getCourseUseCase().addCourse(course);
            admin.setInstructor(instructors[c], course);   // links both sides
        }

        String[] names = {"Ahmed Ali", "Nour Samir", "Youssef Adel", "Mariam Tarek", "Omar Fathy",
                          "Hana Mostafa", "Karim Essam", "Laila Hany", "Ziad Magdy", "Salma Reda"};
        Grade[] sampleGrades = {Grade.A, Grade.B, Grade.BM, Grade.CP, Grade.AM, Grade.F};

        for (int i = 0; i < names.length; i++) {
            String email = names[i].toLowerCase().replace(" ", ".") + "@uni.edu";
            Student s = new Student(names[i], email, "01000000" + String.format("%02d", i), "pass", 2029);
            system.getStudentUseCase().addStudent(s);

            // each student takes two courses; the first six get a grade on the first assessment
            for (int k = 0; k < 2; k++) {
                Course course = system.getCourses().get((i + k) % 3);
                s.takeCourse(course);
                if (i < 6) {
                    Enrollment e = s.getEnrollmentByCourse(course);
                    system.getGradingUseCase().recordGrade(
                            e, course.getAllAssessments().get(0), sampleGrades[i % sampleGrades.length]);
                }
            }
        }
    }
}