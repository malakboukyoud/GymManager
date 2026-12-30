
package controller;

import dao.NotificationDAO;
import model.Notification;
import db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.stream.Collectors;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

public class AlertesController {

    @FXML
    private Label lblNonLues;

    @FXML
    private Label lblTitreListe;

    @FXML
    private Label lblTotal;

    @FXML
    private TextField txtRecherche;

    @FXML
    private VBox listeNotifications;

    @FXML
    private Label lblType;

    @FXML
    private Label lblTitreDetail;

    @FXML
    private Label lblMessageDetail;

    @FXML
    private Label lblDateDetail;

    @FXML
    private Button btnMarquerLue;

    @FXML
    private Button btnArchiver;

    @FXML
    private Button btnSupprimer;

    private Notification notificationSelectionnee;

    private String filtreActuel = "TOUTES";

    private final NotificationDAO dao = new NotificationDAO();


    // ========================================
    // INITIALISATION
    // ========================================

    @FXML
    public void initialize() {

        dao.genererNotifications();

        txtRecherche.textProperty().addListener(
            (observable, ancienneValeur, nouvelleValeur) ->
                afficherNotifications()
        );

        afficherNotifications();
    }


    // ========================================
    // DETERMINER LA CLASSE CSS
    // ========================================

    private String getClasseNotification(String type) {

        if (type == null) {
            return "notification-adherent";
        }

        switch (type.toUpperCase()) {

            case "ADHERENT":
            case "NOUVEL_ADHERENT":
                return "notification-adherent";

            case "EXPIRE":
            case "ABONNEMENT_EXPIRE":
                return "notification-expire";

            case "EXPIRATION_PROCHE":
            case "EXPIRE_BIENTOT":
                return "notification-expire-bientot";

            case "PAIEMENT":
            case "PAIEMENT_EN_ATTENTE":
                return "notification-paiement";

            default:
                return "notification-adherent";
        }
    }


    // ========================================
    // CHARGER LES NOTIFICATIONS
    // ========================================

    private void afficherNotifications() {

        listeNotifications.getChildren().clear();

        List<Notification> notifications = dao.getNotifications();

        String recherche = txtRecherche.getText() == null
                ? ""
                : txtRecherche.getText().trim().toLowerCase();

        List<Notification> resultat = notifications.stream()

            .filter(n -> {

                // FILTRE NON LUES
                if (filtreActuel.equals("NON_LUES") && n.isLu()) {
                    return false;
                }

                // FILTRE IMPORTANTES
                if (filtreActuel.equals("IMPORTANTES")) {

                    String type = n.getType() == null
                            ? ""
                            : n.getType().toUpperCase();

                    boolean importante =
                            type.equals("EXPIRE")
                            || type.equals("PAIEMENT")
                            || type.equals("ABONNEMENT_EXPIRE")
                            || type.equals("PAIEMENT_EN_ATTENTE");

                    if (!importante) {
                        return false;
                    }
                }

                // FILTRE ARCHIVEES
                if (filtreActuel.equals("ARCHIVEES")) {

                    if (!n.isArchive()) {
                        return false;
                    }

                } else {

                    // NE PAS AFFICHER LES ARCHIVEES
                    if (n.isArchive()) {
                        return false;
                    }
                }

                // RECHERCHE
                String titre = n.getTitre() == null
                        ? ""
                        : n.getTitre().toLowerCase();

                String message = n.getMessage() == null
                        ? ""
                        : n.getMessage().toLowerCase();

                return titre.contains(recherche)
                        || message.contains(recherche);

            })

            .collect(Collectors.toList());


        // NOMBRE DE NOTIFICATIONS NON LUES
        int nonLues = (int) notifications.stream()
                .filter(n -> !n.isLu() && !n.isArchive())
                .count();

        lblNonLues.setText(nonLues + " non lues");

        lblTotal.setText(resultat.size() + " alertes");


        // AFFICHER LA LISTE
        for (Notification n : resultat) {
            ajouterNotification(n);
        }


        // AUCUN RESULTAT
        if (resultat.isEmpty()) {

            Label vide = new Label("Aucune notification trouvée.");

            vide.setStyle(
                "-fx-text-fill: #849188;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 25;"
            );

            listeNotifications.getChildren().add(vide);
        }
    }


    // ========================================
    // CREER UNE CARTE NOTIFICATION
    // ========================================

