package com.agripac;

import com.agripac.ui.VentanaPrincipal;
import com.agripac.util.DataSeeder;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto de entrada: abre la interfaz gráfica. (La versión por consola está en MainConsola.) */
public class Main {

    public static void main(String[] args) {
        try {
            DataSeeder.sembrar(); // crea tablas y datos de prueba la primera vez
        } catch (Throwable ex) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar con la base de datos:\n" + ex,
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorada) {
                // si falla, se usa el aspecto por defecto
            }
            new VentanaPrincipal().setVisible(true);
        });
    }
}
