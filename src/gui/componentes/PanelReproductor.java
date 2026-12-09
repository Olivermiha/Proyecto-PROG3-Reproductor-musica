package gui.componentes;

//IAG (herramienta: Claude)

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import domain.Cancion;
import gui.Estilo;
import player.ModoRepeticion;
import player.Reproductor;
import player.ReproductorListener;
import util.FormatoTiempo;

/**
 * Barra inferior del reproductor: canción actual, controles (aleatorio, anterior,
 * play/pausa, siguiente, repetir), barra de progreso y la próxima canción.
 * Solo muestra lo que le cuenta el Reproductor; la lógica está en player.Reproductor.
 */
public class PanelReproductor extends JPanel implements ReproductorListener {
    private static final long serialVersionUID = 1L;

    private final transient Reproductor reproductor;

    private final JLabel lblCancionActual = new JLabel("Ninguna canción en reproducción");
    private final JLabel lblSiguiente = new JLabel();
    private final JToggleButton btnAleatorio = new JToggleButton("⇄");
    private final JButton btnAnterior = new JButton("⏮");
    private final JButton btnPlayPausa = new JButton("▶");
    private final JButton btnSiguiente = new JButton("⏭");
    private final JButton btnRepetir = new JButton("↻");
    private final BarraProgreso barraProgreso = new BarraProgreso();
    private final JLabel lblTiempoActual = new JLabel("0:00", SwingConstants.RIGHT);
    private final JLabel lblDuracion = new JLabel("0:00", SwingConstants.LEFT);

    public PanelReproductor(Reproductor reproductor) {
        this.reproductor = reproductor;
        reproductor.addListener(this);

        setLayout(new BorderLayout(15, 0));
        setBackground(Estilo.COLOR_MENU);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.COLOR_SEPARADOR),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)));

        lblCancionActual.setPreferredSize(new Dimension(220, 40));
        lblSiguiente.setPreferredSize(new Dimension(220, 40));
        lblSiguiente.setHorizontalAlignment(SwingConstants.RIGHT);

        add(lblCancionActual, BorderLayout.WEST);
        add(crearCentro(), BorderLayout.CENTER);
        add(lblSiguiente, BorderLayout.EAST);

        actualizarBotonRepetir(reproductor.getCola().getModo());
    }

    private JPanel crearCentro() {
        // Fila de botones
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        controles.setOpaque(false);
        for (AbstractButton b : new AbstractButton[] { btnAleatorio, btnAnterior, btnPlayPausa, btnSiguiente, btnRepetir }) {
            b.setFocusPainted(false);
            b.setMargin(new Insets(0, 0, 0, 0));   // sin margen interno para que quepa el símbolo
            b.setFont(b.getFont().deriveFont(15f));
            b.setPreferredSize(new Dimension(46, 30));
            controles.add(b);
        }
        btnPlayPausa.setPreferredSize(new Dimension(56, 30));

        btnAleatorio.setToolTipText("Modo aleatorio");
        btnAnterior.setToolTipText("Anterior");
        btnSiguiente.setToolTipText("Siguiente");

        btnAleatorio.addActionListener(e -> {
            reproductor.setAleatorio(btnAleatorio.isSelected());
            btnAleatorio.setForeground(btnAleatorio.isSelected() ? Estilo.COLOR_ACTIVO : null);
            actualizarSiguiente();
        });
        btnAnterior.addActionListener(e -> reproductor.anterior());
        btnPlayPausa.addActionListener(e -> alternarPlayPausa());
        btnSiguiente.addActionListener(e -> reproductor.siguiente());
        btnRepetir.addActionListener(e -> {
            actualizarBotonRepetir(reproductor.cambiarModoRepeticion());
            actualizarSiguiente();
        });

        // Fila de la barra de progreso: tiempo actual | barra | duración
        barraProgreso.setAlCambiarPorUsuario(reproductor::saltarA);
        lblTiempoActual.setPreferredSize(new Dimension(40, 20));
        lblDuracion.setPreferredSize(new Dimension(40, 20));
        lblDuracion.setForeground(Color.GRAY);

        JPanel progreso = new JPanel(new BorderLayout(8, 0));
        progreso.setOpaque(false);
        progreso.add(lblTiempoActual, BorderLayout.WEST);
        progreso.add(barraProgreso, BorderLayout.CENTER);
        progreso.add(lblDuracion, BorderLayout.EAST);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        controles.setAlignmentX(Component.CENTER_ALIGNMENT);
        progreso.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(controles);
        centro.add(progreso);
        return centro;
    }

    private void alternarPlayPausa() {
        if (!reproductor.alternarPlayPausa()) {
            JOptionPane.showMessageDialog(this, "Selecciona primero una canción.",
                    "Sin canción", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarBotonRepetir(ModoRepeticion modo) {
        btnRepetir.setText(modo == ModoRepeticion.UNA ? "↻¹" : "↻");
        btnRepetir.setForeground(modo == ModoRepeticion.NINGUNO ? null : Estilo.COLOR_ACTIVO);
        btnRepetir.setToolTipText(modo.getDescripcion());
    }

    private void actualizarSiguiente() {
        List<Cancion> proximas = reproductor.getCola().getProximas();
        Cancion siguiente = proximas.isEmpty() ? null : proximas.get(0);
        if (siguiente == null && reproductor.getCola().getModo() == ModoRepeticion.TODAS
                && !reproductor.getCola().estaVacia()) {
            siguiente = reproductor.getCola().getOrden().get(0);
        }
        if (reproductor.getCancionActual() == null || siguiente == null) {
            lblSiguiente.setText("");
        } else {
            lblSiguiente.setText("<html><div style='text-align:right'><span style='color:gray'>A continuación</span><br>"
                    + siguiente.getTitulo() + "</div></html>");
        }
    }

    // ---------- Avisos del reproductor ----------

    @Override
    public void cancionCambiada(Cancion cancion) {
        if (cancion == null) {
            lblCancionActual.setText("Ninguna canción en reproducción");
            lblDuracion.setText("0:00");
        } else {
            lblCancionActual.setText("<html><b>" + cancion.getTitulo() + "</b><br>"
                    + "<span style='color:gray'>" + cancion.getArtista() + "</span></html>");
            barraProgreso.setMaximo(cancion.getDuracionSegundos());
            lblDuracion.setText(cancion.getDuracionFormateada());
        }
        actualizarSiguiente();
    }

    @Override
    public void progresoCambiado(int segundos, int duracion) {
        barraProgreso.setValor(segundos);
        lblTiempoActual.setText(FormatoTiempo.formatear(segundos));
    }

    @Override
    public void estadoCambiado(boolean reproduciendo) {
        btnPlayPausa.setText(reproduciendo ? "⏸" : "▶");
    }
}
