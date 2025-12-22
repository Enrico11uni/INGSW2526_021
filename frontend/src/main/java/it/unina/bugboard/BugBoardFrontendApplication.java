package it.unina.bugboard;

import it.unina.bugboard.util.SceneManager;
import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BugBoardFrontendApplication extends Application {

    private static final Logger LOGGER = Logger.getLogger(BugBoardFrontendApplication.class.getName());

    private static final String VIEW_LOGIN = "/view/LoginView.fxml";
    private static final String FONT_REGULAR = "/fonts/Poppins-Regular.ttf";
    private static final String FONT_BOLD = "/fonts/Poppins-Bold.ttf";

    private static final String APP_TITLE = "BugBoard - Login";

    @Override
    public void start(Stage stage) {
        try {
            loadFonts();
            SceneManager.switchScene(stage, VIEW_LOGIN, APP_TITLE, false);
            stage.show();

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Errore critico: Impossibile caricare la vista di Login.", e);
            System.exit(1);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Errore imprevisto all'avvio dell'applicazione.", e);
            System.exit(1);
        }
    }

    private void loadFonts() {
        loadSingleFont(FONT_REGULAR);
        loadSingleFont(FONT_BOLD);
    }

    private void loadSingleFont(String path) {
        try (InputStream fontStream = getClass().getResourceAsStream(path)) {
            if (fontStream != null) {
                Font.loadFont(fontStream, 14);
            } else {
                LOGGER.warning(() -> "Font non trovato nel percorso: " + path);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, e, () -> "Errore I/O durante il caricamento del font: " + path);
        }
    }

    public static void main(String[] args) {
        launch();
    }
}