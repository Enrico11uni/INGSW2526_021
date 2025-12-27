package it.unina.bugboard.controller;

import it.unina.bugboard.service.AuthService;
import it.unina.bugboard.util.AlertUtil;
import it.unina.bugboard.util.ContentRouter;
import it.unina.bugboard.util.SceneManager;
import it.unina.bugboard.util.UtenteSession;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainLayoutController {

    private final AuthService authService = new AuthService();

    @FXML private StackPane contentArea;
    @FXML private MenuButton userMenuButton;

    @FXML
    public void initialize() {
        setupScene();
        setupUserInterface();
    }

    private void setupScene() {
        ContentRouter.setContentArea(contentArea);
        ContentRouter.loadView("/view/DashboardView.fxml");

        Platform.runLater(() -> {
            if (contentArea.getScene() != null) {
                Stage stage = (Stage) contentArea.getScene().getWindow();
                stage.setResizable(true);
                stage.setMinWidth(1200);
                stage.setMinHeight(700);
                stage.centerOnScreen();
            }
        });
    }

    private void setupUserInterface() {
        updateUserLabel();
        buildUserMenu();
    }

    // --- Gestione Label Utente ---
    private void updateUserLabel() {
        UtenteSession session = UtenteSession.getInstance();
        String nome = session.getNameUtente();

        if (nome == null || nome.isEmpty()) nome = "Utente";

        if (session.isAdmin()) {
            userMenuButton.setText(nome + " (ADMIN)");
            userMenuButton.getStyleClass().add("admin-badge-text");
        } else {
            userMenuButton.setText(nome);
        }
    }

    // --- Costruzione Menu Dinamico ---
    private void buildUserMenu() {
        userMenuButton.getItems().clear();
        UtenteSession session = UtenteSession.getInstance();

        // 1. INFO RUOLO
        String ruoloTesto = session.isAdmin() ? "AMMINISTRATORE" : "UTENTE STANDARD";
        MenuItem roleItem = new MenuItem("Ruolo: " + ruoloTesto);

        roleItem.getStyleClass().add("menu-role-header");

        roleItem.setDisable(true);

        userMenuButton.getItems().add(roleItem);
        userMenuButton.getItems().add(new SeparatorMenuItem());

        // 2. Sezione Amministratore
        if (session.isAdmin()) {
            userMenuButton.getItems().add(
                    createMenuItem("Crea Nuova Utenza", this::onCreateUserClick)
            );
        }

        // 3. Sezione Utente Standard
        userMenuButton.getItems().add(
                createMenuItem("Cambia Password", this::onChangePasswordClick)
        );

        // 4. Logout
        userMenuButton.getItems().add(new SeparatorMenuItem());
        userMenuButton.getItems().add(
                createMenuItem("Logout", this::onLogoutClick)
        );
    }

    // Metodo Helper per evitare codice duplicato
    private MenuItem createMenuItem(String text, EventHandler<ActionEvent> action) {
        MenuItem item = new MenuItem(text);
        item.setOnAction(action);
        return item;
    }

    // --- Gestione Azioni Menu ---

    private void onCreateUserClick(ActionEvent event) {
        ContentRouter.loadView("/view/CreateUsersView.fxml");
    }

    private void onChangePasswordClick(ActionEvent event) {
        ContentRouter.loadView("/view/ChangePasswordView.fxml");
    }

    // --- Navigazione Navbar ---

    @FXML
    private void onDashboardClick(ActionEvent event) {
        ContentRouter.loadView("/view/DashboardView.fxml");
    }

    @FXML
    private void onViewIssuesClick(ActionEvent event) {
        ContentRouter.loadView("/view/VisualizzazioneAllIssuesView.fxml");
    }

    @FXML
    private void onViewOwnIssuesClick(ActionEvent event) {
        ContentRouter.loadView("/view/VisualizzazioneOwnIssuesView.fxml");
    }

    @FXML
    private void onNewIssueClick(ActionEvent event) {
        ContentRouter.loadView("/view/InserimentoIssueView.fxml");
    }

    @FXML
    private void onLogoutClick(ActionEvent event) {
        authService.logout();
        try {
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setMinWidth(0);
            stage.setMinHeight(0);
            stage.setMaximized(false);

            SceneManager.switchScene(stage, "/view/LoginView.fxml", "BugBoard - Login", false);

            stage.setResizable(false);

            stage.sizeToScene();

            stage.centerOnScreen();

        } catch (IOException ex) {
            AlertUtil.showError("Errore Logout", "Impossibile tornare alla schermata di login.");
            ex.printStackTrace();
        }
    }
}