/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author USER
 */
public class ConexionBD {
    private static final String URL ="jdbc:mariadb://localhost:3306/sistema_bancario"+ "?sslMode=disable";
    private static final String USER ="Estudiante";
    private static final String PASSWORD ="Estudiante123";
    
    public static Connection conectar()throws SQLException {
    try {
        Class.forName("org.mariadb.jdbc.Driver");
    }catch (ClassNotFoundException e) {
        throw new SQLException("No se encontró el controlador JDBC.", e);
    }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
