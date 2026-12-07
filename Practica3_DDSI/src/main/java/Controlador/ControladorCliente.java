package Controlador;

import Modelo.Cliente;
import Modelo.ClienteDAO;
import Vista.GestionTablasCliente;
import Vista.VistaCRUDCliente;
import Vista.VistaGestionClientes;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.Period;
import java.util.Date;
import java.util.List;
import javax.swing.WindowConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Laura
 */
public class ControladorCliente implements ActionListener {

    private final SessionFactory sessionFactory;
    private final ClienteDAO clienteDAO;
    private final VistaMensajes vistaMensajes;
    private final VistaGestionClientes vClientes;   // panel con la tabla y los 3 botones
    private final VistaCRUDCliente vCRUDCliente;    // JDialog para dar de alta y modificar
    private String operacion;                       // "Nuevo" o "Modificar": qué hace Aceptar

    ControladorCliente(SessionFactory sessionFactory, VistaGestionClientes vClientes) {
        this.sessionFactory = sessionFactory;
        this.vClientes = vClientes;
        this.clienteDAO = new ClienteDAO();
        this.vistaMensajes = new VistaMensajes();
        this.vCRUDCliente = new VistaCRUDCliente();
        GestionTablasCliente.inicializarTablaClientes(vClientes);   // el modelo se crea una sola vez
        configuraDialogoCRUD();
        addListeners();
    }