    private void ajouterNotification(Notification n) {

        VBox contenu = new VBox(7);

        // TITRE
        Label titre = new Label(n.getTitre());

        titre.getStyleClass().add("notification-title");


        // MESSAGE
        Label message = new Label(n.getMessage());

        message.setWrapText(true);

        message.getStyleClass().add("notification-message");


        // TYPE
        Label type = new Label(
            n.getType() == null ? "" : n.getType()
        );

        type.getStyleClass().add("notification-type");


        // DATE
        Label date = new Label(
            n.getDateCreation() == null
                ? ""
                : n.getDateCreation().toString().replace("T", " ")
        );

        date.getStyleClass().add("notification-date");


        // AJOUT DES ELEMENTS
        contenu.getChildren().addAll(
            titre,
            message,
            type,
            date
        );


        // CARTE
        HBox carte = new HBox(contenu);

        carte.setPadding(new Insets(15));

        carte.setMaxWidth(Double.MAX_VALUE);

        carte.getStyleClass().add("notification-card");


        // COULEUR DU TITRE SELON LE TYPE
        contenu.getStyleClass().add(
            getClasseNotification(n.getType())
        );


        // NOTIFICATION DEJA LUE
        if (n.isLu()) {
            carte.getStyleClass().add("notification-lue");
        }


        // SELECTIONNER LA NOTIFICATION
        carte.setOnMouseClicked(
            event -> selectionnerNotification(n)
        );


        listeNotifications.getChildren().add(carte);
    }


    // ========================================
    // SELECTIONNER UNE NOTIFICATION
    // ========================================

    private void selectionnerNotification(Notification n) {

        notificationSelectionnee = n;

        lblType.setText(n.getType());

        lblTitreDetail.setText(n.getTitre());

        lblMessageDetail.setText(n.getMessage());

        lblDateDetail.setText(
            n.getDateCreation() == null
                ? "-"
                : n.getDateCreation().toString().replace("T", " ")
        );


        // MARQUER AUTOMATIQUEMENT COMME LUE
        if (!n.isLu()) {

            modifierEtat(n.getId(), "lu", 1);

            n.setLu(true);

            afficherNotifications();
        }
    }


    // ========================================
    // TOUTES LES NOTIFICATIONS
    // ========================================

    @FXML
    private void afficherToutes() {

        filtreActuel = "TOUTES";

        lblTitreListe.setText("Toutes les notifications");

        afficherNotifications();
    }


    // ========================================
    // NOTIFICATIONS NON LUES
    // ========================================

    @FXML
    private void afficherNonLues() {

        filtreActuel = "NON_LUES";

        lblTitreListe.setText("Notifications non lues");

        afficherNotifications();
    }


    // ========================================
    // NOTIFICATIONS IMPORTANTES
    // ========================================

    @FXML
    private void afficherImportantes() {

        filtreActuel = "IMPORTANTES";

        lblTitreListe.setText("Notifications importantes");

        afficherNotifications();
    }


    // ========================================
    // NOTIFICATIONS ARCHIVEES
    // ========================================

    @FXML
    private void afficherArchivees() {

        filtreActuel = "ARCHIVEES";

        lblTitreListe.setText("Notifications archivées");

        afficherNotifications();
    }


    // ========================================
    // MARQUER COMME LUE
    // ========================================

    @FXML
    private void marquerCommeLue() {

        if (notificationSelectionnee == null) {
            return;
        }

        modifierEtat(notificationSelectionnee.getId(), "lu", 1);

        notificationSelectionnee.setLu(true);

        afficherNotifications();
    }


    // ========================================
    // ARCHIVER UNE NOTIFICATION
    // ========================================

    @FXML
    private void archiverNotification() {

        if (notificationSelectionnee == null) {
            return;
        }

        modifierEtat(
            notificationSelectionnee.getId(),
            "archive",
            1
        );

        notificationSelectionnee.setArchive(true);

        notificationSelectionnee = null;

        viderDetails();

        afficherNotifications();
    }


    // ========================================
    // SUPPRIMER UNE NOTIFICATION
    // ========================================

    @FXML
    private void supprimerNotification() {

        if (notificationSelectionnee == null) {
            return;
        }

        String sql = "DELETE FROM notifications WHERE id = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();

            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, notificationSelectionnee.getId());

            ps.executeUpdate();

            notificationSelectionnee = null;

            viderDetails();

            afficherNotifications();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }


    // ========================================
    // MODIFIER ETAT DANS MYSQL
    // ========================================

    private void modifierEtat(int id, String colonne, int valeur) {

        // AUTORISER UNIQUEMENT CES DEUX COLONNES
        if (!colonne.equals("lu") && !colonne.equals("archive")) {
            return;
        }

        String sql = "UPDATE notifications SET "
                + colonne + " = ? WHERE id = ?";

        try (
            Connection conn = DatabaseConnection.getConnection();

            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, valeur);

            ps.setInt(2, id);

            ps.executeUpdate();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }


    // ========================================
    // VIDER LES DETAILS
    // ========================================

    private void viderDetails() {

        lblType.setText("Notification");

        lblTitreDetail.setText("Sélectionnez une notification");

        lblMessageDetail.setText("Les détails apparaîtront ici.");

        lblDateDetail.setText("-");
    }

}
