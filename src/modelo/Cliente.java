/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USER
 */
public class Cliente {
    //Atributos
    private int idCliente;
    private String identificacion;
    private String nombre;
    private String telefono;
    private String correo;

    //Constructor
    public Cliente(int idCliente, String identificacion, String nombre,String telefono, String correo) {
        this.idCliente = idCliente;
        this.identificacion = identificacion;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }
    
    //Get
    public int getIdCliente() { 
        return idCliente; 
    }
    public String getIdentificacion() { 
        return identificacion; 
    }
    public String getNombre() { 
        return nombre; 
    }
    public String getTelefono() { 
        return telefono; 
    }
    public String getCorreo() { 
        return correo; 
    }

    @Override
    public String toString() {
        return nombre + " (" + identificacion + ")";
    }
}
