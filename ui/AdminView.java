package ui;

import entities.Adminstrator;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import system.GradingSystem;

public class AdminView {
    private final GradingSystem system;
    private final Stage stage;
    private final Adminstrator administrator;

    public AdminView(GradingSystem system, Stage stage, Adminstrator administrator) {
        this.system = system;
        this.stage = stage;
        this.administrator = administrator;
    }

    public void show() {
        StackPane root = new StackPane(new Label("Administrator Dashboard: " + administrator.getName()));
        root.setPadding(new Insets(30));
        stage.setScene(new Scene(root));
    }
}
