package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXComboBox;
import io.github.palexdev.materialfx.controls.MFXTextField;
import it.unina.bugboard.model.Issue;
import it.unina.bugboard.model.Priorita;
import it.unina.bugboard.model.Tipologia;
import it.unina.bugboard.service.IssueService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.AnimationUtil;
import it.unina.bugboard.util.ContentRouter;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class InserimentoIssueController {

    private final IssueService issueService = new IssueService();

    @FXML private StackPane rootPane;
    @FXML private MFXTextField titoloField;
    @FXML private TextArea descrizioneArea;
    @FXML private MFXComboBox<Tipologia> tipologiaCombo;
    @FXML private MFXComboBox<Priorita> prioritaCombo;
    @FXML private MFXButton uploadButton;
    @FXML private Label nomeFileLabel;

    // --- NUOVI CAMPI PER GESTIONE IMMAGINE ---
    @FXML private StackPane imagePreviewContainer; // Contenitore che ha Img + Bottone X
    @FXML private ImageView anteprimaImmagine;
    @FXML private MFXButton removeImageButton;     // Il bottone "X"
    @FXML private MFXButton creaButton;

    private byte[] immagineBytes = null;

    @FXML
    public void initialize() {
        loadComboData();
        setupListeners();
        setupEnterKeyNavigation();

        // Inizialmente nascondiamo il contenitore dell'immagine
        imagePreviewContainer.setVisible(false);

        Platform.runLater(() -> AnimationUtil.playEntranceAnimation(rootPane));
    }

    private void loadComboData() {
        tipologiaCombo.setItems(FXCollections.observableArrayList(Tipologia.values()));
        prioritaCombo.setItems(FXCollections.observableArrayList(Priorita.values()));
    }

    private void setupListeners() {
        uploadButton.setOnAction(e -> handleImageUpload());
        creaButton.setOnAction(e -> handleIssueCreation());
        removeImageButton.setOnAction(e -> handleRemoveImage());

        makeComboOpenOnClick(tipologiaCombo);
        makeComboOpenOnClick(prioritaCombo);
    }

    private void handleImageUpload() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleziona Immagine");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Immagini", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        Stage stage = (Stage) uploadButton.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file == null) return;

        try {
            this.immagineBytes = Files.readAllBytes(file.toPath());
            nomeFileLabel.setText(file.getName());

            // Impostiamo l'immagine
            anteprimaImmagine.setImage(new Image(new ByteArrayInputStream(this.immagineBytes)));

            // Rendiamo visibile il contenitore (Img + X)
            imagePreviewContainer.setVisible(true);

        } catch (IOException ex) {
            AlertUtil.showError("Errore File", "Impossibile leggere il file selezionato.");
            ex.printStackTrace();
        }
    }

    private void handleRemoveImage() {
        this.immagineBytes = null;          // Cancella i dati
        anteprimaImmagine.setImage(null);   // Pulisce la view
        nomeFileLabel.setText("");          // Pulisce il nome file
        imagePreviewContainer.setVisible(false); // Nasconde tutto il blocco
    }

    private void setupEnterKeyNavigation() {
        titoloField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) descrizioneArea.requestFocus();
        });

        tipologiaCombo.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                prioritaCombo.requestFocus();
                prioritaCombo.show();
            }
        });

        prioritaCombo.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) creaButton.requestFocus();
        });

        creaButton.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) creaButton.fire();
        });
    }

    private void handleIssueCreation() {
        if (!isInputValid()) return;
        setProcessingState(true);
        Issue issue = buildIssueFromForm();
        startIssueCreationTask(issue);
    }

    private Issue buildIssueFromForm() {
        Issue issue = new Issue();
        issue.setTitolo(titoloField.getText());
        issue.setDescrizione(descrizioneArea.getText());
        issue.setTipo(tipologiaCombo.getValue());
        issue.setPriorita(prioritaCombo.getValue());
        issue.setImmagine(immagineBytes);
        return issue;
    }

    private void startIssueCreationTask(Issue issue) {
        Task<Issue> task = new Task<>() {
            @Override protected Issue call() throws Exception { return issueService.createIssue(issue); }
        };
        task.setOnSucceeded(e -> onCreationSuccess());
        task.setOnFailed(e -> onCreationFailure(task.getException()));
        new Thread(task).start();
    }

    private void onCreationSuccess() {
        AlertUtil.showInfo("Successo", "Issue creata correttamente!");
        ContentRouter.loadView("/view/VisualizzazioneAllIssuesView.fxml");
    }

    private void onCreationFailure(Throwable ex) {
        setProcessingState(false);
        AlertUtil.handleException(ex);
    }

    private boolean isInputValid() {
        if (isNullOrEmpty(titoloField.getText()) || isNullOrEmpty(descrizioneArea.getText()) ||
                tipologiaCombo.getValue() == null || prioritaCombo.getValue() == null) {
            AlertUtil.showWarning("Dati Mancanti", "Compila tutti i campi obbligatori.");
            return false;
        }
        return true;
    }

    private boolean isNullOrEmpty(String text) { return text == null || text.trim().isEmpty(); }

    private void setProcessingState(boolean isProcessing) {
        creaButton.setDisable(isProcessing);
        creaButton.setText(isProcessing ? "Salvataggio..." : "CREA ISSUE");
    }

    private void makeComboOpenOnClick(MFXComboBox<?> combo) {
        // Il filtro cattura l'evento PRIMA che lo prenda la casella di testo interna.
        combo.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
                if (!combo.isShowing()) {
                    combo.show();
                }
            }
        });
    }

}