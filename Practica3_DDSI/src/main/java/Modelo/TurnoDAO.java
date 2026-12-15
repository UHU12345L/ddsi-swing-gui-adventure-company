package Modelo;

import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;

/**
 * Acceso a la base de datos para la tabla TURNO.
 * Todos los métodos reciben la sesión ya abierta: la abre, confirma y cierra el controlador.
 *
 * @author Laura
 */
public class TurnoDAO {

    /**
     * Devuelve los turnos de una aventura ordenados por fecha.
     * Es la consulta en SQL NATIVO del proyecto (ítem 6 del checklist): usa nombres de
     * tabla y columna reales (TURNO, idAventura), no de clases y atributos.
     *
     * @param sesion sesión de Hibernate abierta
     * @param idAventura código de la aventura
     * @return turnos de la aventura ordenados por fecha y hora (vacía si no tiene)
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public List<Turno> turnosDeAventura(Session sesion, String idAventura) {
        return sesion.createNativeQuery("SELECT * FROM TURNO WHERE idAventura = :idAventura ORDER BY fechaHora", Turno.class)
                .setParameter("idAventura", idAventura).getResultList();
    }

    /**
     * Busca un turno por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta
     * @param idTurno código del turno (por ejemplo "T0001")
     * @return el turno, o null si no existe
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public Turno buscaTurnoPorId(Session sesion, String idTurno) {
        return sesion.find(Turno.class, idTurno);
    }

    /**
     * Genera el código del siguiente turno (R13), con formato Tnnnn.
     *
     * @param sesion sesión de Hibernate abierta
     * @return código nuevo, por ejemplo "T0026" si el mayor es "T0025"
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public String generaIdTurno(Session sesion) {
        String max = sesion.createQuery("SELECT MAX(t.idTurno) FROM Turno t", String.class).getSingleResult();
        int siguiente;
        if (max == null) {
            siguiente = 1;
        } else {
            siguiente = Integer.parseInt(max.substring(1)) + 1;   // "T0025" -> "0025" -> 26
        }
        return String.format("T%04d", siguiente);
    }

    /**
     * Inserta un turno nuevo.
     *
     * @param sesion sesión de Hibernate abierta
     * @param turno turno a insertar (con su aventura y su guía asignados)
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void insertaTurno(Session sesion, Turno turno) {
        sesion.persist(turno);
    }

    /**
     * Elimina un turno (tiene que estar cargado en la sesión).
     *
     * @param sesion sesión de Hibernate abierta
     * @param turno turno a eliminar
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void eliminaTurno(Session sesion, Turno turno) {
        sesion.remove(turno);
    }
}
