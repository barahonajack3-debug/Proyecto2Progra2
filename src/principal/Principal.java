/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package principal;

import conexion.ConexionBD;
import dao.ClienteDAO;
import java.sql.SQLException;
import modelo.Cliente;
import org.mariadb.jdbc.Connection;

/**
 *
 * @author USER
 */
public class Principal {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws SQLException {
        try (Connection con = (Connection) ConexionBD.conectar()) {
            System.out.println("Conexión exitosa a: " + con.getCatalog());
        }catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        ClienteDAO dao = new ClienteDAO();
        try {
            for (Cliente c : dao.listar()) {
            System.out.println(c.getIdCliente() + " | " + c.getNombre());
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
