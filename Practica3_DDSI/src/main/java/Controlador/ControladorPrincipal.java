package Controlador;

import Config.HibernateUtil;
import Vista.VistaGestionAventuras;
import Vista.VistaGestionClientes;
import Vista.VistaGestionGuias;
import Vista.VistaInicio;
import Vista.VistaPrincipal;
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import org.hibernate.SessionFactory;

/**
 * Controlador de la ventana principal: crea el resto de controladores, el CardLayout de paneles
 * y atiende el menú (Inicio, Aventuras, Clientes, Guías, Utilidades, Salir).
 *
 * ===================== RECETA EXAMEN: nuevo menú "Ampliación" con 2 diálogos =====================
 *  1) VistaPrincipal (Design): arrastrar un JMenu a la barra (texto "Ampliación") y dentro 2 JMenuItem.
 *     A cada JMenuItem: text, actionCommand (p. ej. "Ampliacion1") y en Code > Variable Modifiers: public.
 *     El orden de los menús se cambia arrastrándolos en el Navigator.
 *  2) Vista: copiar/pegar el JDialog más parecido y renombrarlo (Refactor > Rename):
 *       - labels con datos   -> VistaEstadisticas
 *       - tabla              -> VistaTurnos / VistaReservas (+ copiar su GestionTablasXxx)
 *       - formulario + botón -> VistaCRUDTurno
 *  3) Controlador: copiar ControladorEstadisticas (labels) o ControladorTurno (tabla) y renombrar.
 *  4) Aquí: atributo + new en el constructor + addActionListener + case (buscar "PARA AÑADIR").
 *  5) DAO: copiar una consulta parecida (filtraAventuras = WHERE + ORDER BY; turnosDeAventura = SQL nativa).
 *  6) "Capturar excepción si el código no existe": find devuelve null -> if (x == null) mensaje;
 *     getSingleResult lanza NoResultException -> catch (jakarta.persistence.NoResultException ex).
 *  7) Otras operaciones típicas:
 *     - Intercambiar un dato entre dos registros (p. ej. la hora de dos turnos): buscar los dos por id,
 *       guardar uno en una variable auxiliar, hacer los dos set y tr.commit() (Hibernate guarda los cambios).
 *     - Mostrar ordenado: ORDER BY en la consulta del DAO (ASC / DESC).
 *     - Contar / sumar: recorrer la colección (ver ControladorEstadisticas) o SELECT COUNT / SUM en el DAO.
 *     - Número a texto para un label: String.valueOf(n). Texto a número: Integer.parseInt(texto) dentro de try/catch.
 * ================================================================================================
 */
public class ControladorPrincipal implements ActionListener {

    private final SessionFactory sessionFactory;
    private final VistaPrincipal vPrincipal;
    private final VistaInicio vInicio;
    private final VistaGestionAventuras vAventura;
    private final VistaGestionClientes vCliente;
    private final VistaGestionGuias vGuia;
    private CardLayout cardLayout;
    // Un controlador por cada panel de gestión
    private final ControladorCliente controladorCliente;
    private final ControladorGuia controladorGuia;
    private final ControladorAventura controladorAventura;
    private final ControladorReserva controladorReserva;
    private final ControladorEstadisticas controladorEstadisticas;
    // PARA AÑADIR (1/4): private final ControladorAmpliacion1 controladorAmpliacion1;

    /**
     * Crea la ventana principal con sus paneles y la muestra.
     * @param sessionFactory la SessionFactory creada en ControladorConexion
     */
    public ControladorPrincipal(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        vPrincipal = new VistaPrincipal();
        vInicio = new VistaInicio();
        vAventura = new VistaGestionAventuras();
        vCliente = new VistaGestionClientes();
        vGuia = new VistaGestionGuias();

        // Cada controlador recibe la SessionFactory y su panel (y crea el modelo de su tabla)
        controladorCliente = new ControladorCliente(sessionFactory, vCliente);
        controladorGuia = new ControladorGuia(sessionFactory, vGuia);
        controladorAventura = new ControladorAventura(sessionFactory, vAventura);
        controladorReserva = new ControladorReserva(sessionFactory);   // su propio JDialog, sin panel
        controladorEstadisticas = new ControladorEstadisticas(sessionFactory);   // JDialog de Utilidades
        // PARA AÑADIR (2/4): controladorAmpliacion1 = new ControladorAmpliacion1(sessionFactory);

        // CardLayout: los paneles, como cartas, en la misma zona de la ventana
        cardLayout = new CardLayout();
        vPrincipal.getContentPane().setLayout(cardLayout);
        vPrincipal.add(vInicio, "Inicio");          // cada panel con su nombre
        vPrincipal.add(vGuia, "Guias");
        vPrincipal.add(vCliente, "Clientes");
        vPrincipal.add(vAventura, "Aventuras");

        addListeners();

        muestraPanel("Inicio");                     // al arrancar, el panel de inicio
        vPrincipal.setSize(1000, 600);              // tamaño de la ventana (más ancha para que quepan las tablas)
        vPrincipal.setLocationRelativeTo(null);     // centrada
        vPrincipal.setVisible(true);                // se muestra al final
    }

    /**
     * Registra el controlador en los ítems del menú y en la X de la ventana.
     */
    private void addListeners() {
        vPrincipal.jMenuItemPaginaPrincipal.addActionListener(this);
        vPrincipal.jMenuItemGestionAventuras.addActionListener(this);
        vPrincipal.jMenuItemGestionClientes.addActionListener(this);
        vPrincipal.jMenuItemGestionGuias.addActionListener(this);
        vPrincipal.jMenuItemSalirAplicacion.addActionListener(this);
        vPrincipal.jMenuItemReservas.addActionListener(this);
        vPrincipal.jMenuItemEstadisticas.addActionListener(this);
        // PARA AÑADIR (3/4): vPrincipal.jMenuItemAmpliacion1.addActionListener(this);

        // La X de la ventana hace lo mismo que el menú Salir
        vPrincipal.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {   // se ejecuta al pulsar la X
                salirAplicacion();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "VolverPaginaPrincipal":
                muestraPanel("Inicio");
                break;
            case "GestionAventuras":
                controladorAventura.InicializarVista();   // se cargan los datos antes de mostrar el panel
                muestraPanel("Aventuras");
                break;
            case "GestionClientes":
                controladorCliente.InicializarVista();
                muestraPanel("Clientes");
                break;
            case "GestionGuias":
                controladorGuia.InicializarVista();
                muestraPanel("Guias");
                break;
            case "GestionReservas":
                controladorReserva.gestionaReservas();   // abre el JDialog modal de reservas
                break;
            case "EstadisticasOcupacion":
                controladorEstadisticas.gestionaEstadisticas();   // abre el JDialog de estadísticas
                break;
            // PARA AÑADIR (4/4): case "Ampliacion1": controladorAmpliacion1.gestionaAmpliacion1(); break;
            case "SalirAplicacion":
                salirAplicacion();
                break;
        }
    }

    /**
     * Muestra el panel indicado; el anterior deja de verse.
     * @param nombrePanel nombre con el que se añadió el panel ("Inicio", "Clientes"...)
     */
    private void muestraPanel(String nombrePanel) {
        cardLayout.show(vPrincipal.getContentPane(), nombrePanel);
    }

    /**
     * Cierra la SessionFactory, la ventana y el programa.
     */
    private void salirAplicacion() {
        HibernateUtil.close();   // libera la conexión con la BD
        vPrincipal.dispose();
        System.exit(0);
    }
}