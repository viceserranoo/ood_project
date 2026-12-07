package com.duoc.ecoprint.dao;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/ecoprint_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private ConexionBD() {}

    public static Connection abrir() throws SQLException {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Error de conexión a EcoPrint: " + e.getMessage());
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }
    }
}
