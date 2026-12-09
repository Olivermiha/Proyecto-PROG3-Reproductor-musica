package gui;

//IAG (herramienta: Claude)

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableCellRenderer;

/** Colores, fuentes y configuración común de la interfaz, para que todas las pantallas se vean igual. */
public final class Estilo {

    public static final Color COLOR_BARRA = new Color(33, 37, 41);
    public static final Color COLOR_MENU = new Color(245, 246, 248);
    public static final Color COLOR_SEPARADOR = new Color(210, 214, 220);
    public static final Color COLOR_PAR = new Color(250, 249, 249);
    public static final Color COLOR_IMPAR = new Color(235, 242, 250);
    public static final Color COLOR_ACTIVO = new Color(30, 185, 84);

    private Estilo() {
    }

    public static JLabel crearTitulo(String texto) {
        JLabel titulo = new JLabel(texto);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        return titulo;
    }

    public static JLabel crearSubtitulo(String texto) {
        JLabel subtitulo = new JLabel(texto);
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        return subtitulo;
    }

    public static JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFocusPainted(false);
        return boton;
    }

    /**
     * Aplica el aspecto común a una tabla: cabecera en negrita, filas alternas y sin rejilla.
     * Las columnas indicadas se centran (por ejemplo, la duración).
     */
    public static void configurarTabla(JTable tabla, int... columnasCentradas) {
        tabla.setRowHeight(28);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.setShowGrid(false);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 30));

        tabla.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel cabecera = new JLabel(value.toString());
            cabecera.setFont(cabecera.getFont().deriveFont(Font.BOLD));
            cabecera.setHorizontalAlignment(centrada(columnasCentradas, column) ? JLabel.CENTER : JLabel.LEFT);
            cabecera.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_SEPARADOR),
                    BorderFactory.createEmptyBorder(0, 6, 0, 6)));
            cabecera.setBackground(table.getTableHeader().getBackground());
            cabecera.setOpaque(true);
            return cabecera;
        });

        TableCellRenderer renderer = (table, value, isSelected, hasFocus, row, column) -> {
            JLabel celda = new JLabel(value == null ? "" : value.toString());
            celda.setHorizontalAlignment(centrada(columnasCentradas, column) ? JLabel.CENTER : JLabel.LEFT);
            celda.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            if (isSelected) {
                celda.setBackground(table.getSelectionBackground());
                celda.setForeground(table.getSelectionForeground());
            } else {
                celda.setBackground(row % 2 == 0 ? COLOR_PAR : COLOR_IMPAR);
                celda.setForeground(table.getForeground());
            }
            celda.setOpaque(true);
            return celda;
        };
        tabla.setDefaultRenderer(Object.class, renderer);
        tabla.setDefaultRenderer(Integer.class, renderer);
    }

    private static boolean centrada(int[] columnas, int columna) {
        return Arrays.stream(columnas).anyMatch(c -> c == columna);
    }
}
