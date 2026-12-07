package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 *
 * @author Laura
 */
public class GuiaDAO {
    //modificar telefono
    public void modificaTelefono(Session sesion, String email, String telefono){
        Guia guia=sesion.createNamedQuery("Guia.findByEmail", Guia.class).setParameter("email",email).getSingleResult();
        guia.setTelefono(telefono);      
    }
    //lista todos los guias (para la tabla)
    public List<Guia> listaGuias(Session sesion){
        return sesion.createNamedQuery("Guia.findAll", Guia.class).getResultList();
    }
    
    //busca un guia por su id (find devuelve null si no existe)
    public Guia buscaGuiaPorId(Session sesion, String idGuia){
        return sesion.find(Guia.class, idGuia);
    }
    //genera id guia
    public String generaIdGuia(Session sesion){
        String max=sesion.createQuery("SELECT MAX(g.idGuia) FROM Guia g", String.class).getSingleResult();
        int siguiente;
        if(max==null){
            siguiente=1;
        }else{
            siguiente=Integer.parseInt(max.substring(1))+1;
        }
        return String.format("G%03d",siguiente);
    }
    //existe email
    public boolean existeEmail(Session sesion, String email){
        List<Guia> guias=sesion.createNamedQuery("Guia.findByEmail", Guia.class).setParameter("email", email).getResultList();
        return !guias.isEmpty();
    }
    //existe el email en otro guia (al modificar)
    public boolean existeEmailOtroGuia(Session sesion, String email, String idGuia){
        List<Guia> guias=sesion.createQuery("SELECT g FROM Guia g WHERE g.email = :email AND g.idGuia <> :idGuia", Guia.class)
                .setParameter("email", email).setParameter("idGuia", idGuia).getResultList();
        return !guias.isEmpty();
    }
    //inserta guia
    public void insertaGuia(Session sesion, Guia guia){
        sesion.persist(guia);
    }
    //elimina guia
    public void eliminaGuia(Session sesion, Guia guia){
        sesion.remove(guia);
    }
}
