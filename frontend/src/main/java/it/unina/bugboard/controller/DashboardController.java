package it.unina.bugboard.controller;

import it.unina.bugboard.service.AuthService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.SceneManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.control.MenuItem;


import java.io.IOException;

public class DashboardController {

    private final AuthService authService = new AuthService();

    @FXML
    private StackPane rootPane;
    @FXML
    private MenuItem logoutMenuItem;

    @FXML
    public void initialize() {
        logoutMenuItem.setOnAction(event -> onLogoutClicked());

        Platform.runLater(() -> {
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setResizable(true);
            stage.setMinWidth(1100);
            stage.setMinHeight(700);
            stage.centerOnScreen();
        });
    }

    private void onLogoutClicked() {
        authService.logout();

        try {
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setMinWidth(0);
            stage.setMinHeight(0);
            stage.setResizable(false);

            SceneManager.switchScene(stage, "/view/LoginView.fxml", "BugBoard - Login", false);
            stage.sizeToScene();
            stage.centerOnScreen();

        } catch (IOException e) {
            AlertUtil.showError("Errore", "Impossibile tornare al login: " + e.getMessage());
        }
    }
}
