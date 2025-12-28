package it.unina.bugboard.util;

import javafx.util.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import io.github.palexdev.materialfx.controls.MFXProgressSpinner;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ContentRouter {

    private static final Logger LOGGER = Logger.getLogger(ContentRouter.class.getName());
    private static StackPane contentArea;
    private static final Set<String> warmedViews = ConcurrentHashMap.newKeySet();
    // set di views che necessitano di rotellina di caricamento
    private static final Set<String> delayedViews = Set.of(
            "/view/VisualizzazioneAllIssuesView.fxml",
            "/view/VisualizzazioneOwnIssuesView.fxml",
            "/view/InserimentoIssueView.fxml");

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

        // mostra in primo luogo uno spinner di caricamento mfx
        showLoadingSpinner();

        // crea un task per caricare l'fxml in background (in un thread separato)
        Task<FXMLLoader> loadTask = new Task<>(){
            @Override
            protected FXMLLoader call() throws Exception{
                FXMLLoader loader = new FXMLLoader(ContentRouter.class.getResource(fxmlPath));
                loader.load(); // causa principale di lag
                return loader;
            }
        };

        loadTask.setOnSucceeded(event -> {
            FXMLLoader loader = loadTask.getValue();
            Parent view = loader.getRoot();
            Object controller = loader.getController();
            initControllerData(controller, data);

            Runnable swap = () -> {
                contentArea.getChildren().setAll(view);
                warmedViews.add(fxmlPath);
            };

            boolean needsDelayedEntrance = delayedViews.contains(fxmlPath) && !warmedViews.contains(fxmlPath);
            if (needsDelayedEntrance) {
                PauseTransition delay = new PauseTransition(Duration.millis(500));
                delay.setOnFinished(e -> Platform.runLater(swap));
                delay.play();
            } else {
                swap.run();
            }
        });

        loadTask.setOnFailed(event -> {
            Throwable ex = loadTask.getException();
            LOGGER.severe("Errore caricamento vista " + fxmlPath + ": " + ex);
        });

        Thread thread = new Thread(loadTask);
        thread.setDaemon(true);
        thread.start();
    }

    // metodo mostra rotellina di caricamento
    private static void showLoadingSpinner() {
        MFXProgressSpinner spinner = new MFXProgressSpinner();
        spinner.setPrefSize(50, 50);

        VBox centeringBox = new VBox(spinner);
        centeringBox.setAlignment(Pos.CENTER);
        centeringBox.setStyle("-fx-background-color: transparent;");

        contentArea.getChildren().clear();
        contentArea.getChildren().add(centeringBox);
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
