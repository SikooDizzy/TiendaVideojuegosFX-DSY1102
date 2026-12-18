module cl.tienda {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.tienda to javafx.fxml;
    opens cl.tienda.controller to javafx.fxml;
    opens cl.tienda.model to javafx.base;

    exports cl.tienda;
    exports cl.tienda.controller;
    exports cl.tienda.model;
    exports cl.tienda.dao;
    exports cl.tienda.repository;
    exports cl.tienda.exception;
}
