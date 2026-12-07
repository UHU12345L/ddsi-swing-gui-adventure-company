package Modelo;

import java.util.List;
import org.hibernate.Session;

/**
 *
 * @author Laura
 */
public class AventuraDAO {
    //lista todas las aventuras (para la tabla)
    public List<Aventura> listaAventuras(Session sesion){
        return sesion.createNamedQuery("Aventura.findAll", Aventura.class).getResultList();
    }
    
    //busca una aventura por su id
    public Aventura buscaAventuraPorId(Session sesion, String idAventura){
        return sesion.find(Aventura.class, idAventura);
    }
    //genera id aventura
    public String generaIdAventura(Session sesion){
        String max=sesion.createQuery("SELECT MAX(a.idAventura) FROM Aventura a", String.class).getSingleResult();
        int siguiente;
        if(max==null){
            siguiente=1;
        }else{
            siguiente=Integer.parseInt(max.substring(2))+1;
        }
        return String.format("AV%03d",siguiente);
    }
    //inserta aventura
    public void insertaAventura(Session sesion, Aventura aventura){
        sesion.persist(aventura);
    }
    //elimina aventura
    public void eliminaAventura(Session sesion, Aventura aventura){
        sesion.remove(aventura);
    }
}
