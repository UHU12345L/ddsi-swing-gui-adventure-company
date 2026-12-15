package Modelo;

import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;

/**
 * Acceso a la base de datos para la tabla RESERVA.
 * Todos los métodos reciben la sesión ya abierta: la abre, confirma y cierra el controlador.
 *
 * @author Laura
 */
public class ReservaDAO {

    /**
     * Devuelve las reservas de un turno ordenadas por código.
     *
     * @param sesion sesión de Hibernate abierta
     * @param idTurno código del turno
     * @return reservas del turno (vacía si no tiene)
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public List<Reserva> reservasDeTurno(Session sesion, String idTurno) {
        return sesion.createQuery("SELECT r FROM Reserva r WHERE r.turno.idTurno = :idTurno ORDER BY r.idReserva", Reserva.class)
                .setParameter("idTurno", idTurno).getResultList();
    }

    /**
     * Busca una reserva por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta
     * @param idReserva código de la reserva (por ejemplo "R0001")
     * @return la reserva, o null si no existe
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public Reserva buscaReservaPorId(Session sesion, String idReserva) {
        return sesion.find(Reserva.class, idReserva);
    }

    /**
     * Comprueba si el cliente ya tiene una reserva en el turno, en cualquier estado (también cancelada).
     *
     * @param sesion sesión de Hibernate abierta
     * @param idCliente código del cliente
     * @param idTurno código del turno
     * @return true si ya existe una reserva de ese cliente en ese turno
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public boolean existeReserva(Session sesion, String idCliente, String idTurno) {
        List<Reserva> reservas = sesion.createQuery("SELECT r FROM Reserva r WHERE r.cliente.idCliente = :idCliente AND r.turno.idTurno = :idTurno", Reserva.class)
                .setParameter("idCliente", idCliente).setParameter("idTurno", idTurno).getResultList();
        return !reservas.isEmpty();
    }

    /**
     * Cuenta las reservas CONFIRMADA de un turno (R8: solo esas ocupan plaza).
     *
     * @param sesion sesión de Hibernate abierta
     * @param idTurno código del turno
     * @return número de reservas confirmadas (0 si no hay; COUNT siempre devuelve una fila)
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public Long cuentaConfirmadas(Session sesion, String idTurno) {
        return sesion.createQuery("SELECT COUNT(r) FROM Reserva r WHERE r.turno.idTurno = :idTurno AND r.estado = 'CONFIRMADA'", Long.class)
                .setParameter("idTurno", idTurno).getSingleResult();
    }

    /**
     * Genera el código de la siguiente reserva (R13), con formato Rnnnn.
     *
     * @param sesion sesión de Hibernate abierta
     * @return código nuevo, por ejemplo "R0016" si el mayor es "R0015"
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public String generaIdReserva(Session sesion) {
        String max = sesion.createQuery("SELECT MAX(r.idReserva) FROM Reserva r", String.class).getSingleResult();
        int siguiente;
        if (max == null) {
            siguiente = 1;
        } else {
            siguiente = Integer.parseInt(max.substring(1)) + 1;   // "R0015" -> "0015" -> 16
        }
        return String.format("R%04d", siguiente);
    }

    /**
     * Inserta una reserva nueva.
     *
     * @param sesion sesión de Hibernate abierta
     * @param reserva reserva a insertar (con su cliente y su turno asignados)
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void insertaReserva(Session sesion, Reserva reserva) {
        sesion.persist(reserva);
    }

    /**
     * Elimina una reserva (tiene que estar cargada en la sesión).
     *
     * @param sesion sesión de Hibernate abierta
     * @param reserva reserva a eliminar
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void eliminaReserva(Session sesion, Reserva reserva) {
        sesion.remove(reserva);
    }
}
