package it.unina.bugboard.util;

import it.unina.bugboard.exception.BugBoardException;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.net.ConnectException;
import java.util.Optional;

public class AlertUtil {

    private AlertUtil() {}

    public static void showInfo(String title, String content) {
        showAlert(Alert.AlertType.INFORMATION, title, content);
    }

    public static void showWarning(String title, String content) {
        showAlert(Alert.AlertType.WARNING, title, content);
    }

    public static void showError(String title, String content) {
        showAlert(Alert.AlertType.ERROR, title, content);
    }

    private static void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static boolean showConfirmation(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static void handleException(Throwable ex) {
        Platform.runLater(() -> {
            if (ex instanceof BugBoardException) {
                showError("Attenzione", ex.getMessage());
            }
            else if (ex instanceof ConnectException) {
                showError("Errore di Connessione", "Impossibile contattare il server. Verifica la tua connessione.");
            }
            else {
                showError("Errore Imprevisto", "Si è verificato un errore tecnico: " + ex.getMessage());
            }
        });
    }
}