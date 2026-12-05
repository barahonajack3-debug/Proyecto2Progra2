/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author USER
 */
public class Movimiento {
    //Atributos
    private int idMovimiento;
    private LocalDateTime fecha;
    private String tipo;// DEPOSITO, RETIRO, TRANSFERENCIA
    private String numeroOrigen;    
    private String numeroDestino;   
    private BigDecimal monto;
    private String estado;// APLICADO o RECHAZADO
    private String detalle;

    public Movimiento(int idMovimiento, LocalDateTime fecha, String tipo,
        String numeroOrigen, String numeroDestino,
        BigDecimal monto, String estado, String detalle) {
        this.idMovimiento = idMovimiento;
        this.fecha = fecha;
        this.tipo = tipo;
        this.numeroOrigen = numeroOrigen;
        this.numeroDestino = numeroDestino;
        this.monto = monto;
        this.estado = estado;
        this.detalle = detalle;
    }

    //Get
    public int getIdMovimiento() { 
        return idMovimiento; 
    }
    public LocalDateTime getFecha() { 
        return fecha; 
    }
    public String getTipo() { 
        return tipo; 
    }
    public String getNumeroOrigen() { 
        return numeroOrigen; 
    }
    public String getNumeroDestino() { 
        return numeroDestino; 
    }
    public BigDecimal getMonto() { 
        return monto; 
    }
    public String getEstado() { 
        return estado; 
    }
    public String getDetalle() { 
        return detalle; 
    }
}
