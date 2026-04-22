module com.example.addressbook {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.studytimer to javafx.fxml, javafx.graphics;
    opens com.studytimer.controller to javafx.fxml;

    exports com.studytimer;
}