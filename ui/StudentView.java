package ui;

import entities.Student;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import system.GradingSystem;

public class StudentView {
    private final GradingSystem system;
    private final Stage stage;
    private final Student student;

    public StudentView(GradingSystem system, Stage stage, Student student) {
        this.system = system;
        this.stage = stage;
        this.student = student;
    }

    public void show() {
        StackPane root = new StackPane(new Label("Student Dashboard: " + student.getName()));
        root.setPadding(new Insets(30));
        stage.setScene(new Scene(root));
    }
}
