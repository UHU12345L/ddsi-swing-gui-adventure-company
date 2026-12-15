package Controlador;

import Modelo.Aventura;
import Modelo.AventuraDAO;
import Modelo.Reserva;
import Modelo.Turno;
import Vista.VistaEstadisticas;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.WindowConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador de "Utilidades > Estadísticas de ocupación" (requisito nuevo del enunciado).
 * Al elegir una aventura en el combo calcula: turnos programados, plazas ofertadas,
 * reservas confirmadas y % de ocupación (con barra de progreso).
 *
 * EXAMEN - esta clase es la PLANTILLA para "elige/escribe un código y muestra datos en labels":
 *  1) Copiar VistaEstadisticas (labels grandes) y esta clase, y renombrar.
 *  2) Crearla en ControladorPrincipal + ítem de menú + case (ver comentarios "PARA AÑADIR" allí).
 *  3) Cambiar los cálculos de muestraEstadisticas():
 *     - contar por categoría (A..E): un contador por categoría y un if/else if con r.getCliente().getCategoria()
 *     - sumar precios: double total += ...; mostrar con String.valueOf(total) o String.format("%.2f", total)
 *  4) Si piden escribir el código en un JTextField + botón Buscar en vez del combo:
 *     buscaAventuraPorId devuelve null si no existe (find) -> if (aventura == null) mensaje de error;
 *     si usas una consulta con getSingleResult() el "no existe" salta como NoResultException:
 *       catch (jakarta.persistence.NoResultException ex) { vistaMensajes.Mensaje(..., "No existe ...", ...); }
 *
 * @author Laura
 */
public class ControladorEstadisticas implements ActionListener {

    private final SessionFactory sessionFactory;
    private final AventuraDAO aventuraDAO;
    private final VistaMensajes vistaMensajes;
    private final VistaEstadisticas vEstadisticas;
    private boolean cargandoCombo = false;   // true mientras se rellena el combo (para ignorar sus eventos)

    ControladorEstadisticas(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.aventuraDAO = new AventuraDAO();
        this.vistaMensajes = new VistaMensajes();
        this.vEstadisticas = new VistaEstadisticas();
        configuraDialogo();
        addListeners();
    }

    private void configuraDialogo() {
        vEstadisticas.setLocationRelativeTo(null);
        vEstadisticas.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vEstadisticas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        vEstadisticas.setResizable(false);
        vEstadisticas.jProgressBarOcupacion.setMinimum(0);
        vEstadisticas.jProgressBarOcupacion.setMaximum(100);   // la barra va de 0 a 100 (%)
    }

    private void addListeners() {
        // Un JComboBox lanza un ActionEvent cada vez que cambia la selección
        vEstadisticas.jComboBoxAventura.setActionCommand("CambiaAventuraEstadisticas");
        vEstadisticas.jComboBoxAventura.addActionListener(this);
        vEstadisticas.jButtonVolver.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "CambiaAventuraEstadisticas":
                if (!cargandoCombo) {         // si se está rellenando el combo no se calcula nada
                    muestraEstadisticas();    // los indicadores se actualizan solos al elegir (ítem 61)
                }
                break;
            case "VolverEstadisticas":
                vEstadisticas.dispose();
                break;
        }
    }

    /**
     * La llama ControladorPrincipal desde el menú. Rellena el combo de aventuras y abre el diálogo.
     */
    public void gestionaEstadisticas() {
        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            List<Aventura> aventuras = aventuraDAO.listaAventuras(sesion);

            cargandoCombo = true;
            vEstadisticas.jComboBoxAventura.removeAllItems();
            for (Aventura a : aventuras) {
                vEstadisticas.jComboBoxAventura.addItem(a.getIdAventura() + " - " + a.getNombre());
            }
            cargandoCombo = false;
            tr.commit();
        } catch (Exception ex) {
            cargandoCombo = false;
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

        muestraEstadisticas();             // datos de la primera aventura del combo
        vEstadisticas.setVisible(true);    // modal: espera hasta que se pulse Volver
    }

    /**
     * Calcula los 4 indicadores de la aventura elegida en el combo y los pinta en los labels.
     */
    private void muestraEstadisticas() {
        String elegido = (String) vEstadisticas.jComboBoxAventura.getSelectedItem();
        if (elegido == null) {   // no hay aventuras dadas de alta
            pintaIndicadores(0, 0, 0);
            return;
        }
        String idAventura = elegido.split(" - ")[0];   // "AV001 - Kayak" -> "AV001"

        Session sesion = null;
        Transaction tr = null;
        try {
            sesion = sessionFactory.openSession();
            tr = sesion.beginTransaction();
            Aventura aventura = aventuraDAO.buscaAventuraPorId(sesion, idAventura);

            // ---- CÁLCULOS: recorrer los turnos de la aventura y las reservas de cada turno ----
            int turnos = 0;        // turnos programados
            int plazas = 0;        // suma de la capacidad de esos turnos
            int confirmadas = 0;   // reservas en estado CONFIRMADA
            for (Turno t : aventura.getTurnos()) {
                turnos++;
                plazas = plazas + t.getCapacidad();
                for (Reserva r : t.getReservas()) {
                    if (r.getEstado().equals("CONFIRMADA")) {
                        confirmadas++;
                    }
                }
            }
            tr.commit();
            pintaIndicadores(turnos, plazas, confirmadas);
        } catch (Exception ex) {
            if (tr != null && tr.isActive()) {
                tr.rollback();
            }
            vistaMensajes.Mensaje(vEstadisticas, "Error al calcular las estadísticas\n" + ex.getMessage(), "AVISO", "error");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    /**
     * Escribe los valores en los labels y en la barra de progreso.
     * @param turnos turnos programados
     * @param plazas plazas ofertadas
     * @param confirmadas reservas confirmadas
     */
    private void pintaIndicadores(int turnos, int plazas, int confirmadas) {
        double porcentaje;
        if (plazas == 0) {
            porcentaje = 0;   // sin plazas no se puede dividir: 0 %
        } else {
            porcentaje = confirmadas * 100.0 / plazas;   // 100.0 para que la división tenga decimales
        }
        String textoPorcentaje = String.format("%.2f %%", porcentaje);   // "77,68 %" (%% escribe el símbolo %)

        vEstadisticas.jLabelTurnos.setText(String.valueOf(turnos));        // int -> texto
        vEstadisticas.jLabelPlazas.setText(String.valueOf(plazas));
        vEstadisticas.jLabelConfirmadas.setText(String.valueOf(confirmadas));
        vEstadisticas.jLabelOcupacion.setText(textoPorcentaje);
        vEstadisticas.jProgressBarOcupacion.setValue((int) Math.round(porcentaje));   // la barra solo admite enteros
        vEstadisticas.jProgressBarOcupacion.setString(textoPorcentaje);              // texto dentro de la barra
    }
}
