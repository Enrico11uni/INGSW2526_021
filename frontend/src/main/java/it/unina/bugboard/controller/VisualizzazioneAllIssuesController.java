package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXTableColumn;
import io.github.palexdev.materialfx.controls.MFXTableView;
import io.github.palexdev.materialfx.controls.cell.MFXTableRowCell;
import io.github.palexdev.materialfx.filter.StringFilter;
import it.unina.bugboard.util.ContentRouter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class VisualizzazioneAllIssuesController {

    @FXML private MFXTableView<IssueRow> issuesTable;

    private final ObservableList<IssueRow> demoData = FXCollections.observableArrayList(
            new IssueRow("Login non funziona", "bug", "todo", "high", "alice"),
            new IssueRow("Aggiungere dark mode", "feature", "done", "medium", "bob"),
            new IssueRow("Domanda su API", "question", "todo", "low", "carol"),
            new IssueRow("Aggiornare README", "documentation", "done", "low", "dave")
    );

    @FXML
    public void initialize() {
        buildColumns();
        setupFilters();
        setupRowDoubleClick();
        setupColumnAutoWidth();
        issuesTable.setItems(demoData);
    }

    private void buildColumns() {
        MFXTableColumn<IssueRow> titleColumn = new MFXTableColumn<>("Titolo", true);
        titleColumn.setRowCellFactory(col -> new MFXTableRowCell<>(IssueRow::getTitle));

        MFXTableColumn<IssueRow> typeColumn = new MFXTableColumn<>("Tipologia", true);
        typeColumn.setRowCellFactory(col -> new PillTableCell("type"));

        MFXTableColumn<IssueRow> statusColumn = new MFXTableColumn<>("Stato", true);
        statusColumn.setRowCellFactory(col -> new PillTableCell("status"));

        MFXTableColumn<IssueRow> priorityColumn = new MFXTableColumn<>("Priorità", true);
        priorityColumn.setRowCellFactory(col -> new PillTableCell("priority"));

        MFXTableColumn<IssueRow> reporterColumn = new MFXTableColumn<>("Reporter", true);
        reporterColumn.setRowCellFactory(col -> new MFXTableRowCell<>(IssueRow::getReporter));

        issuesTable.getTableColumns().setAll(titleColumn, typeColumn, statusColumn, priorityColumn, reporterColumn);
        autoResizeColumns();
    }

    private void setupFilters() {
        issuesTable.getFilters().add(new StringFilter<>("Titolo", IssueRow::getTitle));
        issuesTable.getFilters().add(new StringFilter<>("Tipologia", IssueRow::getType));
        issuesTable.getFilters().add(new StringFilter<>("Stato", IssueRow::getStatus));
        issuesTable.getFilters().add(new StringFilter<>("Priorità", IssueRow::getPriority));
        issuesTable.getFilters().add(new StringFilter<>("Reporter", IssueRow::getReporter));
    }

    private void setupRowDoubleClick() {
        issuesTable.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                var selectionModel = issuesTable.getSelectionModel();
                IssueRow issue = selectionModel.getSelectedValues().isEmpty()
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
        List<MFXTableColumn<IssueRow>> cols = issuesTable.getTableColumns();
        if (cols == null || cols.isEmpty()) return;
        double padding = 20; // small margin to avoid overflow
        double available = Math.max(0, issuesTable.getWidth() - padding);
        double perCol = available / cols.size();
        cols.forEach(c -> c.setPrefWidth(perCol));
    }

    // Celle con label pill colorata in base al valore
    private static class PillTableCell extends MFXTableRowCell<IssueRow, String> {
        private final String kind;

        PillTableCell(String kind) {
            super(extractorFor(kind));
            this.kind = kind;
        }

        private static Function<IssueRow, String> extractorFor(String kind) {
            return switch (kind) {
                case "type" -> IssueRow::getType;
                case "status" -> IssueRow::getStatus;
                case "priority" -> IssueRow::getPriority;
                default -> IssueRow::getTitle;
            };
        }

        @Override
        public void update(IssueRow item) {
            super.update(item);
            if (item == null) {
                setGraphic(null);
                setText(null);
                return;
            }
            String value = switch (kind) {
                case "type" -> item.getType();
                case "status" -> item.getStatus();
                case "priority" -> item.getPriority();
                default -> "";
            };
            if (value == null) {
                setGraphic(null);
                setText(null);
                return;
            }
            Label pill = new Label(value);
            pill.getStyleClass().add("pill-label");
            pill.getStyleClass().add(mapStyle(value));
            setGraphic(new HBox(pill));
            setText(null);
        }

        private String mapStyle(String value) {
            String normalized = value.toLowerCase(Locale.ROOT);
            if ("type".equals(kind)) {
                return switch (normalized) {
                    case "bug" -> "pill-bug";
                    case "documentation" -> "pill-documentation";
                    case "question" -> "pill-question";
                    case "feature" -> "pill-feature";
                    default -> "pill-question";
                };
            } else if ("status".equals(kind)) {
                return switch (normalized) {
                    case "todo", "open", "in_progress" -> "pill-todo";
                    case "done", "closed" -> "pill-done";
                    default -> "pill-todo";
                };
            } else { // priority
                return switch (normalized) {
                    case "high" -> "pill-priority-high";
                    case "medium" -> "pill-priority-medium";
                    case "low" -> "pill-priority-low";
                    default -> "pill-priority-medium";
                };
            }
        }
    }

    // Semplice DTO per popolamento demo
    public static class IssueRow {
        private final SimpleStringProperty title;
        private final SimpleStringProperty type;
        private final SimpleStringProperty status;
        private final SimpleStringProperty priority;
        private final SimpleStringProperty reporter;

        public IssueRow(String title, String type, String status, String priority, String reporter) {
            this.title = new SimpleStringProperty(title);
            this.type = new SimpleStringProperty(type);
            this.status = new SimpleStringProperty(status);
            this.priority = new SimpleStringProperty(priority);
            this.reporter = new SimpleStringProperty(reporter);
        }

        public String getTitle() { return title.get(); }
        public String getType() { return type.get(); }
        public String getStatus() { return status.get(); }
        public String getPriority() { return priority.get(); }
        public String getReporter() { return reporter.get(); }
    }
}
