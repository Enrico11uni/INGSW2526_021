package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXTableColumn;
import io.github.palexdev.materialfx.controls.MFXTableView;
import io.github.palexdev.materialfx.controls.cell.MFXTableRowCell;
import io.github.palexdev.materialfx.filter.StringFilter;
import it.unina.bugboard.model.Issue;
import it.unina.bugboard.service.IssueService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.AnimationUtil;
import it.unina.bugboard.util.ContentRouter;
import it.unina.bugboard.util.UtenteSession;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class VisualizzazioneOwnIssuesController {

    private static final Logger LOGGER = Logger.getLogger(VisualizzazioneOwnIssuesController.class.getName());
    private final IssueService issueService = new IssueService();

    @FXML private MFXTableView<Issue> issuesTable;
    private ContextMenu contextMenu;

    private final ObservableList<Issue> tableData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupContextMenu();
        setupColumns();
        setupFilters();
        setupRowDoubleClick();
        setupColumnResize();

        issuesTable.setItems(tableData);
        loadIssuesData();

        // Animazione di ingresso fluida
        Platform.runLater(() -> {
            if (issuesTable.getParent() != null && issuesTable.getParent().getParent() instanceof Pane) {
                AnimationUtil.playEntranceAnimation((Pane) issuesTable.getParent().getParent());
            }
        });
    }

    private void loadIssuesData() {
        if (UtenteSession.getInstance().getUtente() == null) {
            AlertUtil.showError("Errore", "Sessione scaduta.");
            return;
        }

        Task<List<Issue>> task = new Task<>() {
            @Override
            protected List<Issue> call() throws Exception {
                return issueService.getOwnIssues();
            }
        };

        task.setOnSucceeded(event -> {
            List<Issue> result = task.getValue();
            if (result != null) {
                tableData.setAll(result);
                issuesTable.setItems(null);
                issuesTable.setItems(tableData);
            } else {
                LOGGER.warning("Nessuna issue trovata.");
            }
        });

        task.setOnFailed(event -> {
            Throwable ex = task.getException();
            LOGGER.severe("Errore caricamento issue: " + ex);
            AlertUtil.handleException(ex);
        });

        new Thread(task).start();
    }

    private void setupColumns() {
        MFXTableColumn<Issue> colTitolo = createTextColumn("Titolo", Issue::getTitolo, 300);
        // Anche se sono le "mie" issue, mostrare il reporter mantiene la coerenza visiva
        MFXTableColumn<Issue> colReporter = createTextColumn("Reporter", Issue::getReporterNome, 150);

        MFXTableColumn<Issue> colTipo = createPillColumn("Tipologia", Issue::getTipo, "type", 150);
        MFXTableColumn<Issue> colStato = createPillColumn("Stato", Issue::getStato, "status", 120);
        MFXTableColumn<Issue> colPriorita = createPillColumn("Priorità", Issue::getPriorita, "priority", 120);
        MFXTableColumn<Issue> colAzioni = createActionColumn();

        issuesTable.getTableColumns().setAll(List.of(colTitolo, colTipo, colStato, colPriorita, colReporter, colAzioni));
    }

    // --- HELPER METODI PER COLONNE (Style Glassmorphism & Pills) ---

    private MFXTableColumn<Issue> createTextColumn(String header, java.util.function.Function<Issue, String> extractor, double width) {
        MFXTableColumn<Issue> column = new MFXTableColumn<>(header, true, Comparator.comparing(extractor, Comparator.nullsLast(Comparator.naturalOrder())));
        column.setRowCellFactory(issue -> new MFXTableRowCell<>(extractor));
        column.setPrefWidth(width);
        return column;
    }

    private <T extends Enum<T>> MFXTableColumn<Issue> createPillColumn(String header, java.util.function.Function<Issue, T> extractor, String cssCategory, double width) {
        MFXTableColumn<Issue> column = new MFXTableColumn<>(header, true, Comparator.comparing(extractor, Comparator.nullsLast(Comparator.naturalOrder())));
        column.setPrefWidth(width);
        column.setRowCellFactory(issue -> new MFXTableRowCell<>(i -> "") {
            @Override
            public void update(Issue item) {
                if (item == null) { setGraphic(null); return; }
                T value = extractor.apply(item);
                if (value == null) { setGraphic(null); return; }
                setGraphic(createPillLabel(value.name(), cssCategory));
            }
        });
        return column;
    }

    private MFXTableColumn<Issue> createActionColumn() {
        MFXTableColumn<Issue> column = new MFXTableColumn<>("", false);
        column.setPrefWidth(50);
        column.setMinWidth(50);
        column.setMaxWidth(50);

        column.setRowCellFactory(issue -> new MFXTableRowCell<>(i -> "") {
            @Override
            public void update(Issue item) {
                if (item == null) { setGraphic(null); return; }

                Label actionIcon = new Label(":");
                actionIcon.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-cursor: hand;");
                HBox container = new HBox(actionIcon);
                container.setAlignment(Pos.CENTER);

                container.setOnMouseClicked(event -> {
                    if (event.getButton() == MouseButton.PRIMARY) {
                        issuesTable.getSelectionModel().selectItem(item);
                        showContextMenu(actionIcon, event.getScreenX(), event.getScreenY());
                    }
                });
                setGraphic(container);
            }
        });
        return column;
    }

    private HBox createPillLabel(String text, String category) {
        Label label = new Label(text.toUpperCase());
        label.getStyleClass().add("pill-label");
        label.getStyleClass().add(getCssClassFor(text, category));
        HBox container = new HBox(label);
        container.setAlignment(Pos.CENTER_LEFT);
        return container;
    }

    private String getCssClassFor(String value, String category) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return switch (category) {
            case "type" -> switch (normalized) {
                case "feature" -> "pill-feature";
                case "documentation" -> "pill-documentation";
                case "question" -> "pill-question";
                default -> "pill-bug";
            };
            case "status" -> switch (normalized) {
                case "in_progress", "wip" -> "pill-progress";
                case "done", "closed", "completato" -> "pill-done";
                default -> "pill-todo";
            };
            case "priority" -> switch (normalized) {
                case "high", "alta" -> "pill-priority-high";
                case "low", "bassa" -> "pill-priority-low";
                default -> "pill-priority-medium";
            };
            default -> "pill-todo";
        };
    }

    private void setupFilters() {
        issuesTable.getFilters().addAll(List.of(
                new StringFilter<>("Tipologia", issue -> issue.getTipo() != null ? issue.getTipo().name() : ""),
                new StringFilter<>("Stato", issue -> issue.getStato() != null ? issue.getStato().name() : ""),
                new StringFilter<>("Priorità", issue -> issue.getPriorita() != null ? issue.getPriorita().name() : "")
        ));
    }

    private void setupColumnResize() {
        issuesTable.widthProperty().addListener((obs, oldVal, newVal) -> {
            double tableWidth = newVal.doubleValue();
            double usableWidth = tableWidth - 20;
            if (usableWidth > 0 && !issuesTable.getTableColumns().isEmpty()) {
                var columns = issuesTable.getTableColumns();
                double actionsColumnWidth = 50.0;
                double contentWidth = usableWidth - actionsColumnWidth;

                if (columns.size() > 5) {
                    columns.get(5).setPrefWidth(actionsColumnWidth);
                    columns.get(5).setMinWidth(actionsColumnWidth);
                    columns.get(5).setMaxWidth(actionsColumnWidth);
                }

                columns.get(0).setPrefWidth(contentWidth * 0.34); // Titolo
                columns.get(1).setPrefWidth(contentWidth * 0.13); // Tipo
                columns.get(2).setPrefWidth(contentWidth * 0.22); // Stato
                columns.get(3).setPrefWidth(contentWidth * 0.11); // Prio
                columns.get(4).setPrefWidth(contentWidth * 0.20); // Reporter
            }
        });
    }

    private void setupRowDoubleClick() {
        issuesTable.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                issuesTable.getSelectionModel().getSelectedValues().stream()
                        .findFirst()
                        .ifPresent(selectedIssue ->
                                ContentRouter.loadView("/view/IssueDetailView.fxml", selectedIssue)
                        );
            }
        });
    }

    private void setupContextMenu() {
        contextMenu = new ContextMenu();
        issuesTable.setOnContextMenuRequested(event ->
                showContextMenu(issuesTable, event.getScreenX(), event.getScreenY())
        );
    }

    private void showContextMenu(javafx.scene.Node anchor, double screenX, double screenY) {
        Issue selected = issuesTable.getSelectionModel().getSelectedValues().stream().findFirst().orElse(null);
        if (selected == null) return;

        contextMenu.getItems().clear();

        // 1. AVANZA STATO (Se non è DONE)
        if (selected.getStato() != null && !selected.getStato().name().equals("DONE")) {
            MenuItem itemAvanza = new MenuItem("Avanza Stato");
            itemAvanza.setOnAction(e -> handleAvanzamento(selected));
            contextMenu.getItems().add(itemAvanza);
        }

        // 2. ELIMINA ISSUE (Sempre visibile perché sono "Own Issues")
        MenuItem itemElimina = new MenuItem("Elimina Issue");
        itemElimina.setStyle("-fx-text-fill: #ff4444;");
        itemElimina.setOnAction(e -> handleEliminazione(selected));
        contextMenu.getItems().add(itemElimina);

        contextMenu.show(anchor, screenX, screenY);
    }

    private void handleAvanzamento(Issue issue) {
        try {
            issueService.avanzaStato(issue);
            loadIssuesData();
            AlertUtil.showInfo("Successo", "Stato issue aggiornato correttamente");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            AlertUtil.showError("Errore", "Operazione interrotta.");
        } catch (Exception e) {
            // Qui gestiamo errori del service, inclusi quelli di ApiErrorHandler
            AlertUtil.handleException(e);
        }
    }

    private void handleEliminazione(Issue issue) {
        boolean confirm = AlertUtil.showConfirmation("Elimina", "Sei sicuro di voler eliminare questa tua segnalazione?");

        if (confirm) {
            try {
                issueService.deleteIssue(issue);
                tableData.remove(issue);
                // Refresh tabella
                issuesTable.setItems(null);
                issuesTable.setItems(tableData);
                AlertUtil.showInfo("Eliminata", "Issue rimossa con successo.");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                AlertUtil.showError("Errore", "Operazione interrotta.");
            } catch (Exception e) {
                // Gestione errori API
                AlertUtil.handleException(e);
            }
        }
    }
}