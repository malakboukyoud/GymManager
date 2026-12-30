
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import db.DatabaseConnection;
import model.Notification;

public class NotificationDAO {

    // GENERER AUTOMATIQUEMENT LES NOTIFICATIONS
    public void genererNotifications() {

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                System.out.println("Connexion impossible !");
                return;
            }

            // 1. ABONNEMENTS EXPIRES
            String expires =
                "INSERT IGNORE INTO notifications " +
                "(event_key, type, titre, message, reference_type, reference_id) " +
                "SELECT CONCAT('EXPIRE-', s.id), 'EXPIRE', " +
                "'Abonnement expiré', " +
                "CONCAT('L’abonnement de ', a.nom, ' ', a.prenom, " +
                "' est expiré depuis le ', DATE_FORMAT(s.date_fin, '%d/%m/%Y')), " +
                "'SOUSCRIPTION', s.id " +
                "FROM souscriptions s " +
                "JOIN adherents a ON a.id = s.adherent_id " +
                "WHERE s.date_fin < CURDATE() " +
                "AND s.statut <> 'ANNULE'";

            // 2. ABONNEMENTS QUI EXPIRENT DANS 7 JOURS
            String proches =
                "INSERT IGNORE INTO notifications " +
                "(event_key, type, titre, message, reference_type, reference_id) " +
                "SELECT CONCAT('PROCHE-', s.id), 'EXPIRATION_PROCHE', " +
                "'Expiration prochaine', " +
                "CONCAT('L’abonnement de ', a.nom, ' ', a.prenom, " +
                "' expire le ', DATE_FORMAT(s.date_fin, '%d/%m/%Y')), " +
                "'SOUSCRIPTION', s.id " +
                "FROM souscriptions s " +
                "JOIN adherents a ON a.id = s.adherent_id " +
                "WHERE s.date_fin BETWEEN CURDATE() " +
                "AND DATE_ADD(CURDATE(), INTERVAL 7 DAY) " +
                "AND s.statut = 'EN_COURS'";

            // 3. PAIEMENTS EN ATTENTE
            String paiements =
                "INSERT IGNORE INTO notifications " +
                "(event_key, type, titre, message, reference_type, reference_id) " +
                "SELECT CONCAT('PAIEMENT-', p.id), 'PAIEMENT', " +
                "'Paiement en attente', " +
                "CONCAT('Un paiement de ', p.montant, ' DH est en attente pour ', " +
                "a.nom, ' ', a.prenom), " +
                "'PAIEMENT', p.id " +
                "FROM paiements p " +
                "JOIN souscriptions s ON s.id = p.souscription_id " +
                "JOIN adherents a ON a.id = s.adherent_id " +
                "WHERE p.statut = 'EN_ATTENTE'";

            // 4. NOUVEAUX ADHERENTS
            String adherents =
                "INSERT IGNORE INTO notifications " +
                "(event_key, type, titre, message, reference_type, reference_id) " +
                "SELECT CONCAT('ADHERENT-', a.id), 'ADHERENT', " +
                "'Nouvel adhérent', " +
                "CONCAT(a.nom, ' ', a.prenom, ' a été ajouté à GymManager.'), " +
                "'ADHERENT', a.id " +
                "FROM adherents a";

            executer(conn, expires);
            executer(conn, proches);
            executer(conn, paiements);
            executer(conn, adherents);

            System.out.println("Notifications générées avec succès !");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // EXECUTER UNE REQUETE
    private void executer(Connection conn, String sql)
            throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            int lignes = ps.executeUpdate();

            System.out.println(
                "Notifications insérées : " + lignes
            );
        }
    }

    // RECUPERER LES NOTIFICATIONS
    public List<Notification> getNotifications() {

        List<Notification> liste = new ArrayList<>();

        String sql =
            "SELECT * FROM notifications " +
            "ORDER BY date_creation DESC";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                System.out.println("Connexion impossible !");
                return liste;
            }

            try (
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
            ) {

                while (rs.next()) {

                    Timestamp timestamp =
                        rs.getTimestamp("date_creation");

                    liste.add(new Notification(
                        rs.getInt("id"),
                        rs.getString("event_key"),
                        rs.getString("type"),
                        rs.getString("titre"),
                        rs.getString("message"),
                        rs.getString("reference_type"),
                        rs.getInt("reference_id"),
                        timestamp != null
                            ? timestamp.toLocalDateTime()
                            : null,
                        rs.getBoolean("lu"),
                        rs.getBoolean("archive")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return liste;
    }
}
