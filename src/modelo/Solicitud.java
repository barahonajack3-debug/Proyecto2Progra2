/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.math.BigDecimal;

/**
 *
 * @author Usuario
 */
public class Solicitud {

    private final int id;
    private final TipoOperacion tipo;
    private final Integer idCuentaOrigen;
    private final Integer idCuentaDestino;
    private final BigDecimal monto;

    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;
    private String resultado = "";
    private String nombreHilo = "";

    public Solicitud(int id, TipoOperacion tipo, Integer idCuentaOrigen,
            Integer idCuentaDestino, BigDecimal monto) {
        this.id = id;
        this.tipo = tipo;
        this.idCuentaOrigen = idCuentaOrigen;
        this.idCuentaDestino = idCuentaDestino;
        this.monto = monto;
    }

    public void marcarProcesando(String nombreHilo) {
        this.nombreHilo = nombreHilo;
        this.estado = EstadoSolicitud.PROCESANDO;
    }

    public void finalizar(ResultadoOperacion resultadoOperacion) {
        this.estado = switch (resultadoOperacion.getEstado()) {
            case APLICADA -> EstadoSolicitud.APLICADA;
            case RECHAZADA -> EstadoSolicitud.RECHAZADA;
            case INVALIDA, ERROR -> EstadoSolicitud.ERROR;
        };
        this.resultado = resultadoOperacion.getMensaje();
    }

    public int getId() {
        return id;
    }

    public TipoOperacion getTipo() {
        return tipo;
    }

    public Integer getIdCuentaOrigen() {
        return idCuentaOrigen;
    }

    public Integer getIdCuentaDestino() {
        return idCuentaDestino;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public String getResultado() {
        return resultado;
    }

    public String getNombreHilo() {
        return nombreHilo;
    }
}
