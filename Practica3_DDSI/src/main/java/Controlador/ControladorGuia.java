package Controlador;

import Modelo.Guia;
import Modelo.GuiaDAO;
import Vista.GestionTablasGuia;
import Vista.VistaCRUDGuia;
import Vista.VistaGestionGuias;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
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
public class ControladorGuia implements ActionListener {

    private final SessionFactory sessionFactory;
    private final GuiaDAO guiaDAO;
    private final VistaMensajes vistaMensajes;
    private final VistaGestionGuias vGuias;
    private final VistaCRUDGuia vCRUDGuia;
    private String operacion;   // "Nuevo" o "Modificar"

    ControladorGuia(SessionFactory sessionFactory, VistaGestionGuias vGuias) {
        this.sessionFactory = sessionFactory;
        this.vGuias = vGuias;
        this.guiaDAO = new GuiaDAO();
        this.vistaMensajes = new VistaMensajes();
        this.vCRUDGuia = new VistaCRUDGuia();
        GestionTablasGuia.inicializarTablaGuias(vGuias);
        configuraDialogoCRUD();
        addListeners();
    }

    private void configuraDialogoCRUD() {
        vCRUDGuia.setLocationRelativeTo(null);
        vCRUDGuia.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDGuia.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDGuia.setResizable(false);
        vCRUDGuia.jTextFieldIdGuia.setEditable(false);   // R13
    }

