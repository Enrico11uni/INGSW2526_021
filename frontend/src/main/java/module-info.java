module bugboard {
    // Diciamo a Java che ci servono queste librerie grafiche
    requires javafx.controls;
    requires javafx.fxml;

    requires MaterialFX;

    // Serve per leggere il JSON (lo userai dopo)
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    requires java.net.http;

    // "apriamo" il nostro package a JavaFX per fargli caricare la grafica
    opens it.unina.bugboard to javafx.fxml;

    opens it.unina.bugboard.controller to javafx.fxml;

    opens it.unina.bugboard.model to com.fasterxml.jackson.databind;

    // Esportiamo il package principale per farlo avviare
    exports it.unina.bugboard;
}