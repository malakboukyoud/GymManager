
package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/resources/view/Login.fxml")
        );

        Scene scene = new Scene(loader.load());

        // CSS global de l'application
        scene.getStylesheets().add(
            getClass().getResource("/resources/style/app.css").toExternalForm()
        );

        primaryStage.setTitle("GymManager - Connexion");
        primaryStage.setScene(scene);

        primaryStage.setWidth(1200);
        primaryStage.setHeight(750);

        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(650);

        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
