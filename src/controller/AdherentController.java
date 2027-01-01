package controller;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.function.Function;

import dao.AdherentDAO;
import model.Adherent;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class AdherentController {

    @FXML private Label lblTotal, lblActifs, lblInactifs;
    @FXML private TextField tfRecherche, tfNom, tfPrenom, tfTelephone, tfEmail, tfAdresse, tfNotes;
    @FXML private DatePicker dpNaissance;
    @FXML private ComboBox<String> cbStatut;
    @FXML private TableView<Adherent> table;
    @FXML private TableColumn<Adherent, String> colNom, colPrenom, colTelephone, colEmail, colStatut;

    private final AdherentDAO dao = new AdherentDAO();
    private FilteredList<Adherent> filtres;

    @FXML
    private void initialize() {
        colonne(colNom, a -> a.nom());
        colonne(colPrenom, a -> a.prenom());
        colonne(colTelephone, a -> a.telephone());
        colonne(colEmail, a -> a.email());
        colonne(colStatut, a -> a.statut());
        cbStatut.getItems().addAll("ACTIF", "INACTIF");
        cbStatut.setValue("ACTIF");
        // Un clic sur une ligne remplit le formulaire
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, a) -> remplir(a));
        tfRecherche.textProperty().addListener((obs, ancien, texte) -> filtrer());
        actualiser();
    }

    private void colonne(TableColumn<Adherent, String> col, Function<Adherent, String> valeur) {
        col.setCellValueFactory(d -> new SimpleStringProperty(valeur.apply(d.getValue())));
    }

    private void actualiser() {
        try {
            List<Adherent> liste = dao.findAll();
            filtres = new FilteredList<>(FXCollections.observableArrayList(liste));
            table.setItems(filtres);
            filtrer();
            long actifs = liste.stream().filter(a -> a.statut().equals("ACTIF")).count();
            lblTotal.setText(String.valueOf(liste.size()));
            lblActifs.setText(String.valueOf(actifs));
            lblInactifs.setText(String.valueOf(liste.size() - actifs));
        } catch (SQLException | NullPointerException e) {
            System.out.println("Base non connectee : " + e.getMessage());
        }
    }

    private void filtrer() {
        if (filtres == null) return;
        String t = tfRecherche.getText().toLowerCase();
        filtres.setPredicate(a -> (a.nom() + " " + a.prenom()).toLowerCase().contains(t));
    }

    private void remplir(Adherent a) {
        if (a == null) return;
        tfNom.setText(a.nom());
        tfPrenom.setText(a.prenom());
        tfTelephone.setText(a.telephone());
        tfEmail.setText(a.email());
        tfAdresse.setText(a.adresse());
        dpNaissance.setValue(a.naissance());
        cbStatut.setValue(a.statut());
        tfNotes.setText(a.notes());
    }

    private Adherent lireFormulaire(int id) {
        return new Adherent(id, texte(tfNom), texte(tfPrenom), texte(tfTelephone), texte(tfEmail),
                texte(tfAdresse), dpNaissance.getValue(), cbStatut.getValue(), texte(tfNotes));
    }

    // Champ vide = null (important : email est UNIQUE dans la base)
    private String texte(TextField champ) {
        String t = champ.getText();
        return t == null || t.isBlank() ? null : t.trim();
    }

    @FXML
    private void ajouter() {
        enregistrer(lireFormulaire(0), true);
    }

    @FXML
    private void modifier() {
        Adherent choisi = table.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            alerte("Sélectionnez un adhérent.");
            return;
        }
        enregistrer(lireFormulaire(choisi.id()), false);
    }

    private void enregistrer(Adherent a, boolean nouveau) {
        if (a.nom() == null || a.prenom() == null) {
            alerte("Le nom et le prénom sont obligatoires.");
            return;
        }
        try {
            if (nouveau) dao.insert(a); else dao.update(a);
            vider();
            actualiser();
        } catch (SQLIntegrityConstraintViolationException e) {
            alerte("Cet email existe déjà.");
        } catch (SQLException e) {
            alerte(e.getMessage());
        }
    }

    @FXML
    private void supprimer() {
        Adherent choisi = table.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            alerte("Sélectionnez un adhérent.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer " + choisi.nom() + " ?");
        styliser(confirmation);
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            dao.delete(choisi.id());
            vider();
            actualiser();
        } catch (SQLIntegrityConstraintViolationException e) {
            alerte("Cet adhérent a des souscriptions. Mettez son statut à INACTIF.");
        } catch (SQLException e) {
            alerte(e.getMessage());
        }
    }

    @FXML
    private void vider() {
        for (TextField champ : new TextField[] {tfNom, tfPrenom, tfTelephone, tfEmail, tfAdresse, tfNotes}) {
            champ.clear();
        }
        dpNaissance.setValue(null);
        cbStatut.setValue("ACTIF");
        table.getSelectionModel().clearSelection();
    }

    private void alerte(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message);
        styliser(alert);
        alert.showAndWait();
    }

    private void styliser(Alert alert) {
        DialogPane pane = alert.getDialogPane();
        pane.getStylesheets().add(getClass().getResource("/resources/style/style.css").toExternalForm());
        pane.getStyleClass().add("gym-alert");
    }
}