/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import conexion.ConexionBD;
import java.math.BigDecimal;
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
                        return new ResultadoOperacion(
                                EstadoOperacion.ERROR,
                                "Validación de transferencia: " + motivoRechazo
                                        + " El registro del rechazo está pendiente de implementación.");
                    }
                }

                return new ResultadoOperacion(
                        EstadoOperacion.ERROR, "Operación aún no implementada.");
            } finally {
                conexion.rollback();
            }
        } catch (SQLException ex) {
            return new ResultadoOperacion(
                    EstadoOperacion.ERROR, "No se pudo consultar y bloquear las cuentas.");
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

    private String validarEntrada (TipoOperacion tipo, Integer idCuentaOrigen,Integer idCuentaDestino, BigDecimal monto){
      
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
