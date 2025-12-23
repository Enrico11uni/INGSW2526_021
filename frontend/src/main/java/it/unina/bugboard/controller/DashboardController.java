package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXButton;
import it.unina.bugboard.util.ContentRouter;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DashboardController {

    @FXML
    private StackPane rootPane;

    // Card Grande Totale
    @FXML private Label totalIssuesLabel;
    @FXML private MFXButton reportIssueButton;

    // Card Piccole (Griglia)
    @FXML private Label todoIssuesLabel;
    @FXML private Label doneIssuesLabel;
    @FXML private Label bugIssuesLabel;
    @FXML private Label documentationIssuesLabel;
    @FXML private Label questionIssuesLabel;
    @FXML private Label featureIssuesLabel;

    @FXML
    public void initialize() {
        // Qui inizializzi solo i dati della dashboard.
        // Non gestire più Logout o dimensioni finestra qui.

        loadDashboardData();

        // Setup eventuale bottone "Segnala Rapida" presente nella Dashboard
        if (reportIssueButton != null) {
            reportIssueButton.setOnAction(event -> {
                ContentRouter.loadView("/view/InserimentoIssueView.fxml");
            });        }
    }

    private void loadDashboardData() {
        // TODO: In futuro chiamerai il Service per avere i numeri veri
        // Per ora mettiamo dei placeholder per vedere che funziona

        setLabelText(totalIssuesLabel, "0");
        setLabelText(todoIssuesLabel, "0");
        setLabelText(doneIssuesLabel, "0");
        setLabelText(bugIssuesLabel, "0");
        setLabelText(documentationIssuesLabel, "0");
        setLabelText(questionIssuesLabel, "0");
        setLabelText(featureIssuesLabel, "0");
    }

    private void setLabelText(Label label, String text) {
        if (label != null) {
            label.setText(text);
        }
    }
}