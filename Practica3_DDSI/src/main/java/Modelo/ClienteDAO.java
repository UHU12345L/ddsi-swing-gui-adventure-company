package Modelo;

import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;

/**
 * Acceso a la base de datos para la tabla CLIENTE.
 * Todos los métodos reciben la sesión ya abierta: la abre, confirma y cierra el controlador.
 *
 * @author Laura
 */
public class ClienteDAO {

    /**
     * Devuelve todos los clientes (consulta nombrada Cliente.findAll).
     *
     * @param sesion sesión de Hibernate abierta
     * @return lista con todos los clientes (vacía si no hay ninguno)
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public List<Cliente> listaClientes(Session sesion) {
        return sesion.createNamedQuery("Cliente.findAll", Cliente.class).getResultList();
    }

    /**
     * Busca un cliente por su clave primaria.
     *
     * @param sesion sesión de Hibernate abierta
     * @param idCliente código del cliente (por ejemplo "CL001")
     * @return el cliente, o null si no existe
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public Cliente buscaClientePorId(Session sesion, String idCliente) {
        return sesion.find(Cliente.class, idCliente);
    }

    /**
     * Comprueba si ya hay algún cliente con ese email (consulta nombrada Cliente.findByEmail).
     *
     * @param sesion sesión de Hibernate abierta
     * @param email email a comprobar
     * @return true si ya existe un cliente con ese email
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public boolean existeEmail(Session sesion, String email) {
        List<Cliente> clientes = sesion.createNamedQuery("Cliente.findByEmail", Cliente.class)
                .setParameter("email", email).getResultList();
        return !clientes.isEmpty();
    }

    /**
     * Comprueba si el email lo tiene OTRO cliente (al modificar, el propio cliente no cuenta).
     *
     * @param sesion sesión de Hibernate abierta
     * @param email email a comprobar
     * @param idCliente código del cliente que se está modificando
     * @return true si otro cliente distinto ya usa ese email
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public boolean existeEmailOtroCliente(Session sesion, String email, String idCliente) {
        List<Cliente> clientes = sesion.createQuery("SELECT c FROM Cliente c WHERE c.email = :email AND c.idCliente <> :idCliente", Cliente.class)
                .setParameter("email", email).setParameter("idCliente", idCliente).getResultList();
        return !clientes.isEmpty();
    }

    /**
     * Genera el código del siguiente cliente (R13), con formato CLnnn.
     *
     * @param sesion sesión de Hibernate abierta
     * @return código nuevo, por ejemplo "CL011" si el mayor es "CL010"
     * @throws HibernateException si falla el acceso a la base de datos
     */
    public String generaIdCliente(Session sesion) {
        String max = sesion.createQuery("SELECT MAX(c.idCliente) FROM Cliente c", String.class).getSingleResult();
        int siguiente;
        if (max == null) {
            siguiente = 1;
        } else {
            siguiente = Integer.parseInt(max.substring(2)) + 1;   // "CL010" -> "010" -> 11
        }
        return String.format("CL%03d", siguiente);
    }

    /**
     * Inserta un cliente nuevo.
     *
     * @param sesion sesión de Hibernate abierta
     * @param cliente cliente a insertar
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void insertaCliente(Session sesion, Cliente cliente) {
        sesion.persist(cliente);
    }

    /**
     * Elimina un cliente (tiene que estar cargado en la sesión).
     *
     * @param sesion sesión de Hibernate abierta
     * @param cliente cliente a eliminar
     * @throws HibernateException si se incumple alguna restricción de la base de datos
     */
    public void eliminaCliente(Session sesion, Cliente cliente) {
        sesion.remove(cliente);
    }
}
