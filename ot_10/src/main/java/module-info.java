module com.example.ot_10 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.ot_10 to javafx.fxml;
    exports com.example.ot_10;
}