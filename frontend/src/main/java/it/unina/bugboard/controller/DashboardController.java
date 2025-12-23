package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXButton;
import it.unina.bugboard.exception.BugBoardException;
import it.unina.bugboard.model.DashboardStats;
import it.unina.bugboard.service.DashboardService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.ContentRouter;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.net.ConnectException;

public class DashboardController{

    private final DashboardService dashboardService = new DashboardService();

    @FXML private Label totalIssuesLabel;
    @FXML private Label todoIssuesLabel;
    @FXML private Label doneIssuesLabel;
    @FXML private Label bugIssuesLabel;
    @FXML private Label documentationIssuesLabel;
    @FXML private Label questionIssuesLabel;
    @FXML private Label featureIssuesLabel;

    @FXML private MFXButton reportIssueButton;

    @FXML
    public void initialize() {
        loadDashboardData();

        reportIssueButton.setOnAction( event -> {
            ContentRouter.loadView("/view/InserimentoIssueView.fxml");
        });
    }

    // Metodi helper privati
    private void loadDashboardData() {
        Task<DashboardStats> task = createWorkerTask();

        task.setOnSucceeded(e -> updateUI(task.getValue()));
        task.setOnFailed(e -> handleError(task.getException()));

        new Thread(task).start();
    }

    private Task<DashboardStats> createWorkerTask() {
        return new Task<>(){
            @Override
            protected DashboardStats call() throws Exception{ // il controllo viene passato al service che lancia le eccezioni personalizzate
                return dashboardService.getDashboardStats();
            }
        };
    }

    private void updateUI(DashboardStats stats){
        if(stats == null)
            return;

        totalIssuesLabel.setText(String.valueOf(stats.getTotalIssues()));
        todoIssuesLabel.setText(String.valueOf(stats.getTodoIssues()));
        doneIssuesLabel.setText(String.valueOf(stats.getDoneIssues()));
        bugIssuesLabel.setText(String.valueOf(stats.getBugCount()));
        documentationIssuesLabel.setText(String.valueOf(stats.getDocumentationCount()));
        questionIssuesLabel.setText(String.valueOf(stats.getQuestionCount()));
        featureIssuesLabel.setText(String.valueOf(stats.getFeatureCount()));
    }

    private void handleError(Throwable exception) {
        // Qui gestiamo le tue eccezioni personalizzate
        if (exception instanceof BugBoardException) {
            AlertUtil.showError("Errore Dati", exception.getMessage());
        } else if (exception instanceof ConnectException) {
            AlertUtil.showError("Errore di Connessione", "Impossibile contattare il server.");
        } else {
            AlertUtil.showError("Errore Imprevisto", "Errore nel caricamento dashboard: " + exception.getMessage());
        }
        // Imposta un valore di default visivo per indicare errore
        totalIssuesLabel.setText("-");
    }

}