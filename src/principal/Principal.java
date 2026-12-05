/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package principal;

import conexion.ConexionBD;
import dao.ClienteDAO;
import dao.CuentaDAO;
import dao.MovimientoDAO;
import java.sql.SQLException;
import modelo.Cliente;
import modelo.Cuenta;
import modelo.Movimiento;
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
        //Probar conexion
        System.out.println("===================================");
        System.out.println(" PROPAR CONEXION");
        System.out.println("===================================");
        try (Connection con = (Connection) ConexionBD.conectar()) {
            System.out.println("Conexión exitosa a: " + con.getCatalog());
        }catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println("===================================");
        System.out.println(" PROBAR CLIENTES");
        System.out.println("===================================");
        ClienteDAO dao = new ClienteDAO();
        try {
            for (Cliente c : dao.listar()) {
            System.out.println(c.getIdCliente() + " | " + c.getNombre());
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println("===================================");
        System.out.println(" PROBAR CUENTAS");
        System.out.println("===================================");
        CuentaDAO cuentaDAO = new CuentaDAO();
        try {
            int nueva = cuentaDAO.crear(1);   // crea una cuenta para Ana (id_cliente 1)
            System.out.println("Nueva cuenta id: " + nueva);
            for (Cuenta c : cuentaDAO.listar()) {
                System.out.println(c.getNumeroCuenta() + " | " + c.getNombreCliente()
                + " | " + c.getSaldo() + " | " + c.getEstado());
            }
            System.out.println("===================================");
            System.out.println(" PROBAR MOVIMIENTOS");
            System.out.println("===================================");
            MovimientoDAO movDAO = new MovimientoDAO();
            for (Movimiento m : movDAO.listar()) {
                System.out.println(m.getTipo() + " | " + m.getNumeroOrigen()
                + " | " + m.getNumeroDestino() + " | " + m.getMonto());
            }
            System.out.println("===================================");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        javax.swing.JFrame f = new javax.swing.JFrame("Prueba Clientes");
        f.add(new vista.PnlClientes());
        f.pack();
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }
    
    
    
}
