/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package principal;

import java.awt.EventQueue;
import javax.swing.JFrame;
import vista.PnlClientes;

/**
 *
 * @author USER
 */
public class Principal {

    public static void main(String[] args) {
        // Ventana temporal de prueba mientras se desarrolla la ventana principal.
        // No se crean cuentas ni se modifican datos automáticamente al iniciar.
        EventQueue.invokeLater(() -> {
            JFrame f = new JFrame("Sistema Bancario - Clientes");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(new PnlClientes());
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
