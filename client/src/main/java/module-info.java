module com.team04.midproject.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires javafx.swing;
    requires javafx.media;
    requires javafx.graphics;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.rmi;
    requires com.google.gson;

    requires com.team04.midproject.common;

    // UI Components
    opens com.team04.midproject.client.user.view to javafx.fxml;
    exports com.team04.midproject.client.user.view;

    opens com.team04.midproject.client.user.controller to javafx.fxml;
    exports com.team04.midproject.client.user.controller;

    opens com.team04.midproject.client.admin.view to javafx.fxml;
    exports com.team04.midproject.client.admin.view;

    opens com.team04.midproject.client.admin.controller to javafx.fxml;
    exports com.team04.midproject.client.admin.controller;

    opens com.team04.midproject.client.admin to javafx.graphics;
    exports com.team04.midproject.client.admin;
}