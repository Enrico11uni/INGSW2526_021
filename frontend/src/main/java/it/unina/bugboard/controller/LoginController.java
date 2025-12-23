package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import it.unina.bugboard.service.AuthService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.AnimationUtil;
import it.unina.bugboard.util.SceneManager;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Logger;

public class LoginController {

    private static final Logger LOGGER = Logger.getLogger(LoginController.class.getName());
    private final AuthService authService = new AuthService();

    private static final String MAIN_LAYOUT_FXML = "/view/MainLayout.fxml";
    private static final String HOME_TITLE = "BugBoard - Dashboard";

    @FXML private StackPane rootPane;
    @FXML private MFXTextField emailField;
    @FXML private MFXPasswordField passwordField;
    @FXML private MFXButton loginButton;

    @FXML
    public void initialize() {
        loginButton.setOnAction(event -> onLoginClicked());
        setupEnterKeyHandlers();
        Platform.runLater(() -> AnimationUtil.playEntranceAnimation(rootPane));
    }

    // Metodi helper private
    private void onLoginClicked() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (isInputInvalid(email, password)) {
            AlertUtil.showWarning("Campi mancanti", "Per favore inserisci email e password.");
            return;
        }
        executeLoginTask(email, password);
    }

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
                return authService.login(email, password);
            }
        };
    }

    private void handleLoginSuccess(boolean isAuthenticated, String email) {
        setUiLoadingState(false);
        if (isAuthenticated) {
            LOGGER.info(() -> "Login effettuato: " + email);
            navigateToDashboard();
        } else {
            AlertUtil.showError("Accesso Negato", "Email o password non corretti.");
        }
    }

    private void handleLoginError(Throwable exception) {
        setUiLoadingState(false);
        AlertUtil.handleException(exception);
    }

    private void navigateToDashboard() {
        try {
            Stage currentStage = (Stage) loginButton.getScene().getWindow();
            SceneManager.switchScene(currentStage, MAIN_LAYOUT_FXML, HOME_TITLE, true);
        } catch (IOException e) {
            AlertUtil.showError("Errore Applicazione", "Impossibile caricare la Dashboard.");
            e.printStackTrace(); // Utile per debug console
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