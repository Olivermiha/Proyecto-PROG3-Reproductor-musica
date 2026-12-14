package gui.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import domain.Cancion;
import domain.CancionUsuario;
import domain.Usuario;
import gui.AccionesCancion;

// Pantalla "Favoritas": las canciones más escuchadas del usuario, de más a menos.

public class PanelFavoritas extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String[] OPCIONES = { "Top 5", "Top 10", "Todas" };
    private static final int[] LIMITES = { 5, 10, Integer.MAX_VALUE };

    private final transient Usuario usuario;
    private final transient AccionesCancion acciones;
    private final transient List<CancionUsuario> enTabla = new ArrayList<>();

    private final JComboBox<String> comboTop = new JComboBox<>(OPCIONES);
    private final JLabel lblResumen = new JLabel(" ");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] { "#", "Título", "Artista", "Veces", "Última escucha" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int columna) {
            return (columna == 0 || columna == 3) ? Integer.class : String.class;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PanelFavoritas(Usuario usuario, AccionesCancion acciones) {
        this.usuario = usuario;
        this.acciones = acciones;

        setLayout(new BorderLayout(10, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(crearCabecera(), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        configurarTabla();
        comboTop.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                refrescar();
            }
        });
        refrescar();
    }

    private JPanel crearCabecera() {
        JLabel titulo = new JLabel("Favoritas de " + usuario.getNombre());
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));

        lblResumen.setForeground(Color.GRAY);

        JPanel textos = new JPanel(new BorderLayout(0, 4));
        textos.add(titulo, BorderLayout.NORTH);
        textos.add(lblResumen, BorderLayout.SOUTH);

        JPanel selector = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        selector.add(new JLabel("Mostrar: "));
        selector.add(comboTop);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(textos, BorderLayout.WEST);
        cabecera.add(selector, BorderLayout.EAST);
        return cabecera;
    }

    private void configurarTabla() {
        tabla.setRowHeight(26);
        tabla.setShowGrid(false);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(JLabel.CENTER);
        tabla.getColumnModel().getColumn(0).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        tabla.getColumnModel().getColumn(3).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(3).setMaxWidth(80);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(140);

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    reproducirSeleccionada();
                }
            }
        });
    }

    /** Vuelve a calcular las favoritas a partir del historial actual del usuario. */
    public void refrescar() {
        int limite = LIMITES[comboTop.getSelectedIndex()];
        List<CancionUsuario> todas = CancionUsuario.deUsuario(usuario);

        enTabla.clear();
        enTabla.addAll(todas.subList(0, Math.min(limite, todas.size())));

        modelo.setRowCount(0);
        int puesto = 1;
        for (CancionUsuario cu : enTabla) {
            modelo.addRow(new Object[] {
                puesto++,
                cu.getCancion().getTitulo(),
                cu.getCancion().getArtista(),
                cu.getVecesEscuchada(),
                cu.getUltimaEscucha().format(FORMATO_FECHA)
            });
        }

        lblResumen.setText(todas.isEmpty()
                ? "Todavía no has escuchado nada: reproduce canciones y aparecerán aquí."
                : "Mostrando " + enTabla.size() + " de " + todas.size() + " canciones escuchadas. Doble clic para reproducir.");
    }

    private void reproducirSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona primero una canción de la tabla.",
                    "Sin canción", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // La cola de reproducción será la lista de favoritas que se está viendo
        List<Cancion> contexto = new ArrayList<>();
        for (CancionUsuario cu : enTabla) {
            contexto.add(cu.getCancion());
        }
        acciones.reproducir(contexto, enTabla.get(fila).getCancion());
    }
}
