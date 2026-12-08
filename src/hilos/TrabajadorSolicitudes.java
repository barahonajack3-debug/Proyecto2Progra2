/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

import dao.OperacionDAO;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import modelo.EstadoOperacion;
import modelo.ResultadoOperacion;
import modelo.Solicitud;

/**
 *
 * @author Usuario
 */
public class TrabajadorSolicitudes implements Runnable {

    private final ConcurrentLinkedQueue<Solicitud> cola;
    private final OperacionDAO operacionDAO;
    private final Runnable refrescarTabla;
    private final CountDownLatch inicio;

    public TrabajadorSolicitudes(
            ConcurrentLinkedQueue<Solicitud> cola,
            OperacionDAO operacionDAO,
            Runnable refrescarTabla) {
        this(cola, operacionDAO, refrescarTabla, null);
    }

    public TrabajadorSolicitudes(ConcurrentLinkedQueue<Solicitud> cola,
            OperacionDAO operacionDAO, Runnable refrescarTabla, CountDownLatch inicio) {
        this.cola = cola;
        this.operacionDAO = operacionDAO;
        this.refrescarTabla = refrescarTabla;
        this.inicio = inicio;
    }

    @Override
    public void run() {
        String nombreHilo = Thread.currentThread().getName();
        Solicitud solicitud;

        while ((solicitud = cola.poll()) != null) {
            procesarSolicitud(solicitud, nombreHilo);
            if (inicio != null) {
                return;
            }
        }
    }

    private void procesarSolicitud(Solicitud solicitud, String nombreHilo) {
        SwingUtilities.invokeLater(() -> {
            solicitud.marcarProcesando(nombreHilo);
            refrescarTabla.run();
        });

        ResultadoOperacion resultado = ejecutarSolicitud(solicitud);
        SwingUtilities.invokeLater(() -> {
            solicitud.finalizar(resultado);
            refrescarTabla.run();
        });
    }

    private ResultadoOperacion ejecutarSolicitud(Solicitud solicitud) {
        if (inicio != null) {
            inicio.countDown();
            try {
                if (!inicio.await(5, TimeUnit.SECONDS)) {
                    return new ResultadoOperacion(EstadoOperacion.ERROR,
                            "No fue posible coordinar los dos retiros.");
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return new ResultadoOperacion(EstadoOperacion.ERROR,
                        "El trabajador se interrumpió antes de iniciar el retiro.");
            }
        }

        return operacionDAO.ejecutarOperacion(
                solicitud.getTipo(),
                solicitud.getIdCuentaOrigen(),
                solicitud.getIdCuentaDestino(),
                solicitud.getMonto(),
                false);

    }
}
