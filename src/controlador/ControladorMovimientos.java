/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.MovimientoDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import modelo.Movimiento;

/**
 *
 * @author USER
 */
public class ControladorMovimientos {
    private final MovimientoDAO dao;
    
    public ControladorMovimientos() {
        dao = new MovimientoDAO();
    }
    
    public ArrayList<Movimiento> listar() throws SQLException {
        return dao.listar();
    }

    public ArrayList<Movimiento> listarPorNumeroCuenta(String numeroCuenta) throws SQLException {
        return dao.listarPorNumeroCuenta(numeroCuenta);
    }
}
