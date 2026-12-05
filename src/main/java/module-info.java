module com.ihec.l2bi1.sauvepanier {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.ihec.l2bi1.sauvepanier to javafx.fxml;
    exports com.ihec.l2bi1.sauvepanier;
}