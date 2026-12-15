package Controlador;

import Modelo.Aventura;
import Modelo.AventuraDAO;
import Modelo.Reserva;
import Modelo.Turno;
import Modelo.TurnoDAO;
import Vista.GestionTablasAventura;
import Vista.VistaCRUDAventura;
import Vista.VistaGestionAventuras;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.Period;
import java.util.List;
import javax.swing.WindowConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador del panel "Gestión de Aventuras": tabla, filtro de búsqueda y CRUD (Nuevo/Baja/Modificar).
 * También abre la gestión de turnos de la aventura seleccionada (ControladorTurno).
 *
 * EXAMEN - dónde tocar:
 *  - Nuevo botón en el panel  -> addListeners() + case en actionPerformed() + método privado.
 *  - Otro criterio de filtro   -> añadir el texto al combo (VistaGestionAventuras) y un else if en AventuraDAO.filtraAventuras.
 *  - Mostrar otra columna      -> GestionTablasAventura (columnasTabla + fila[i]).
 *
 * @author Laura
 */
public class ControladorAventura implements ActionListener {

    private final SessionFactory sessionFactory;
    private final AventuraDAO aventuraDAO;
    private final TurnoDAO turnoDAO;
    private final VistaMensajes vistaMensajes;
    private final VistaGestionAventuras vAventuras;
    private final VistaCRUDAventura vCRUDAventura;
    private final ControladorTurno controladorTurno;   // gestiona el diálogo de turnos
    private String operacion;                          // "Nuevo" o "Modificar"

    // Filtro activo de la tabla: si campoFiltro es null se muestran todas las aventuras
    private String campoFiltro = null;   // "Nombre", "Tipo", "Dificultad" o "Precio máximo"
    private String valorFiltro = null;   // texto que ha escrito el usuario

    ControladorAventura(SessionFactory sessionFactory, VistaGestionAventuras vAventuras) {
        this.sessionFactory = sessionFactory;
        this.vAventuras = vAventuras;
        this.aventuraDAO = new AventuraDAO();
        this.turnoDAO = new TurnoDAO();
        this.vistaMensajes = new VistaMensajes();
        this.vCRUDAventura = new VistaCRUDAventura();
        this.controladorTurno = new ControladorTurno(sessionFactory);   // los turnos dependen de las aventuras
        GestionTablasAventura.inicializarTablaAventuras(vAventuras);
        configuraDialogoCRUD();
        addListeners();
    }

    private void configuraDialogoCRUD() {
        vCRUDAventura.setLocationRelativeTo(null);
        vCRUDAventura.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDAventura.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vCRUDAventura.setResizable(false);
        vCRUDAventura.jTextFieldIdAventura.setEditable(false);   // R13

        // Valores permitidos por los CHECK de la tabla AVENTURA
        String[] tipos = {"SENDERISMO", "CICLOTURISMO", "KAYAK", "ESCALADA", "BARRANQUISMO",
            "RUTA_ECUESTRE", "VISITA_URBANA", "VISITA_MUSEO", "VISITA_MONUMENTO", "RUTA_GASTRONOMICA"};
        vCRUDAventura.jComboBoxTipo.removeAllItems();
        for (String tipo : tipos) {
            vCRUDAventura.jComboBoxTipo.addItem(tipo);
        }
        vCRUDAventura.jComboBoxDificultad.removeAllItems();
        vCRUDAventura.jComboBoxDificultad.addItem("BAJA");
        vCRUDAventura.jComboBoxDificultad.addItem("MEDIA");
        vCRUDAventura.jComboBoxDificultad.addItem("ALTA");
    }

