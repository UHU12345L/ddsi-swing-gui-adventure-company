package Controlador;

import Modelo.Aventura;
import Modelo.AventuraDAO;
import Modelo.Cliente;
import Modelo.ClienteDAO;
import Modelo.Reserva;
import Modelo.ReservaDAO;
import Modelo.Turno;
import Modelo.TurnoDAO;
import Vista.GestionTablasReserva;
import Vista.VistaCRUDReserva;
import Vista.VistaMensajes;
import Vista.VistaReservas;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.WindowConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador de la gestión de reservas (menú Utilidades > Reservas).
 * @author Laura
 */
public class ControladorReserva implements ActionListener {

    private final SessionFactory sessionFactory;
    private final ReservaDAO reservaDAO;
    private final TurnoDAO turnoDAO;
    private final AventuraDAO aventuraDAO;
    private final ClienteDAO clienteDAO;
    private final VistaMensajes vistaMensajes;
    private final VistaReservas vReservas;         // JDialog con los desplegables, los datos del turno y la tabla
    private final VistaCRUDReserva vCRUDReserva;   // JDialog para nueva reserva y modificar reserva
    private String operacion;                      // "Nuevo" o "Modificar"
    private boolean cargandoCombos = false;        // true mientras se rellenan los desplegables

    // Formato de la fecha y hora de los turnos en los desplegables
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    ControladorReserva(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.reservaDAO = new ReservaDAO();
        this.turnoDAO = new TurnoDAO();
        this.aventuraDAO = new AventuraDAO();
        this.clienteDAO = new ClienteDAO();
        this.vistaMensajes = new VistaMensajes();
        this.vReservas = new VistaReservas();
        this.vCRUDReserva = new VistaCRUDReserva();
        GestionTablasReserva.inicializarTablaReservas(vReservas);
        GestionTablasReserva.dibujarTablaReservas(vReservas);
        configuraDialogos();
        addListeners();
    }

    private void configuraDialogos() {
        vReservas.setLocationRelativeTo(null);
        vReservas.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vReservas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vReservas.setResizable(false);

        vCRUDReserva.setLocationRelativeTo(null);
        vCRUDReserva.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDReserva.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDReserva.setResizable(false);
        // Campos que nunca se escriben a mano
        vCRUDReserva.jTextFieldIdReserva.setEditable(false);
        vCRUDReserva.jTextFieldTurno.setEditable(false);
        vCRUDReserva.jTextFieldImporte.setEditable(false);

        // Valoración: "Sin valorar" (NULL en la BD) o de 1 a 5
        vCRUDReserva.jComboBoxValoracion.removeAllItems();
        vCRUDReserva.jComboBoxValoracion.addItem("Sin valorar");
        for (int i = 1; i <= 5; i++) {
            vCRUDReserva.jComboBoxValoracion.addItem(String.valueOf(i));   // int -> "1", "2"...
        }

        // Los desplegables también avisan al controlador cuando se elige un elemento
        vReservas.jComboBoxAventura.setActionCommand("SeleccionaAventura");
        vReservas.jComboBoxTurno.setActionCommand("SeleccionaTurno");
    }

