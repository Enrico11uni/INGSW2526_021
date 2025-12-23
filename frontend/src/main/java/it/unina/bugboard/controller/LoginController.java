package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import it.unina.bugboard.exception.BugBoardException;
import it.unina.bugboard.service.AuthService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.SceneManager;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.ConnectException;
import java.util.logging.Logger;

public class LoginController {

    private static final Logger LOGGER = Logger.getLogger(LoginController.class.getName());
    private final AuthService authService = new AuthService();

    //private static final String DASHBOARD_VIEW = "/view/DashboardView.fxml";
    private static final String DASHBOARD_TITLE = "BugBoard - Dashboard";

    @FXML private MFXTextField emailField;
    @FXML private MFXPasswordField passwordField;
    @FXML private MFXButton loginButton;

    @FXML
    public void initialize() {
        loginButton.setOnAction(event -> onLoginClicked());
        setupEnterKeyHandlers();
    }

    private void onLoginClicked() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (isInputInvalid(email, password)) {
            AlertUtil.showWarning("Campi mancanti", "Per favore inserisci email e password.");
            return;
        }

        executeLoginTask(email, password);
    }

    // Metodi helper privati
    private void executeLoginTask(String email, String password) {
        setUiLoadingState(true);

        Task<Boolean> loginTask = createWorkerTask(email, password);

        loginTask.setOnSucceeded(e -> handleLoginSuccess(loginTask.getValue(), email));
        loginTask.setOnFailed(e -> handleLoginError(loginTask.getException()));

        new Thread(loginTask).start();
    }

    private Task<Boolean> createWorkerTask(String email, String password) {
        return new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                // Chiamata bloccante al servizio di backend
                return authService.login(email, password);
            }
        };
    }

    private void handleLoginSuccess(boolean isAuthenticated, String email) {
        setUiLoadingState(false);

        if (isAuthenticated) {
            LOGGER.info(() -> "Login effettuato con successo per: " + email);
            navigateToDashboard();
        } else {
            AlertUtil.showError("Accesso Negato", "Email o password non corretti.");
        }
    }

    private void handleLoginError(Throwable exception) {
        setUiLoadingState(false);

        if (exception instanceof BugBoardException) {
            AlertUtil.showError("Errore", exception.getMessage());
        }
        else if (exception instanceof ConnectException) {
            AlertUtil.showError("Errore di Connessione", "Impossibile contattare il server.");
        }
        else {
            AlertUtil.showError("Errore Imprevisto", "Si è verificato un errore tecnico.");
        }
    }

    private void navigateToDashboard() {
        try {
            Stage currentStage = (Stage) loginButton.getScene().getWindow();
            SceneManager.switchScene(currentStage, "/view/MainLayout.fxml", DASHBOARD_TITLE, true);

        } catch (IOException e) {
            AlertUtil.showError("Errore Applicazione", "Impossibile caricare la Dashboard. Controlla l'installazione.");
        }
    }

    private void setupEnterKeyHandlers() {
        emailField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) passwordField.requestFocus();
        });

        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) loginButton.fire();
        });
    }

    private boolean isInputInvalid(String email, String password) {
        return email == null || email.isEmpty() || password == null || password.isEmpty();
    }

    private void setUiLoadingState(boolean isLoading) {
        loginButton.setDisable(isLoading);
        loginButton.setText(isLoading ? "Verifica..." : "Log in");
    }
}