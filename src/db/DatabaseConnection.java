
package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/gymmanager";

    private static final String USER = "root";

    private static final String PASSWORD = "";

    public static Connection getConnection() {

        try {
            Connection conn = DriverManager.getConnection(
                    URL, USER, PASSWORD
            );

            System.out.println("Connexion MySQL réussie !");

            return conn;

        } catch (SQLException e) {

            System.out.println("Erreur de connexion : " + e.getMessage());

            return null;
        }
    }
}