    private void addListeners() {
        vReservas.jComboBoxAventura.addActionListener(this);
        vReservas.jComboBoxTurno.addActionListener(this);
        vReservas.jButtonNuevaReserva.addActionListener(this);
        vReservas.jButtonModificarReserva.addActionListener(this);
        vReservas.jButtonBorrarReserva.addActionListener(this);
        vReservas.jButtonVolver.addActionListener(this);
        vCRUDReserva.jButtonAceptar.addActionListener(this);
        vCRUDReserva.jButtonCancelar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "SeleccionaAventura":
                if (!cargandoCombos) {   // removeAllItems/addItem también lanzan este evento: se ignora
                    cargaTurnos();
                }
                break;
            case "SeleccionaTurno":
                if (!cargandoCombos) {
                    refrescaDatosTurno();
                }
                break;
            case "NuevaReserva":
                nuevaReserva();
                break;
            case "ModificarReserva":
                modificarReserva();
                break;
            case "BorrarReserva":
                borrarReserva();
                break;
            case "VolverReservas":
                vReservas.dispose();
                break;
            case "AceptarReserva":
                aceptarReserva();
                break;
            case "CancelarReserva":
                vCRUDReserva.dispose();
                break;
        }
    }

    //ABRIR LA VENTANA

    /**
     * La llama ControladorPrincipal desde el menú Utilidades > Reservas.
     */
    public void gestionaReservas() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            List<Aventura> aventuras = aventuraDAO.listaAventuras(sesion);
            cargandoCombos = true;
            vReservas.jComboBoxAventura.removeAllItems();
            for (Aventura a : aventuras) {
                vReservas.jComboBoxAventura.addItem(a.getIdAventura() + " - " + a.getNombre());   // "AV001 - Senderos..."
            }
            cargandoCombos = false;
            tr.commit();
        } catch (Exception ex) {
            cargandoCombos = false;
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al cargar las aventuras\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        cargaTurnos();                  // turnos de la primera aventura (y sus reservas)
        vReservas.setTitle("Gestión de Reservas");
        vReservas.setVisible(true);     // modal: se queda aquí hasta pulsar Volver
    }

    // DESPLEGABLES

    /**
     * Rellena el desplegable de turnos con los de la aventura elegida.
     */
    private void cargaTurnos() {
        String idAventura = idSeleccionado(vReservas.jComboBoxAventura.getSelectedItem(), 5);   // "AV001"
        cargandoCombos = true;
        vReservas.jComboBoxTurno.removeAllItems();
        cargandoCombos = false;
        if (idAventura == null) {   // no hay aventuras
            refrescaDatosTurno();
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            List<Turno> turnos = turnoDAO.turnosDeAventura(sesion, idAventura);
            cargandoCombos = true;
            for (Turno t : turnos) {
                vReservas.jComboBoxTurno.addItem(t.getIdTurno() + " - " + t.getFechaHora().format(FORMATO_FECHA_HORA));
            }
            cargandoCombos = false;
            tr.commit();
        } catch (Exception ex) {
            cargandoCombos = false;
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vReservas, "Error al cargar los turnos\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        refrescaDatosTurno();   // datos y reservas del primer turno (o vacío si no tiene)
    }

    /**
     * Saca el id del texto de un desplegable: "AV001 - Senderos..." -> "AV001".
     * @param elegido elemento seleccionado (getSelectedItem), puede ser null
     * @param longitud número de caracteres del id (5 para AVnnn, Tnnnn y CLnnn)
     * @return el id, o null si no hay nada seleccionado
     */
    private String idSeleccionado(Object elegido, int longitud) {
        if (elegido == null) {
            return null;
        }
        return ((String) elegido).substring(0, longitud);
    }

    /**
     * Muestra los datos del turno elegido (guía, plazas, precio, edad mínima) y sus reservas en la tabla.
     */
    private void refrescaDatosTurno() {
        String idTurno = idSeleccionado(vReservas.jComboBoxTurno.getSelectedItem(), 5);
        GestionTablasReserva.vaciarTablaReservas();
        if (idTurno == null) {   // la aventura no tiene turnos
            vReservas.jLabelGuia.setText("Guía: -");
            vReservas.jLabelPlazas.setText("Plazas confirmadas: -");
            vReservas.jLabelPrecio.setText("Precio: -");
            vReservas.jLabelEdadMinima.setText("Edad mínima: -");
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Turno turno = turnoDAO.buscaTurnoPorId(sesion, idTurno);
            Long confirmadas = reservaDAO.cuentaConfirmadas(sesion, idTurno);

            vReservas.jLabelGuia.setText("Guía: " + turno.getGuia().getIdGuia() + " - "
                    + turno.getGuia().getNombre() + " " + turno.getGuia().getApellidos());
            vReservas.jLabelPlazas.setText("Plazas confirmadas: " + confirmadas + " / " + turno.getCapacidad());
            vReservas.jLabelPrecio.setText("Precio: " + turno.getAventura().getPrecio() + " €");
            vReservas.jLabelEdadMinima.setText("Edad mínima: " + turno.getAventura().getEdadMinima() + " años");

            List<Reserva> reservas = reservaDAO.reservasDeTurno(sesion, idTurno);
            GestionTablasReserva.rellenarTablaReservas(reservas);   // con la sesión abierta (lee el cliente)
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vReservas, "Error al cargar las reservas\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    //NUEVA RESERVA

    private void nuevaReserva() {
        String idTurno = idSeleccionado(vReservas.jComboBoxTurno.getSelectedItem(), 5);
        if (idTurno == null) {
            vistaMensajes.Mensaje(vReservas, "Seleccione un turno", "AVISO", "error");
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            String idReserva = reservaDAO.generaIdReserva(sesion);   // R13: Rnnnn
            Turno turno = turnoDAO.buscaTurnoPorId(sesion, idTurno);

            vCRUDReserva.jTextFieldIdReserva.setText(idReserva);
            vCRUDReserva.jTextFieldTurno.setText(textoTurno(turno));
            vCRUDReserva.jTextFieldImporte.setText(turno.getAventura().getPrecio() + " €");   // R9

            // Clientes: "CL001 - Nombre Apellidos"
            vCRUDReserva.jComboBoxCliente.removeAllItems();
            List<Cliente> clientes = clienteDAO.listaClientes(sesion);
            for (Cliente c : clientes) {
                vCRUDReserva.jComboBoxCliente.addItem(c.getIdCliente() + " - " + c.getNombre() + " " + c.getApellidos());
            }
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vReservas, "Error al preparar la reserva\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDReserva.jComboBoxCliente.setEnabled(true);   // en una nueva sí se elige el cliente
        // Una reserva nueva solo puede empezar PENDIENTE o CONFIRMADA (cancelarla no tiene sentido)
        vCRUDReserva.jComboBoxEstado.removeAllItems();
        vCRUDReserva.jComboBoxEstado.addItem("PENDIENTE");
        vCRUDReserva.jComboBoxEstado.addItem("CONFIRMADA");
        // En una nueva reserva no se introduce la valoración: se oculta
        vCRUDReserva.jLabelValoracion.setVisible(false);
        vCRUDReserva.jComboBoxValoracion.setVisible(false);
        vCRUDReserva.pack();   // reajusta el tamaño al ocultar la fila

        operacion = "Nuevo";
        vCRUDReserva.setTitle("Nueva Reserva");
        vCRUDReserva.setVisible(true);   // modal: espera hasta que se cierre
        refrescaDatosTurno();
    }

    //MODIFICAR RESERVA

    private void modificarReserva() {
        int fila = vReservas.jTableReservas.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(vReservas, "Seleccione una reserva de la tabla", "AVISO", "error");
            return;
        }
        String idReserva = (String) vReservas.jTableReservas.getValueAt(fila, 0);

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Reserva reserva = reservaDAO.buscaReservaPorId(sesion, idReserva);

            vCRUDReserva.jTextFieldIdReserva.setText(reserva.getIdReserva());
            vCRUDReserva.jTextFieldTurno.setText(textoTurno(reserva.getTurno()));
            vCRUDReserva.jTextFieldImporte.setText(reserva.getImporte() + " €");   // el importe guardado, no el precio actual
            // El cliente no se puede cambiar: solo se muestra el suyo
            Cliente c = reserva.getCliente();
            vCRUDReserva.jComboBoxCliente.removeAllItems();
            vCRUDReserva.jComboBoxCliente.addItem(c.getIdCliente() + " - " + c.getNombre() + " " + c.getApellidos());

            vCRUDReserva.jComboBoxEstado.removeAllItems();
            vCRUDReserva.jComboBoxEstado.addItem("PENDIENTE");
            vCRUDReserva.jComboBoxEstado.addItem("CONFIRMADA");
            vCRUDReserva.jComboBoxEstado.addItem("CANCELADA");
            vCRUDReserva.jComboBoxEstado.setSelectedItem(reserva.getEstado());

            if (reserva.getValoracion() == null) {
                vCRUDReserva.jComboBoxValoracion.setSelectedItem("Sin valorar");
            } else {
                vCRUDReserva.jComboBoxValoracion.setSelectedItem(String.valueOf(reserva.getValoracion()));
            }
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vReservas, "Error al cargar la reserva\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDReserva.jComboBoxCliente.setEnabled(false);   // no editable
        vCRUDReserva.jLabelValoracion.setVisible(true);
        vCRUDReserva.jComboBoxValoracion.setVisible(true);
        vCRUDReserva.pack();

        operacion = "Modificar";
        vCRUDReserva.setTitle("Modificar Reserva");
        vCRUDReserva.setVisible(true);
        refrescaDatosTurno();
    }

    //BOTÓN ACEPTAR

    private void aceptarReserva() {
        if (operacion.equals("Nuevo")) {
            insertaReserva();
        } else {
            actualizaReserva();
        }
    }

    private void insertaReserva() {
        String idReserva = vCRUDReserva.jTextFieldIdReserva.getText();
        String idTurno = idSeleccionado(vReservas.jComboBoxTurno.getSelectedItem(), 5);
        String idCliente = idSeleccionado(vCRUDReserva.jComboBoxCliente.getSelectedItem(), 5);   // "CL001"
        String estado = (String) vCRUDReserva.jComboBoxEstado.getSelectedItem();
        if (idCliente == null) {
            vistaMensajes.Mensaje(vCRUDReserva, "No hay clientes dados de alta", "AVISO", "error");
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Turno turno = turnoDAO.buscaTurnoPorId(sesion, idTurno);
            Cliente cliente = clienteDAO.buscaClientePorId(sesion, idCliente);
            LocalDateTime ahora = LocalDateTime.now();
            // R7: edad del cliente el día del turno
            int edad = Period.between(cliente.getFechaNacimiento(), turno.getFechaHora().toLocalDate()).getYears();

            String error = null;
            if (reservaDAO.existeReserva(sesion, idCliente, idTurno)) {
                error = "El cliente ya tiene una reserva en este turno (aunque esté cancelada)";
            } else if (!ahora.isBefore(turno.getFechaHora())) {
                error = "El turno ya ha empezado: la reserva debe hacerse antes (R6)";
            } else if (edad < turno.getAventura().getEdadMinima()) {
                error = "El cliente tendrá " + edad + " años el día del turno y la edad mínima es "
                        + turno.getAventura().getEdadMinima() + " (R7)";
            } else if (estado.equals("CONFIRMADA")
                    && reservaDAO.cuentaConfirmadas(sesion, idTurno) >= turno.getCapacidad()) {
                error = "El turno está completo: no quedan plazas confirmadas (R8)";
            }

            if (error != null) {
                tr.rollback();
                vistaMensajes.Mensaje(vCRUDReserva, error, "AVISO", "error");   // el diálogo sigue abierto
            } else {
                // R9: el importe es el precio de la aventura en este momento
                Reserva reserva = new Reserva(idReserva, ahora, turno.getAventura().getPrecio(), estado);
                reserva.setCliente(cliente);               // lados propietarios: van a la BD
                reserva.setTurno(turno);
                reservaDAO.insertaReserva(sesion, reserva);
                cliente.getReservas().add(reserva);        // lados inversos: solo memoria
                turno.getReservas().add(reserva);
                tr.commit();
                vistaMensajes.Mensaje(vCRUDReserva, "Reserva " + idReserva + " insertada correctamente", "AVISO", "info");
                vCRUDReserva.dispose();
            }
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vCRUDReserva, "Error al insertar la reserva\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void actualizaReserva() {
        String idReserva = vCRUDReserva.jTextFieldIdReserva.getText();
        String estado = (String) vCRUDReserva.jComboBoxEstado.getSelectedItem();
        String textoValoracion = (String) vCRUDReserva.jComboBoxValoracion.getSelectedItem();
        Short valoracion;
        if (textoValoracion.equals("Sin valorar")) {
            valoracion = null;                                 // NULL en la BD
        } else {
            valoracion = Short.parseShort(textoValoracion);    // "5" -> 5
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Reserva reserva = reservaDAO.buscaReservaPorId(sesion, idReserva);
            Turno turno = reserva.getTurno();
            String estadoAnterior = reserva.getEstado();
            Short valoracionAnterior = reserva.getValoracion();
            // Momento en que termina el turno (R10)
            LocalDateTime finTurno = turno.getFechaHora().plusMinutes(turno.getAventura().getDuracion());

            String error = null;
            if (estadoAnterior.equals("CANCELADA") && !estado.equals("CANCELADA")) {
                error = "Una reserva cancelada no puede volver a pendiente ni a confirmada (R11)";
            } else if (estado.equals("CONFIRMADA") && !estadoAnterior.equals("CONFIRMADA")
                    && reservaDAO.cuentaConfirmadas(sesion, turno.getIdTurno()) >= turno.getCapacidad()) {
                // solo se cuenta si pasa a confirmada: si ya lo estaba, ya ocupaba su plaza
                error = "El turno está completo: no se puede confirmar (R8)";
            } else if ((valoracion != null || valoracionAnterior != null) && !estado.equals("CONFIRMADA")) {
                error = "Solo se valoran reservas confirmadas, y una reserva valorada debe seguir confirmada (R10)";
            } else if (valoracion != null && !finTurno.isBefore(LocalDateTime.now())) {
                error = "Solo se puede valorar cuando el turno ya se ha realizado (R10)";
            }

            if (error != null) {
                tr.rollback();
                vistaMensajes.Mensaje(vCRUDReserva, error, "AVISO", "error");
            } else {
                reserva.setEstado(estado);           // objeto gestionado: basta con set + commit
                reserva.setValoracion(valoracion);
                tr.commit();
                vistaMensajes.Mensaje(vCRUDReserva, "Reserva " + idReserva + " modificada correctamente", "AVISO", "info");
                vCRUDReserva.dispose();
            }
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vCRUDReserva, "Error al modificar la reserva\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    //BORRAR RESERVA

    private void borrarReserva() {
        int fila = vReservas.jTableReservas.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(vReservas, "Seleccione una reserva de la tabla", "AVISO", "error");
            return;
        }
        String idReserva = (String) vReservas.jTableReservas.getValueAt(fila, 0);
        String nombreCliente = (String) vReservas.jTableReservas.getValueAt(fila, 2);   // columna "Nombre"

        int respuesta = vistaMensajes.Dialogo(vReservas, "¿Seguro que desea borrar la reserva "
                + idReserva + " de " + nombreCliente + "?");
        if (respuesta != 0) {   // 0 = Sí
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Reserva reserva = reservaDAO.buscaReservaPorId(sesion, idReserva);
            reserva.getCliente().getReservas().remove(reserva);   // se quita de los dos lados inversos
            reserva.getTurno().getReservas().remove(reserva);
            reservaDAO.eliminaReserva(sesion, reserva);
            tr.commit();
            vistaMensajes.Mensaje(vReservas, "Reserva " + idReserva + " eliminada correctamente", "AVISO", "info");
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vReservas, "Error al eliminar la reserva\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        refrescaDatosTurno();
    }

    //AUXILIAR

    /**
     * Texto del turno para el diálogo: "T0001 - 19/09/2026 09:00 - AV001 Senderos de Aracena".
     * Se llama con la sesión abierta (lee la aventura).
     */
    private String textoTurno(Turno turno) {
        return turno.getIdTurno() + " - " + turno.getFechaHora().format(FORMATO_FECHA_HORA) + " - "
                + turno.getAventura().getIdAventura() + " " + turno.getAventura().getNombre();
    }
}
