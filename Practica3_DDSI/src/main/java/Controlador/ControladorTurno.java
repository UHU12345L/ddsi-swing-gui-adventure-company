package Controlador;

import Modelo.Aventura;
import Modelo.AventuraDAO;
import Modelo.Guia;
import Modelo.GuiaDAO;
import Modelo.Turno;
import Modelo.TurnoDAO;
import Vista.GestionTablasTurno;
import Vista.VistaCRUDTurno;
import Vista.VistaMensajes;
import Vista.VistaTurnos;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import javax.swing.WindowConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador de la gestión de turnos de una aventura:
 *  - VistaTurnos (diálogo con la tabla y los botones Añadir Turno / Baja de Turno / Cerrar)
 *  - VistaCRUDTurno (diálogo modal para añadir un turno; el código se genera al abrirlo)
 * Comprueba las reglas R4 y R5 (solapes) antes de guardar.
 *
 * @author Laura
 */
public class ControladorTurno implements ActionListener {

    private final SessionFactory sessionFactory;
    private final TurnoDAO turnoDAO;
    private final AventuraDAO aventuraDAO;
    private final GuiaDAO guiaDAO;
    private final VistaMensajes vistaMensajes;
    private final VistaTurnos vTurnos;         // JDialog con la tabla de turnos
    private final VistaCRUDTurno vCRUDTurno;   // JDialog para añadir un turno
    private String idAventura;           // aventura cuyos turnos se están mostrando

    ControladorTurno(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.turnoDAO = new TurnoDAO();
        this.aventuraDAO = new AventuraDAO();
        this.guiaDAO = new GuiaDAO();
        this.vistaMensajes = new VistaMensajes();
        this.vTurnos = new VistaTurnos();
        this.vCRUDTurno = new VistaCRUDTurno();
        GestionTablasTurno.inicializarTablaTurnos(vTurnos);
        GestionTablasTurno.dibujarTablaTurnos(vTurnos);
        configuraDialogo();
        addListeners();
    }

    private void configuraDialogo() {
        vTurnos.setLocationRelativeTo(null);
        vTurnos.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vTurnos.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vTurnos.setResizable(false);

        // Mismo patrón para el diálogo de añadir turno (modal: setVisible(true) se queda esperando)
        vCRUDTurno.setLocationRelativeTo(null);
        vCRUDTurno.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDTurno.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDTurno.setResizable(false);
    }

