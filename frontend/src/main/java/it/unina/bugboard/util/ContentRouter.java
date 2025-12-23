package it.unina.bugboard.util;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

public class ContentRouter {

    private static final Logger LOGGER = Logger.getLogger(ContentRouter.class.getName());
    private static StackPane contentArea;

    private ContentRouter() {}

    public static void setContentArea(StackPane area){
        contentArea = area;
    }

    public static void loadView(String fxmlPath){
        if(contentArea == null){
            return;
        }

        try{
            FXMLLoader loader = new FXMLLoader(ContentRouter.class.getResource(fxmlPath));
            Parent view = loader.load();

            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
        } catch(IOException ex){
            LOGGER.log(Level.SEVERE, "Errore nel caricamento della vista: "+fxmlPath, ex);
        }
    }


}
