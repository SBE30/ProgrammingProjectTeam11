package ui;

import javafx.scene.Scene;
import javafx.scene.control.Label;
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
        VBox root = new VBox(10, new Label("Login screen goes here"));
        stage.setScene(new Scene(root, 400, 300));
    }
}