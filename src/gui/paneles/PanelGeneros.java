package gui.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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
import javax.swing.table.TableRowSorter;

import domain.Cancion;
import domain.Genero;
import gui.AccionesCancion;
import util.FormatoTiempo;

/*
 Pantalla "Géneros": gráfico de barras con el número de canciones de cada género,
 tarjetas con un resumen y una tabla con las canciones del género elegido.
 
  Es un panel independiente: solo lee la lista de canciones que recibe y usa
  AccionesCancion para reproducir. No modifica ninguna otra clase del proyecto.
 
 Uso (desde donde se quiera mostrar):
      PanelGeneros panel = new PanelGeneros(listaCanciones, acciones);
      panel.refrescar(listaCanciones);   // si cambia la biblioteca
 */
public class PanelGeneros extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String TODOS = "Todos los géneros";
    private static final Color[] COLORES = {
        new Color(66, 133, 244), new Color(219, 68, 55), new Color(244, 180, 0),
        new Color(15, 157, 88), new Color(171, 71, 188), new Color(255, 112, 67),
        new Color(120, 144, 156)
    };

    private final transient AccionesCancion acciones;
    private transient List<Cancion> canciones = new ArrayList<>();
    private final transient List<Cancion> enTabla = new ArrayList<>();

    private final JLabel lblTotal = new JLabel("0");
    private final JLabel lblDuracion = new JLabel("0 s");
    private final JLabel lblGeneroTop = new JLabel("-");
    private final JLabel lblContador = new JLabel(" ");
    private final JComboBox<Object> comboGenero = new JComboBox<>();
    private final GraficoBarras grafico = new GraficoBarras();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] { "Título", "Artista", "Álbum", "Duración" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PanelGeneros(List<Cancion> canciones, AccionesCancion acciones) {
        this.acciones = acciones;

        setLayout(new BorderLayout(10, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(crearNorte(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);

        configurarCombo();
        configurarTabla();
        refrescar(canciones);
    }

    // Construcción de la pantalla

    private JPanel crearNorte() {
        JLabel titulo = new JLabel("Géneros");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));

        JPanel selector = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        selector.add(new JLabel("Mostrar: "));
        selector.add(comboGenero);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(selector, BorderLayout.EAST);

        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 10, 0));
        tarjetas.add(crearTarjeta("Canciones", lblTotal));
        tarjetas.add(crearTarjeta("Duración total", lblDuracion));
        tarjetas.add(crearTarjeta("Género principal", lblGeneroTop));

        JPanel norte = new JPanel(new BorderLayout(0, 15));
        norte.add(cabecera, BorderLayout.NORTH);
        norte.add(tarjetas, BorderLayout.CENTER);
        return norte;
    }

    private JPanel crearCentro() {
        grafico.setPreferredSize(new Dimension(300, 200));

        lblContador.setForeground(Color.GRAY);

        JPanel zonaTabla = new JPanel(new BorderLayout(0, 6));
        zonaTabla.add(lblContador, BorderLayout.NORTH);
        zonaTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 15));
        centro.add(grafico, BorderLayout.NORTH);
        centro.add(zonaTabla, BorderLayout.CENTER);
        return centro;
    }

    private JPanel crearTarjeta(String titulo, JLabel valor) {
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(Color.GRAY);
        valor.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel tarjeta = new JPanel(new BorderLayout(0, 4));
        tarjeta.setBackground(new Color(245, 247, 250));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 214, 220)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        tarjeta.add(lblTitulo, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);
        return tarjeta;
    }

    private void configurarCombo() {
        comboGenero.addItem(TODOS);
        for (Genero g : Genero.values()) {
            comboGenero.addItem(g);
        }
        comboGenero.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                grafico.setSeleccionado(generoElegido());
                cargarTabla();
            }
        });
    }

    private void configurarTabla() {
        tabla.setRowHeight(26);
        tabla.setShowGrid(false);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setAutoCreateRowSorter(true);

        // Las duraciones ("3:45") se ordenan por segundos y no por texto
        TableRowSorter<?> sorter = (TableRowSorter<?>) tabla.getRowSorter();
        sorter.setComparator(3, (a, b) -> Integer.compare(aSegundos(a.toString()), aSegundos(b.toString())));

        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(JLabel.CENTER);
        tabla.getColumnModel().getColumn(3).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(3).setMaxWidth(90);

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    reproducirSeleccionada();
                }
            }
        });

        // Clic en una barra del gráfico = elegir ese género en el desplegable
        grafico.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Genero g = grafico.generoEn(e.getX(), e.getY());
                comboGenero.setSelectedItem(g == null ? TODOS : g);
            }
        });
    }

    // Datos

    // Vuelve a calcular todo con la lista de canciones indicada. 
    public void refrescar(List<Cancion> nuevas) {
        canciones = nuevas == null ? new ArrayList<>() : new ArrayList<>(nuevas);

        Map<Genero, Integer> conteo = new EnumMap<>(Genero.class);
        int segundos = 0;
        for (Cancion c : canciones) {
            conteo.merge(c.getGenero(), 1, Integer::sum);
            segundos += c.getDuracionSegundos();
        }

        lblTotal.setText(String.valueOf(canciones.size()));
        lblDuracion.setText(FormatoTiempo.formatearLargo(segundos));
        lblGeneroTop.setText(generoMasFrecuente(conteo));

        grafico.setDatos(conteo);
        cargarTabla();
    }

    private String generoMasFrecuente(Map<Genero, Integer> conteo) {
        if (conteo.isEmpty()) {
            return "-";
        }
        Map.Entry<Genero, Integer> mejor = Collections.max(conteo.entrySet(), Map.Entry.comparingByValue());
        return mejor.getKey().getNombre();
    }

    /** Devuelve el género elegido en el desplegable, o null si está "Todos". */
    private Genero generoElegido() {
        Object elegido = comboGenero.getSelectedItem();
        return elegido instanceof Genero ? (Genero) elegido : null;
    }

    private void cargarTabla() {
        Genero filtro = generoElegido();
        enTabla.clear();
        modelo.setRowCount(0);

        for (Cancion c : canciones) {
            if (filtro == null || c.getGenero() == filtro) {
                enTabla.add(c);
                modelo.addRow(new Object[] { c.getTitulo(), c.getArtista(), c.getAlbum(), c.getDuracionFormateada() });
            }
        }
        lblContador.setText(filtro == null
                ? enTabla.size() + " canciones en total"
                : enTabla.size() + " canciones de " + filtro.getNombre());
    }

    private void reproducirSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona primero una canción de la tabla.",
                    "Sin canción", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // La tabla puede estar ordenada: hay que traducir la fila de la vista a la del modelo
        Cancion elegida = enTabla.get(tabla.convertRowIndexToModel(fila));
        acciones.reproducir(new ArrayList<>(enTabla), elegida);
    }

    /** "3:45" -> 225, "1:02:05" -> 3725. */
    private static int aSegundos(String texto) {
        int total = 0;
        for (String parte : texto.split(":")) {
            total = total * 60 + Integer.parseInt(parte);
        }
        return total;
    }

    // Gráfico de barras dibujado a mano (sin librerías externas)

    private static class GraficoBarras extends JPanel {
        private static final long serialVersionUID = 1L;

        private static final int MARGEN = 10;
        private static final int ETIQUETAS = 22;

        private Map<Genero, Integer> datos = new EnumMap<>(Genero.class);
        private Genero seleccionado;

        GraficoBarras() {
            setOpaque(false);
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 214, 220)));
        }

        void setDatos(Map<Genero, Integer> datos) {
            this.datos = datos;
            repaint();
        }

        void setSeleccionado(Genero genero) {
            this.seleccionado = genero;
            repaint();
        }

        /** Género cuya barra (o etiqueta) contiene el punto, o null si no hay ninguna. */
        Genero generoEn(int x, int y) {
            Genero[] generos = Genero.values();
            int ancho = (getWidth() - 2 * MARGEN) / generos.length;
            int indice = (x - MARGEN) / Math.max(1, ancho);
            if (x < MARGEN || indice < 0 || indice >= generos.length) {
                return null;
            }
            return generos[indice];
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Genero[] generos = Genero.values();
            int maximo = 1;
            for (int n : datos.values()) {
                maximo = Math.max(maximo, n);
            }

            int ancho = (getWidth() - 2 * MARGEN) / generos.length;
            int baseY = getHeight() - ETIQUETAS - 4;
            int altoMax = baseY - 20;
            FontMetrics fm = g2.getFontMetrics();

            for (int i = 0; i < generos.length; i++) {
                int valor = datos.getOrDefault(generos[i], 0);
                int alto = valor * altoMax / maximo;
                int x = MARGEN + i * ancho + ancho / 6;
                int w = ancho * 2 / 3;

                boolean apagada = seleccionado != null && seleccionado != generos[i];
                Color color = COLORES[i % COLORES.length];
                g2.setColor(apagada ? new Color(color.getRed(), color.getGreen(), color.getBlue(), 70) : color);
                g2.fillRoundRect(x, baseY - alto, w, alto, 8, 8);

                g2.setColor(getForeground());
                String num = String.valueOf(valor);
                g2.drawString(num, x + (w - fm.stringWidth(num)) / 2, baseY - alto - 4);

                String nombre = generos[i].getNombre();
                g2.drawString(nombre, x + (w - fm.stringWidth(nombre)) / 2, baseY + 16);
            }
            g2.dispose();
        }
    }
}
