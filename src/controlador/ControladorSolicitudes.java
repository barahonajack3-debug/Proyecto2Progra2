/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.OperacionDAO;
import hilos.TrabajadorSolicitudes;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.swing.SwingUtilities;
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

    public boolean procesarPendientes(
            Runnable alIniciar,
            Runnable refrescarTabla,
            Runnable alFinalizar) {

        ConcurrentLinkedQueue<Solicitud> cola = prepararCola();
        if (cola.isEmpty()) {
            return false;
        }

        OperacionDAO operacionDAO = new OperacionDAO();

        Thread trabajador1 = new Thread(
                new TrabajadorSolicitudes(cola, operacionDAO, refrescarTabla),
                "Trabajador 1");

        Thread trabajador2 = new Thread(
                new TrabajadorSolicitudes(cola, operacionDAO, refrescarTabla),
                "Trabajador 2");

        Thread coordinador = new Thread(() -> {
            trabajador1.start();
            trabajador2.start();

            esperarTrabajadores(trabajador1, trabajador2);

            SwingUtilities.invokeLater(() -> {
                finalizarLote();
                alFinalizar.run();
            });
        }, "Coordinador de solicitudes");

        alIniciar.run();
        coordinador.start();
        return true;
    }

    private void esperarTrabajadores(Thread trabajador1, Thread trabajador2) {
        boolean interrumpido = false;

        while (true) {
            try {
                trabajador1.join();
                trabajador2.join();
                break;
            } catch (InterruptedException ex) {
                interrumpido = true;
            }
        }

        if (interrumpido) {
            Thread.currentThread().interrupt();
        }
    }

    public void finalizarLote() {
        procesando = false;
    }
}
