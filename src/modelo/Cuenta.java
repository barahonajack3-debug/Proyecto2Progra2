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
public class Cuenta {
    //Atributos
    private int idCuenta;
    private int idCliente;
    private String nombreCliente;
    private String numeroCuenta;
    private BigDecimal saldo;
    private LocalDateTime fechaApertura;
    private String estado;

    //Constructor
    public Cuenta(int idCuenta, int idCliente, String nombreCliente,
        String numeroCuenta, BigDecimal saldo,
        LocalDateTime fechaApertura, String estado) {
        this.idCuenta = idCuenta;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.numeroCuenta = numeroCuenta;
        this.saldo = saldo;
        this.fechaApertura = fechaApertura;
        this.estado = estado;
    }
    
    //Get
    public int getIdCuenta() { 
        return idCuenta; 
    }
    public int getIdCliente() { 
        return idCliente; 
    }
    public String getNombreCliente() { 
        return nombreCliente; }
    public String getNumeroCuenta() { return numeroCuenta; 
    }
    public BigDecimal getSaldo() { 
        return saldo; 
    }
    public LocalDateTime getFechaApertura() { 
        return fechaApertura; 
    }
    public String getEstado() { 
        return estado; 
    }

    @Override
    public String toString() {
        return "Cuenta " + idCuenta + " - " + nombreCliente;
    }
}
