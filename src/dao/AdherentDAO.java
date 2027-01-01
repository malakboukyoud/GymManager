package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Adherent;
import db.DatabaseConnection;

public class AdherentDAO {

    public List<Adherent> findAll() throws SQLException {
        List<Adherent> liste = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM adherents ORDER BY id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Date d = rs.getDate("date_naissance");
                LocalDate naissance = d == null ? null : d.toLocalDate();
                liste.add(new Adherent(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom"),
                        rs.getString("telephone"), rs.getString("email"), rs.getString("adresse"),
                        naissance, rs.getString("statut"), rs.getString("notes")));
            }
        }
        return liste;
    }

    public void insert(Adherent a) throws SQLException {
        executer("INSERT INTO adherents (nom, prenom, telephone, email, adresse, date_naissance, statut, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)", a, false);
    }

    public void update(Adherent a) throws SQLException {
        executer("UPDATE adherents SET nom=?, prenom=?, telephone=?, email=?, adresse=?, "
                + "date_naissance=?, statut=?, notes=? WHERE id=?", a, true);
    }

    // Methode commune a insert et update
    private void executer(String sql, Adherent a, boolean avecId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.nom());
            ps.setString(2, a.prenom());
            ps.setString(3, a.telephone());
            ps.setString(4, a.email());
            ps.setString(5, a.adresse());
            ps.setDate(6, a.naissance() == null ? null : Date.valueOf(a.naissance()));
            ps.setString(7, a.statut());
            ps.setString(8, a.notes());
            if (avecId) {
                ps.setInt(9, a.id());
            }
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM adherents WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}