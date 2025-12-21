package it.unina.bugboard;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class BugBoardFrontendApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        loadFonts();

        FXMLLoader fxmlLoader = new FXMLLoader(BugBoardFrontendApplication.class.getResource("/view/LoginView.fxml"));

        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("BugBoard - Login");

        try {
            Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/icons/logo_app_BugBoard.png")));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.out.println("Attenzione: Icona applicazione non trovata.");
        }

        stage.setResizable(false);

        stage.setScene(scene);
        stage.show();
    }

    // Metodo di utilità per caricare i font personalizzati
    private void loadFonts() {
        try {
            Font.loadFont(getClass().getResourceAsStream("/fonts/Poppins-Regular.ttf"), 14);
            Font.loadFont(getClass().getResourceAsStream("/fonts/Poppins-Bold.ttf"), 14);
        } catch (Exception e) {
            System.err.println("ERRORE CRITICO: Non riesco a caricare i font. Controlla la cartella src/main/resources/fonts!");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}