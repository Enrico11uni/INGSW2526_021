package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXComboBox;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import it.unina.bugboard.model.Ruolo;
import it.unina.bugboard.model.Utente;
import it.unina.bugboard.service.UtenteService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.AnimationUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;

public class CreateUsersController {

    // --- COSTANTI E CONFIGURAZIONE ---
    private static final String EMAIL_REGEX = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
    // Regex identica a quella usata nel Backend e in ChangePasswordController
    private static final String PASS_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).{8,}$";

    private final UtenteService utenteService = new UtenteService();

    @FXML private StackPane rootPane;
    @FXML private MFXTextField nomeField;
    @FXML private MFXTextField cognomeField;
    @FXML private MFXTextField emailField;
    @FXML private MFXPasswordField passwordField;
    @FXML private MFXComboBox<Ruolo> ruoloCombo;
    @FXML private MFXButton creaButton;

    @FXML
    public void initialize() {
        initUI();
        setupListeners();
        setupEnterKeyNavigation();
        Platform.runLater(() -> AnimationUtil.playEntranceAnimation(rootPane));
    }

    private void initUI() {
        ruoloCombo.setItems(FXCollections.observableArrayList(Ruolo.values()));
    }

    private void setupListeners() {
        creaButton.setOnAction(e -> handleRegistration());

        ruoloCombo.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
                if (!ruoloCombo.isShowing()) {
                    ruoloCombo.show();
                }
            }
        });
    }

    // --- NAVIGAZIONE TASTIERA (UX) ---
    private void setupEnterKeyNavigation() {
        chainFocus(nomeField, cognomeField);
        chainFocus(cognomeField, emailField);
        chainFocus(emailField, passwordField);

        passwordField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                ruoloCombo.requestFocus();
                ruoloCombo.show();
            }
        });

        ruoloCombo.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) creaButton.fire();
        });
    }

    // Helper generico per passare il focus
    private void chainFocus(Node current, Node next) {
        current.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) next.requestFocus();
        });
    }

    // --- LOGICA DI BUSINESS ---
    private void handleRegistration() {
        if (!validateForm()) return;

        Utente nuovoUtente = buildUtenteFromFields();
        executeCreationTask(nuovoUtente);
    }

    private void executeCreationTask(Utente utente) {
        setProcessingState(true);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                utenteService.creaUtente(utente);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            setProcessingState(false);
            AlertUtil.showInfo("Successo", "Utente " + utente.getNome() + " creato con successo.");
            clearForm();
        });

        task.setOnFailed(e -> {
            setProcessingState(false);
            AlertUtil.handleException(task.getException());
        });

        new Thread(task).start();
    }

    // --- VALIDAZIONE ---
    private boolean validateForm() {
        if (areFieldsEmpty()) {
            AlertUtil.showWarning("Dati Mancanti", "Tutti i campi sono obbligatori.");
            return false;
        }

        if (!emailField.getText().matches(EMAIL_REGEX)) {
            AlertUtil.showWarning("Email Non Valida", "Inserisci un indirizzo email valido (es. nome@bugboard.com).");
            return false;
        }

        if (!passwordField.getText().matches(PASS_REGEX)) {
            AlertUtil.showWarning("Password Debole",
                    "La password deve contenere:\n" +
                            "- Almeno 8 caratteri\n" +
                            "- Una maiuscola e una minuscola\n" +
                            "- Un numero e un carattere speciale (@#$%^&+=!_)");
            return false;
        }

        return true;
    }

    private boolean areFieldsEmpty() {
        return isNullOrEmpty(nomeField.getText()) ||
                isNullOrEmpty(cognomeField.getText()) ||
                isNullOrEmpty(emailField.getText()) ||
                isNullOrEmpty(passwordField.getText()) ||
                ruoloCombo.getValue() == null;
    }

    private boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    // --- UI HELPERS ---
    private Utente buildUtenteFromFields() {
        return new Utente(
                nomeField.getText(),
                cognomeField.getText(),
                emailField.getText(),
                passwordField.getText(),
                ruoloCombo.getValue()
        );
    }

    private void clearForm() {
        nomeField.clear();
        cognomeField.clear();
        emailField.clear();
        passwordField.clear();
        ruoloCombo.clearSelection();
        nomeField.requestFocus();
    }

    private void setProcessingState(boolean isProcessing) {
        creaButton.setDisable(isProcessing);
        creaButton.setText(isProcessing ? "Registrazione..." : "REGISTRA UTENTE");

        nomeField.setDisable(isProcessing);
        cognomeField.setDisable(isProcessing);
        emailField.setDisable(isProcessing);
        passwordField.setDisable(isProcessing);
        ruoloCombo.setDisable(isProcessing);
    }
}