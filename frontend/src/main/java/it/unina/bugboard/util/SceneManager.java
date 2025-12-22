package it.unina.bugboard.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SceneManager {

    private static final Logger LOGGER = Logger.getLogger(SceneManager.class.getName());
    private static final String APP_ICON_PATH = "/icons/logo_app_BugBoard.png";

    private SceneManager() {}

    public static void switchScene(Stage stage, String fxmlPath, String title, boolean resizable) throws IOException {
        try {
            Parent root = loadFxml(fxmlPath);
            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.setTitle(title);
            stage.setResizable(resizable);
            stage.centerOnScreen();

            ensureAppIcon(stage);

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, () -> "Errore critico nel caricamento della scena: " + fxmlPath);
            throw e;
        }
    }

    private static Parent loadFxml(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxmlPath));
        return loader.load();
    }

    private static void ensureAppIcon(Stage stage) {
        try {
            if (stage.getIcons().isEmpty()) {
                stage.getIcons().add(new Image(Objects.requireNonNull(SceneManager.class.getResourceAsStream(APP_ICON_PATH))));
            }
        } catch (Exception ignored) {
            LOGGER.warning("Impossibile caricare icona app durante il cambio scena.");
        }
    }
}