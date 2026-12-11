package cl.duoc.huellasur.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    public static final String URL = "jdbc:mysql://localhost:3306/huellasur_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    public static String USER = "root";
    public static String PASSWORD = "root";

    private ConexionDB() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
