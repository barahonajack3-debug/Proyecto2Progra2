/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Usuario
 */
public class ResultadoOperacion {
    
    private final EstadoOperacion estado;
    private final String mensaje;

    public ResultadoOperacion(EstadoOperacion estado, String mensaje) {
        this.estado = estado;
        this.mensaje = mensaje;
    }

    public EstadoOperacion getEstado() {
        return estado;
    }

    public String getMensaje() {
        return mensaje;
    }
    
    
    
}
