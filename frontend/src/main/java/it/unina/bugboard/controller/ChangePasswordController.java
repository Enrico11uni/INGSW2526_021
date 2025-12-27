package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import it.unina.bugboard.service.UtenteService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.AnimationUtil;
import it.unina.bugboard.util.UtenteSession;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;

public class ChangePasswordController {

    private final UtenteService utenteService = new UtenteService();

    @FXML private StackPane rootPane;
    @FXML private MFXPasswordField vecchiaPassField;
    @FXML private MFXPasswordField nuovaPassField;
    @FXML private MFXPasswordField confermaPassField;
    @FXML private MFXButton saveButton;

    @FXML
    public void initialize() {
        saveButton.setOnAction(e -> initiatePasswordChange());
        setupEnterKeyNavigation();
        Platform.runLater(() -> AnimationUtil.playEntranceAnimation(rootPane));
    }

    private void setupEnterKeyNavigation() {
        vecchiaPassField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) nuovaPassField.requestFocus();
        });
        nuovaPassField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) confermaPassField.requestFocus();
        });
        confermaPassField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) saveButton.fire();
        });
    }

    private void initiatePasswordChange() {
        String oldPass = vecchiaPassField.getText();
        String newPass = nuovaPassField.getText();
        String confirmPass = confermaPassField.getText();

        if (!isInputValid(oldPass, newPass, confirmPass)) {
            return;
        }

        executeChangePasswordTask(oldPass, newPass);
    }

    private boolean isInputValid(String oldPass, String newPass, String confirmPass) {
        if (oldPass.isEmpty() || newPass.isEmpty()) {
            AlertUtil.showWarning("Dati Mancanti", "Compila tutti i campi obbligatori.");
            return false;
        }

        if (!newPass.equals(confirmPass)) {
            AlertUtil.showError("Errore", "La nuova password e la conferma non coincidono.");
            return false;
        }

        if (oldPass.equals(newPass)) {
            AlertUtil.showWarning("Attenzione", "La nuova password deve essere diversa da quella attuale.");
            return false;
        }

        // --- VALIDAZIONE ROBUSTEZZA (Regex identica al Backend) ---
        if (!isValidPassword(newPass)) {
            AlertUtil.showWarning("Password Debole",
                    "La password deve contenere:\n" +
                            "- Almeno 8 caratteri\n" +
                            "- Una maiuscola e una minuscola\n" +
                            "- Un numero e un carattere speciale (@#$%^&+=!_)");
            return false;
        }

        return true;
    }

    private boolean isValidPassword(String password) {
        // Regex: min 8 char, 1 digit, 1 lower, 1 upper, 1 special char
        String regex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).{8,}$";
        return password.matches(regex);
    }

    private void executeChangePasswordTask(String oldPass, String newPass) {
        setProcessing(true);
        Long userId = UtenteSession.getInstance().getIdUtente();

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                utenteService.cambiaPassword(userId, oldPass, newPass);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            setProcessing(false);
            AlertUtil.showInfo("Successo", "Password aggiornata correttamente.");
            clearFields();
        });

        task.setOnFailed(e -> {
            setProcessing(false);
            AlertUtil.handleException(task.getException());
        });

        new Thread(task).start();
    }

    private void clearFields() {
        vecchiaPassField.clear();
        nuovaPassField.clear();
        confermaPassField.clear();
    }

    private void setProcessing(boolean processing) {
        saveButton.setDisable(processing);
        saveButton.setText(processing ? "Attendere..." : "SALVA MODIFICHE");
        vecchiaPassField.setDisable(processing);
        nuovaPassField.setDisable(processing);
        confermaPassField.setDisable(processing);
    }
}