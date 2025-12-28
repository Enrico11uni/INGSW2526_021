package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXTableColumn;
import io.github.palexdev.materialfx.controls.MFXTableView;
import io.github.palexdev.materialfx.controls.cell.MFXTableRowCell;
import io.github.palexdev.materialfx.filter.StringFilter;
import it.unina.bugboard.model.Issue;
import it.unina.bugboard.service.IssueService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.AnimationUtil;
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

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;
import it.unina.bugboard.util.UtenteSession;
import javafx.stage.Stage;

public class VisualizzazioneAllIssuesController {

    private static final Logger LOGGER = Logger.getLogger(VisualizzazioneAllIssuesController.class.getName());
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
        Platform.runLater(() -> AnimationUtil.playEntranceAnimation((Pane) issuesTable.getParent().getParent()));
    }

    private void loadIssuesData() {
        Task<List<Issue>> task = new Task<>() {
            @Override
            protected List<Issue> call() throws Exception {
                // Il service chiamerà ApiErrorHandler se qualcosa va storto
                return issueService.getAllIssues();
            }
        };

        task.setOnSucceeded(event -> {
            List<Issue> result = task.getValue();
            if (result != null) {
                tableData.setAll(result);
                // Refresh grafico
                issuesTable.setItems(null);
                issuesTable.setItems(tableData);
            } else {
                LOGGER.warning("Nessuna issue trovata o lista nulla.");
            }
        });

        task.setOnFailed(event -> {
            Throwable ex = task.getException();
            LOGGER.severe("Errore nel caricamento delle issue: " + ex);

            AlertUtil.handleException(ex);
        });

        new Thread(task).start();
    }

    private void setupColumns() {
        // Colonne di Testo Semplice
        MFXTableColumn<Issue> colTitolo = createTextColumn("Titolo", Issue::getTitolo, 300);
        MFXTableColumn<Issue> colReporter = createTextColumn("Reporter", Issue::getReporterNome, 150);

        // Colonne con "Pillole" (Logica complessa astratta via)
        MFXTableColumn<Issue> colTipo = createPillColumn("Tipologia", Issue::getTipo, "type", 150);
        MFXTableColumn<Issue> colStato = createPillColumn("Stato", Issue::getStato, "status", 120);
        MFXTableColumn<Issue> colPriorita = createPillColumn("Priorità", Issue::getPriorita, "priority", 120);
        MFXTableColumn<Issue> colAzioni = createActionColumn();

        issuesTable.getTableColumns().setAll(List.of(colTitolo, colTipo, colStato, colPriorita, colReporter, colAzioni));
    }

    // Metodi helper di creazione delle colonne, da passare a setupColumns()

    // Colonne "Text"
    private MFXTableColumn<Issue> createTextColumn(String header, java.util.function.Function<Issue, String> extractor, double width) {
        // Creiamo la colonna rendendola ordinabile tramite l'extractor
        MFXTableColumn<Issue> column = new MFXTableColumn<>(header, true, Comparator.comparing(extractor, Comparator.nullsLast(Comparator.naturalOrder())));
        column.setRowCellFactory(issue -> new MFXTableRowCell<>(extractor));
        column.setPrefWidth(width);
        return column;
    }

    // Colonne "pillola" contenente le label di "Tipologia", "Stato", "Priorità"
    private <T extends Enum<T>> MFXTableColumn<Issue> createPillColumn(String header, java.util.function.Function<Issue, T> extractor, String cssCategory, double width) {
        // Comparator.nullsLast evita crash se il valore è null nel DB
        MFXTableColumn<Issue> column = new MFXTableColumn<>(header, true, Comparator.comparing(extractor, Comparator.nullsLast(Comparator.naturalOrder()))
        );

        column.setPrefWidth(width);
        column.setRowCellFactory(issue -> new MFXTableRowCell<>(i -> "") {
            @Override
            public void update(Issue item) {
                if (item == null) { setGraphic(null); return; }
                T value = extractor.apply(item);
                if (value == null) { setGraphic(null); return; } // Gestisce il null grafico
                setGraphic(createPillLabel(value.name(), cssCategory));
            }
        });

        return column;
    }

    // Colonne "Azioni" con i tre puntini
    private MFXTableColumn<Issue> createActionColumn() {
        MFXTableColumn<Issue> column = new MFXTableColumn<>("", false); // Intestazione vuota
        column.setPrefWidth(50);
        column.setMinWidth(50);
        column.setMaxWidth(50);

        column.setRowCellFactory(issue -> new MFXTableRowCell<>(i -> "") {
            @Override
            public void update(Issue item) {
                if (item == null) { setGraphic(null); return; }

                // Label che funge da bottone icona
                Label actionIcon = new Label(":");
                actionIcon.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-cursor: hand;");

                HBox container = new HBox(actionIcon);
                container.setAlignment(Pos.CENTER);

                // Evento click sull'icona (Tasto Sinistro)
                container.setOnMouseClicked(event -> {
                    if (event.getButton() == MouseButton.PRIMARY) {
                        issuesTable.getSelectionModel().selectItem(item);
                        // Mostra il menu sotto l'icona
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

        // Determina la classe CSS specifica
        String cssClass = getCssClassFor(text, category);
        label.getStyleClass().add(cssClass);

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
                new StringFilter<>("Tipologia", issue ->
                        issue.getTipo() != null ? issue.getTipo().name() : ""),
                new StringFilter<>("Stato", issue ->
                        issue.getStato() != null ? issue.getStato().name() : ""),
                new StringFilter<>("Priorità", issue ->
                        issue.getPriorita() != null ? issue.getPriorita().name() : "")
        ));
    }

    // Metodo per impostare la dimensione delle colonne in %
    private void setupColumnResize() {
        issuesTable.widthProperty().addListener((obs, oldVal, newVal) -> {
            double tableWidth = newVal.doubleValue();
            double usableWidth = tableWidth - 20;

            if (usableWidth > 0 && !issuesTable.getTableColumns().isEmpty()) {
                var columns = issuesTable.getTableColumns();

                double actionsColumnWidth = 42.0;

                // Controllo di sicurezza: verifichiamo che esista la 6a colonna
                if (columns.size() > 5) {
                    MFXTableColumn<Issue> colAzioni = columns.get(5);
                    colAzioni.setPrefWidth(actionsColumnWidth);
                    colAzioni.setMinWidth(actionsColumnWidth);
                    colAzioni.setMaxWidth(actionsColumnWidth);
                } else {
                    actionsColumnWidth = 0;
                }

                // Spazio rimasto per il contenuto
                double contentWidth = usableWidth - actionsColumnWidth;

                // Titolo (più largo): 34%
                columns.get(0).setPrefWidth(contentWidth * 0.34);

                // Tipo: 13%
                columns.get(1).setPrefWidth(contentWidth * 0.13);

                // Stato: 22%
                columns.get(2).setPrefWidth(contentWidth * 0.22);

                // Priorità: 11%
                columns.get(3).setPrefWidth(contentWidth * 0.11);

                // Reporter: 20%
                columns.get(4).setPrefWidth(contentWidth * 0.20);
            }
        });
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

    private void setupContextMenu() {
        contextMenu = new ContextMenu();
        // Permettiamo anche il tasto destro generico sulla riga (opzionale ma comodo)
        issuesTable.setOnContextMenuRequested(event ->
                showContextMenu(issuesTable, event.getScreenX(), event.getScreenY())
        );
    }

    private void showContextMenu(javafx.scene.Node anchor, double screenX, double screenY) {
        Issue selected = issuesTable.getSelectionModel().getSelectedValues().stream().findFirst().orElse(null);
        if (selected == null) return;

        contextMenu.getItems().clear();

        // --- VOCE 1: AVANZA STATO ---
        if (selected.getStato() != null && !selected.getStato().name().equals("DONE")) {
            MenuItem itemAvanza = new MenuItem("Avanza Stato");
            itemAvanza.setOnAction(e -> handleAvanzamento(selected));
            contextMenu.getItems().add(itemAvanza);
        }

        // --- VOCE 2: ELIMINA ---
        if (UtenteSession.getInstance().isAdmin()) {
            MenuItem itemElimina = new MenuItem("Elimina Issue");
            itemElimina.setStyle("-fx-text-fill: #ff4444;"); // Rosso
            itemElimina.setOnAction(e -> handleEliminazione(selected));
            contextMenu.getItems().add(itemElimina);
        }

        contextMenu.show(anchor, screenX, screenY);

    }

    private void handleAvanzamento(Issue issue) {
        try{
            issueService.avanzaStato(issue);
            loadIssuesData();
            AlertUtil.showInfo("Successo","Stato issue aggiornato correttamente");
        }catch(InterruptedException ex){
            Thread.currentThread().interrupt();
            AlertUtil.showError("Errore", "Operazione interrotta.");
        } catch(Exception e){
            AlertUtil.handleException(e);
        }
    }

    private void handleEliminazione(Issue issue) {
        boolean confirm = AlertUtil.showConfirmation("Elimina", "Sei sicuro?");

        if (confirm) {
            try{
                issueService.deleteIssue(issue);
                tableData.remove(issue);
                issuesTable.setItems(null);
                issuesTable.setItems(tableData);

                AlertUtil.showInfo("Eliminata", "Issue rimossa con successo.");
            }catch(InterruptedException ex){
                Thread.currentThread().interrupt();
                AlertUtil.showError("Errore", "Operazione interrotta.");
            }catch(Exception e){
                AlertUtil.handleException(e);
            }
        }
    }
}