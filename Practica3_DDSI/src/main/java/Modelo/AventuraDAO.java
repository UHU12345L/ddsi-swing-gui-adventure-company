package Modelo;

import java.math.BigDecimal;
import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;

/**
 * Acceso a la base de datos para la tabla AVENTURA.
 * Todos los métodos reciben la sesión ya abierta: la abre, confirma y cierra el controlador.
 *
 * @author Laura
 */
public class AventuraDAO {

    /**
     * Devuelve todas las aventuras (consulta nombrada Aventura.findAll).
     *
     * @param sesion sesión de Hibernate abierta
     * @return lista con todas las aventuras (vacía si no hay ninguna)
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public List<Aventura> listaAventuras(Session sesion) {
        return sesion.createNamedQuery("Aventura.findAll", Aventura.class).getResultList();
    }

    /**
     * Filtra las aventuras por el campo elegido y las devuelve ordenadas por nombre.
     * En "Nombre" vale con escribir parte del nombre; en "Tipo" y "Dificultad" el valor debe ser exacto;
     * en "Precio máximo" devuelve las que cuestan como mucho ese precio.
     *
     * EXAMEN: plantilla de "filtrar por una condición y mostrar ordenado". Para un filtro nuevo,
     * copia un bloque "else if", cambia el WHERE y el ORDER BY, y el tipo del parámetro.
     *
     * @param sesion sesión de Hibernate abierta
     * @param campo campo por el que se filtra: "Nombre", "Tipo", "Dificultad" o "Precio máximo"
     * @param valor texto escrito por el usuario (para el precio, un número)
     * @return aventuras que cumplen el filtro, ordenadas por nombre
     * @throws NumberFormatException si el campo es "Precio máximo" y el valor no es un número
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public List<Aventura> filtraAventuras(Session sesion, String campo, String valor) {
        if (campo.equals("Nombre")) {
            // LIKE con % delante y detrás: contiene el texto; UPPER para no distinguir mayúsculas
            return sesion.createQuery("SELECT a FROM Aventura a WHERE UPPER(a.nombre) LIKE :valor ORDER BY a.nombre", Aventura.class)
                    .setParameter("valor", "%" + valor.toUpperCase() + "%").getResultList();
        } else if (campo.equals("Tipo")) {
            return sesion.createQuery("SELECT a FROM Aventura a WHERE a.tipo = :valor ORDER BY a.nombre", Aventura.class)
                    .setParameter("valor", valor.toUpperCase()).getResultList();
        } else if (campo.equals("Dificultad")) {
            return sesion.createQuery("SELECT a FROM Aventura a WHERE a.dificultad = :valor ORDER BY a.nombre", Aventura.class)
                    .setParameter("valor", valor.toUpperCase()).getResultList();
        } else {   // "Precio máximo"
            BigDecimal precioMaximo = new BigDecimal(valor.replace(",", "."));
            return sesion.createQuery("SELECT a FROM Aventura a WHERE a.precio <= :valor ORDER BY a.precio", Aventura.class)
                    .setParameter("valor", precioMaximo).getResultList();
        }
    }

    /**
     * Busca una aventura por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta
     * @param idAventura código de la aventura (por ejemplo "AV001")
     * @return la aventura, o null si no existe (find no lanza excepción)
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public Aventura buscaAventuraPorId(Session sesion, String idAventura) {
        return sesion.find(Aventura.class, idAventura);
    }

    /**
     * Genera el código de la siguiente aventura (R13): el mayor existente + 1, con formato AVnnn.
     *
     * @param sesion sesión de Hibernate abierta
     * @return código nuevo, por ejemplo "AV011" si el mayor es "AV010"
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public String generaIdAventura(Session sesion) {
        String max = sesion.createQuery("SELECT MAX(a.idAventura) FROM Aventura a", String.class).getSingleResult();
        int siguiente;
        if (max == null) {   // tabla vacía
            siguiente = 1;
        } else {
            siguiente = Integer.parseInt(max.substring(2)) + 1;   // "AV010" -> "010" -> 10 -> 11
        }
        return String.format("AV%03d", siguiente);   // %03d: 3 cifras con ceros delante
    }

    /**
     * Inserta una aventura nueva (el INSERT se ejecuta en el commit).
     *
     * @param sesion sesión de Hibernate abierta
     * @param aventura aventura a insertar
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void insertaAventura(Session sesion, Aventura aventura) {
        sesion.persist(aventura);
    }

    /**
     * Elimina una aventura (tiene que estar cargada en la sesión).
     *
     * @param sesion sesión de Hibernate abierta
     * @param aventura aventura a eliminar
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void eliminaAventura(Session sesion, Aventura aventura) {
        sesion.remove(aventura);
    }
}
