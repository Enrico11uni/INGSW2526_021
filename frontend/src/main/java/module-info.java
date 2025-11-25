module unina.bugboard.frontend {
    // Diciamo a Java che ci servono queste librerie grafiche
    requires javafx.controls;
    requires javafx.fxml;

    // Serve per leggere il JSON (lo userai dopo)
    requires com.fasterxml.jackson.databind;

    // "apriamo" il nostro package a JavaFX per fargli caricare la grafica
    opens unina.bugboard.frontend to javafx.fxml;

    // Esportiamo il package principale per farlo avviare
    exports unina.bugboard.frontend;
}