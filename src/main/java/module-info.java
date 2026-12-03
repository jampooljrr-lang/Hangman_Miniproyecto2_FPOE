module com.univalle.hangmangame {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.univalle.hangmangame to javafx.fxml;
    exports com.univalle.hangmangame;
    exports com.univalle.hangmangame.controller;
    opens com.univalle.hangmangame.controller to javafx.fxml;
}