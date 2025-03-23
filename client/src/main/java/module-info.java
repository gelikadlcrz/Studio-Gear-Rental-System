module com.team04.midproject.client {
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

//    user controllers
    exports com.team04.midproject.client.user.controller;
    opens com.team04.midproject.client.user.controller to javafx.fxml;
    exports com.team04.midproject.client.user.model;
    opens com.team04.midproject.client.user.model to javafx.fxml;
    exports com.team04.midproject.client.user.view;
    opens com.team04.midproject.client.user.view to javafx.fxml;



    requires com.team04.midproject.common;

    // Open specific packages to JavaFX
    opens com.team04.midproject.client to javafx.fxml;


    exports com.team04.midproject.client.user;
}