    private void addListeners() {
        vGuias.jButtonNuevoGuia.addActionListener(this);
        vGuias.jButtonBajaGuia.addActionListener(this);
        vGuias.jButtonModificarGuia.addActionListener(this);
        vCRUDGuia.jButtonAceptar.addActionListener(this);
        vCRUDGuia.jButtonCancelar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "NuevoGuia":
                nuevoGuia();
                break;
            case "BajaGuia":
                bajaGuia();
                break;
            case "ModificarGuia":
                modificarGuia();
                break;
            case "AceptarGuia":
                aceptarGuia();
                break;
            case "CancelarGuia":
                vCRUDGuia.dispose();
                break;
        }
    }

    public void InicializarVista() {
        GestionTablasGuia.dibujarTablaGuias(vGuias);
        refrescaTablaGuias();
    }

    private void refrescaTablaGuias() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            List<Guia> lGuias = guiaDAO.listaGuias(sesion);
            GestionTablasGuia.vaciarTablaGuias();
            GestionTablasGuia.rellenarTablaGuias(lGuias);
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error en la petición de guías\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void nuevoGuia() {
        String idGuia = null;
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            idGuia = guiaDAO.generaIdGuia(sesion);   // R13: Gnnn
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al generar el código del guía\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        limpiaFormulario();
        vCRUDGuia.jTextFieldIdGuia.setText(idGuia);
        operacion = "Nuevo";
        vCRUDGuia.setTitle("Nuevo Guía");
        vCRUDGuia.setVisible(true);
        refrescaTablaGuias();
    }

    private void bajaGuia() {
        int fila = vGuias.jTableGuias.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(null, "Seleccione un guía de la tabla", "AVISO", "error");
            return;
        }
        String idGuia = (String) vGuias.jTableGuias.getValueAt(fila, 0);

        int respuesta = vistaMensajes.Dialogo(null, "¿Desea eliminar el guía " + idGuia + "?");
        if (respuesta != 0) {
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Guia guia = guiaDAO.buscaGuiaPorId(sesion, idGuia);
            if (!guia.getTurnos().isEmpty()) {
                // TURNO tiene clave ajena a GUIA (sin ON DELETE CASCADE)
                tr.rollback();
                vistaMensajes.Mensaje(null, "No se puede eliminar el guía " + idGuia + " porque tiene turnos asignados",
                        "AVISO", "error");
            } else {
                guiaDAO.eliminaGuia(sesion, guia);
                tr.commit();
                vistaMensajes.Mensaje(null, "Guía " + idGuia + " eliminado correctamente", "AVISO", "info");
            }
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al eliminar el guía\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        refrescaTablaGuias();
    }

    private void modificarGuia() {
        int fila = vGuias.jTableGuias.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(null, "Seleccione un guía de la tabla", "AVISO", "error");
            return;
        }
        String idGuia = (String) vGuias.jTableGuias.getValueAt(fila, 0);

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Guia guia = guiaDAO.buscaGuiaPorId(sesion, idGuia);
            vCRUDGuia.jTextFieldIdGuia.setText(guia.getIdGuia());
            vCRUDGuia.jTextFieldNombre.setText(guia.getNombre());
            vCRUDGuia.jTextFieldApellidos.setText(guia.getApellidos());
            vCRUDGuia.jTextFieldTelefono.setText(guia.getTelefono());
            vCRUDGuia.jTextFieldEmail.setText(guia.getEmail());
            vCRUDGuia.jDateChooserFechaAlta.setDate(guia.getFechaAlta());   // ya es Date: no hace falta convertir
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al cargar el guía\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        operacion = "Modificar";
        vCRUDGuia.setTitle("Modificar Guía");
        vCRUDGuia.setVisible(true);
        refrescaTablaGuias();
    }

    private void aceptarGuia() {
        String idGuia = vCRUDGuia.jTextFieldIdGuia.getText();
        String nombre = vCRUDGuia.jTextFieldNombre.getText().trim();
        String apellidos = vCRUDGuia.jTextFieldApellidos.getText().trim();
        String telefono = vCRUDGuia.jTextFieldTelefono.getText().trim();
        String email = vCRUDGuia.jTextFieldEmail.getText().trim();
        Date fechaChooser = vCRUDGuia.jDateChooserFechaAlta.getDate();

        // En GUIA todos los campos son obligatorios (teléfono y email también, a diferencia de CLIENTE)
        if (nombre.isEmpty() || apellidos.isEmpty() || telefono.isEmpty() || email.isEmpty()) {
            vistaMensajes.Mensaje(vCRUDGuia, "Todos los campos son obligatorios", "AVISO", "error");
            return;
        }
        if (nombre.length() > 50 || apellidos.length() > 100) {
            vistaMensajes.Mensaje(vCRUDGuia, "Nombre: máximo 50 caracteres. Apellidos: máximo 100", "AVISO", "error");
            return;
        }
        if (telefono.length() > 15 || email.length() > 100) {
            vistaMensajes.Mensaje(vCRUDGuia, "Teléfono: máximo 15 caracteres. Email: máximo 100", "AVISO", "error");
            return;
        }
        if (fechaChooser == null) {
            vistaMensajes.Mensaje(vCRUDGuia, "La fecha de alta es obligatoria", "AVISO", "error");
            return;
        }
        LocalDate fechaAltaLocal = ConversorFechas.dateALocalDate(fechaChooser);
        // R3: fecha de alta estrictamente anterior a hoy
        if (!fechaAltaLocal.isBefore(LocalDate.now())) {
            vistaMensajes.Mensaje(vCRUDGuia, "La fecha de alta debe ser anterior a hoy (R3)", "AVISO", "error");
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            // Se vuelve a pasar a Date para que se guarde sin la hora que trae el calendario
            Date fechaAlta = ConversorFechas.localDateADate(fechaAltaLocal);

            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            if (operacion.equals("Nuevo")) {
                if (guiaDAO.existeEmail(sesion, email)) {
                    tr.rollback();
                    vistaMensajes.Mensaje(vCRUDGuia, "Ya existe un guía con ese email", "AVISO", "error");
                    return;
                }
                Guia guia = new Guia(idGuia, nombre, apellidos, telefono, email, fechaAlta);
                guiaDAO.insertaGuia(sesion, guia);
                tr.commit();
                vistaMensajes.Mensaje(vCRUDGuia, "Guía " + idGuia + " insertado correctamente", "AVISO", "info");
            } else {
                if (guiaDAO.existeEmailOtroGuia(sesion, email, idGuia)) {
                    tr.rollback();
                    vistaMensajes.Mensaje(vCRUDGuia, "Ya existe otro guía con ese email", "AVISO", "error");
                    return;
                }
                Guia guia = guiaDAO.buscaGuiaPorId(sesion, idGuia);
                guia.setNombre(nombre);
                guia.setApellidos(apellidos);
                guia.setTelefono(telefono);
                guia.setEmail(email);
                guia.setFechaAlta(fechaAlta);
                tr.commit();
                vistaMensajes.Mensaje(vCRUDGuia, "Guía " + idGuia + " modificado correctamente", "AVISO", "info");
            }
            vCRUDGuia.dispose();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vCRUDGuia, "Error al guardar el guía\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void limpiaFormulario() {
        vCRUDGuia.jTextFieldIdGuia.setText("");
        vCRUDGuia.jTextFieldNombre.setText("");
        vCRUDGuia.jTextFieldApellidos.setText("");
        vCRUDGuia.jTextFieldTelefono.setText("");
        vCRUDGuia.jTextFieldEmail.setText("");
        vCRUDGuia.jDateChooserFechaAlta.setDate(null);
    }
}