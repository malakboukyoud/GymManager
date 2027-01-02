package controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import dao.NotificationDAO;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Shear;

public class MainLayoutController {

    @FXML private BorderPane root;
    @FXML private Button btnDashboard, btnAdherents, btnAbonnements, btnPaiements, btnAlertes;

    @FXML private void initialize() { ouvrirDashboard(); }

    // Dashboard : cloche + Admin. Autres pages : retour + titre
    private void changerBarre(String nom) {
        HBox barre = (HBox) root.getTop();
        barre.getStyleClass().remove("sport-header");
        if (nom.equals("Dashboard")) {
            barreSport(barre);
            return;
        }
        Button retour = new Button("← Tableau de bord");
        retour.getStyleClass().add("secondary-button");
        retour.setOnAction(e -> ouvrirDashboard());

        Label titre = new Label(switch (nom) {
            case "Adherent" -> "Gestion des adhérents";
            case "Abonnement" -> "Gestion des abonnements";
            case "Paiement" -> "Gestion des paiements";
            default -> "Notifications";
        });
        titre.getStyleClass().add("page-title");

        barre.setAlignment(Pos.CENTER_LEFT);
        barre.getChildren().setAll(retour, titre);
    }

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

    // Barre "sport" du Dashboard
    private void barreSport(HBox barre) {
        Label titre = new Label("Salut Admin, prêt pour la séance ?");
        titre.getStyleClass().add("sport-title");

        String jour = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRANCE));
        Label date = new Label(jour.substring(0, 1).toUpperCase() + jour.substring(1));
        date.getStyleClass().add("sport-date");

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        SVGPath icone = new SVGPath();
        icone.setContent("M12 2a6 6 0 0 0-6 6v4l-2 4v1h16v-1l-2-4V8a6 6 0 0 0-6-6z"
                + "M10 19a2 2 0 0 0 4 0z");
        icone.getStyleClass().add("sport-icon");
        Button cloche = new Button();
        cloche.setGraphic(icone);
        cloche.getStyleClass().add("sport-bell");
        cloche.setOnAction(e -> ouvrirAlertes());
        StackPane zoneCloche = new StackPane(cloche);

        // nombre de notifications non lues
        long nonLues = new NotificationDAO().getNotifications().stream()
                .filter(n -> !n.isLu() && !n.isArchive()).count();
        if (nonLues > 0) {
            Label badge = new Label(Long.toString(nonLues));
            badge.getStyleClass().add("sport-badge");
            badge.setMouseTransparent(true);
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            zoneCloche.getChildren().add(badge);
        }

        Label avatar = new Label("A");
        avatar.getStyleClass().add("sport-avatar");
        Label nom = new Label("Admin");
        nom.getStyleClass().add("sport-user");

        barre.getStyleClass().add("sport-header");
        barre.setAlignment(Pos.CENTER_LEFT);
        barre.getChildren().setAll(new VBox(2, titre, date), espace,
                bande("sport-stripe"), bande("sport-stripe-fine"),
                zoneCloche, avatar, nom);
    }

    // bande inclinee decorative
    private Region bande(String style) {
        Region r = new Region();
        r.getStyleClass().add(style);
        r.getTransforms().add(new Shear(-0.45, 0));
        return r;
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
                if (nom.equals("Abonnement")) {
                    bp.setTop(null); // ancien header de la page
                }
            }
            // cacher l'ancien titre pour ne pas l'afficher deux fois
            Node ancienTitre = page.lookup(".page-title");
            if (ancienTitre != null) {
                ancienTitre.setVisible(false);
                ancienTitre.setManaged(false);
            }
            changerBarre(nom);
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