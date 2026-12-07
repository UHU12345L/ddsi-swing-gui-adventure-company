package Controlador;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * Conversiones entre Date (lo que usa JDateChooser) y LocalDate (lo que usan Cliente y Turno).
 * @author Laura
 */
public class ConversorFechas {

    // Formato para Date (java.util), como en la documentación de JCalendar
    private static final SimpleDateFormat FORMATO_DATE = new SimpleDateFormat("dd/MM/yyyy");
    // Formato para LocalDate (java.time), como en las diapositivas de la 2ª parte
    private static final DateTimeFormatter FORMATO_LOCALDATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Pasa un Date del JDateChooser a LocalDate.
     * @param fecha fecha elegida en el calendario
     * @return la misma fecha como LocalDate
     */
    public static LocalDate dateALocalDate(Date fecha) {
        String texto = FORMATO_DATE.format(fecha);   // Date -> "15/04/1990"
        String[] partes = texto.split("/");           // "15/04/1990" -> {"15", "04", "1990"}
        int dia = Integer.parseInt(partes[0]);
        int mes = Integer.parseInt(partes[1]);
        int anio = Integer.parseInt(partes[2]);
        return LocalDate.of(anio, mes, dia);
    }

    /**
     * Pasa un LocalDate a Date para ponerlo en un JDateChooser (o en Guia.fechaAlta).
     * @param fecha fecha como LocalDate
     * @return la misma fecha como Date (a las 00:00)
     * @throws ParseException si el texto no tiene el formato dd/MM/yyyy (no debería pasar)
     */
    public static Date localDateADate(LocalDate fecha) throws ParseException {
        String texto = fecha.format(FORMATO_LOCALDATE);   // LocalDate -> "15/04/1990"
        return FORMATO_DATE.parse(texto);                 // "15/04/1990" -> Date
    }
}