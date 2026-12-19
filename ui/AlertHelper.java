
package ui;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;


public class AlertHelper {

    private static final String DEFAULT_ERROR_MESSAGE = "Something went wrong.";
    private static final String DEFAULT_INFO_MESSAGE = "No details available.";
    private static final String DEFAULT_CONFIRM_MESSAGE = "Are you sure?";

    private AlertHelper() {
    }

    public static void showError(String message) {
        String text = orDefault(message, DEFAULT_ERROR_MESSAGE);
        buildAlert(AlertType.ERROR, "Error", text).showAndWait();
    }

    public static void showInfo(String message) {
        String text = orDefault(message, DEFAULT_INFO_MESSAGE);
        buildAlert(AlertType.INFORMATION, "Information", text).showAndWait();
    }

    public static boolean confirm(String message) {
        String text = orDefault(message, DEFAULT_CONFIRM_MESSAGE);

        Optional<ButtonType> result =
                buildAlert(AlertType.CONFIRMATION, "Please confirm", text).showAndWait();

        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static String orDefault(String message, String fallback) {
        if (message == null || message.trim().isEmpty()) {
            return fallback;
        }
        return message;
    }

    private static Alert buildAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert;
    }
}

