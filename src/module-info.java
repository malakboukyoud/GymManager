/**
 * 
 */
/**
 * 
 */

module GymManager_final1 {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    
    exports application;
    
    opens controller to javafx.fxml;
    opens model to javafx.base;
    
}
