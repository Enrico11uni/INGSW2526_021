package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXButton;
import it.unina.bugboard.model.DashboardStats;
import it.unina.bugboard.service.DashboardService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.AnimationUtil;
import it.unina.bugboard.util.ContentRouter;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DashboardController {

    private final DashboardService dashboardService = new DashboardService();

    @FXML private StackPane rootPane;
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
        reportIssueButton.setOnAction(event -> {
            ContentRouter.loadView("/view/InserimentoIssueView.fxml");
        });
        Platform.runLater(() -> AnimationUtil.playEntranceAnimation(rootPane));
    }

    // Metodi helper privati
    private void loadDashboardData() {
        Task<DashboardStats> task = createWorkerTask();

        task.setOnSucceeded(e -> updateUI(task.getValue()));
        task.setOnFailed(e -> handleError(task.getException()));

        new Thread(task).start();
    }

    private Task<DashboardStats> createWorkerTask() {
        return new Task<>() {
            @Override
            protected DashboardStats call() throws Exception {
                return dashboardService.getDashboardStats();
            }
        };
    }

    private void updateUI(DashboardStats stats) {
        if (stats == null) return;

        totalIssuesLabel.setText(String.valueOf(stats.getTotalIssues()));
        todoIssuesLabel.setText(String.valueOf(stats.getTodoIssues()));
        doneIssuesLabel.setText(String.valueOf(stats.getDoneIssues()));
        bugIssuesLabel.setText(String.valueOf(stats.getBugCount()));
        documentationIssuesLabel.setText(String.valueOf(stats.getDocumentationCount()));
        questionIssuesLabel.setText(String.valueOf(stats.getQuestionCount()));
        featureIssuesLabel.setText(String.valueOf(stats.getFeatureCount()));
    }

    private void handleError(Throwable exception) {
        AlertUtil.handleException(exception);
        totalIssuesLabel.setText("-");
    }
}