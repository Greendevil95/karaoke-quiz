module com.example.karaoke {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires javafx.media;

    requires atlantafx.base;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;
    requires org.kordamp.ikonli.materialdesign2;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;

    requires java.sql;
    requires java.prefs;

    opens com.example.karaoke to javafx.fxml;
    opens com.example.karaoke.controller to javafx.fxml;
    opens com.example.karaoke.model to javafx.base;
    exports com.example.karaoke;
}
