package controller;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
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
