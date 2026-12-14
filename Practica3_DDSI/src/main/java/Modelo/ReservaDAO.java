package Modelo;

import java.util.List;
import org.hibernate.Session;

/**
 *
 * @author Laura
 */
public class ReservaDAO {
    //reservas de un turno (para la tabla)
    public List<Reserva> reservasDeTurno(Session sesion, String idTurno){
        return sesion.createQuery("SELECT r FROM Reserva r WHERE r.turno.idTurno = :idTurno ORDER BY r.idReserva", Reserva.class)
                .setParameter("idTurno", idTurno).getResultList();
    }
    //busca una reserva por su id (null si no existe)
    public Reserva buscaReservaPorId(Session sesion, String idReserva){
        return sesion.find(Reserva.class, idReserva);
    }
    //genera id reserva (formato R0001)
    public String generaIdReserva(Session sesion){
        String max=sesion.createQuery("SELECT MAX(r.idReserva) FROM Reserva r", String.class).getSingleResult();
        int siguiente;
        if(max==null){
            siguiente=1;
        }else{
            siguiente=Integer.parseInt(max.substring(1))+1;   // "R0015" -> "0015" -> 15 -> 16
        }
        return String.format("R%04d",siguiente);
    }
    //existe ya una reserva de ese cliente en ese turno (en cualquier estado, tambien cancelada)
    public boolean existeReserva(Session sesion, String idCliente, String idTurno){
        List<Reserva> reservas=sesion.createQuery("SELECT r FROM Reserva r WHERE r.cliente.idCliente = :idCliente AND r.turno.idTurno = :idTurno", Reserva.class)
                .setParameter("idCliente", idCliente).setParameter("idTurno", idTurno).getResultList();
        return !reservas.isEmpty();
    }
    //numero de reservas CONFIRMADA de un turno (R8)
    public Long cuentaConfirmadas(Session sesion, String idTurno){
        return sesion.createQuery("SELECT COUNT(r) FROM Reserva r WHERE r.turno.idTurno = :idTurno AND r.estado = 'CONFIRMADA'", Long.class)
                .setParameter("idTurno", idTurno).getSingleResult();   // COUNT siempre devuelve una fila
    }
    //inserta reserva
    public void insertaReserva(Session sesion, Reserva reserva){
        sesion.persist(reserva);
    }
    //elimina reserva
    public void eliminaReserva(Session sesion, Reserva reserva){
        sesion.remove(reserva);
    }
}