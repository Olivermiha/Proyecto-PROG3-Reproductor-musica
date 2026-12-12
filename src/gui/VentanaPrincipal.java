package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import db.GestorBD;
import domain.Biblioteca;
import domain.Cancion;
import domain.TipoCuenta;
import domain.Usuario;
import gui.componentes.PanelReproductor;
import gui.paneles.PanelArtista;
import gui.paneles.PanelCanciones;
import gui.paneles.PanelEstadisticas;
import gui.paneles.PanelFavoritas;
import gui.paneles.PanelGeneros;
import gui.paneles.PanelInicio;
import player.Reproductor;
import player.ReproductorListener;
import util.Recomendador;


public class VentanaPrincipal extends JFrame implements AccionesCancion {
    private static final long serialVersionUID = 1L;

    private static final String PANEL_INICIO = "Inicio";
    private static final String PANEL_CANCIONES = "Canciones";
    private static final String PANEL_ARTISTAS = "Artistas";
    private static final String PANEL_ESTADISTICAS = "Estadísticas";
    private static final String PANEL_GENEROS = "Géneros";
    private static final String PANEL_FAVORITAS = "Favoritas";

    private static final int NUM_RECOMENDADAS = 10;

    private final transient Usuario usuario;
    private final transient Biblioteca biblioteca;
    private final transient GestorBD gestorBD;
    private final transient Reproductor reproductor = new Reproductor();

    private JPanel panelContenido;
    private CardLayout cardLayout;
    private final Map<String, JToggleButton> botonesMenu = new LinkedHashMap<>();

    private PanelInicio panelInicio;
    private PanelCanciones panelCanciones;
    private PanelArtista panelArtista;
    private PanelEstadisticas panelEstadisticas;
    private PanelGeneros panelGeneros;
    private PanelFavoritas panelFavoritas;

    private JLabel lblCuenta;
    private JButton btnCambiarPlan;

