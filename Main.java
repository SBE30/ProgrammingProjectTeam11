import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import entities.Adminstrator;
import entities.Course;
import entities.Instructor;
import entities.Student;
import enums.AcademicTitle;
import system.GradingSystem;
import system.GradingStore;
import ui.AlertHelper;
import ui.LoginView;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        GradingSystem system;
        Path dataPath = GradingStore.defaultPath();
        try {
            if (Files.exists(dataPath)) {
                system = GradingStore.load(dataPath);
            } else {
                system = new GradingSystem();
                loadSampleData(system);
                GradingStore.save(system, dataPath);
            }
        } catch (IOException ex) {
            AlertHelper.showError("Could not load or save grading data.\n" + ex.getMessage());
            Platform.exit();
            return;
        }

        stage.initStyle(StageStyle.DECORATED);
        stage.setTitle("Student Grading System");
        stage.setResizable(true);
        stage.setWidth(900);
        stage.setHeight(600);
        new LoginView(system, stage).show();          // first screen; it passes system on
        KeyCodeCombination fullScreenKey = new KeyCodeCombination(KeyCode.F11);
        stage.setFullScreenExitHint("Press Esc or F11 to exit full screen");
        stage.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (fullScreenKey.match(event)) {
                stage.setFullScreen(!stage.isFullScreen());
                event.consume();
            }
        });
        stage.setMaximized(true);
        stage.show();
    }

    // 1 admin, 3 instructors, 3 courses, and 10 students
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
            system.getCourseUseCase().addCourse(course);
            admin.setInstructor(instructors[c], course);   // links both sides
        }

        String[] names = {"Ahmed Ali", "Nour Samir", "Youssef Adel", "Mariam Tarek", "Omar Fathy",
                          "Hana Mostafa", "Karim Essam", "Laila Hany", "Ziad Magdy", "Salma Reda"};

        for (int i = 0; i < names.length; i++) {
            String email = names[i].toLowerCase().replace(" ", ".") + "@uni.edu";
            Student s = new Student(names[i], email, "01000000" + String.format("%02d", i), "pass", 2029);
            system.getStudentUseCase().addStudent(s);

            // Each student takes two courses.
            for (int k = 0; k < 2; k++) {
                Course course = system.getCourses().get((i + k) % 3);
                s.takeCourse(course);
            }
        }
    }
}