    private void addListeners() {
        vTurnos.jButtonAnadirTurno.addActionListener(this);
        vTurnos.jButtonEliminarTurno.addActionListener(this);
        vTurnos.jButtonCerrarTurnos.addActionListener(this);
        vCRUDTurno.jButtonAceptar.addActionListener(this);
        vCRUDTurno.jButtonCancelar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "AnadirTurno":        // botón "Añadir Turno" de VistaTurnos -> abre VistaCRUDTurno
                nuevoTurno();
                break;
            case "AceptarTurno":       // botón "Aceptar" de VistaCRUDTurno -> valida y guarda
                anadirTurno();
                break;
            case "CancelarTurno":
                vCRUDTurno.dispose();
                break;
            case "EliminarTurno":
                eliminarTurno();
                break;
            case "CerrarTurnos":
                vTurnos.dispose();
                break;
        }
    }

    /**
     * La llama ControladorAventura al pulsar "Gestión de Turnos". Carga los datos y abre el diálogo.
     * @param idAventura aventura seleccionada en la tabla de aventuras
     */
    public void gestionaTurnos(String idAventura) {
        this.idAventura = idAventura;

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Aventura aventura = aventuraDAO.buscaAventuraPorId(sesion, idAventura);
            String textoAventura = aventura.getIdAventura() + ": " + aventura.getNombre()
                    + " (" + aventura.getDuracion() + " min)";
            vTurnos.jLabelAventura.setText("Aventura " + textoAventura);
            vCRUDTurno.jTextFieldAventura.setText(textoAventura);   // se muestra también al añadir

            // Desplegable de guías del diálogo de añadir: "G001 - Nombre Apellidos"
            vCRUDTurno.jComboBoxGuia.removeAllItems();
            List<Guia> guias = guiaDAO.listaGuias(sesion);
            for (Guia g : guias) {
                vCRUDTurno.jComboBoxGuia.addItem(g.getIdGuia() + " - " + g.getNombre() + " " + g.getApellidos());
            }
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al cargar los datos de la aventura\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        refrescaTablaTurnos();
        vTurnos.setTitle("Gestión de Turnos");
        vTurnos.setVisible(true);   // modal: se vuelve a ControladorAventura al cerrarlo
    }

    private void refrescaTablaTurnos() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            List<Turno> lTurnos = turnoDAO.turnosDeAventura(sesion, idAventura);
            GestionTablasTurno.vaciarTablaTurnos();
            GestionTablasTurno.rellenarTablaTurnos(lTurnos);   // con la sesión abierta (lee guía y reservas)
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vTurnos, "Error en la petición de turnos\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Botón "Añadir Turno": genera el código del turno (R13) y abre el diálogo VistaCRUDTurno vacío.
     */
    private void nuevoTurno() {
        String idTurno = null;
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            idTurno = turnoDAO.generaIdTurno(sesion);   // R13: Tnnnn (siguiente código libre)
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vTurnos, "Error al generar el código del turno\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDTurno.jTextFieldIdTurno.setText(idTurno);   // no editable: lo pone el programa
        vCRUDTurno.jDateChooserFecha.setDate(null);
        vCRUDTurno.jTextFieldHora.setText("");
        vCRUDTurno.jTextFieldCapacidad.setText("");
        vCRUDTurno.setVisible(true);   // modal: el código sigue aquí cuando se cierra el diálogo
        refrescaTablaTurnos();
    }

    /**
     * Botón "Aceptar" de VistaCRUDTurno: valida los datos, comprueba R4/R5 y guarda el turno.
     */
    private void anadirTurno() {
        String idTurno = vCRUDTurno.jTextFieldIdTurno.getText();
        Date fechaChooser = vCRUDTurno.jDateChooserFecha.getDate();
        String textoHora = vCRUDTurno.jTextFieldHora.getText().trim();
        String textoCapacidad = vCRUDTurno.jTextFieldCapacidad.getText().trim();

        if (fechaChooser == null) {
            vistaMensajes.Mensaje(vCRUDTurno, "Elija la fecha del turno", "AVISO", "error");
            return;
        }
        if (vCRUDTurno.jComboBoxGuia.getSelectedItem() == null) {
            vistaMensajes.Mensaje(vCRUDTurno, "No hay guías dados de alta", "AVISO", "error");
            return;
        }

        int hora;
        int minutos;
        short capacidad;
        try {
            String[] partes = textoHora.split(":");   // "09:30" -> {"09", "30"}
            hora = Integer.parseInt(partes[0]);
            minutos = Integer.parseInt(partes[1]);    // si no hay ":" salta ArrayIndexOutOfBoundsException
            capacidad = Short.parseShort(textoCapacidad);
        } catch (Exception ex) {
            vistaMensajes.Mensaje(vCRUDTurno, "La hora debe tener el formato HH:mm y la capacidad debe ser un número",
                    "AVISO", "error");
            return;
        }
        if (hora < 0 || hora > 23 || minutos < 0 || minutos > 59) {
            vistaMensajes.Mensaje(vCRUDTurno, "Hora no válida", "AVISO", "error");
            return;
        }
        if (capacidad <= 0) {   // CHECK capacidad > 0
            vistaMensajes.Mensaje(vCRUDTurno, "La capacidad debe ser mayor que 0", "AVISO", "error");
            return;
        }

        // fecha del calendario + hora escrita -> LocalDateTime
        LocalDateTime fechaHora = ConversorFechas.dateALocalDate(fechaChooser).atTime(hora, minutos);
        String elegido = (String) vCRUDTurno.jComboBoxGuia.getSelectedItem();
        String idGuia = elegido.substring(0, 4);   // "G001 - Ana López" -> "G001"

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Aventura aventura = aventuraDAO.buscaAventuraPorId(sesion, idAventura);
            Guia guia = guiaDAO.buscaGuiaPorId(sesion, idGuia);

            Turno turno = new Turno(idTurno, fechaHora, capacidad, aventura, guia);
            String error = compruebaSolapes(turno);   // R4 y R5
            if (error != null) {
                tr.rollback();
                vistaMensajes.Mensaje(vCRUDTurno, error, "AVISO", "error");
            } else {
                turnoDAO.insertaTurno(sesion, turno);
                aventura.getTurnos().add(turno);   // se sincronizan los dos lados inversos
                guia.getTurnos().add(turno);
                tr.commit();
                vistaMensajes.Mensaje(vCRUDTurno, "Turno " + idTurno + " añadido correctamente", "AVISO", "info");
                vCRUDTurno.dispose();   // se cierra el diálogo y nuevoTurno() refresca la tabla
            }
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vCRUDTurno, "Error al añadir el turno\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void eliminarTurno() {
        int fila = vTurnos.jTableTurnos.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(vTurnos, "Seleccione un turno de la tabla", "AVISO", "error");
            return;
        }
        String idTurno = (String) vTurnos.jTableTurnos.getValueAt(fila, 0);

        int respuesta = vistaMensajes.Dialogo(vTurnos, "¿Desea eliminar el turno " + idTurno + "?");
        if (respuesta != 0) {
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Turno turno = turnoDAO.buscaTurnoPorId(sesion, idTurno);
            if (!turno.getReservas().isEmpty()) {
                tr.rollback();
                vistaMensajes.Mensaje(vTurnos, "No se puede eliminar el turno " + idTurno + " porque tiene reservas",
                        "AVISO", "error");
            } else {
                turno.getAventura().getTurnos().remove(turno);   // se quita de los dos lados inversos
                turno.getGuia().getTurnos().remove(turno);
                turnoDAO.eliminaTurno(sesion, turno);
                tr.commit();
                vistaMensajes.Mensaje(vTurnos, "Turno " + idTurno + " eliminado correctamente", "AVISO", "info");
            }
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vTurnos, "Error al eliminar el turno\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        refrescaTablaTurnos();
    }

    //REGLAS R4 Y R5

    /**
     * Comprueba que el turno no se solapa con otro de su aventura (R4) ni con otro de su guía (R5).
     * Intervalos semiabiertos [inicio, fin): dos turnos contiguos (uno empieza cuando acaba el otro) son válidos.
     * Es static porque ControladorAventura también la usa al cambiar la duración (R12).
     * Se llama con la sesión abierta (recorre colecciones).
     * @param turno turno a comprobar (con fechaHora, aventura y guía)
     * @return mensaje de error, o null si no hay solapes
     */
    static String compruebaSolapes(Turno turno) {
        LocalDateTime inicio = turno.getFechaHora();
        LocalDateTime fin = inicio.plusMinutes(turno.getAventura().getDuracion());

        // R4: turnos de la misma aventura
        for (Turno t : turno.getAventura().getTurnos()) {
            if (!t.getIdTurno().equals(turno.getIdTurno())) {   // no se compara consigo mismo
                LocalDateTime finOtro = t.getFechaHora().plusMinutes(t.getAventura().getDuracion());
                if (inicio.isBefore(finOtro) && t.getFechaHora().isBefore(fin)) {
                    return "El turno se solapa con el turno " + t.getIdTurno() + " de la misma aventura (R4)";
                }
            }
        }
        // R5: turnos del mismo guía (de cualquier aventura, cada uno con su propia duración)
        for (Turno t : turno.getGuia().getTurnos()) {
            if (!t.getIdTurno().equals(turno.getIdTurno())) {
                LocalDateTime finOtro = t.getFechaHora().plusMinutes(t.getAventura().getDuracion());
                if (inicio.isBefore(finOtro) && t.getFechaHora().isBefore(fin)) {
                    return "El guía " + turno.getGuia().getIdGuia() + " ya tiene el turno " + t.getIdTurno()
                            + " a esa hora (R5)";
                }
            }
        }
        return null;
    }
}