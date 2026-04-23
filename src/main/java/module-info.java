module org.example.mydatabaseapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports com.gradebook.main;

    opens org.example.mydatabaseapp to javafx.fxml;
    opens com.gradebook.controller to javafx.fxml;
    opens com.gradebook.model to javafx.fxml, javafx.base;
    opens com.gradebook.dao to javafx.fxml;

    exports org.example.mydatabaseapp;
}