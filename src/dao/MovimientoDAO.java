/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import conexion.ConexionBD;
import java.util.ArrayList;
import modelo.Movimiento;
import org.mariadb.jdbc.Connection;

/**
 *
 * @author USER
 */
public class MovimientoDAO {
    private static final String SQL_BASE =
        "SELECT m.id_movimiento, m.fecha, m.tipo, m.monto, m.estado, m.detalle, "
        + "co.numero_cuenta AS origen, cd.numero_cuenta AS destino "
        + "FROM movimientos m "
        + "LEFT JOIN cuentas co ON m.cuenta_origen = co.id_cuenta "
        + "LEFT JOIN cuentas cd ON m.cuenta_destino = cd.id_cuenta ";

    private static final String ORDEN ="ORDER BY m.fecha DESC, m.id_movimiento DESC";

    //Listar mivimientos
    public ArrayList<Movimiento> listar() throws SQLException {
        return ejecutarListado(SQL_BASE + ORDEN, null);
    }

    // Muestra los movimientos donde la cuenta es origen O destino
    public ArrayList<Movimiento> listarPorCuenta(int idCuenta) throws SQLException {
        String sql = SQL_BASE
            + "WHERE m.cuenta_origen = ? OR m.cuenta_destino = ? "
            + ORDEN;
        return ejecutarListado(sql, idCuenta);
    }

    //
    private ArrayList<Movimiento> ejecutarListado(String sql, Integer idCuenta)throws SQLException {
        ArrayList<Movimiento> movimientos = new ArrayList<>();
        try (Connection con = (Connection) ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql)) {
            if (idCuenta != null) {
                ps.setInt(1, idCuenta);
                ps.setInt(2, idCuenta);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(new Movimiento(
                        rs.getInt("id_movimiento"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("tipo"),
                        rs.getString("origen"),    // null si no aplica
                        rs.getString("destino"),   // null si no aplica
                        rs.getBigDecimal("monto"),
                        rs.getString("estado"),
                        rs.getString("detalle")));
                }
            }
        }
        return movimientos;
    }
}
