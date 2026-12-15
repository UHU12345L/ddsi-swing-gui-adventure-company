package Vista;

import Modelo.Turno;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Métodos que gestionan la tabla (JTable) de turnos.
 * @author Laura
 */
public class GestionTablasTurno {

    private static DefaultTableModel modeloTablaTurnos;
    private static JTable tablaTurnos;   // la tabla de la vista (para ajustar el ancho de sus columnas)

    // Formato con el que se muestra la fecha y hora del turno
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static void inicializarTablaTurnos(VistaTurnos vTurnos) {
        modeloTablaTurnos = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vTurnos.jTableTurnos.setModel(modeloTablaTurnos);
        tablaTurnos = vTurnos.jTableTurnos;   // se guarda la tabla para ajustar sus columnas al rellenarla
    }

    public static void dibujarTablaTurnos(VistaTurnos vTurnos) {
        String[] columnasTabla = {"Turno", "Fecha y hora", "Capacidad", "Guía", "Reservas"};
        modeloTablaTurnos.setColumnIdentifiers(columnasTabla);

        // AUTO_RESIZE_OFF: cada columna con su ancho; si no caben, sale barra horizontal (sin "...")
        vTurnos.jTableTurnos.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        vTurnos.jTableTurnos.getTableHeader().setResizingAllowed(false);
        vTurnos.jTableTurnos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Los anchos los calcula UtilTablas.ajustarColumnas al rellenar la tabla
    }

    public static void vaciarTablaTurnos() {
        while (modeloTablaTurnos.getRowCount() > 0) {
            modeloTablaTurnos.removeRow(0);
        }
    }

    /**
     * Añade una fila por turno. Se llama con la sesión abierta, porque lee el guía y las reservas.
     * @param turnos turnos de la aventura
     */
    public static void rellenarTablaTurnos(List<Turno> turnos) {
        Object[] fila = new Object[5];
        for (Turno t : turnos) {
            fila[0] = t.getIdTurno();
            fila[1] = t.getFechaHora().format(FORMATO_FECHA_HORA);   // LocalDateTime -> "20/12/2026 09:30"
            fila[2] = t.getCapacidad();
            fila[3] = t.getGuia().getIdGuia() + " - " + t.getGuia().getNombre() + " " + t.getGuia().getApellidos();
            fila[4] = t.getReservas().size();   // nº de reservas: si es > 0 el turno no se puede borrar
            modeloTablaTurnos.addRow(fila);
        }
        UtilTablas.ajustarColumnas(tablaTurnos);   // ancho de cada columna = su dato más largo
    }
}