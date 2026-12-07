package Aplicacion;

import Controlador.ControladorConexion;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

public class Pr3_2627 {

    public static void main(String[] args) {
        // Look and Feel Nimbus (viene con Java): cambia el aspecto de todos los componentes
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (Exception e) {
            System.err.println("No se pudo aplicar el Look and Feel: " + e.getMessage());
        }
        /*
         * Se inicia la aplicación creando el controlador de conexión.
         * La interfaz se crea en el hilo de Swing con invokeLater.
         */
        SwingUtilities.invokeLater(() -> new ControladorConexion());
    }
}