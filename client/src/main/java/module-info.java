module com.team04.midproject.client {
    requires javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.rmi;

    requires com.team04.midproject.common;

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