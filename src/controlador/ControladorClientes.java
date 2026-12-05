/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.ClienteDAO;
import java.util.ArrayList;
import modelo.Cliente;
import java.sql.SQLException;

/**
 *
 * @author USER
 */
public class ControladorClientes {
    private final ClienteDAO dao = new ClienteDAO();
    
    //Listar clientes
    public ArrayList<Cliente> listar() throws SQLException {
        return dao.listar();
    }

    //Buscar clientes
    public ArrayList<Cliente> buscar(String texto) throws SQLException {
        return dao.buscar(texto);
    }

    //Devuelve null si se registró. si no, el mensaje de error
    public String registrar(String identificacion, String nombre,
        String telefono, String correo) throws SQLException {
        String error = validar(identificacion, nombre, telefono, correo);
        if (error != null) {
            return error;
        }
        if (dao.existeIdentificacion(identificacion, 0)) {
            return "Ya existe un cliente con esa identificación.";
        }
        dao.registrar(new Cliente(0, identificacion, nombre, telefono, correo));
        return null;
    }

    //Devuelve null si se registró. si no, el mensaje de error
    public String modificar(int idCliente, String identificacion, String nombre,
        String telefono, String correo) throws SQLException {
        String error = validar(identificacion, nombre, telefono, correo);
        if (error != null) {
            return error;
        }
        if (dao.existeIdentificacion(identificacion, idCliente)) {
            return "Otro cliente ya tiene esa identificación.";
        }
        boolean ok = dao.modificar(
                new Cliente(idCliente, identificacion, nombre, telefono, correo));
        return ok ? null : "Cliente no encontrado.";
    }

    //Devuelve null si se eliminó. si no, el mensaje de error
    public String eliminar(int idCliente) throws SQLException {
        if (dao.tieneCuentas(idCliente)) {
            return "No se puede eliminar: el cliente tiene cuentas asociadas.";
        }
        return dao.eliminar(idCliente) ? null : "Cliente no encontrado.";
    }

    //Devuelve null si los datos son válidos
    private String validar(String identificacion, String nombre,
        String telefono, String correo) {
        if (identificacion.isBlank() || nombre.isBlank()
                || telefono.isBlank() || correo.isBlank()) {
            return "Todos los campos son obligatorios.";
        }
        int arroba = correo.indexOf('@');
        int punto = correo.lastIndexOf('.');
        boolean correoValido = arroba > 0
                && arroba == correo.lastIndexOf('@')
                && punto > arroba + 1
                && punto < correo.length() - 1;
        if (!correoValido) {
            return "El correo debe tener un @ y un punto después del @.";
        }
        return null;
    }
}
