package it.unina.bugboard.controller;

import it.unina.bugboard.util.ContentRouter;
import it.unina.bugboard.util.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainLayoutController {

    private static final Logger LOGGER = Logger.getLogger(MainLayoutController.class.getName());

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize(){
        // Collega il MainLayout al Router
        ContentRouter.setContentArea(contentArea);

        //Carica la vista di default (Dashboard)
        ContentRouter.loadView("/view/DashboardView.fxml");
    }

    @FXML
    private void onDashboardClick(ActionEvent event){
        ContentRouter.loadView("/view/DashboardView.fxml");
    }

    @FXML
    private void onViewAllIssuesClick(ActionEvent event){
        ContentRouter.loadView("/view/VisualizzazioneAllIssuesView.fxml");
    }

    @FXML
    private void onViewOwnIssuesClick(ActionEvent event){
        ContentRouter.loadView("/view/VisualizzazioneOwnIssuesView.fxml");
    }

    @FXML
    private void onInsertIssueClick(ActionEvent event){
        ContentRouter.loadView("/view/InserimentoIssueView.fxml");
    }

    @FXML
    private void onLogoutClick(ActionEvent event){
        try{
            Stage stage = (Stage) contentArea.getScene().getWindow();
            SceneManager.switchScene(stage, "/view/LoginView.fxml", "BugBoard - Login", false);
        } catch(IOException ex){
            LOGGER.log(Level.SEVERE, "Errore durante il logout: impossibile caricare la vista di login.", ex);
        }

    }
}
