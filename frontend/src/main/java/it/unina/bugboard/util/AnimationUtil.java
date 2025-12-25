package it.unina.bugboard.util;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

public class AnimationUtil {

    private AnimationUtil(){}

    public static void playEntranceAnimation(Pane container) {
        if (container != null && !container.getChildren().isEmpty()) {
            Node content = container.getChildren().get(0);

            // 1. Setup Stato Iniziale (Trasparente e piccolo)
            content.setOpacity(0);
            content.setScaleX(0.9);
            content.setScaleY(0.9);

            // 2. Definizione Transizioni
            FadeTransition fade = new FadeTransition(Duration.millis(450), content);
            fade.setFromValue(0);
            fade.setToValue(1);

            ScaleTransition scale = new ScaleTransition(Duration.millis(450), content);
            scale.setFromX(0.9);
            scale.setFromY(0.9);
            scale.setToX(1);
            scale.setToY(1);

            // 3. Esecuzione Parallela
            ParallelTransition transition = new ParallelTransition(fade, scale);
            transition.play();
        }
    }
}