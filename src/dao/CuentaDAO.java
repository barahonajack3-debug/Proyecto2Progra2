/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.CallableStatement;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import conexion.ConexionBD;
import java.util.ArrayList;
import java.sql.Types;
import modelo.Cuenta;
import java.sql.Connection;

/**
 *
 * @author USER
 */
public class CuentaDAO {
    // Llama al procedimiento almacenado sp_crear_cuenta y devuelve el id generado
    public int crear(int idCliente) throws SQLException {
        String sql = "{CALL sp_crear_cuenta(?, ?)}";
        try (Connection con = ConexionBD.conectar();
            CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idCliente);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();
            return cs.getInt(2);
        }
    }

    //Listar cuentas
    public ArrayList<Cuenta> listar() throws SQLException {
        String sql = "SELECT c.*, cl.nombre FROM cuentas c "
                   + "JOIN clientes cl ON c.id_cliente = cl.id_cliente "
                   + "ORDER BY c.id_cuenta";
        return ejecutarListado(sql, null);
    }

    //Listar cuentas por cliente
    public ArrayList<Cuenta> listarPorCliente(int idCliente) throws SQLException {
        String sql = "SELECT c.*, cl.nombre FROM cuentas c "
            + "JOIN clientes cl ON c.id_cliente = cl.id_cliente "
            + "WHERE c.id_cliente = ? ORDER BY c.id_cuenta";
        return ejecutarListado(sql, idCliente);
    }

    // Solo cierra si la cuenta está ACTIVA y su saldo es cero.
    // Devuelve true si la fila se actualizó.
    public boolean cerrar(int idCuenta) throws SQLException {
        String sql = "UPDATE cuentas SET estado = 'CERRADA' "
            + "WHERE id_cuenta = ? AND saldo = 0 AND estado = 'ACTIVA'";
        try (Connection con = ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            return ps.executeUpdate() == 1;
        }
    }

    // Método privado reutilizable: si idCliente es null, lista todas
    private ArrayList<Cuenta> ejecutarListado(String sql, Integer idCliente)throws SQLException {
        ArrayList<Cuenta> cuentas = new ArrayList<>();
        try (Connection con = ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {
            if (idCliente != null) {
                ps.setInt(1, idCliente);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cuentas.add(new Cuenta(
                        rs.getInt("id_cuenta"),
                        rs.getInt("id_cliente"),
                        rs.getString("nombre"),
                        rs.getString("numero_cuenta"),
                        rs.getBigDecimal("saldo"),
                        rs.getTimestamp("fecha_apertura").toLocalDateTime(),
                        rs.getString("estado")));
                }
            }
        }
        return cuentas;
    }
    
    //Buscar cuenta por id
    public Cuenta buscarPorId(int idCuenta) throws SQLException {
        String sql = "SELECT c.*, cl.nombre FROM cuentas c "
                   + "JOIN clientes cl ON c.id_cliente = cl.id_cliente "
                   + "WHERE c.id_cuenta = ?";
        ArrayList<Cuenta> lista = ejecutarListado(sql, idCuenta);
        return lista.isEmpty() ? null : lista.get(0);
    }
}
