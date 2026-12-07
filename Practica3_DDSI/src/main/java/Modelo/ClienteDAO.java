package Modelo;

import java.util.List;
import org.hibernate.Session;

/**
 *
 * @author Laura
 */
public class ClienteDAO {
    //insertaCliente con persist
    public void insertaCliente(Session sesion, Cliente cliente){
        sesion.persist(cliente);
    }
    //existe email
    public boolean existeEmail(Session sesion, String email){
        List<Cliente> clientes=sesion.createNamedQuery("Cliente.findByEmail", Cliente.class).setParameter("email", email).getResultList();
        return !clientes.isEmpty();
    }
    //genera id cliente
    public String generaIdCliente(Session session){
        String max=session.createQuery("SELECT MAX(c.idCliente) FROM Cliente c", String.class).getSingleResult();
        
        int siguiente;
        if(max==null){
            siguiente=1;
        }else{
            siguiente=Integer.parseInt(max.substring(2))+1;
        }
        return String.format("CL%03d",siguiente);
    }
    //lista todos los clientes (para la tabla)
    public List<Cliente> listaClientes(Session sesion){
        return sesion.createNamedQuery("Cliente.findAll", Cliente.class).getResultList();
    }
    
    //busca un cliente por su id
    public Cliente buscaClientePorId(Session sesion, String idCliente){
        return sesion.find(Cliente.class, idCliente);
    }
    //existe el email en otro cliente (al modificar, el propio cliente no cuenta)
    public boolean existeEmailOtroCliente(Session sesion, String email, String idCliente){
        List<Cliente> clientes=sesion.createQuery("SELECT c FROM Cliente c WHERE c.email = :email AND c.idCliente <> :idCliente", Cliente.class)
                .setParameter("email", email).setParameter("idCliente", idCliente).getResultList();
        return !clientes.isEmpty();
    }
    //elimina un cliente (tiene que estar cargado en la sesion)
    public void eliminaCliente(Session sesion, Cliente cliente){
        sesion.remove(cliente);
    }
}
