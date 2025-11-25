package unina.bugboard.frontend;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class BugBoardFrontendApplication extends Application {

    @Override
    public void start(Stage stage) {
        String javaVersion = System.getProperty("java.version");
        String javafxVersion = System.getProperty("javafx.version");

        // Creiamo una semplice etichetta di testo
        Label l = new Label("Ciao! JavaFX " + javafxVersion + ", running on Java " + javaVersion + ".");
        Scene scene = new Scene(new StackPane(l), 640, 480);

        stage.setScene(scene);
        stage.setTitle("BugBoard 2026 - Client");
        stage.show(); // Questo comando apre la finestra
    }

    public static void main(String[] args) {
        launch(); // Questo comando avvia JavaFX
    }
}