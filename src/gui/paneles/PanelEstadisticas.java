package gui.paneles;

//IAG (herramienta: Claude)

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import domain.Cancion;
import domain.Reproduccion;
import domain.Usuario;
import gui.Estilo;
import util.Estadisticas;
import util.FormatoTiempo;

/** Resumen de lo que ha escuchado el usuario: totales, canciones y artistas más escuchados. */
public class PanelEstadisticas extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int TOP = 10;

    private final transient Usuario usuario;

    private final JLabel lblReproducciones = new JLabel();
    private final JLabel lblTiempo = new JLabel();
    private final JLabel lblDistintas = new JLabel();
    private final DefaultTableModel modeloCanciones = crearModelo("#", "Canción", "Artista", "Veces");
    private final DefaultTableModel modeloArtistas = crearModelo("#", "Artista", "Veces");
    private final JButton btnBorrarHistorial = Estilo.crearBoton("Borrar historial");

    /** @param alBorrarHistorial acción del botón "Borrar historial" (la hace VentanaPrincipal con la BD) */
    public PanelEstadisticas(Usuario usuario, Runnable alBorrarHistorial) {
        this.usuario = usuario;
        btnBorrarHistorial.addActionListener(e -> alBorrarHistorial.run());

        setLayout(new BorderLayout(10, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 10, 0));
        tarjetas.add(crearTarjeta("Reproducciones", lblReproducciones));
        tarjetas.add(crearTarjeta("Tiempo escuchado", lblTiempo));
        tarjetas.add(crearTarjeta("Canciones distintas", lblDistintas));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(Estilo.crearTitulo("Estadísticas"), BorderLayout.WEST);
        cabecera.add(btnBorrarHistorial, BorderLayout.EAST);

        JPanel norte = new JPanel(new BorderLayout(0, 15));
        norte.add(cabecera, BorderLayout.NORTH);
        norte.add(tarjetas, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        JPanel tablas = new JPanel(new GridLayout(1, 2, 15, 0));
        tablas.add(crearZonaTabla("Canciones más escuchadas", modeloCanciones, 0, 3));
        tablas.add(crearZonaTabla("Artistas más escuchados", modeloArtistas, 0, 2));
        add(tablas, BorderLayout.CENTER);

        refrescar();
    }

    private static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JPanel crearTarjeta(String titulo, JLabel valor) {
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(Color.GRAY);
        valor.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel tarjeta = new JPanel(new BorderLayout(0, 4));
        tarjeta.setBackground(Estilo.COLOR_MENU);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.COLOR_SEPARADOR),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        tarjeta.add(lblTitulo, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearZonaTabla(String titulo, DefaultTableModel modelo, int... centradas) {
        JTable tabla = new JTable(modelo);
        Estilo.configurarTabla(tabla, centradas);
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);

        JPanel zona = new JPanel(new BorderLayout(0, 6));
        zona.add(Estilo.crearSubtitulo(titulo), BorderLayout.NORTH);
        zona.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return zona;
    }

    /** Recalcula todo a partir del historial (se llama cada vez que se abre la pantalla). */
    public void refrescar() {
        List<Reproduccion> historial = usuario.getHistorial();
        btnBorrarHistorial.setEnabled(!historial.isEmpty());

        lblReproducciones.setText(String.valueOf(historial.size()));
        lblTiempo.setText(FormatoTiempo.formatearLargo(Estadisticas.segundosEscuchados(historial)));
        HashSet<Cancion> distintas = new HashSet<>();
        for (Reproduccion r : historial) {
            distintas.add(r.getCancion());
        }
        lblDistintas.setText(String.valueOf(distintas.size()));

        modeloCanciones.setRowCount(0);
        int pos = 1;
        for (Map.Entry<Cancion, Integer> e : Estadisticas.ranking(Estadisticas.contarPorCancion(historial), TOP)) {
            modeloCanciones.addRow(new Object[] { pos++, e.getKey().getTitulo(), e.getKey().getArtista(), e.getValue() });
        }

        modeloArtistas.setRowCount(0);
        pos = 1;
        for (Map.Entry<String, Integer> e : Estadisticas.ranking(Estadisticas.contarPorArtista(historial), TOP)) {
            modeloArtistas.addRow(new Object[] { pos++, e.getKey(), e.getValue() });
        }
    }
}
