
package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import db.DatabaseConnection;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField txtIdentifiant;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMessage;

    // AUTHENTIFICATION
    @FXML
    private void handleLogin() {

        String identifiant = txtIdentifiant.getText().trim();
        String password = txtPassword.getText();

        // Vérification des champs vides
        if (identifiant.isEmpty() || password.isEmpty()) {
            afficherMessage(
                "Veuillez remplir tous les champs.",
                "warning"
            );
            return;
        }

        String sql = "SELECT * FROM administrateur "
                   + "WHERE identifiant = ? AND mot_de_passe = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                afficherMessage(
                    "Impossible de contacter la base de données.",
                    "error"
                );
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, identifiant);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        System.out.println("Administrateur connecté.");

                        // Ouvrir directement la page Notifications
                        ouvrirPageAlertes();

                    } else {

                        afficherMessage(
                            "Identifiant ou mot de passe incorrect.",
                            "error"
                        );
                    }
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            afficherMessage(
                "Une erreur est survenue lors de la connexion.",
                "error"
            );
        }
    }

    // NAVIGATION VERS ALERTES
    private void ouvrirPageAlertes() {

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/resources/view/Abonnement.fxml"
                )
            );

            Parent root = loader.load();

            Stage stage = (Stage) txtIdentifiant
                    .getScene()
                    .getWindow();

            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                getClass().getResource(
                    "/resources/style/app.css"
                ).toExternalForm()
            );

            stage.setScene(scene);
            stage.setTitle("GymManager - Notifications");
            stage.centerOnScreen();
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            afficherMessage(
                "Impossible d'ouvrir la page d'Alertes.",
                "error"
            );
        }
    }

    // AFFICHAGE DES MESSAGES DANS LOGIN
    private void afficherMessage(String message, String type) {

        lblMessage.setText(message);

        lblMessage.getStyleClass().removeAll(
            "error", "success", "warning"
        );

        lblMessage.getStyleClass().add(type);

        lblMessage.setVisible(true);
        lblMessage.setManaged(true);
    }
}
