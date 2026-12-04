package gui.paneles;

//IAG (herramienta: Claude)

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import domain.Artista;
import domain.Biblioteca;
import gui.AccionesCancion;
import gui.Estilo;
import gui.MenuCancion;
import gui.modelos.CancionesTableModel;
import util.FormatoTiempo;

/** Página de un artista: datos, álbumes y canciones. Se elige el artista en el desplegable. */
public class PanelArtista extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient AccionesCancion acciones;
    private final JComboBox<Artista> cbArtistas;
    private final JLabel lblNombre = new JLabel();
    private final JLabel lblInfo = new JLabel();
    private final JLabel lblAlbumes = new JLabel();
    private final CancionesTableModel modelo = new CancionesTableModel(new ArrayList<>());

    public PanelArtista(Biblioteca biblioteca, AccionesCancion acciones) {
        this.acciones = acciones;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        cbArtistas = new JComboBox<>(biblioteca.getArtistas().toArray(new Artista[0]));
        cbArtistas.addActionListener(e -> mostrar((Artista) cbArtistas.getSelectedItem()));

        JPanel selector = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        selector.add(new JLabel("Artista: "));
        selector.add(cbArtistas);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(Estilo.crearTitulo("Artistas"), BorderLayout.WEST);
        cabecera.add(selector, BorderLayout.EAST);

        lblNombre.setFont(lblNombre.getFont().deriveFont(java.awt.Font.BOLD, 20f));
        JPanel ficha = new JPanel(new BorderLayout(0, 4));
        ficha.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        ficha.add(lblNombre, BorderLayout.NORTH);
        ficha.add(lblInfo, BorderLayout.CENTER);
        ficha.add(lblAlbumes, BorderLayout.SOUTH);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(cabecera, BorderLayout.NORTH);
        norte.add(ficha, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        JTable tabla = new JTable(modelo);
        Estilo.configurarTabla(tabla, 2);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(300);
        MenuCancion.instalar(tabla, modelo, acciones);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton btnReproducir = Estilo.crearBoton("▶ Reproducir todo");
        btnReproducir.addActionListener(e -> reproducirTodo());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sur.add(btnReproducir);
        add(sur, BorderLayout.SOUTH);

        if (cbArtistas.getItemCount() > 0) {
            mostrar(cbArtistas.getItemAt(0));
        }
    }

    /** Muestra el artista con ese nombre (lo usa el menú "Ir al artista"). */
    public void mostrarArtista(String nombre) {
        for (int i = 0; i < cbArtistas.getItemCount(); i++) {
            if (cbArtistas.getItemAt(i).getNombre().equalsIgnoreCase(nombre)) {
                cbArtistas.setSelectedIndex(i);   // dispara mostrar()
                return;
            }
        }
    }

    private void mostrar(Artista artista) {
        if (artista == null) {
            return;
        }
        lblNombre.setText(artista.getNombre());
        lblInfo.setText(artista.getNumCanciones() + " canciones · "
                + FormatoTiempo.formatearLargo(artista.getDuracionTotal()));
        lblAlbumes.setText("Álbumes: " + String.join(", ", artista.getAlbumes()));
        modelo.setCanciones(new ArrayList<>(artista.getCanciones()));
    }

    private void reproducirTodo() {
        if (modelo.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Este artista no tiene canciones.");
            return;
        }
        acciones.reproducir(modelo.getCanciones(), modelo.getCancion(0));
    }
}
