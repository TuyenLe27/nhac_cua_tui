// src/main/java/module-info.java
module com.example.nhaccuatui {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.sql;
    requires org.kordamp.bootstrapfx.core;
    requires jbcrypt;
    requires java.desktop;
    requires javafx.web;

    // MỞ CHO FXML TRUY CẬP CONTROLLER
    opens com.example.nhaccuatui.controller to javafx.fxml;
    opens com.example.nhaccuatui to javafx.fxml;

    exports com.example.nhaccuatui;
}