    private void addListeners() {
        vAventuras.jButtonNuevaAventura.addActionListener(this);
        vAventuras.jButtonBajaAventura.addActionListener(this);
        vAventuras.jButtonModificarAventura.addActionListener(this);
        vAventuras.jButtonGestionTurnos.addActionListener(this);
        vAventuras.jButtonFiltrar.addActionListener(this);
        vAventuras.jButtonQuitarFiltro.addActionListener(this);
        vCRUDAventura.jButtonAceptar.addActionListener(this);
        vCRUDAventura.jButtonCancelar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "NuevaAventura":
                nuevaAventura();
                break;
            case "BajaAventura":
                bajaAventura();
                break;
            case "ModificarAventura":
                modificarAventura();
                break;
            case "GestionTurnos":
                gestionTurnos();
                break;
            case "FiltrarAventuras":
                filtrarAventuras();
                break;
            case "QuitarFiltroAventuras":
                quitarFiltro();
                break;
            case "AceptarAventura":
                aceptarAventura();
                break;
            case "CancelarAventura":
                vCRUDAventura.dispose();
                break;
        }
    }

    public void InicializarVista() {
        GestionTablasAventura.dibujarTablaAventuras(vAventuras);
        refrescaTablaAventuras();
    }

    /**
     * Vuelve a leer las aventuras de la BD y las pinta en la tabla.
     * Si hay un filtro activo se respeta (así tras Nuevo/Modificar no se pierde el filtro).
     * @return número de aventuras mostradas
     */
    private int refrescaTablaAventuras() {
        int total = 0;
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            List<Aventura> lAventuras;
            if (campoFiltro == null) {
                lAventuras = aventuraDAO.listaAventuras(sesion);                              // todas
            } else {
                lAventuras = aventuraDAO.filtraAventuras(sesion, campoFiltro, valorFiltro);   // filtradas
            }
            GestionTablasAventura.vaciarTablaAventuras();
            GestionTablasAventura.rellenarTablaAventuras(lAventuras);
            total = lAventuras.size();
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error en la petición de aventuras\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        return total;
    }

    // ===================== FILTRO DE BÚSQUEDA (requisito nuevo del enunciado) =====================
    // EXAMEN: plantilla para "filtrar por X y mostrar ordenado":
    //   1) leer el criterio de la vista y validarlo (vacío, número...)
    //   2) consulta en el DAO con WHERE ... ORDER BY ...
    //   3) vaciar + rellenar la tabla (GestionTablas) y avisar si no sale nada

    /**
     * Botón "Filtrar": muestra solo las aventuras que cumplen el criterio elegido en el combo.
     */
    private void filtrarAventuras() {
        String campo = (String) vAventuras.jComboBoxCampoFiltro.getSelectedItem();
        String valor = vAventuras.jTextFieldValorFiltro.getText().trim();

        if (valor.isEmpty()) {
            vistaMensajes.Mensaje(null, "Escriba un valor para buscar", "AVISO", "error");
            return;
        }
        if (campo.equals("Precio máximo")) {
            try {
                new java.math.BigDecimal(valor.replace(",", "."));   // solo se comprueba que es un número
            } catch (NumberFormatException ex) {
                vistaMensajes.Mensaje(null, "El precio máximo debe ser un número (p. ej. 40 o 39,50)", "AVISO", "error");
                return;
            }
        }

        campoFiltro = campo;   // se guarda el filtro para que refrescaTablaAventuras lo use
        valorFiltro = valor;
        int total = refrescaTablaAventuras();
        if (total == 0) {
            vistaMensajes.Mensaje(null, "No hay aventuras con " + campo + " = " + valor, "AVISO", "info");
        }
    }

    /**
     * Botón "Quitar filtro": vuelve a mostrar todas las aventuras.
     */
    private void quitarFiltro() {
        campoFiltro = null;
        valorFiltro = null;
        vAventuras.jTextFieldValorFiltro.setText("");
        vAventuras.jComboBoxCampoFiltro.setSelectedIndex(0);
        refrescaTablaAventuras();
    }

    // ===================== CRUD DE AVENTURAS =====================

    private void nuevaAventura() {
        String idAventura = null;
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            idAventura = aventuraDAO.generaIdAventura(sesion);   // R13: AVnnn
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al generar el código de la aventura\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        limpiaFormulario();
        vCRUDAventura.jTextFieldIdAventura.setText(idAventura);
        operacion = "Nuevo";
        vCRUDAventura.setTitle("Nueva Aventura");
        vCRUDAventura.setVisible(true);
        refrescaTablaAventuras();
    }

    private void bajaAventura() {
        int fila = vAventuras.jTableAventuras.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(null, "Seleccione una aventura de la tabla", "AVISO", "error");
            return;
        }
        String idAventura = (String) vAventuras.jTableAventuras.getValueAt(fila, 0);

        int respuesta = vistaMensajes.Dialogo(null, "¿Desea eliminar la aventura " + idAventura
                + "?\nSe eliminarán también sus turnos");
        if (respuesta != 0) {
            return;
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Aventura aventura = aventuraDAO.buscaAventuraPorId(sesion, idAventura);

            // Si algún turno tiene reservas no se puede borrar (RESERVA tiene clave ajena a TURNO)
            boolean tieneReservas = false;
            for (Turno t : aventura.getTurnos()) {
                if (!t.getReservas().isEmpty()) {
                    tieneReservas = true;
                }
            }

            if (tieneReservas) {
                tr.rollback();
                vistaMensajes.Mensaje(null, "No se puede eliminar la aventura " + idAventura
                        + " porque tiene turnos con reservas", "AVISO", "error");
            } else {
                // Primero sus turnos (quitándolos también de la colección del guía), después la aventura
                for (Turno t : aventura.getTurnos()) {
                    t.getGuia().getTurnos().remove(t);
                    turnoDAO.eliminaTurno(sesion, t);
                }
                aventuraDAO.eliminaAventura(sesion, aventura);
                tr.commit();
                vistaMensajes.Mensaje(null, "Aventura " + idAventura + " eliminada correctamente", "AVISO", "info");
            }
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al eliminar la aventura\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        refrescaTablaAventuras();
    }

    private void modificarAventura() {
        int fila = vAventuras.jTableAventuras.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(null, "Seleccione una aventura de la tabla", "AVISO", "error");
            return;
        }
        String idAventura = (String) vAventuras.jTableAventuras.getValueAt(fila, 0);

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Aventura aventura = aventuraDAO.buscaAventuraPorId(sesion, idAventura);
            vCRUDAventura.jTextFieldIdAventura.setText(aventura.getIdAventura());
            vCRUDAventura.jTextFieldNombre.setText(aventura.getNombre());
            vCRUDAventura.jTextAreaDescripcion.setText(aventura.getDescripcion());
            vCRUDAventura.jComboBoxTipo.setSelectedItem(aventura.getTipo());
            vCRUDAventura.jComboBoxDificultad.setSelectedItem(aventura.getDificultad());
            vCRUDAventura.jTextFieldDuracion.setText(String.valueOf(aventura.getDuracion()));    // short -> texto
            vCRUDAventura.jTextFieldPrecio.setText(aventura.getPrecio().toString());              // BigDecimal -> "45.00"
            vCRUDAventura.jTextFieldEdadMinima.setText(String.valueOf(aventura.getEdadMinima()));
            tr.commit();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(null, "Error al cargar la aventura\n" + ex.getMessage(), "AVISO", "error");
            return;
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        operacion = "Modificar";
        vCRUDAventura.setTitle("Modificar Aventura");
        vCRUDAventura.setVisible(true);
        refrescaTablaAventuras();
    }

    private void aceptarAventura() {
        String idAventura = vCRUDAventura.jTextFieldIdAventura.getText();
        String nombre = vCRUDAventura.jTextFieldNombre.getText().trim();
        String descripcion = vCRUDAventura.jTextAreaDescripcion.getText().trim();
        String tipo = (String) vCRUDAventura.jComboBoxTipo.getSelectedItem();
        String dificultad = (String) vCRUDAventura.jComboBoxDificultad.getSelectedItem();

        if (nombre.isEmpty()) {
            vistaMensajes.Mensaje(vCRUDAventura, "El nombre es obligatorio", "AVISO", "error");
            return;
        }
        if (nombre.length() > 100) {
            vistaMensajes.Mensaje(vCRUDAventura, "El nombre admite como máximo 100 caracteres", "AVISO", "error");
            return;
        }

        // Los números se escriben en campos de texto: hay que convertirlos
        short duracion;
        BigDecimal precio;
        short edadMinima;
        try {
            duracion = Short.parseShort(vCRUDAventura.jTextFieldDuracion.getText().trim());
            // new BigDecimal("45.50"); se cambia la coma por punto por si escriben 45,50
            precio = new BigDecimal(vCRUDAventura.jTextFieldPrecio.getText().trim().replace(",", "."));
            edadMinima = Short.parseShort(vCRUDAventura.jTextFieldEdadMinima.getText().trim());
        } catch (NumberFormatException ex) {
            vistaMensajes.Mensaje(vCRUDAventura, "Duración, precio y edad mínima deben ser números", "AVISO", "error");
            return;
        }

        // Restricciones CHECK de la tabla AVENTURA
        if (duracion <= 0) {
            vistaMensajes.Mensaje(vCRUDAventura, "La duración (en minutos) debe ser mayor que 0", "AVISO", "error");
            return;
        }
        if (precio.compareTo(BigDecimal.ZERO) < 0) {   // con BigDecimal se compara con compareTo, no con <
            vistaMensajes.Mensaje(vCRUDAventura, "El precio no puede ser negativo", "AVISO", "error");
            return;
        }
        if (precio.scale() > 2 || precio.compareTo(new BigDecimal("999999.99")) > 0) {   // DECIMAL(8,2)
            vistaMensajes.Mensaje(vCRUDAventura, "El precio admite 2 decimales y como máximo 999999.99", "AVISO", "error");
            return;
        }
        if (edadMinima < 0 || edadMinima > 127) {   // TINYINT: hasta 127
            vistaMensajes.Mensaje(vCRUDAventura, "La edad mínima debe estar entre 0 y 127", "AVISO", "error");
            return;
        }
        if (descripcion.isEmpty()) {
            descripcion = null;   // la descripción es opcional
        }

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();

            if (operacion.equals("Nuevo")) {
                Aventura aventura = new Aventura(idAventura, nombre, tipo, dificultad, duracion, precio, edadMinima);
                aventura.setDescripcion(descripcion);
                aventuraDAO.insertaAventura(sesion, aventura);
                tr.commit();
                vistaMensajes.Mensaje(vCRUDAventura, "Aventura " + idAventura + " insertada correctamente", "AVISO", "info");
            } else {
                Aventura aventura = aventuraDAO.buscaAventuraPorId(sesion, idAventura);
                short duracionAnterior = aventura.getDuracion();
                short edadAnterior = aventura.getEdadMinima();

                aventura.setNombre(nombre);
                aventura.setDescripcion(descripcion);
                aventura.setTipo(tipo);
                aventura.setDificultad(dificultad);
                aventura.setDuracion(duracion);
                aventura.setPrecio(precio);   // R9: las reservas ya hechas conservan su importe
                aventura.setEdadMinima(edadMinima);

                // R12: si cambia la duración o la edad mínima se vuelven a comprobar R4, R5 y R7
                String error = null;
                if (duracion != duracionAnterior) {
                    for (Turno t : aventura.getTurnos()) {
                        error = ControladorTurno.compruebaSolapes(t);   // ya usa la duración nueva
                        if (error != null) {
                            break;
                        }
                    }
                }
                if (error == null && edadMinima > edadAnterior) {   // solo puede fallar si la edad sube
                    error = compruebaEdadReservas(aventura);
                }

                if (error != null) {
                    tr.rollback();   // se deshacen los set
                    vistaMensajes.Mensaje(vCRUDAventura, "No se puede modificar la aventura (R12):\n" + error,
                            "AVISO", "error");
                    return;
                }
                tr.commit();
                vistaMensajes.Mensaje(vCRUDAventura, "Aventura " + idAventura + " modificada correctamente", "AVISO", "info");
            }
            vCRUDAventura.dispose();
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vCRUDAventura, "Error al guardar la aventura\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * R7: cada cliente con reserva (no cancelada) en un turno de la aventura debe tener
     * la edad mínima, calculada a la fecha del turno.
     * @return mensaje de error, o null si se cumple
     */
    private String compruebaEdadReservas(Aventura aventura) {
        for (Turno t : aventura.getTurnos()) {
            for (Reserva r : t.getReservas()) {
                if (!r.getEstado().equals("CANCELADA")) {
                    int edad = Period.between(r.getCliente().getFechaNacimiento(),
                            t.getFechaHora().toLocalDate()).getYears();   // edad el día del turno
                    if (edad < aventura.getEdadMinima()) {
                        return "El cliente " + r.getCliente().getIdCliente() + " (reserva " + r.getIdReserva()
                                + ") no tendría la edad mínima en el turno " + t.getIdTurno() + " (R7)";
                    }
                }
            }
        }
        return null;
    }

    private void gestionTurnos() {
        int fila = vAventuras.jTableAventuras.getSelectedRow();
        if (fila == -1) {
            vistaMensajes.Mensaje(null, "Seleccione una aventura para ver sus turnos", "AVISO", "error");
            return;
        }
        String idAventura = (String) vAventuras.jTableAventuras.getValueAt(fila, 0);
        controladorTurno.gestionaTurnos(idAventura);   // abre el diálogo modal de turnos
    }

    private void limpiaFormulario() {
        vCRUDAventura.jTextFieldIdAventura.setText("");
        vCRUDAventura.jTextFieldNombre.setText("");
        vCRUDAventura.jTextAreaDescripcion.setText("");
        vCRUDAventura.jComboBoxTipo.setSelectedIndex(0);
        vCRUDAventura.jComboBoxDificultad.setSelectedIndex(0);
        vCRUDAventura.jTextFieldDuracion.setText("");
        vCRUDAventura.jTextFieldPrecio.setText("");
        vCRUDAventura.jTextFieldEdadMinima.setText("");
    }
}