    public VentanaPrincipal(Usuario usuario, Biblioteca biblioteca, GestorBD gestorBD) {
        this.usuario = usuario;
        this.biblioteca = biblioteca;
        this.gestorBD = gestorBD;

        setTitle("REPRODUCTOR DE MÚSICA");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 520));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);   // se cierra en salir()
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        ImageIcon im = new ImageIcon("images/play.jpg");
        setIconImage(im.getImage());

        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(crearMenuLateral(), BorderLayout.WEST);
        add(crearContenidoCentral(), BorderLayout.CENTER);
        add(new PanelReproductor(reproductor), BorderLayout.SOUTH);

        // Cada canción que empieza a sonar se apunta en el historial del usuario y en la BD
        reproductor.addListener(new ReproductorListener() {
            @Override
            public void cancionCambiada(Cancion cancion) {
                if (cancion != null) {
                    gestorBD.insertarReproduccion(usuario, usuario.registrarReproduccion(cancion));
                }
            }

            @Override
            public void progresoCambiado(int segundos, int duracion) {
            }

            @Override
            public void estadoCambiado(boolean reproduciendo) {
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        mostrar(PANEL_INICIO);
    }


    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Estilo.COLOR_BARRA);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.COLOR_SEPARADOR),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));

        JLabel lblTitulo = new JLabel("♫ Simulador de música");
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 18f));
        lblTitulo.setForeground(Color.WHITE);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        derecha.setOpaque(false);
        lblCuenta = new JLabel();
        lblCuenta.setForeground(Color.WHITE);
        btnCambiarPlan = Estilo.crearBoton("");
        btnCambiarPlan.addActionListener(e -> cambiarPlan());
        JButton btnCerrarSesion = Estilo.crearBoton("Cerrar sesión");
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
        JButton btnEliminarCuenta = Estilo.crearBoton("Eliminar cuenta");
        btnEliminarCuenta.addActionListener(e -> eliminarCuenta());
        derecha.add(lblCuenta);
        derecha.add(btnCambiarPlan);
        derecha.add(btnCerrarSesion);
        derecha.add(btnEliminarCuenta);

        barra.add(lblTitulo, BorderLayout.WEST);
        barra.add(derecha, BorderLayout.EAST);
        actualizarTextoCuenta();
        return barra;
    }

    private JPanel crearMenuLateral() {
        JPanel menu = new JPanel(new GridLayout(0, 1, 5, 5));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        ButtonGroup grupo = new ButtonGroup();
        for (String nombre : new String[] { PANEL_INICIO, PANEL_CANCIONES, PANEL_ARTISTAS, PANEL_ESTADISTICAS, PANEL_GENEROS, PANEL_FAVORITAS }) {
            JToggleButton boton = crearBotonMenu(nombre);
            grupo.add(boton);
            menu.add(boton);
            botonesMenu.put(nombre, boton);
        }

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Estilo.COLOR_MENU);
        contenedor.setPreferredSize(new Dimension(170, 0));
        contenedor.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Estilo.COLOR_SEPARADOR));
        contenedor.add(menu, BorderLayout.NORTH);
        return contenedor;
    }

    private JToggleButton crearBotonMenu(String panel) {
        JToggleButton boton = new JToggleButton(panel);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(0, 34));
        boton.addActionListener(e -> mostrar(panel));
        return boton;
    }

    private JPanel crearContenidoCentral() {
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);

        panelInicio = new PanelInicio(usuario, recomendaciones(), this);
        panelCanciones = new PanelCanciones(biblioteca.getCanciones(), this);
        panelArtista = new PanelArtista(biblioteca, this);
        panelEstadisticas = new PanelEstadisticas(usuario, this::borrarHistorial);
        panelGeneros = new PanelGeneros(biblioteca.getCanciones(), this);
        panelFavoritas = new PanelFavoritas(usuario, this);

        panelContenido.add(panelInicio, PANEL_INICIO);
        panelContenido.add(panelCanciones, PANEL_CANCIONES);
        panelContenido.add(panelArtista, PANEL_ARTISTAS);
        panelContenido.add(panelEstadisticas, PANEL_ESTADISTICAS);
        panelContenido.add(panelGeneros, PANEL_GENEROS);
        panelContenido.add(panelFavoritas, PANEL_FAVORITAS);
        return panelContenido;
    }

    // Cambia de pantalla, marca el botón del menú y refresca los datos que puedan haber cambiado. 
    private void mostrar(String panel) {
        if (panel.equals(PANEL_INICIO)) {
            panelInicio.actualizar(recomendaciones());
        } else if (panel.equals(PANEL_ESTADISTICAS)) {
            panelEstadisticas.refrescar();
        } else if (panel.equals(PANEL_FAVORITAS)) {
            panelFavoritas.refrescar();
        }
        botonesMenu.get(panel).setSelected(true);
        cardLayout.show(panelContenido, panel);
    }

    private List<Cancion> recomendaciones() {
        return Recomendador.recomendar(biblioteca, usuario.getHistorial(), NUM_RECOMENDADAS);
    }

    //AccionesCancion
    @Override
    public void reproducir(List<Cancion> contexto, Cancion cancion) {
        if (!usuario.esPremium()) {
            JOptionPane.showMessageDialog(this,
                    "Anuncio: ¡Hazte Premium para escuchar sin interrupciones!",
                    "Plan Free", JOptionPane.INFORMATION_MESSAGE);
        }
        reproductor.reproducir(contexto, cancion);
    }

    @Override
    public void verArtista(String nombreArtista) {
        panelArtista.mostrarArtista(nombreArtista);
        mostrar(PANEL_ARTISTAS);
    }

    //Cuenta 
    private void cambiarPlan() {
        boolean haciaPremium = !usuario.esPremium();
        String mensaje = haciaPremium
                ? "¿Quieres cambiar al plan Premium?"
                : "¿Quieres volver al plan Free?";
        int respuesta = JOptionPane.showConfirmDialog(this, mensaje, "Cambiar plan",
                JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            usuario.setTipoCuenta(haciaPremium ? TipoCuenta.PREMIUM : TipoCuenta.FREE);
            if (!gestorBD.actualizarTipoCuenta(usuario)) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar el cambio de plan en la base de datos.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            actualizarTextoCuenta();
            mostrar(PANEL_INICIO);
        }
    }

    private void actualizarTextoCuenta() {
        lblCuenta.setText(usuario.getNombre() + " | " + usuario.getTipoCuenta().getNombre());
        btnCambiarPlan.setText(usuario.esPremium() ? "Pasar a Free" : "Hazte Premium");
    }

    private void cerrarSesion() {
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Quieres cerrar la sesión?", "Cerrar sesión",
                JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            terminar();
            dispose();
            new VentanaLogin(gestorBD, biblioteca).setVisible(true);
        }
    }

    // Borra la cuenta de la BD (y su historial, por el ON DELETE CASCADE) y vuelve al login. 
    private void eliminarCuenta() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres eliminar la cuenta \"" + usuario.getNombre() + "\"?\n"
                + "Se borrarán también todo tu historial y tus estadísticas.\n"
                + "Esta acción no se puede deshacer.",
                "Eliminar cuenta", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        if (!gestorBD.eliminarUsuario(usuario)) {
            JOptionPane.showMessageDialog(this, "No se pudo eliminar la cuenta de la base de datos.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        terminar();
        dispose();
        JOptionPane.showMessageDialog(null, "La cuenta se ha eliminado.");
        new VentanaLogin(gestorBD, biblioteca).setVisible(true);
    }

    // Borra el historial del usuario en la BD y en memoria (botón de la pantalla Estadísticas). 
    private void borrarHistorial() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Quieres borrar todo tu historial de reproducciones?\n"
                + "Las estadísticas y las recomendaciones volverán a empezar de cero.",
                "Borrar historial", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        int borradas = gestorBD.borrarHistorial(usuario);
        if (borradas < 0) {
            JOptionPane.showMessageDialog(this, "No se pudo borrar el historial de la base de datos.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        usuario.vaciarHistorial();
        panelEstadisticas.refrescar();
        panelInicio.actualizar(recomendaciones());
        JOptionPane.showMessageDialog(this, "Se han borrado " + borradas + " reproducciones.");
    }

    private void salir() {
        terminar();
        dispose();
        System.exit(0);
    }

    /** Para el reproductor y el hilo de carga de canciones. */
    private void terminar() {
        reproductor.detener();
        panelCanciones.detenerCarga();
    }
}
