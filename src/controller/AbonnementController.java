
package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import db.DatabaseConnection;
import model.Souscription;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.stage.Stage;
import javafx.scene.control.DialogPane;
import dao.NotificationDAO;

public class AbonnementController {

    // TABLEAU
    @FXML private TableView<Souscription> table;
    @FXML private TableColumn<Souscription, String> refCol;
    @FXML private TableColumn<Souscription, String> adherentCol;
    @FXML private TableColumn<Souscription, String> typeCol;
    @FXML private TableColumn<Souscription, String> debutCol;
    @FXML private TableColumn<Souscription, String> finCol;
    @FXML private TableColumn<Souscription, String> prixCol;
    @FXML private TableColumn<Souscription, String> statutCol;

    // STATISTIQUES
    @FXML private Label lblTotal;
    @FXML private Label lblActifs;
    @FXML private Label lblExpires;

    @FXML
    public void initialize() {
        System.out.println("TEST INITIALIZE ABONNEMENT");

        configurerTableau();
        chargerSouscriptions();

        NotificationDAO notificationDAO = new NotificationDAO();
        notificationDAO.genererNotifications();
    }

    // CONFIGURATION DU TABLEAU
    private void configurerTableau() {
        refCol.setCellValueFactory(new PropertyValueFactory<>("reference"));
        adherentCol.setCellValueFactory(new PropertyValueFactory<>("adherent"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        debutCol.setCellValueFactory(new PropertyValueFactory<>("dateDebut"));
        finCol.setCellValueFactory(new PropertyValueFactory<>("dateFin"));
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prix"));
        statutCol.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }

    // CHARGER LES SOUSCRIPTIONS

private void chargerSouscriptions() {

    ObservableList<Souscription> liste =
            FXCollections.observableArrayList();

    String sql =
            "SELECT s.id, " +
            "CONCAT(a.nom, ' ', a.prenom) AS adherent, " +
            "ab.nom AS type_abonnement, " +
            "s.date_debut, s.date_fin, s.montant, s.statut " +
            "FROM souscriptions s " +
            "LEFT JOIN adherents a ON s.adherent_id = a.id " +
            "LEFT JOIN abonnements ab ON s.abonnement_id = ab.id " +
            "ORDER BY s.id DESC";

    try (Connection conn = DatabaseConnection.getConnection()) {

        if (conn == null) {
            System.out.println("Connexion impossible !");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");
                String adherent = rs.getString("adherent");
                String type = rs.getString("type_abonnement");
                String debut = rs.getString("date_debut");
                String fin = rs.getString("date_fin");

                java.math.BigDecimal montant =
                        rs.getBigDecimal("montant");

                String prix = montant != null
                        ? montant.toString() + " DH"
                        : "0 DH";

                String statut = rs.getString("statut");

                liste.add(new Souscription(
                        id, adherent, type,
                        debut, fin, prix, statut
                ));
            }
        }

        System.out.println("Souscriptions récupérées : " + liste.size());

        table.setItems(liste);
        actualiserStatistiques(liste);

    } catch (SQLException e) {
        e.printStackTrace();
    }
}

    // STATISTIQUES
    private void actualiserStatistiques(ObservableList<Souscription> liste) {

        int total = liste.size();
        int actifs = 0;
        int expires = 0;

        LocalDate aujourdHui = LocalDate.now();

        for (Souscription s : liste) {

            boolean dateExpiree = false;

            try {
                dateExpiree = s.getDateFin() != null
                        && LocalDate.parse(s.getDateFin()).isBefore(aujourdHui);
            } catch (Exception e) {
                dateExpiree = false;
            }

            if ("EN_COURS".equals(s.getStatut()) && !dateExpiree) {
                actifs++;
            } else if ("TERMINE".equals(s.getStatut()) || dateExpiree) {
                expires++;
            }
        }

        lblTotal.setText(String.valueOf(total));
        lblActifs.setText(String.valueOf(actifs));
        lblExpires.setText(String.valueOf(expires));
    }

    // AJOUTER UNE SOUSCRIPTION
    @FXML
    private void add() {

        System.out.println("Bouton Ajouter cliqué !");

        ComboBox<AdherentOption> adherentBox = new ComboBox<>();
        ComboBox<AbonnementOption> abonnementBox = new ComboBox<>();

        chargerAdherents(adherentBox);
        chargerTypesAbonnement(abonnementBox);

        adherentBox.setPromptText("Choisir un adhérent");
        abonnementBox.setPromptText("Choisir un abonnement");

        adherentBox.setPrefWidth(250);
        abonnementBox.setPrefWidth(250);

        if (adherentBox.getItems().isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucun adhérent",
                    "Ajoute d'abord un adhérent actif dans la page Adhérents.");
            return;
        }

        if (abonnementBox.getItems().isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucun abonnement",
                    "Vérifie que les types d'abonnements existent et sont actifs.");
            return;
        }

