package controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.function.Function;

import dao.PaiementDAO;
import model.Paiement;
import model.SouscriptionReste;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class PaiementController {

    @FXML private TableView<Paiement> table;
    @FXML private TableColumn<Paiement, String> colAdherent, colDate, colMontant, colMode, colStatut;
    @FXML private ComboBox<SouscriptionReste> cbSouscription;
    @FXML private ComboBox<String> cbMode;
    @FXML private TextField tfMontant;
    @FXML private DatePicker dpDate;

    private final PaiementDAO dao = new PaiementDAO();

    @FXML
    private void initialize() {
        colonne(colAdherent, p -> p.adherent());
        colonne(colDate, p -> p.date().toString());
        colonne(colMontant, p -> p.montant() + " DH");
        colonne(colMode, p -> p.mode());
        colonne(colStatut, p -> p.statut());
        cbMode.getItems().addAll("ESPECES", "CARTE", "VIREMENT", "AUTRE");
        cbMode.setValue("ESPECES");
        dpDate.setValue(LocalDate.now());
        actualiser();
    }

    // Dit a chaque colonne quelle valeur afficher
    private void colonne(TableColumn<Paiement, String> col, Function<Paiement, String> valeur) {
        col.setCellValueFactory(d -> new SimpleStringProperty(valeur.apply(d.getValue())));
    }

    private void actualiser() {
        try {
            table.setItems(FXCollections.observableArrayList(dao.findAll()));
            cbSouscription.setItems(FXCollections.observableArrayList(dao.findNonSoldees()));
        } catch (SQLException | NullPointerException e) {
            System.out.println("Base non connectee : " + e.getMessage());
        }
    }

    @FXML
    private void ajouter() {
        SouscriptionReste s = cbSouscription.getValue();
        if (s == null || dpDate.getValue() == null) {
            message("Choisissez une souscription et une date.");
            return;
        }
        try {
            BigDecimal montant = new BigDecimal(tfMontant.getText().trim().replace(',', '.'));
            if (montant.signum() <= 0 || montant.compareTo(s.reste()) > 0) {
                message("Le montant doit être entre 0 et " + s.reste() + " DH.");
                return;
            }
            dao.insert(new Paiement(0, s.id(), "", dpDate.getValue(), montant, cbMode.getValue(), "PAYE"));
            tfMontant.clear();
            actualiser();
        } catch (NumberFormatException e) {
            message("Montant invalide.");
        } catch (SQLException e) {
            message("Erreur base de données : " + e.getMessage());
        }
    }

    private void message(String texte) {
        new Alert(Alert.AlertType.WARNING, texte).showAndWait();
    }
}