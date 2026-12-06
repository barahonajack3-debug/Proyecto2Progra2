    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.ClienteDAO;
import dao.CuentaDAO;
import java.util.ArrayList;
import modelo.Cliente;
import modelo.Cuenta;
import java.sql.SQLException;

/**
 *
 * @author USER
 */
public class ControladorCuentas {
    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    public ArrayList<Cliente> listarClientes() throws SQLException {
        return clienteDAO.listar();
    }

    public ArrayList<Cuenta> listar() throws SQLException {
        return cuentaDAO.listar();
    }

    public ArrayList<Cuenta> listarPorCliente(int idCliente) throws SQLException {
        return cuentaDAO.listarPorCliente(idCliente);
    }

    // Crea la cuenta (nace con saldo 0 y ACTIVA) y devuelve la cuenta creada
    public Cuenta crear(int idCliente) throws SQLException {
        int idNueva = cuentaDAO.crear(idCliente);
        return cuentaDAO.buscarPorId(idNueva);
    }

    // Devuelve null si se cerró; si no, el mensaje de error
    public String cerrar(int idCuenta) throws SQLException {
        Cuenta cuenta = cuentaDAO.buscarPorId(idCuenta);
        if (cuenta == null) {
            return "Cuenta no encontrada.";
        }
        if (cuenta.getEstado().equals("CERRADA")) {
            return "La cuenta ya está cerrada.";
        }
        if (cuenta.getSaldo().signum() != 0) {
            return "No se puede cerrar: el saldo debe ser cero.";
        }
        return cuentaDAO.cerrar(idCuenta) ? null : "No se pudo cerrar la cuenta.";
    }
}
