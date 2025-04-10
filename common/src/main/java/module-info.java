module com.team04.midproject.common {
    exports service;
    exports model;
    requires java.rmi;
    requires com.google.gson;
    opens model to com.google.gson;
    requires javafx.controls;
    requires java.desktop;
}