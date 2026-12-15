package Vista;

import Modelo.Aventura;
import java.util.List;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Clase de utilidad con los métodos que gestionan la tabla (JTable) de aventuras.
 * @author Laura
 */
public class GestionTablasAventura {

    private static DefaultTableModel modeloTablaAventuras;
    private static JTable tablaAventuras;   // la tabla de la vista (para ajustar el ancho de sus columnas)

    /**
     * Crea el modelo de la tabla (celdas no editables) y se lo asigna al JTable.
     * @param vAventuras vista donde está el JTable de aventuras
     */
    public static void inicializarTablaAventuras(VistaGestionAventuras vAventuras) {
        modeloTablaAventuras = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vAventuras.jTableAventuras.setModel(modeloTablaAventuras);
        tablaAventuras = vAventuras.jTableAventuras;   // se guarda la tabla para ajustar sus columnas al rellenarla
    }

    /**
     * Configura la tabla: cabeceras, ancho de columnas y tipo de selección.
     * @param vAventuras vista donde está el JTable de aventuras
     */
    public static void dibujarTablaAventuras(VistaGestionAventuras vAventuras) {
        String[] columnasTabla = {"Aventura", "Nombre", "Descripción", "Tipo",
            "Dificultad", "Duración (min)", "Precio (€)", "Edad Mínima"};
        modeloTablaAventuras.setColumnIdentifiers(columnasTabla);

        // AUTO_RESIZE_OFF: cada columna con su ancho; si no caben, sale barra horizontal (sin "...")
        vAventuras.jTableAventuras.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        vAventuras.jTableAventuras.getTableHeader().setResizingAllowed(false);
        vAventuras.jTableAventuras.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Los anchos los calcula UtilTablas.ajustarColumnas al rellenar la tabla
    }

    /**
     * Borra todas las filas de la tabla.
     */
    public static void vaciarTablaAventuras() {
        while (modeloTablaAventuras.getRowCount() > 0) {
            modeloTablaAventuras.removeRow(0);
        }
    }

    /**
     * Añade a la tabla una fila por cada aventura de la lista.
     * @param aventuras lista de aventuras obtenida de la BD
     */
    public static void rellenarTablaAventuras(List<Aventura> aventuras) {
        Object[] fila = new Object[8];
        for (Aventura a : aventuras) {
            fila[0] = a.getIdAventura();
            fila[1] = a.getNombre();
            fila[2] = a.getDescripcion();
            fila[3] = a.getTipo();
            fila[4] = a.getDificultad();
            fila[5] = a.getDuracion();
            fila[6] = a.getPrecio();      // BigDecimal: se muestra tal cual (p. ej. 45.00)
            fila[7] = a.getEdadMinima();
            modeloTablaAventuras.addRow(fila);
        }
        UtilTablas.ajustarColumnas(tablaAventuras);   // ancho de cada columna = su dato más largo
    }
}