        DatePicker dateDebut = new DatePicker(LocalDate.now());
        DatePicker dateFin = new DatePicker();
        dateFin.setDisable(true);

        TextField montantField = new TextField();
        montantField.setPromptText("Montant en DH");

        // Calcul automatique
        abonnementBox.setOnAction(e -> calculerDateFin(
                abonnementBox, dateDebut, dateFin, montantField
        ));

        dateDebut.setOnAction(e -> calculerDateFin(
                abonnementBox, dateDebut, dateFin, montantField
        ));

        // FORMULAIRE
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(18);
        grid.setPadding(new Insets(20));
        grid.getStyleClass().add("subscription-form");

        adherentBox.getStyleClass().add("form-combo");
        abonnementBox.getStyleClass().add("form-combo");
        dateDebut.getStyleClass().add("form-date");
        dateFin.getStyleClass().add("form-date");
        montantField.getStyleClass().add("form-input");

        grid.add(new Label("Adhérent"), 0, 0);
        grid.add(adherentBox, 1, 0);

        grid.add(new Label("Type d'abonnement"), 0, 1);
        grid.add(abonnementBox, 1, 1);

        grid.add(new Label("Date de début"), 0, 2);
        grid.add(dateDebut, 1, 2);

        grid.add(new Label("Date de fin"), 0, 3);
        grid.add(dateFin, 1, 3);

        grid.add(new Label("Montant (DH)"), 0, 4);
        grid.add(montantField, 1, 4);

        // DIALOGUE
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle souscription");
        dialog.setHeaderText("Enregistrer une nouvelle souscription");

        dialog.getDialogPane().getStyleClass().add("subscription-dialog");

