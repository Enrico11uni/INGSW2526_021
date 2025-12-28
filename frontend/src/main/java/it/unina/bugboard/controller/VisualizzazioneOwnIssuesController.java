package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXTableColumn;
import io.github.palexdev.materialfx.controls.MFXTableView;
import io.github.palexdev.materialfx.controls.cell.MFXTableRowCell;
import io.github.palexdev.materialfx.filter.StringFilter;
import it.unina.bugboard.model.Issue;
import it.unina.bugboard.service.IssueService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.AnimationUtil;
import it.unina.bugboard.util.UtenteSession;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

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

        // Animazione di ingresso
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

    private void setupRowDoubleClick() {
        issuesTable.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                Issue selected = issuesTable.getSelectionModel().getSelectedValues().stream().findFirst().orElse(null);

                if (selected != null) {
                    openDetailPopup(selected); // <--- Chiamiamo il metodo popup
                    event.consume();
                }
            }
        });
    }

    // Metodo privato per creare e aprire la finestra
    private void openDetailPopup(Issue issue) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/IssueDetailView.fxml"));
            javafx.scene.Parent root = loader.load();

            // Passiamo i dati al controller
            IssueDetailController controller = loader.getController();
            controller.setModel(issue);

            // Creiamo la nuova finestra (Stage)
            Stage stage = new Stage();
            stage.setTitle("Dettaglio Issue #" + issue.getIdIssue());

            // Impostiamo Modality.APPLICATION_MODAL così non puoi cliccare sotto finché non chiudi questa
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);

            javafx.scene.Scene scene = new javafx.scene.Scene(root);

            // Aggiungiamo il CSS per mantenere lo stile
            scene.getStylesheets().add(getClass().getResource("/styles/AppStyles.css").toExternalForm());

            stage.setScene(scene);

            // Dimensioni comode per il popup
            stage.setWidth(1100);
            stage.setHeight(750);

            stage.showAndWait(); // Mostra e aspetta

        } catch (Exception e) {
            AlertUtil.showError("Errore apertura dettaglio", e.getMessage());
        }
    }

    // metodo del tasto di aggiornamento
    @FXML
    private void onRefreshClick(){
        issuesTable.setDisable(true);
        loadIssuesData();

        new java.util.Timer().schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> issuesTable.setDisable(false));
            }
        }, 500); // Mezzo secondo di "freeze" tasto
    }

    // --- METODI STANDARD PER TABELLA ---

    private void setupColumns() {
        MFXTableColumn<Issue> colTitolo = createTextColumn("Titolo", Issue::getTitolo, 300);
        MFXTableColumn<Issue> colReporter = createTextColumn("Reporter", Issue::getReporterNome, 150);
        MFXTableColumn<Issue> colTipo = createPillColumn("Tipologia", Issue::getTipo, "type", 150);
        MFXTableColumn<Issue> colStato = createPillColumn("Stato", Issue::getStato, "status", 120);
        MFXTableColumn<Issue> colPriorita = createPillColumn("Priorità", Issue::getPriorita, "priority", 120);
        MFXTableColumn<Issue> colAzioni = createActionColumn();
        issuesTable.getTableColumns().setAll(List.of(colTitolo, colTipo, colStato, colPriorita, colReporter, colAzioni));
    }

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
                columns.get(0).setPrefWidth(contentWidth * 0.34);
                columns.get(1).setPrefWidth(contentWidth * 0.13);
                columns.get(2).setPrefWidth(contentWidth * 0.22);
                columns.get(3).setPrefWidth(contentWidth * 0.11);
                columns.get(4).setPrefWidth(contentWidth * 0.20);
            }
        });
    }

    private void setupContextMenu() {
        contextMenu = new ContextMenu();
        issuesTable.setOnContextMenuRequested(event -> showContextMenu(issuesTable, event.getScreenX(), event.getScreenY()));
    }

    private void showContextMenu(javafx.scene.Node anchor, double screenX, double screenY) {
        Issue selected = issuesTable.getSelectionModel().getSelectedValues().stream().findFirst().orElse(null);
        if (selected == null) return;
        contextMenu.getItems().clear();
        if (selected.getStato() != null && !selected.getStato().name().equals("DONE")) {
            MenuItem itemAvanza = new MenuItem("Avanza Stato");
            itemAvanza.setOnAction(e -> handleAvanzamento(selected));
            contextMenu.getItems().add(itemAvanza);
        }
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
        } catch (Exception e) {
            AlertUtil.handleException(e);
        }
    }

    private void handleEliminazione(Issue issue) {
        boolean confirm = AlertUtil.showConfirmation("Elimina", "Sei sicuro di voler eliminare questa tua segnalazione?");
        if (confirm) {
            try {
                issueService.deleteIssue(issue);
                tableData.remove(issue);
                issuesTable.setItems(null);
                issuesTable.setItems(tableData);
                AlertUtil.showInfo("Eliminata", "Issue rimossa con successo.");
            } catch (Exception e) {
                AlertUtil.handleException(e);
            }
        }
    }
}