package gui;

//IAG (herramienta: Claude)

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;

import domain.Cancion;
import gui.modelos.CancionesTableModel;

/** Menú de clic derecho para las tablas de canciones (reproducir, ir al artista) y doble clic / ENTER para reproducir. */
public final class MenuCancion {

    private MenuCancion() {
    }

    public static JPopupMenu crear(Cancion cancion, List<Cancion> contexto, AccionesCancion acciones) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem reproducir = new JMenuItem("▶  Reproducir");
        reproducir.addActionListener(e -> acciones.reproducir(contexto, cancion));

        JMenuItem artista = new JMenuItem("Ir a " + cancion.getArtista());
        artista.addActionListener(e -> acciones.verArtista(cancion.getArtista()));

        menu.add(reproducir);
        menu.addSeparator();
        menu.add(artista);
        return menu;
    }

    /** Solo el menú de clic derecho (para tablas que ya gestionan su doble clic). */
    public static void instalarMenu(JTable tabla, CancionesTableModel modelo, AccionesCancion acciones) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mostrarSiProcede(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mostrarSiProcede(e);
            }

            private void mostrarSiProcede(MouseEvent e) {
                if (!e.isPopupTrigger()) {
                    return;
                }
                int fila = tabla.rowAtPoint(e.getPoint());
                if (fila == -1) {
                    return;
                }
                tabla.setRowSelectionInterval(fila, fila);
                crear(modelo.getCancion(fila), modelo.getCanciones(), acciones)
                        .show(tabla, e.getX(), e.getY());
            }
        });
    }

    /** Menú de clic derecho + doble clic y ENTER para reproducir. */
    public static void instalar(JTable tabla, CancionesTableModel modelo, AccionesCancion acciones) {
        instalarMenu(tabla, modelo, acciones);

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tabla.getSelectedRow();
                if (e.getClickCount() == 2 && fila != -1) {
                    acciones.reproducir(modelo.getCanciones(), modelo.getCancion(fila));
                }
            }
        });

        tabla.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int fila = tabla.getSelectedRow();
                if (e.getKeyCode() == KeyEvent.VK_ENTER && fila != -1) {
                    e.consume();
                    acciones.reproducir(modelo.getCanciones(), modelo.getCancion(fila));
                }
            }
        });
    }
}
