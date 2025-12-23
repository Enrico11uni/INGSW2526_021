package it.unina.bugboard.controller;

import it.unina.bugboard.service.AuthService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.ContentRouter;
import it.unina.bugboard.util.SceneManager;
import it.unina.bugboard.util.UtenteSession;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainLayoutController {

    private final AuthService authService = new AuthService();

    @FXML
    private StackPane contentArea;
    @FXML
    private MenuButton userMenuButton;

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

        // 2. Impostiamo il nome utente appena la finestra si apre
        setUsername();
    }

    // 3. Metodo helper per cambiare il testo
    private void setUsername() {
        String email = UtenteSession.getInstance().getNameUtente();

        if (email != null && !email.isEmpty()) {
            userMenuButton.setText(email);
        } else {
            userMenuButton.setText("Utente"); // Fallback se qualcosa va storto
        }
    }

    @FXML
    private void onDashboardClick(ActionEvent event) {
        ContentRouter.loadView("/view/DashboardView.fxml");
    }

    @FXML
    private void onViewIssuesClick(ActionEvent event) {
        ContentRouter.loadView("/view/VisualizzazioneAllIssuesView.fxml");
    }

    @FXML
    private void onViewOwnIssuesClick(ActionEvent event) {
        ContentRouter.loadView("/view/VisualizzazioneOwnIssuesView.fxml");
    }

    @FXML
    private void onNewIssueClick(ActionEvent event) {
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
            AlertUtil.showError("Errore Logout", "Impossibile tornare alla schermata di login.");
            ex.printStackTrace();
        }
    }
}