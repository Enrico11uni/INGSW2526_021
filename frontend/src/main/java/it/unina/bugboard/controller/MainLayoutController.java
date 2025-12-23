package it.unina.bugboard.controller;

import it.unina.bugboard.service.AuthService;
import it.unina.bugboard.util.ContentRouter;
import it.unina.bugboard.util.SceneManager;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainLayoutController {

    private static final Logger LOGGER = Logger.getLogger(MainLayoutController.class.getName());
    private final AuthService authService = new AuthService();

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize() {
        ContentRouter.setContentArea(contentArea);
        ContentRouter.loadView("/view/DashboardView.fxml");

        Platform.runLater(() -> {
            if (contentArea.getScene() != null) {
                Stage stage = (Stage) contentArea.getScene().getWindow();
                stage.setResizable(true);
                stage.setMinWidth(1200);
                stage.setMinHeight(700);
                stage.centerOnScreen();
            }
        });
    }

    @FXML
    private void onDashboardClick(ActionEvent event) {
        ContentRouter.loadView("/view/DashboardView.fxml");
    }

    @FXML
    private void onViewIssuesClick(ActionEvent event) { // Corretto per matchare l'FXML
        // Assicurati che questo file esista o cambialo con uno esistente
        ContentRouter.loadView("/view/VisualizzazioneAllIssuesView.fxml");
    }

    @FXML
    private void onViewOwnIssuesClick(ActionEvent event) {
        // Carica la vista delle issue personali
        // Assicurati che il file si chiami esattamente così nella cartella view
        ContentRouter.loadView("/view/VisualizzazioneOwnIssuesView.fxml");
    }

    @FXML
    private void onNewIssueClick(ActionEvent event) { // Corretto per matchare l'FXML
        ContentRouter.loadView("/view/InserimentoIssueView.fxml");
    }

    @FXML
    private void onLogoutClick(ActionEvent event) {
        authService.logout();
        try {
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setMinWidth(0);
            stage.setMinHeight(0);
            stage.setResizable(false);
            SceneManager.switchScene(stage, "/view/LoginView.fxml", "BugBoard - Login", false);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Errore logout", ex);
        }
    }
}