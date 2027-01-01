package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/gymmanager";

    public static Connection getConnection() {

        Properties p = new Properties();

        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException e) {
            System.out.println("db.properties ma kaynch : root bla mot de passe");
        }

        try {
            Connection conn = DriverManager.getConnection(
                    URL,
                    p.getProperty("db.user", "root"),
                    p.getProperty("db.password", ""));

            System.out.println("Connexion MySQL réussie !");
            return conn;

        } catch (SQLException e) {
            System.out.println("Erreur de connexion : " + e.getMessage());
            return null;
        }
    }
}