        try {
            dialog.getDialogPane().getStylesheets().add(
                    getClass().getResource("/resources/style/app.css").toExternalForm()
            );
        } catch (Exception e) {
            System.out.println("CSS du dialogue non chargé.");
        }

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL
        );

        Button btnOK = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        Button btnCancel = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);

        btnOK.setText("Enregistrer");
        btnCancel.setText("Annuler");

        btnOK.getStyleClass().add("primary-button");
        btnCancel.getStyleClass().add("secondary-button");

        Optional<ButtonType> resultat = dialog.showAndWait();

        if (!resultat.isPresent() || resultat.get() != ButtonType.OK) {
            return;
        }

        // VALIDATION
        if (adherentBox.getValue() == null
                || abonnementBox.getValue() == null
                || dateDebut.getValue() == null
                || dateFin.getValue() == null
                || montantField.getText().trim().isEmpty()) {

            afficherAlerte(Alert.AlertType.WARNING, "Champs obligatoires",
                    "Veuillez remplir tous les champs.");
            return;
        }

        try {
            double montant = Double.parseDouble(
                    montantField.getText().trim().replace(",", ".")
            );

            if (montant <= 0) {
                throw new NumberFormatException();
            }

            if (dateFin.getValue().isBefore(dateDebut.getValue())) {
                afficherAlerte(Alert.AlertType.WARNING, "Dates invalides",
                        "La date de fin doit être après la date de début.");
                return;
            }

            enregistrerSouscription(
                    adherentBox.getValue().id,
                    abonnementBox.getValue().id,
                    dateDebut.getValue(),
                    dateFin.getValue(),
                    montant
            );

        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.WARNING, "Montant invalide",
                    "Saisis un montant numérique positif.");
        }
    }

    private void calculerDateFin(
            ComboBox<AbonnementOption> abonnementBox,
            DatePicker dateDebut,
            DatePicker dateFin,
            TextField montantField) {

        AbonnementOption choix = abonnementBox.getValue();

        if (choix != null && dateDebut.getValue() != null) {
            dateFin.setValue(dateDebut.getValue().plusMonths(choix.dureeMois));
            montantField.setText(String.valueOf(choix.prix));
        }
    }

    // CHARGER LES ADHERENTS
    private void chargerAdherents(ComboBox<AdherentOption> combo) {

        String sql = "SELECT id, nom, prenom FROM adherents " +
                     "WHERE statut = 'ACTIF' ORDER BY nom";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) return;

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    combo.getItems().add(new AdherentOption(
                            rs.getInt("id"),
                            rs.getString("nom") + " " + rs.getString("prenom")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            afficherAlerte(Alert.AlertType.ERROR, "Erreur SQL",
                    "Impossible de charger les adhérents : " + e.getMessage());
        }
    }

    // CHARGER LES TYPES D'ABONNEMENTS
    private void chargerTypesAbonnement(ComboBox<AbonnementOption> combo) {

        String sql = "SELECT id, nom, duree_mois, prix FROM abonnements " +
                     "WHERE actif = 1 ORDER BY prix";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) return;

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    combo.getItems().add(new AbonnementOption(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getInt("duree_mois"),
                            rs.getDouble("prix")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            afficherAlerte(Alert.AlertType.ERROR, "Erreur SQL",
                    "Impossible de charger les abonnements : " + e.getMessage());
        }
    }

    // ENREGISTRER DANS MYSQL
    private void enregistrerSouscription(
            int adherentId,
            int abonnementId,
            LocalDate debut,
            LocalDate fin,
            double montant) {

        String sql = "INSERT INTO souscriptions " +
                "(adherent_id, abonnement_id, date_debut, date_fin, statut, montant) " +
                "VALUES (?, ?, ?, ?, 'EN_COURS', ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur",
                        "Connexion à la base de données impossible.");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, adherentId);
                ps.setInt(2, abonnementId);
                ps.setDate(3, java.sql.Date.valueOf(debut));
                ps.setDate(4, java.sql.Date.valueOf(fin));
                ps.setDouble(5, montant);

                ps.executeUpdate();

                afficherAlerte(Alert.AlertType.INFORMATION, "Succès",
                        "La souscription a été ajoutée avec succès.");

                chargerSouscriptions();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            afficherAlerte(Alert.AlertType.ERROR, "Erreur SQL",
                    "Impossible d'enregistrer : " + e.getMessage());
        }
    }

    // SUPPRIMER
    @FXML
    private void delete() {

        Souscription selection =
                table.getSelectionModel().getSelectedItem();

        if (selection == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Attention",
                    "Veuillez sélectionner une souscription.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        styliserAlerte(confirmation);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer la souscription ?");
        confirmation.setContentText(
                "Voulez-vous vraiment supprimer " + selection.getReference() + " ?"
        );

        Optional<ButtonType> resultat = confirmation.showAndWait();

        if (resultat.isPresent() && resultat.get() == ButtonType.OK) {

            String sql = "DELETE FROM souscriptions WHERE id = ?";

            try (Connection conn = DatabaseConnection.getConnection()) {

                if (conn == null) return;

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, selection.getId());
                    ps.executeUpdate();

                    afficherAlerte(Alert.AlertType.INFORMATION, "Succès",
                            "Souscription supprimée.");

                    chargerSouscriptions();
                }

            } catch (SQLException e) {
                e.printStackTrace();
                afficherAlerte(Alert.AlertType.ERROR, "Erreur SQL",
                        "Impossible de supprimer : " + e.getMessage());
            }
        }
    }

    // RETOUR AU TABLEAU DE BORD
    @FXML
    private void back() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/resources/view/Dashboard.fxml")
            );

            Parent root = loader.load();

            Stage stage = (Stage) table.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("GymManager - Tableau de bord");
            stage.centerOnScreen();

        } catch (Exception e) {
            e.printStackTrace();
            afficherAlerte(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir le tableau de bord : " + e.getMessage());
        }
    }

    // ALERTES
 // ALERTES PERSONNALISÉES
    private void afficherAlerte(
            Alert.AlertType type, String titre, String message) {

        Alert alert = new Alert(type);

        alert.setTitle("GymManager");
        alert.setHeaderText(titre);
        alert.setContentText(message);

        styliserAlerte(alert);

        alert.showAndWait();
    }

    // STYLE CSS DES ALERTES
    private void styliserAlerte(Alert alert) {

        DialogPane pane = alert.getDialogPane();

        pane.getStylesheets().add(
            getClass().getResource("/resources/style/app.css").toExternalForm()
        );

        pane.getStyleClass().add("gym-alert");
    }
    // OPTION ADHERENT
    private static class AdherentOption {
        private int id;
        private String nom;

        public AdherentOption(int id, String nom) {
            this.id = id;
            this.nom = nom;
        }

        @Override
        public String toString() {
            return nom;
        }
    }

    // OPTION ABONNEMENT
    private static class AbonnementOption {
        private int id;
        private String nom;
        private int dureeMois;
        private double prix;

        public AbonnementOption(int id, String nom, int dureeMois, double prix) {
            this.id = id;
            this.nom = nom;
            this.dureeMois = dureeMois;
            this.prix = prix;
        }

        @Override
        public String toString() {
            return nom + " - " + prix + " DH";
        }
    }
}
