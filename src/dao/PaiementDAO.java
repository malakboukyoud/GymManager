package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Paiement;
import model.SouscriptionReste;
import db.DatabaseConnection;

// DAO : la seule classe qui contient du SQL
public class PaiementDAO {

    public List<Paiement> findAll() throws SQLException {
        String sql = "SELECT p.*, CONCAT(a.nom, ' ', a.prenom) AS adherent "
                + "FROM paiements p "
                + "JOIN souscriptions s ON s.id = p.souscription_id "
                + "JOIN adherents a ON a.id = s.adherent_id "
                + "ORDER BY p.date_paiement DESC, p.id DESC";
        List<Paiement> liste = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Paiement(rs.getInt("id"), rs.getInt("souscription_id"),
                        rs.getString("adherent"), rs.getDate("date_paiement").toLocalDate(),
                        rs.getBigDecimal("montant"), rs.getString("mode_paiement"),
                        rs.getString("statut")));
            }
        }
        return liste;
    }

    // Les souscriptions qui ne sont pas encore totalement payees
    public List<SouscriptionReste> findNonSoldees() throws SQLException {
        String sql = "SELECT s.id, CONCAT(a.nom, ' ', a.prenom, ' - ', b.nom) AS libelle, "
                + "s.montant - COALESCE(SUM(p.montant), 0) AS reste "
                + "FROM souscriptions s "
                + "JOIN adherents a ON a.id = s.adherent_id "
                + "JOIN abonnements b ON b.id = s.abonnement_id "
                + "LEFT JOIN paiements p ON p.souscription_id = s.id AND p.statut = 'PAYE' "
                + "WHERE s.statut <> 'ANNULE' "
                + "GROUP BY s.id, a.nom, a.prenom, b.nom, s.montant "
                + "HAVING reste > 0";
        List<SouscriptionReste> liste = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new SouscriptionReste(rs.getInt("id"), rs.getString("libelle"),
                        rs.getBigDecimal("reste")));
            }
        }
        return liste;
    }

    public void insert(Paiement p) throws SQLException {
        String sql = "INSERT INTO paiements (souscription_id, date_paiement, montant, mode_paiement, statut) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.souscriptionId());
            ps.setDate(2, Date.valueOf(p.date()));
            ps.setBigDecimal(3, p.montant());
            ps.setString(4, p.mode());
            ps.setString(5, p.statut());
            ps.executeUpdate();
        }
    }
}