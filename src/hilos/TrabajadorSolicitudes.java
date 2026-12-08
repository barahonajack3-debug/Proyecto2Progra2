/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

import dao.OperacionDAO;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.swing.SwingUtilities;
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

    public TrabajadorSolicitudes(
            ConcurrentLinkedQueue<Solicitud> cola,
            OperacionDAO operacionDAO,
            Runnable refrescarTabla) {
        this.cola = cola;
        this.operacionDAO = operacionDAO;
        this.refrescarTabla = refrescarTabla;
    }

    @Override
    public void run() {
        String nombreHilo = Thread.currentThread().getName();
        Solicitud solicitud;

        while ((solicitud = cola.poll()) != null) {
            procesarSolicitud(solicitud, nombreHilo);
        }
    }

    private void procesarSolicitud(Solicitud solicitud, String nombreHilo) {
        SwingUtilities.invokeLater(() -> {
            solicitud.marcarProcesando(nombreHilo);
            refrescarTabla.run();
        });

        ResultadoOperacion resultado = operacionDAO.ejecutarOperacion(
                solicitud.getTipo(),
                solicitud.getIdCuentaOrigen(),
                solicitud.getIdCuentaDestino(),
                solicitud.getMonto(),
                false);

        SwingUtilities.invokeLater(() -> {
            solicitud.finalizar(resultado);
            refrescarTabla.run();
        });
    }
}
