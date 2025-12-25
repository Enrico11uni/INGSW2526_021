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

    // metodo base loadView senza parametro
    public static void loadView(String fxmlPath) {
        loadView(fxmlPath, null);
    }

    // Overload del metodo loadView passando un parametro
    public static void loadView(String fxmlPath, Object data) {
        if (contentArea == null) {
            LOGGER.severe("ContentArea non inizializzata!");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(ContentRouter.class.getResource(fxmlPath));
            Parent view = loader.load();

            Object controller = loader.getController();

            initControllerData(controller, data);

            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);

        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, ex, () -> "Errore nel caricamento della vista: " + fxmlPath);
        }
    }

    // Metodo helper privato
    @SuppressWarnings("unchecked")
    private static void initControllerData(Object controller, Object data) {
        if (data != null && controller instanceof DataInitializable) {
            try {
                // Cast e passaggio dati
                ((DataInitializable<Object>) controller).setModel(data);
            } catch (ClassCastException e) {
                // Se i tipi non coincidono (es. passo un Utente a un controller che vuole una Issue)
                LOGGER.warning("Il tipo di dati passato non corrisponde a quello atteso dal controller: " + e.getMessage());
            }
        }
    }

}
