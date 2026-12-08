/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import conexion.ConexionBD;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.EstadoOperacion;
import modelo.ResultadoOperacion;
import modelo.TipoOperacion;

/**
 *
 * @author Usuario
 */
public class OperacionDAO {
    
    private static final BigDecimal MONTO_MAXIMO = new BigDecimal ("9999999999999.99");

    public ResultadoOperacion ejecutarOperacion(
            TipoOperacion tipo,
            Integer idCuentaOrigen,
            Integer idCuentaDestino,
            BigDecimal monto,
            boolean simularError) {

        String errorValidacion = validarEntrada(
                tipo, idCuentaOrigen, idCuentaDestino, monto);

        if (errorValidacion != null) {
            return new ResultadoOperacion(
                    EstadoOperacion.INVALIDA, errorValidacion);
        }

        try (Connection conexion = ConexionBD.conectar()) {
            conexion.setAutoCommit(false);
            boolean transaccionConfirmada = false;

            try {
                CuentaBloqueada origen = null;
                CuentaBloqueada destino = null;

                if (idCuentaOrigen != null && idCuentaDestino != null
                        && idCuentaDestino < idCuentaOrigen) {
                    destino = bloquearCuenta(conexion, idCuentaDestino);
                    origen = bloquearCuenta(conexion, idCuentaOrigen);
                } else {
                    if (idCuentaOrigen != null) {
                        origen = bloquearCuenta(conexion, idCuentaOrigen);
                    }
                    if (idCuentaDestino != null) {
                        destino = bloquearCuenta(conexion, idCuentaDestino);
                    }
                }

                if (idCuentaOrigen != null && origen == null) {
                    return new ResultadoOperacion(
                            EstadoOperacion.INVALIDA, "La cuenta de origen no existe.");
                }

                if (idCuentaDestino != null && destino == null) {
                    return new ResultadoOperacion(
                            EstadoOperacion.INVALIDA, "La cuenta de destino no existe.");
                }

                if (tipo == TipoOperacion.TRANSFERENCIA) {
                    String motivoRechazo = validarTransferencia(origen, destino, monto);

                    if (motivoRechazo != null) {
                        registrarMovimiento(conexion, idCuentaOrigen, idCuentaDestino,
                                tipo, monto, "RECHAZADO", motivoRechazo);

                        conexion.commit();
                        transaccionConfirmada = true;

                        return new ResultadoOperacion(
                                EstadoOperacion.RECHAZADA, motivoRechazo);
                    }

                    BigDecimal nuevoSaldoOrigen = origen.saldo().subtract(monto);
                    BigDecimal nuevoSaldoDestino = destino.saldo().add(monto);

                    actualizarSaldo(conexion, idCuentaOrigen, nuevoSaldoOrigen);

                    if (simularError) {
                        throw new ErrorSimuladoTransferencia();
                    }

                    actualizarSaldo(conexion, idCuentaDestino, nuevoSaldoDestino);

                    String detalle = "Transferencia aplicada correctamente.";
                    registrarMovimiento(conexion, idCuentaOrigen, idCuentaDestino,
                            tipo, monto, "APLICADO", detalle);

                    conexion.commit();
                    transaccionConfirmada = true;

                    return new ResultadoOperacion(EstadoOperacion.APLICADA, detalle);
                }

                return new ResultadoOperacion(
                        EstadoOperacion.ERROR, "Operación aún no implementada.");
            } finally {
                if (!transaccionConfirmada) {
                    conexion.rollback();
                }
            }
        } catch (ErrorSimuladoTransferencia ex) {
            return new ResultadoOperacion(EstadoOperacion.ERROR,
                    "Error simulado. Se revirtió la transferencia y se conservaron los saldos.");
        } catch (SQLException ex) {
            return new ResultadoOperacion(
                    EstadoOperacion.ERROR, "Ocurrió un error en la transacción bancaria.");
        }
    }

    private static final class ErrorSimuladoTransferencia extends SQLException {
        private static final long serialVersionUID = 1L;
    }

