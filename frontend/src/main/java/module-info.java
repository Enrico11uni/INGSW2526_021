module bugboard {
    requires javafx.controls;
    requires javafx.fxml;

    requires MaterialFX;

    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    requires java.net.http;
    requires java.logging;
    requires javafx.graphics;

    opens it.unina.bugboard to javafx.fxml;

    opens it.unina.bugboard.controller to javafx.fxml;

    opens it.unina.bugboard.model to com.fasterxml.jackson.databind;

    exports it.unina.bugboard;
}