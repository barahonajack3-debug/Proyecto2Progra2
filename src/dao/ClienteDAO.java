/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import conexion.ConexionBD;
import modelo.Cliente;
import org.mariadb.jdbc.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 *
 * @author USER
 */
public class ClienteDAO {
    
    //Funcion para registar clientes
    public void registrar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes "
            + "(identificacion, nombre, telefono, correo) "
            + "VALUES (?, ?, ?, ?)";
        try (Connection con = (Connection) ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            ps.executeUpdate();
        }
    }

    //Funcion para listar clientes
    public ArrayList<Cliente> listar() throws SQLException {
        ArrayList<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT * FROM clientes ORDER BY id_cliente";
        try (Connection con = (Connection) ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(crearCliente(rs));
            }
        }
        return clientes;
    }

    //Busca por nombre o identificación
    public ArrayList<Cliente> buscar(String texto) throws SQLException {
        ArrayList<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT * FROM clientes "
            + "WHERE nombre LIKE ? OR identificacion LIKE ? "
            + "ORDER BY id_cliente";
        try (Connection con = (Connection) ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {
            String patron = "%" + texto + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(crearCliente(rs));
                }
            }
        }
        return clientes;
    }

    // Devuelve true si se encontró el cliente y se actualizó
    public boolean modificar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET identificacion = ?, nombre = ?, "
             + "telefono = ?, correo = ? WHERE id_cliente = ?";
        try (Connection con = (Connection) ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            ps.setInt(5, c.getIdCliente());
            return ps.executeUpdate() > 0;
        }
    }

    //Funcion para eliminar cliente
    public boolean eliminar(int idCliente) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try (Connection con = (Connection) ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() > 0;
        }
    }

    // Para detectar identificaciones duplicadas.
    // Al registrar use idExcluir = 0; al modificar use el id del cliente.
    public boolean existeIdentificacion(String identificacion, int idExcluir)throws SQLException {
        String sql = "SELECT COUNT(*) FROM clientes "
            + "WHERE identificacion = ? AND id_cliente <> ?";
        try (Connection con = (Connection) ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Cuentas activas O cerradas: ambas impiden eliminar
    public boolean tieneCuentas(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cuentas WHERE id_cliente = ?";
        try (Connection con = (Connection) ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Convierte el registro actual del ResultSet en un objeto Cliente
    private Cliente crearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
            rs.getInt("id_cliente"),
            rs.getString("identificacion"),
            rs.getString("nombre"),
            rs.getString("telefono"),
            rs.getString("correo"));
    } 
}
