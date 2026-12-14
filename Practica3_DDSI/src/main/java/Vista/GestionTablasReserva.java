package Vista;

import Modelo.Reserva;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

/**
 * Clase de utilidad con los métodos que gestionan la tabla (JTable) de reservas.
 * @author Laura
 */
public class GestionTablasReserva {

    private static DefaultTableModel modeloTablaReservas;

    // Formato con el que se muestra la fecha y hora de la reserva
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static void inicializarTablaReservas(VistaReservas vReservas) {
        modeloTablaReservas = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vReservas.jTableReservas.setModel(modeloTablaReservas);
    }

    public static void dibujarTablaReservas(VistaReservas vReservas) {
        String[] columnasTabla = {"Reserva", "Cliente", "Nombre", "Fecha de reserva", "Importe", "Estado", "Valoración"};
        modeloTablaReservas.setColumnIdentifiers(columnasTabla);

        vReservas.jTableReservas.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        vReservas.jTableReservas.getTableHeader().setResizingAllowed(false);
        vReservas.jTableReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] anchuras = {70, 70, 200, 120, 80, 100, 80};
        TableColumnModel modeloColumna = vReservas.jTableReservas.getColumnModel();
        for (int i = 0; i < anchuras.length; i++) {
            TableColumn columna = modeloColumna.getColumn(i);
            int ancho = anchuras[i];
            columna.setMinWidth(ancho);
            columna.setPreferredWidth(ancho);
        }
    }

    public static void vaciarTablaReservas() {
        while (modeloTablaReservas.getRowCount() > 0) {
            modeloTablaReservas.removeRow(0);
        }
    }

    /**
     * Añade una fila por reserva. Se llama con la sesión abierta, porque lee el cliente.
     * @param reservas reservas del turno
     */
    public static void rellenarTablaReservas(List<Reserva> reservas) {
        Object[] fila = new Object[7];
        for (Reserva r : reservas) {
            fila[0] = r.getIdReserva();
            fila[1] = r.getCliente().getIdCliente();
            fila[2] = r.getCliente().getNombre() + " " + r.getCliente().getApellidos();
            fila[3] = r.getFechaReserva().format(FORMATO_FECHA_HORA);   // LocalDateTime -> "15/09/2026 10:30"
            fila[4] = r.getImporte() + " €";                              // BigDecimal -> "28.00 €"
            fila[5] = r.getEstado();
            fila[6] = r.getValoracion();                                  // Short: si es null, la celda sale vacía
            modeloTablaReservas.addRow(fila);
        }
    }
}