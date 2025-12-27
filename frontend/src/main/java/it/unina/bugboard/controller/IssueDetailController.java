package it.unina.bugboard.controller;

import io.github.palexdev.materialfx.controls.MFXScrollPane;
import it.unina.bugboard.model.Commento;
import it.unina.bugboard.model.Issue;
import it.unina.bugboard.service.CommentoService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.DataInitializable;
import it.unina.bugboard.util.UtenteSession;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


import java.io.ByteArrayInputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class IssueDetailController implements DataInitializable<Issue> {

    @FXML
    private Label lblPageTitle;
    @FXML
    private Label lblTitolo;
    @FXML
    private Label lblReporter;
    @FXML
    private Label lblDescrizione;
    @FXML
    private Label lblNoImage;

    @FXML
    private HBox boxTipo;
    @FXML
    private HBox boxPriorita;
    @FXML
    private HBox boxStato;

    @FXML
    private ImageView imageViewSmall;
    @FXML
    private ImageView imageViewFull;
    @FXML
    private StackPane imageModal;

    @FXML
    private VBox chatContainer;
    @FXML
    private MFXScrollPane scrollChat;
    @FXML
    private TextArea txtCommento;

    private Issue currentIssue;
    private final CommentoService commentoService = new CommentoService();

    @Override
    public void setModel(Issue model) {
        this.currentIssue = model;
        if (this.currentIssue != null) {
            setupUI();
            loadChatMessages();
        }
    }

    // --------------------------------------------

    private void setupUI() {
        lblPageTitle.setText("Issue #" + currentIssue.getIdIssue());
        lblTitolo.setText(currentIssue.getTitolo());
        lblDescrizione.setText(currentIssue.getDescrizione());
        lblReporter.setText(currentIssue.getReporterNome());

        setupBadge(boxTipo, currentIssue.getTipo().name(), "type");
        setupBadge(boxPriorita, currentIssue.getPriorita().name(), "priority");
        setupBadge(boxStato, currentIssue.getStato().name(), "status");

        gestisciImmagine();
    }

    private void gestisciImmagine() {
        if (currentIssue.getImmagine() != null && currentIssue.getImmagine().length > 0) {
            try {
                ByteArrayInputStream inputStream = new ByteArrayInputStream(currentIssue.getImmagine());
                Image img = new Image(inputStream);
                imageViewSmall.setImage(img);
                imageViewFull.setImage(img);
                lblNoImage.setVisible(false);
                imageViewSmall.setVisible(true);
            } catch (Exception e) {
                lblNoImage.setVisible(true);
                imageViewSmall.setVisible(false);
            }
        } else {
            imageViewSmall.setVisible(false);
            lblNoImage.setVisible(true);
        }
    }

    @FXML
    private void openImageModal() {
        if (imageViewSmall.getImage() != null) {
            imageModal.setVisible(true);
        }
    }

    @FXML
    private void closeImageModal() {
        imageModal.setVisible(false);
    }

    private void loadChatMessages() {
        Task<List<Commento>> task = new Task<>() {
            @Override
            protected List<Commento> call() throws Exception {
                // Chiama il service per ottenere i commenti dal backend
                return commentoService.getCommentiByIssue(currentIssue.getIdIssue());
            }
        };

        task.setOnSucceeded(e -> {
            chatContainer.getChildren().clear();
            List<Commento> commenti = task.getValue();
            if (commenti != null) {
                // MODIFICA QUI: Recuperiamo l'ID, non il nome
                Long myId = UtenteSession.getInstance().getIdUtente();

                for (Commento c : commenti) {
                    boolean isMe = false;
                    if (myId != null && c.getAutoreId() != null) {
                        isMe = c.getAutoreId().equals(myId);
                    }

                    String dataStr = (c.getDataCreazione() != null)
                            ? c.getDataCreazione().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))
                            : "";

                    addChatBubble(c, isMe, dataStr);
                }
            }
            Platform.runLater(() -> scrollChat.setVvalue(1.0));
        });

        task.setOnFailed(e -> AlertUtil.handleException(task.getException()));
        new Thread(task).start();
    }

    @FXML
    private void sendComment() {
        String testo = txtCommento.getText().trim();
        if (testo.isEmpty()) return;

        Task<Commento> task = new Task<>() {
            @Override
            protected Commento call() throws Exception {
                return commentoService.createCommento(testo, currentIssue.getIdIssue());
            }
        };

        task.setOnSucceeded(e -> {
            Commento nuovo = task.getValue();

            nuovo.setAutoreNome(UtenteSession.getInstance().getNameUtente());
            nuovo.setAutoreId(UtenteSession.getInstance().getIdUtente());

            addChatBubble(nuovo, true, "Adesso");
            txtCommento.clear();
            Platform.runLater(() -> scrollChat.setVvalue(1.0));
        });

        task.setOnFailed(e -> AlertUtil.handleException(task.getException()));
        new Thread(task).start();
    }

    private void deleteComment(Commento commento, HBox bubbleNode) {
        boolean confirm = AlertUtil.showConfirmation("Elimina Commento", "Sei sicuro?");
        if (!confirm) return;

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                commentoService.eliminaCommento(commento.getIdCommento());
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            chatContainer.getChildren().remove(bubbleNode);
            AlertUtil.showInfo("Fatto", "Commento eliminato.");
        });

        task.setOnFailed(e -> AlertUtil.handleException(task.getException()));
        new Thread(task).start();
    }

    // -------- Helper metodi --------------
    private void addChatBubble(Commento commento, boolean isMe, String date) {
        VBox bubble = new VBox(2);
        bubble.setMaxWidth(240);
        bubble.getStyleClass().add(isMe ? "chat-bubble-me" : "chat-bubble-other");

        Label lblUser = new Label(isMe ? "Tu" : commento.getAutoreNome());
        lblUser.getStyleClass().add("chat-user-label");

        Label lblMsg = new Label(commento.getTesto());
        lblMsg.getStyleClass().add("chat-msg-label");
        lblMsg.setWrapText(true);

        Label lblDate = new Label(date);
        lblDate.getStyleClass().add("chat-date-label");
        lblDate.setAlignment(Pos.BOTTOM_RIGHT);

        bubble.getChildren().addAll(lblUser, lblMsg, lblDate);

        HBox alignBox = new HBox(bubble);
        alignBox.setAlignment(isMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        // Context Menu per eliminazione (Tasto Destro)
        if (UtenteSession.getInstance().isAdmin() ||
                (UtenteSession.getInstance().getIdUtente() != null && UtenteSession.getInstance().getIdUtente().equals(commento.getAutoreId()))) {

            ContextMenu cm = new ContextMenu();
            MenuItem deleteItem = new MenuItem("Elimina messaggio");
            deleteItem.setStyle("-fx-text-fill: red;");
            deleteItem.setOnAction(e -> deleteComment(commento, alignBox));
            cm.getItems().add(deleteItem);

            bubble.setOnContextMenuRequested(e -> cm.show(bubble, e.getScreenX(), e.getScreenY()));
        }

        chatContainer.getChildren().add(alignBox);
    }

    @FXML
    private void goBack() {
        // Recuperiamo lo Stage (la finestra) a partire da un elemento qualsiasi della scena
        Stage stage = (Stage) lblPageTitle.getScene().getWindow();
        stage.close();
    }

    // Logica Badge (Copiata)
    private void setupBadge(HBox container, String text, String category) {
        container.getChildren().clear();
        Label label = new Label(text.toUpperCase());
        label.getStyleClass().add("pill-label");
        label.getStyleClass().add(getCssClassFor(text, category));
        container.getChildren().add(label);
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
}

