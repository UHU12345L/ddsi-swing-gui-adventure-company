package Modelo;

import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;

/**
 * Acceso a la base de datos para la tabla GUIA.
 * Todos los métodos reciben la sesión ya abierta: la abre, confirma y cierra el controlador.
 *
 * @author Laura
 */
public class GuiaDAO {

    /**
     * Devuelve todos los guías (consulta nombrada Guia.findAll).
     *
     * @param sesion sesión de Hibernate abierta
     * @return lista con todos los guías (vacía si no hay ninguno)
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public List<Guia> listaGuias(Session sesion) {
        return sesion.createNamedQuery("Guia.findAll", Guia.class).getResultList();
    }

    /**
     * Busca un guía por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta
     * @param idGuia código del guía (por ejemplo "G001")
     * @return el guía, o null si no existe
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public Guia buscaGuiaPorId(Session sesion, String idGuia) {
        return sesion.find(Guia.class, idGuia);
    }

    /**
     * Comprueba si ya hay algún guía con ese email (consulta nombrada Guia.findByEmail).
     *
     * @param sesion sesión de Hibernate abierta
     * @param email email a comprobar
     * @return true si ya existe un guía con ese email
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public boolean existeEmail(Session sesion, String email) {
        List<Guia> guias = sesion.createNamedQuery("Guia.findByEmail", Guia.class)
                .setParameter("email", email).getResultList();
        return !guias.isEmpty();
    }

    /**
     * Comprueba si el email lo tiene OTRO guía (al modificar, el propio guía no cuenta).
     *
     * @param sesion sesión de Hibernate abierta
     * @param email email a comprobar
     * @param idGuia código del guía que se está modificando
     * @return true si otro guía distinto ya usa ese email
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public boolean existeEmailOtroGuia(Session sesion, String email, String idGuia) {
        List<Guia> guias = sesion.createQuery("SELECT g FROM Guia g WHERE g.email = :email AND g.idGuia <> :idGuia", Guia.class)
                .setParameter("email", email).setParameter("idGuia", idGuia).getResultList();
        return !guias.isEmpty();
    }

    /**
     * Genera el código del siguiente guía (R13), con formato Gnnn.
     *
     * @param sesion sesión de Hibernate abierta
     * @return código nuevo, por ejemplo "G011" si el mayor es "G010"
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public String generaIdGuia(Session sesion) {
        String max = sesion.createQuery("SELECT MAX(g.idGuia) FROM Guia g", String.class).getSingleResult();
        int siguiente;
        if (max == null) {
            siguiente = 1;
        } else {
            siguiente = Integer.parseInt(max.substring(1)) + 1;   // "G010" -> "010" -> 11
        }
        return String.format("G%03d", siguiente);
    }

    /**
     * Inserta un guía nuevo.
     *
     * @param sesion sesión de Hibernate abierta
     * @param guia guía a insertar
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void insertaGuia(Session sesion, Guia guia) {
        sesion.persist(guia);
    }

    /**
     * Elimina un guía (tiene que estar cargado en la sesión).
     *
     * @param sesion sesión de Hibernate abierta
     * @param guia guía a eliminar
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void eliminaGuia(Session sesion, Guia guia) {
        sesion.remove(guia);
    }
}
