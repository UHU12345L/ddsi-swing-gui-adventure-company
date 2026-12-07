package Modelo;

import java.util.List;
import org.hibernate.Session;

/**
 *
 * @author Laura
 */
public class TurnoDAO {
    //lista turnos por capacidad
    public List<Turno> listaTurnosPorCapacidad(Session sesion){
        return sesion.createQuery("SELECT t FROM Turno t ORDER BY t.capacidad DESC", Turno.class).getResultList();
    }
    
    //turnos de una aventura ordenados por fecha (para la tabla de turnos)
    public List<Turno> turnosDeAventura(Session sesion, String idAventura){
        return sesion.createQuery("SELECT t FROM Turno t WHERE t.aventura.idAventura = :idAventura ORDER BY t.fechaHora", Turno.class)
                .setParameter("idAventura", idAventura).getResultList();
    }
    //busca un turno por su id
    public Turno buscaTurnoPorId(Session sesion, String idTurno){
        return sesion.find(Turno.class, idTurno);
    }
    //genera id turno
    public String generaIdTurno(Session sesion){
        String max=sesion.createQuery("SELECT MAX(t.idTurno) FROM Turno t", String.class).getSingleResult();
        int siguiente;
        if(max==null){
            siguiente=1;
        }else{
            siguiente=Integer.parseInt(max.substring(1))+1;   // "T0025" -> "0025" -> 26
        }
        return String.format("T%04d",siguiente);
    }
    //inserta turno
    public void insertaTurno(Session sesion, Turno turno){
        sesion.persist(turno);
    }
    //elimina turno
    public void eliminaTurno(Session sesion, Turno turno){
        sesion.remove(turno);
    }
}