    /**
     * Configura el JDialog una sola vez: modal, centrado, no redimensionable y desplegables rellenos.
     */
    private void configuraDialogoCRUD() {
        vCRUDCliente.setLocationRelativeTo(null);
        vCRUDCliente.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);   // bloquea el resto de la aplicación
        vCRUDCliente.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);  // la X lo cierra
        vCRUDCliente.setResizable(false);
        vCRUDCliente.jTextFieldIdCliente.setEditable(false);   // el código lo genera la aplicación (R13)

        vCRUDCliente.jComboBoxIdioma.removeAllItems();          // quita los "Item 1, Item 2..." de NetBeans
        vCRUDCliente.jComboBoxIdioma.addItem("ES");
        vCRUDCliente.jComboBoxIdioma.addItem("EN");
        vCRUDCliente.jComboBoxIdioma.addItem("FR");
        vCRUDCliente.jComboBoxIdioma.addItem("DE");

        vCRUDCliente.jComboBoxCategoria.removeAllItems();
        vCRUDCliente.jComboBoxCategoria.addItem("GENERAL");
        vCRUDCliente.jComboBoxCategoria.addItem("INFANTIL");
        vCRUDCliente.jComboBoxCategoria.addItem("ESTUDIANTE");
        vCRUDCliente.jComboBoxCategoria.addItem("SENIOR");
    }

    /**
     * Botones del panel y del diálogo. Se registran una vez (si no, cada clic se ejecutaría varias veces).
     */
    private void addListeners() {
        vClientes.jButtonNuevoCliente.addActionListener(this);
        vClientes.jButtonBajaCliente.addActionListener(this);
        vClientes.jButtonModificarCliente.addActionListener(this);
        vCRUDCliente.jButtonAceptar.addActionListener(this);
        vCRUDCliente.jButtonCancelar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "NuevoCliente":
                nuevoCliente();
                break;
            case "BajaCliente":
                bajaCliente();
                break;
            case "ModificarCliente":
                modificarCliente();
                break;
            case "AceptarCliente":
                aceptarCliente();
                break;
            case "CancelarCliente":
                vCRUDCliente.dispose();   // se cierra sin tocar la BD
                break;
        }
    }

    /**
     * Prepara la tabla y la rellena. Se llama cada vez que se abre Gestión de Clientes.
     */
    public void InicializarVista() {
        GestionTablasCliente.dibujarTablaClientes(vClientes);
        refrescaTablaClientes();
    }

    private void refrescaTablaClientes() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            List<Cliente> lClientes = clienteDAO.listaClientes(sesion);
            GestionTablasCliente.vaciarTablaClientes();
            GestionTablasCliente.rellenarTablaClientes(lClientes);
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error en la petición de clientes\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void nuevoCliente() {
        String idCliente = null;
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            idCliente = clienteDAO.generaIdCliente(sesion);   // R13: MAX + 1 con formato CLnnn
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al generar el código del cliente\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        limpiaFormulario();
        vCRUDCliente.jTextFieldIdCliente.setText(idCliente);
        operacion = "Nuevo";
        vCRUDCliente.setTitle("Nuevo Cliente");
        vCRUDCliente.setVisible(true);   // modal: el método se queda aquí hasta que se cierre el diálogo
        refrescaTablaClientes();         // al cerrarse, se actualiza la tabla
    }

    private void bajaCliente() {
        int fila = vClientes.jTableClientes.getSelectedRow();   // -1 si no hay fila seleccionada
        if (fila == -1) {
            vistaMensajes.Mensaje(null, "Seleccione un cliente de la tabla", "AVISO", "error");
            return;
        }
        String idCliente = (String) vClientes.jTableClientes.getValueAt(fila, 0);   // columna 0 = código

        int respuesta = vistaMensajes.Dialogo(null, "¿Desea eliminar el cliente " + idCliente + "?");
        if (respuesta != 0) {   // 0 = Sí; No, Cancelar o la X no hacen nada
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Cliente cliente = clienteDAO.buscaClientePorId(sesion, idCliente);
            if (!cliente.getReservas().isEmpty()) {
                // RESERVA tiene clave ajena a CLIENTE: no se puede borrar un cliente con reservas
                tr.rollback();
                vistaMensajes.Mensaje(null, "No se puede eliminar el cliente " + idCliente + " porque tiene reservas",
                        "AVISO", "error");
            } else {
                clienteDAO.eliminaCliente(sesion, cliente);
                tr.commit();
                vistaMensajes.Mensaje(null, "Cliente " + idCliente + " eliminado correctamente", "AVISO", "info");
            }
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al eliminar el cliente\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        refrescaTablaClientes();
    }

    private void modificarCliente() {
        int fila = vClientes.jTableClientes.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(null, "Seleccione un cliente de la tabla", "AVISO", "error");
            return;
        }
        String idCliente = (String) vClientes.jTableClientes.getValueAt(fila, 0);

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Cliente cliente = clienteDAO.buscaClientePorId(sesion, idCliente);
            cargaFormulario(cliente);   // se pasan los datos del cliente al diálogo
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al cargar el cliente\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        operacion = "Modificar";
        vCRUDCliente.setTitle("Modificar Cliente");
        vCRUDCliente.setVisible(true);
        refrescaTablaClientes();
    }

    /**
     * Valida los datos y, si están bien, inserta (Nuevo) o actualiza (Modificar).
     * Si algo falla se muestra el error y el diálogo sigue abierto.
     */
    private void aceptarCliente() {
        String idCliente = vCRUDCliente.jTextFieldIdCliente.getText();
        String nombre = vCRUDCliente.jTextFieldNombre.getText().trim();
        String apellidos = vCRUDCliente.jTextFieldApellidos.getText().trim();
        String telefono = vCRUDCliente.jTextFieldTelefono.getText().trim();
        String email = vCRUDCliente.jTextFieldEmail.getText().trim();
        String idioma = (String) vCRUDCliente.jComboBoxIdioma.getSelectedItem();        // getSelectedItem devuelve Object
        String categoria = (String) vCRUDCliente.jComboBoxCategoria.getSelectedItem();
        Date fechaChooser = vCRUDCliente.jDateChooserFechaNacimiento.getDate();          // null si no se ha elegido

        //Restricciones de los atributos (tabla CLIENTE)
        if (nombre.isEmpty() || apellidos.isEmpty()) {
            vistaMensajes.Mensaje(vCRUDCliente, "El nombre y los apellidos son obligatorios", "AVISO", "error");
            return;
        }
        if (nombre.length() > 50 || apellidos.length() > 100) {
            vistaMensajes.Mensaje(vCRUDCliente, "Nombre: máximo 50 caracteres. Apellidos: máximo 100", "AVISO", "error");
            return;
        }
        if (telefono.length() > 15) {
            vistaMensajes.Mensaje(vCRUDCliente, "El teléfono admite como máximo 15 caracteres", "AVISO", "error");
            return;
        }
        if (email.length() > 100) {
            vistaMensajes.Mensaje(vCRUDCliente, "El email admite como máximo 100 caracteres", "AVISO", "error");
            return;
        }
        if (fechaChooser == null) {
            vistaMensajes.Mensaje(vCRUDCliente, "La fecha de nacimiento es obligatoria", "AVISO", "error");
            return;
        }
        LocalDate fechaNacimiento = ConversorFechas.dateALocalDate(fechaChooser);

        //Reglas de negocio
        // R1: estrictamente anterior a hoy
        if (!fechaNacimiento.isBefore(LocalDate.now())) {
            vistaMensajes.Mensaje(vCRUDCliente, "La fecha de nacimiento debe ser anterior a hoy (R1)", "AVISO", "error");
            return;
        }
        // R2: categoría coherente con la edad
        int edad = Period.between(fechaNacimiento, LocalDate.now()).getYears();
        if (categoria.equals("INFANTIL") && edad > 14) {
            vistaMensajes.Mensaje(vCRUDCliente, "La categoría INFANTIL exige 14 años o menos (R2)", "AVISO", "error");
            return;
        }
        if (categoria.equals("SENIOR") && edad < 65) {
            vistaMensajes.Mensaje(vCRUDCliente, "La categoría SENIOR exige 65 años o más (R2)", "AVISO", "error");
            return;
        }

        // Teléfono y email son opcionales: vacíos se guardan como NULL (y no "", por el UNIQUE del email)
        if (telefono.isEmpty()) {
            telefono = null;
        }
        if (email.isEmpty()) {
            email = null;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            if (operacion.equals("Nuevo")) {
                if (email != null && clienteDAO.existeEmail(sesion, email)) {
                    tr.rollback();
                    vistaMensajes.Mensaje(vCRUDCliente, "Ya existe un cliente con ese email", "AVISO", "error");
                    return;   // el finally cierra la sesión igualmente
                }
                Cliente cliente = new Cliente(idCliente, nombre, apellidos, telefono,
                        fechaNacimiento, email, idioma, categoria);
                clienteDAO.insertaCliente(sesion, cliente);
                tr.commit();
                vistaMensajes.Mensaje(vCRUDCliente, "Cliente " + idCliente + " insertado correctamente", "AVISO", "info");
            } else {
                if (email != null && clienteDAO.existeEmailOtroCliente(sesion, email, idCliente)) {
                    tr.rollback();
                    vistaMensajes.Mensaje(vCRUDCliente, "Ya existe otro cliente con ese email", "AVISO", "error");
                    return;
                }
                Cliente cliente = clienteDAO.buscaClientePorId(sesion, idCliente);
                // Objeto cargado en la sesión: basta con los set y el commit (dirty checking)
                cliente.setNombre(nombre);
                cliente.setApellidos(apellidos);
                cliente.setTelefono(telefono);
                cliente.setFechaNacimiento(fechaNacimiento);
                cliente.setEmail(email);
                cliente.setIdiomaPreferido(idioma);
                cliente.setCategoria(categoria);
                tr.commit();
                vistaMensajes.Mensaje(vCRUDCliente, "Cliente " + idCliente + " modificado correctamente", "AVISO", "info");
            }
            vCRUDCliente.dispose();   // solo se cierra si todo ha ido bien
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vCRUDCliente, "Error al guardar el cliente\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    //AUXILIARES DEL FORMULARIO

    private void limpiaFormulario() {
        vCRUDCliente.jTextFieldIdCliente.setText("");
        vCRUDCliente.jTextFieldNombre.setText("");
        vCRUDCliente.jTextFieldApellidos.setText("");
        vCRUDCliente.jTextFieldTelefono.setText("");
        vCRUDCliente.jTextFieldEmail.setText("");
        vCRUDCliente.jDateChooserFechaNacimiento.setDate(null);   // calendario vacío
        vCRUDCliente.jComboBoxIdioma.setSelectedIndex(0);          // primera opción
        vCRUDCliente.jComboBoxCategoria.setSelectedIndex(0);
    }

    private void cargaFormulario(Cliente cliente) throws Exception {
        vCRUDCliente.jTextFieldIdCliente.setText(cliente.getIdCliente());
        vCRUDCliente.jTextFieldNombre.setText(cliente.getNombre());
        vCRUDCliente.jTextFieldApellidos.setText(cliente.getApellidos());
        vCRUDCliente.jTextFieldTelefono.setText(cliente.getTelefono());   // si es null, el campo queda vacío
        vCRUDCliente.jTextFieldEmail.setText(cliente.getEmail());
        vCRUDCliente.jDateChooserFechaNacimiento.setDate(ConversorFechas.localDateADate(cliente.getFechaNacimiento()));
        vCRUDCliente.jComboBoxIdioma.setSelectedItem(cliente.getIdiomaPreferido());   // selecciona "ES", "EN"...
        vCRUDCliente.jComboBoxCategoria.setSelectedItem(cliente.getCategoria());
    }
}