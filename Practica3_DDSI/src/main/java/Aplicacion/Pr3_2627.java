package Aplicacion;

import Controlador.ControladorConexion;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

/**
 * Clase principal de la aplicación "Huelva Sin Límites" (Práctica 3 de DDSI).
 *
 * <pre>{@code
 * MAPA DEL PROYECTO (dónde está cada cosa):
 *  Aplicacion  Pr3_2627 ............ main: Nimbus + abre la ventana de conexión.
 *  Config      HibernateUtil ....... crea la SessionFactory con el usuario/contraseña del login.
 *  Controlador ControladorConexion . login (VistaConexion). Si conecta, crea ControladorPrincipal.
 *              ControladorPrincipal  menú + CardLayout + crea el resto de controladores. RECETA EXAMEN aquí.
 *              ControladorCliente / ControladorGuia ... tabla + CRUD (VistaGestionXxx + VistaCRUDXxx).
 *              ControladorAventura . tabla + FILTRO + CRUD; abre ControladorTurno.
 *              ControladorTurno .... VistaTurnos (tabla) + VistaCRUDTurno (añadir) + reglas R4/R5.
 *              ControladorReserva .. VistaReservas + VistaCRUDReserva + reglas de reservas.
 *              ControladorEstadisticas  Utilidades > Estadísticas (combo + labels + barra). PLANTILLA "datos en labels".
 *              ConversorFechas ..... Date (JDateChooser) <-> LocalDate.
 *  Modelo      Entidades (Aventura, Turno, Guia, Cliente, Reserva) y sus DAO (consultas HQL / SQL nativa).
 *  Vista       Paneles y JDialogs (.form), GestionTablasXxx (modelo de cada JTable), UtilTablas (ancho de columnas),
 *              VistaMensajes (Mensaje = aviso, Dialogo = pregunta Sí/No -> 0 es Sí).
 *
 * PATRÓN DE TODA OPERACIÓN CON LA BD (copiar tal cual):
 *   Session sesion = null; Transaction tr = null;
 *   try { sesion = sessionFactory.openSession(); tr = sesion.beginTransaction(); ...DAO...; tr.commit(); }
 *   catch (Exception ex) { if (tr != null && tr.isActive()) tr.rollback(); mensaje de error }
 *   finally { if (sesion != null && sesion.isOpen()) sesion.close(); }
 * }</pre>
 *
 * @author Laura
 */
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