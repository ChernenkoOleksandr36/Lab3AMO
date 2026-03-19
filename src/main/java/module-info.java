module org.example.lab3amo {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.lab3amo to javafx.fxml;
    exports org.example.lab3amo;
}