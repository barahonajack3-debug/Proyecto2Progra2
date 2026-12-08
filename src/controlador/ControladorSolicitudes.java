/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import modelo.EstadoSolicitud;
import modelo.Solicitud;
import modelo.TipoOperacion;

/**
 *
 * @author Usuario
 */
public class ControladorSolicitudes {

    private final List<Solicitud> solicitudes = new ArrayList<>();
    private int siguienteId = 1;
    private boolean procesando;

    public Solicitud agregarSolicitud(TipoOperacion tipo, Integer idCuentaOrigen,
            Integer idCuentaDestino, BigDecimal monto) {
        if (procesando) {
            throw new IllegalStateException("Ya hay un lote en procesamiento.");
        }

        Solicitud solicitud = new Solicitud(
                siguienteId++, tipo, idCuentaOrigen, idCuentaDestino, monto);
        solicitudes.add(solicitud);
        return solicitud;
    }

    public boolean eliminarPendiente(int idSolicitud) {
        if (procesando) {
            return false;
        }

        return solicitudes.removeIf(solicitud ->
                solicitud.getId() == idSolicitud
                        && solicitud.getEstado() == EstadoSolicitud.PENDIENTE);
    }

    public List<Solicitud> listarSolicitudes() {
        return List.copyOf(solicitudes);
    }

    public ConcurrentLinkedQueue<Solicitud> prepararCola() {
        if (procesando) {
            throw new IllegalStateException("Ya hay un lote en procesamiento.");
        }

        ConcurrentLinkedQueue<Solicitud> cola = new ConcurrentLinkedQueue<>();

        for (Solicitud solicitud : solicitudes) {
            if (solicitud.getEstado() == EstadoSolicitud.PENDIENTE) {
                cola.offer(solicitud);
            }
        }

        procesando = !cola.isEmpty();
        return cola;
    }

    public void finalizarLote() {
        procesando = false;
    }
}
