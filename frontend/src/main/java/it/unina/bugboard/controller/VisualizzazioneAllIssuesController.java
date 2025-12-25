
// frontend/src/main/java/it/unina/bugboard/controller/VisualizzazioneAllIssuesController.java
package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXTableColumn;
import io.github.palexdev.materialfx.controls.MFXTableView;
import io.github.palexdev.materialfx.controls.cell.MFXTableRowCell;
import io.github.palexdev.materialfx.filter.StringFilter;
import it.unina.bugboard.model.Issue;
import it.unina.bugboard.service.IssueService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.ContentRouter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.logging.Logger;

public class VisualizzazioneAllIssuesController {

    private static enum Kind { TYPE, STATUS, PRIORITY }

    private static final Logger LOGGER = Logger.getLogger(VisualizzazioneAllIssuesController.class.getName());
    private final IssueService issueService = new IssueService();

    @FXML private MFXTableView<Issue> issuesTable;

    private final ObservableList<Issue> rows = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        buildColumns();
        setupFilters();
        setupRowDoubleClick();
        setupColumnAutoWidth();
        issuesTable.setItems(rows);
        issuesTable.getStylesheets().add(getClass().getResource("/styles/AppStyles.css").toExternalForm());
        loadIssues();
    }

    private void loadIssues() {
        Task<List<Issue>> task = new Task<>() {
            @Override
            protected List<Issue> call() throws Exception {
                return issueService.getAllIssues();
            }
        };

        task.setOnSucceeded(e -> rows.setAll(task.getValue()));

        task.setOnFailed(e -> {
            LOGGER.severe(() -> "Errore caricamento issue: " + task.getException());
            AlertUtil.handleException(task.getException());
        });

        new Thread(task).start();
    }

    private void buildColumns() {
        MFXTableColumn<Issue> titleColumn = new MFXTableColumn<>("Titolo", true);
        titleColumn.setRowCellFactory(col -> new MFXTableRowCell<>(Issue::getTitolo));

        MFXTableColumn<Issue> typeColumn = new MFXTableColumn<>("Tipologia", true);
        typeColumn.setRowCellFactory(col -> new PillTableCell(Kind.TYPE));

        MFXTableColumn<Issue> statusColumn = new MFXTableColumn<>("Stato", true);
        statusColumn.setRowCellFactory(col -> new PillTableCell(Kind.STATUS));

        MFXTableColumn<Issue> priorityColumn = new MFXTableColumn<>("Priorità", true);
        priorityColumn.setRowCellFactory(col -> new PillTableCell(Kind.PRIORITY));

        MFXTableColumn<Issue> reporterColumn = new MFXTableColumn<>("Reporter", true);
        reporterColumn.setRowCellFactory(col -> new MFXTableRowCell<>(Issue::getReporterNome));

        issuesTable.getTableColumns().setAll(titleColumn, typeColumn, statusColumn, priorityColumn, reporterColumn);
        autoResizeColumns();
    }

    private void setupFilters() {
        issuesTable.getFilters().add(new StringFilter<>("Titolo", Issue::getTitolo));
        issuesTable.getFilters().add(new StringFilter<>("Tipologia", i -> safeLower(i.getTipo())));
        issuesTable.getFilters().add(new StringFilter<>("Stato", i -> safeLower(i.getStato())));
        issuesTable.getFilters().add(new StringFilter<>("Priorità", i -> safeLower(i.getPriorita())));
        issuesTable.getFilters().add(new StringFilter<>("Reporter", Issue::getReporterNome));
    }

    private String safeLower(Enum<?> val) {
        return val == null ? "" : val.name().toLowerCase(Locale.ROOT);
    }

    private void setupRowDoubleClick() {
        issuesTable.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                var selectionModel = issuesTable.getSelectionModel();
                Issue issue = selectionModel.getSelectedValues().isEmpty()
                        ? null
                        : selectionModel.getSelectedValues().get(0);
                if (issue != null) {
                    ContentRouter.loadView("/view/IssueDetailView.fxml");
                }
            }
        });
    }

    private void setupColumnAutoWidth() {
        issuesTable.widthProperty().addListener((obs, oldV, newV) -> autoResizeColumns());
    }

    private void autoResizeColumns() {
        var cols = issuesTable.getTableColumns();
        if (cols == null || cols.isEmpty()) return;
        double padding = 20;
        double available = Math.max(0, issuesTable.getWidth() - padding);
        double perCol = available / cols.size();
        cols.forEach(c -> c.setPrefWidth(perCol));
    }

    private static class PillTableCell extends MFXTableRowCell<Issue, String> {
        private final Kind kind;

        PillTableCell(Kind kind) {
            super(extractorFor(kind));
            this.kind = kind;
        }

        private static Function<Issue, String> extractorFor(Kind kind) {
            return issue -> {
                if (issue == null) return "";
                Enum<?> val = switch (kind) {
                    case TYPE -> issue.getTipo();
                    case STATUS -> issue.getStato();
                    case PRIORITY -> issue.getPriorita();
                };
                return val != null ? val.name().toLowerCase(Locale.ROOT) : "";
            };
        }

        @Override
        public void update(Issue item) {
            super.update(item);
            if (item == null) {
                setGraphic(null);
                return;
            }
            String value = extractorFor(kind).apply(item);
            if (value.isEmpty()) {
                setGraphic(null);
                return;
            }
            Label pill = new Label(value);
            pill.getStyleClass().addAll("pill-label", mapStyle(value));
            setGraphic(new HBox(pill));
        }

        private String mapStyle(String value) {
            String normalized = value.toLowerCase(Locale.ROOT);
            if (kind == Kind.TYPE) {
                return switch (normalized) {
                    case "bug" -> "pill-bug";
                    case "documentation" -> "pill-documentation";
                    case "question" -> "pill-question";
                    case "feature" -> "pill-feature";
                    default -> "pill-question";
                };
            } else if (kind == Kind.STATUS) {
                return switch (normalized) {
                    case "todo", "open", "in_progress" -> "pill-todo";
                    case "done", "closed" -> "pill-done";
                    default -> "pill-todo";
                };
            } else { // PRIORITY
                return switch (normalized) {
                    case "high" -> "pill-priority-high";
                    case "medium" -> "pill-priority-medium";
                    case "low" -> "pill-priority-low";
                    default -> "pill-priority-medium";
                };
            }
        }
    }
}
