module com.example.ot_databazebs {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.ot_databazebs to javafx.fxml;
    exports com.example.ot_databazebs;
}