package com.duoc.ecoprint.dao;
import java.sql.*;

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

    public static void cerrar(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión en EcoPrint: " + e.getMessage());
            }
        }
    }

    public static void cerrar(Connection conn, PreparedStatement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                if (!rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar ResultSet en EcoPrint: " + e.getMessage());
            }
        }
        if (stmt != null) {
            try {
                if (!stmt.isClosed()) {
                    stmt.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar PreparedStatement en EcoPrint: " + e.getMessage());
            }
        }
        cerrar(conn);
    }
}
