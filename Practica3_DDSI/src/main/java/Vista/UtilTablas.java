package Vista;

import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

/**
 * Utilidad común para todas las tablas (JTable) del proyecto.
 *
 * @author Laura
 */
public class UtilTablas {

    /**
     * Ajusta el ancho de cada columna al dato más largo que tiene (o a su cabecera, si es más larga),
     * para que ningún dato aparezca cortado con "..." (ítem 18 del checklist).
     * La tabla tiene que estar en AUTO_RESIZE_OFF: si las columnas no caben, sale la barra horizontal.
     * Se llama al final de cada rellenarTablaXxx, cuando la tabla ya tiene sus filas.
     *
     * @param tabla tabla a ajustar
     */
    public static void ajustarColumnas(JTable tabla) {
        for (int col = 0; col < tabla.getColumnCount(); col++) {
            TableColumn columna = tabla.getColumnModel().getColumn(col);

            // Ancho de la cabecera
            TableCellRenderer rendCabecera = tabla.getTableHeader().getDefaultRenderer();
            Component cabecera = rendCabecera.getTableCellRendererComponent(tabla, columna.getHeaderValue(), false, false, -1, col);
            int ancho = cabecera.getPreferredSize().width;

            // Ancho de cada celda de esa columna: nos quedamos con el mayor
            for (int fila = 0; fila < tabla.getRowCount(); fila++) {
                Component celda = tabla.prepareRenderer(tabla.getCellRenderer(fila, col), fila, col);
                ancho = Math.max(ancho, celda.getPreferredSize().width);
            }
            columna.setPreferredWidth(ancho + 15);   // +15 de margen para que no quede justo
        }
    }
}