    private void actualizarSaldo(
            Connection conexion, int idCuenta, BigDecimal nuevoSaldo)
            throws SQLException {

        String sql = "UPDATE cuentas SET saldo = ? WHERE id_cuenta = ?";

        try (PreparedStatement actualizacion = conexion.prepareStatement(sql)) {
            actualizacion.setBigDecimal(1, nuevoSaldo);
            actualizacion.setInt(2, idCuenta);

            if (actualizacion.executeUpdate() != 1) {
                throw new SQLException("No se pudo actualizar el saldo de la cuenta " + idCuenta);
            }
        }
    }

    private void registrarMovimiento(
            Connection conexion,
            int idCuentaOrigen,
            int idCuentaDestino,
            TipoOperacion tipo,
            BigDecimal monto,
            String estado,
            String detalle) throws SQLException {

        String sql = "{CALL sp_registrar_movimiento(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement movimiento = conexion.prepareCall(sql)) {
            movimiento.setInt(1, idCuentaOrigen);
            movimiento.setInt(2, idCuentaDestino);
            movimiento.setString(3, tipo.name());
            movimiento.setBigDecimal(4, monto);
            movimiento.setString(5, estado);
            movimiento.setString(6, detalle);
            movimiento.execute();
        }
    }

    private record CuentaBloqueada(BigDecimal saldo, String estado) {
    }

    private CuentaBloqueada bloquearCuenta(Connection conexion, int idCuenta)
            throws SQLException {
        String sql = "SELECT saldo, estado FROM cuentas "
                + "WHERE id_cuenta = ? FOR UPDATE";

        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idCuenta);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }

                return new CuentaBloqueada(
                        resultado.getBigDecimal("saldo"),
                        resultado.getString("estado"));
            }
        }
    }
    
    private String validarTransferencia(
            CuentaBloqueada origen,
            CuentaBloqueada destino,
            BigDecimal monto) {

        if (!"ACTIVA".equals(origen.estado())) {
            return "La cuenta de origen está cerrada.";
        }

        if (!"ACTIVA".equals(destino.estado())) {
            return "La cuenta de destino está cerrada.";
        }

        if (origen.saldo().compareTo(monto) < 0) {
            return "La cuenta de origen no tiene fondos suficientes.";
        }

        BigDecimal saldoDestinoResultante = destino.saldo().add(monto);
        if (saldoDestinoResultante.compareTo(MONTO_MAXIMO) > 0) {
            return "El saldo de la cuenta de destino superaría el límite permitido.";
        }

        return null;
    }

    public static String validarEntrada(TipoOperacion tipo, Integer idCuentaOrigen,
            Integer idCuentaDestino, BigDecimal monto) {
      
        if (tipo == null){
            return "Seleccione un tipo de operación.";
        }
        if (monto == null || monto.signum() <= 0){
            return "El monto debe ser mayor que cero.";
        }
        if (monto.scale() > 2 || monto.compareTo(MONTO_MAXIMO) > 0) {
            return "El monto debe tener como máximo dos decimales "
                    + "y estar dentro del límite permitido.";
        }
        switch (tipo){
           case DEPOSITO:
                if (idCuentaOrigen != null
                        || idCuentaDestino == null || idCuentaDestino <= 0) {
                    return "El depósito requiere solo una cuenta de destino válida.";
                }
                break; 
                
            case RETIRO:
                if (idCuentaOrigen == null || idCuentaOrigen <= 0
                        || idCuentaDestino != null) {
                    return "El retiro requiere solo una cuenta de origen válida.";
                }
                break;

            case TRANSFERENCIA:
                if (idCuentaOrigen == null || idCuentaOrigen <= 0
                        || idCuentaDestino == null || idCuentaDestino <= 0) {
                    return "Seleccione cuentas válidas de origen y destino.";
                }
                
                if (idCuentaOrigen.equals(idCuentaDestino)){
                   return "Las cuentas de origen y destino deben de ser diferentes";
                }
                break;
        }
        return null;
    }
}
