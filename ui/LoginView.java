package ui;

import entities.Adminstrator;
import entities.Instructor;
import entities.Person;
import entities.Student;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import system.GradingSystem;

public class LoginView {
    private final GradingSystem system;
    private final Stage stage;

    public LoginView(GradingSystem system, Stage stage) {
        this.system = system;
        this.stage = stage;
    }

    public void show() {
        Label title = new Label("Student Grading System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setMaxWidth(280);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(280);

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);          // pressing Enter also logs in

        loginButton.setOnAction(e ->
                handleLogin(emailField.getText().trim(), passwordField.getText()));

        VBox root = new VBox(12, title, emailField, passwordField, loginButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        stage.setScene(new Scene(root, 900, 600));
    }

    private void handleLogin(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {            // input format check only
            AlertHelper.showError("Please enter your email and password.");
            return;
        }

        try {
            Person person = system.login(email, password);      // rule check lives in GradingSystem

            switch (person.getRole()) {
                case STUDENT -> new StudentView(system, stage, (Student) person).show();
                case INSTRUCTOR -> new InstructorView(system, stage, (Instructor) person).show();
                case ADMINISTRATOR -> new AdminView(system, stage, (Adminstrator) person).show();
            }
        } catch (IllegalArgumentException e) {                  // wrong email or password
            AlertHelper.showError(e.getMessage());
        }
    }
}