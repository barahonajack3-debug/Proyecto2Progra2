/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.math.BigDecimal;
import modelo.TipoOperacion;

/**
 *
 * @author Usuario
 */
public class OperacionDAO {
    
    private static final BigDecimal MONTO_MAXIMO = new BigDecimal ("9999999999999.99");
    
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
