package controller;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import db.DatabaseConnection;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class DashboardController {
    public record Member(String name, String plan, String date, String status) {}
    public record Notice(String title, String detail, boolean expired) {}

    @FXML private Label dateLabel, adherentsCount, abonnementsCount, revenusCount, renewCount, revenueTotal;
    @FXML private ComboBox<Integer> yearSelector;
    @FXML private BarChart<String, Number> revenueChart;
    @FXML private VBox alertList;
    @FXML private TableView<Member> membersTable;
    @FXML private TableColumn<Member, String> nameColumn, planColumn, dateColumn, statusColumn;
    private Map<Integer, List<Number>> revenues = Map.of();
    private Consumer<String> navigationHandler;
    private static final String[] MONTHS = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin", "Juil", "Août", "Sep", "Oct", "Nov", "Déc"};

    @FXML private void initialize() {
        dateLabel.setText(LocalDate.now().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.FRANCE)));
        nameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().name()));
        planColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().plan()));
        dateColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().date()));
        statusColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().status()));
        int year = LocalDate.now().getYear();
        yearSelector.setItems(FXCollections.observableArrayList(year, year - 1));
        yearSelector.getSelectionModel().selectFirst();
        chargerDonnees();
    }

    // CHARGER LES DONNEES DE LA BASE
    private void chargerDonnees() {
        try (Connection c = DatabaseConnection.getConnection()) {
            if (c == null) return;
            Statement st = c.createStatement();

            ResultSet rs = st.executeQuery(
                "SELECT (SELECT COUNT(*) FROM adherents), "
              + "(SELECT COUNT(*) FROM souscriptions WHERE statut='EN_COURS' AND date_fin>=CURDATE()), "
              + "(SELECT COALESCE(SUM(montant),0) FROM paiements WHERE statut='PAYE' "
              + " AND YEAR(date_paiement)=YEAR(CURDATE()) AND MONTH(date_paiement)=MONTH(CURDATE())), "
              + "(SELECT COUNT(*) FROM souscriptions WHERE statut='EN_COURS' "
              + " AND date_fin BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY))");
            if (rs.next()) {
                setStatistics(rs.getInt(1), rs.getInt(2), rs.getDouble(3), rs.getInt(4));
            }

            Map<Integer, List<Number>> data = new HashMap<>();
            int annee = LocalDate.now().getYear();
            data.put(annee, new ArrayList<>(Collections.nCopies(12, 0)));
            data.put(annee - 1, new ArrayList<>(Collections.nCopies(12, 0)));
            rs = st.executeQuery("SELECT YEAR(date_paiement), MONTH(date_paiement), SUM(montant) "
              + "FROM paiements WHERE statut='PAYE' GROUP BY 1, 2");
            while (rs.next()) {
                List<Number> mois = data.get(rs.getInt(1));
                if (mois != null) mois.set(rs.getInt(2) - 1, rs.getDouble(3));
            }
            setRevenueData(data);

            List<Member> membres = new ArrayList<>();
            rs = st.executeQuery("SELECT CONCAT(a.nom,' ',a.prenom), "
              + "COALESCE((SELECT b.nom FROM souscriptions s JOIN abonnements b ON b.id=s.abonnement_id "
              + " WHERE s.adherent_id=a.id ORDER BY s.date_debut DESC LIMIT 1), '-'), "
              + "DATE_FORMAT(a.date_inscription,'%d/%m/%Y'), a.statut "
              + "FROM adherents a ORDER BY a.id DESC LIMIT 5");
            while (rs.next()) {
                membres.add(new Member(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)));
            }
            setMembers(membres);

            List<Notice> alertes = new ArrayList<>();
            rs = st.executeQuery("SELECT CONCAT(a.nom,' ',a.prenom), "
              + "DATE_FORMAT(s.date_fin,'%d/%m/%Y'), s.date_fin < CURDATE() "
              + "FROM souscriptions s JOIN adherents a ON a.id=s.adherent_id "
              + "WHERE s.statut='EN_COURS' AND s.date_fin <= DATE_ADD(CURDATE(), INTERVAL 7 DAY) "
              + "ORDER BY s.date_fin LIMIT 5");
            while (rs.next()) {
                boolean expire = rs.getBoolean(3);
                alertes.add(new Notice(rs.getString(1),
                    (expire ? "Expiré le " : "Expire le ") + rs.getString(2), expire));
            }
            setAlerts(alertes);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setNavigationHandler(Consumer<String> handler) { navigationHandler = handler; }

    public void setStatistics(int members, int active, double revenue, int renewals) {
        adherentsCount.setText(Integer.toString(members));
        abonnementsCount.setText(Integer.toString(active));
        revenusCount.setText(format(revenue) + " MAD");
        renewCount.setText(Integer.toString(renewals));
    }

    public void setRevenueData(Map<Integer, List<Number>> data) {
        revenues = data;
        yearSelector.setItems(FXCollections.observableArrayList(data.keySet().stream().sorted(java.util.Comparator.reverseOrder()).toList()));
        yearSelector.getSelectionModel().selectFirst();
        changeYear();
    }

    public void setMembers(List<Member> members) {
        membersTable.setItems(FXCollections.observableArrayList(members));
    }

    public void setAlerts(List<Notice> notices) {
        alertList.getChildren().clear();
        for (Notice notice : notices) {
            Label title = new Label(notice.title());
            title.getStyleClass().add("alert-title");
            if (notice.expired()) title.getStyleClass().add("alert-expired");
            Label detail = new Label(notice.detail());
            detail.getStyleClass().add("alert-detail");
            detail.setWrapText(true);
            VBox item = new VBox(3, title, detail);
            item.getStyleClass().add("alert-item");
            alertList.getChildren().add(item);
        }
    }

    private static String format(double value) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMaximumFractionDigits(2);
        return format.format(value);
    }

    @FXML private void changeYear() {
        Integer year = yearSelector.getValue();
        List<Number> values = year == null ? null : revenues.get(year);
        revenueChart.getData().clear();
        if (values == null) { revenueTotal.setText("—"); return; }
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        double total = 0;
        for (int i = 0; i < Math.min(12, values.size()); i++) {
            Number value = values.get(i);
            series.getData().add(new XYChart.Data<>(MONTHS[i], value));
            total += value.doubleValue();
        }
        revenueChart.getData().add(series);
        revenueTotal.setText(format(total) + " MAD");
    }

    @FXML private void dashboard() { navigate("dashboard"); }
    @FXML private void adherents() { navigate("adherents"); }
    @FXML private void abonnements() { navigate("abonnements"); }
    @FXML private void paiements() { navigate("paiements"); }
    @FXML private void alertes() { navigate("alertes"); }
    @FXML private void logout() { navigate("logout"); }
    @FXML private void addMember() { navigate("addMember"); }
    @FXML private void addPayment() { navigate("addPayment"); }

    private void navigate(String destination) {
        if (navigationHandler != null) {
            navigationHandler.accept(destination);
        } else if (!destination.equals("dashboard")) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("GymManager");
            alert.setHeaderText(null);
            alert.setContentText("Connectez l’action « " + destination + " » à votre application.");
            alert.showAndWait();
        }
    }
}