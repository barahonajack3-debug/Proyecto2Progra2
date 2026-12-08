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
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import javax.swing.SwingUtilities;
import modelo.EstadoSolicitud;
import modelo.Solicitud;
import modelo.TipoOperacion;

/**
 *
 * @author Usuario
 */
public class ControladorSolicitudes {

    private static final BigDecimal MONTO_PRUEBA = new BigDecimal("10000");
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

        iniciarTrabajadores(cola, null, alIniciar, refrescarTabla, alFinalizar);
        return true;
    }

    public boolean procesarPruebaRetiros(
            Runnable alIniciar, Runnable refrescarTabla, Runnable alFinalizar) {
        List<Solicitud> pendientes = solicitudes.stream()
                .filter(solicitud -> solicitud.getEstado() == EstadoSolicitud.PENDIENTE)
                .toList();
        if (pendientes.size() != 2
                || !esRetiroDePrueba(pendientes.get(0))
                || !esRetiroDePrueba(pendientes.get(1))
                || !Objects.equals(pendientes.get(0).getIdCuentaOrigen(),
                        pendientes.get(1).getIdCuentaOrigen())) {
            return false;
        }

        iniciarTrabajadores(prepararCola(), new CountDownLatch(2),
                alIniciar, refrescarTabla, alFinalizar);
        return true;
    }

    private boolean esRetiroDePrueba(Solicitud solicitud) {
        return solicitud.getTipo() == TipoOperacion.RETIRO
                && solicitud.getIdCuentaOrigen() != null
                && solicitud.getMonto().compareTo(MONTO_PRUEBA) == 0;
    }

    private void iniciarTrabajadores(ConcurrentLinkedQueue<Solicitud> cola,
            CountDownLatch inicio, Runnable alIniciar, Runnable refrescarTabla,
            Runnable alFinalizar) {
        OperacionDAO operacionDAO = new OperacionDAO();

        Thread trabajador1 = new Thread(
                new TrabajadorSolicitudes(cola, operacionDAO, refrescarTabla, inicio),
                "Trabajador 1");

        Thread trabajador2 = new Thread(
                new TrabajadorSolicitudes(cola, operacionDAO, refrescarTabla, inicio),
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
