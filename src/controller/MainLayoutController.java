package controller;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;

public class MainLayoutController {

    @FXML private BorderPane root;
    @FXML private Button btnDashboard, btnAdherents, btnAbonnements, btnPaiements, btnAlertes;

    @FXML private void initialize() { ouvrirDashboard(); }

    @FXML private void ouvrirDashboard() { ouvrir("Dashboard", btnDashboard); }
    @FXML private void ouvrirAdherents() { ouvrir("Adherent", btnAdherents); }
    @FXML private void ouvrirAbonnements() { ouvrir("Abonnement", btnAbonnements); }
    @FXML private void ouvrirPaiements() { ouvrir("Paiement", btnPaiements); }
    @FXML private void ouvrirAlertes() { ouvrir("Alertes", btnAlertes); }

    @FXML
    private void deconnecter() {
        Alert alerte = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vous déconnecter ?");
        if (alerte.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            Parent login = FXMLLoader.load(getClass().getResource("/resources/view/Login.fxml"));
            root.getScene().setRoot(login);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void ouvrir(String nom, Button bouton) {
        for (Button b : new Button[] { btnDashboard, btnAdherents, btnAbonnements, btnPaiements, btnAlertes }) {
            b.getStyleClass().remove("active");
        }
        bouton.getStyleClass().add("active");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/view/" + nom + ".fxml"));
            Parent page = loader.load();

            // connecter les boutons du Dashboard
            if (loader.getController() instanceof DashboardController dashboard) {
                dashboard.setNavigationHandler(this::naviguer);
            }
            // cacher l'ancien menu de la page
            if (page instanceof BorderPane bp) {
                bp.setLeft(null);
            }
            root.setCenter(page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void naviguer(String destination) {
        switch (destination) {
            case "adherents", "addMember" -> ouvrirAdherents();
            case "abonnements" -> ouvrirAbonnements();
            case "paiements", "addPayment" -> ouvrirPaiements();
            case "alertes" -> ouvrirAlertes();
            case "logout" -> deconnecter();
            default -> ouvrirDashboard();
        }
    }
}