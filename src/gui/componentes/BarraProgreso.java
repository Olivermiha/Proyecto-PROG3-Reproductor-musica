package gui.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;

import javax.swing.JComponent;


public class BarraProgreso extends JComponent {
    private static final long serialVersionUID = 1L;

    private static final Color COLOR_FONDO = new Color(205, 209, 215);
    private static final Color COLOR_RELLENO = new Color(33, 37, 41);
    private static final Color COLOR_BORDE_BOLA = new Color(150, 155, 162);

    private static final int GROSOR = 4;
    private static final int RADIO = 7;

    private int maximo = 100;
    private int valor = 0;
    private IntConsumer alCambiarPorUsuario;

    public BarraProgreso() {
        setPreferredSize(new Dimension(200, RADIO * 2 + 4));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                moverA(e.getX());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                moverA(e.getX());
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    private void moverA(int x) {
        if (!isEnabled()) {
            return;
        }
        int ancho = getWidth() - RADIO * 2;
        double proporcion = Math.max(0, Math.min(1, (x - RADIO) / (double) ancho));
        setValor((int) Math.round(proporcion * maximo));
        if (alCambiarPorUsuario != null) {
            alCambiarPorUsuario.accept(valor);
        }
    }

    public void setMaximo(int maximo) {
        this.maximo = Math.max(1, maximo);
        repaint();
    }

    public void setValor(int valor) {
        this.valor = Math.max(0, Math.min(maximo, valor));
        repaint();
    }

    public int getValor() {
        return valor;
    }

    public void setAlCambiarPorUsuario(IntConsumer accion) {
        this.alCambiarPorUsuario = accion;
    }


    //PARTE CREADA CON IA

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int ancho = getWidth() - RADIO * 2;    // espacio para que la bola no se corte en los extremos
        int centroY = getHeight() / 2;
        int xBola = RADIO + (int) Math.round(ancho * (valor / (double) maximo));

        // Línea de fondo
        g2.setColor(COLOR_FONDO);
        g2.fillRoundRect(RADIO, centroY - GROSOR / 2, ancho, GROSOR, GROSOR, GROSOR);

        // Parte ya reproducida
        g2.setColor(COLOR_RELLENO);
        g2.fillRoundRect(RADIO, centroY - GROSOR / 2, xBola - RADIO, GROSOR, GROSOR, GROSOR);

        // Bola
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fillOval(xBola - RADIO, centroY - RADIO + 1, RADIO * 2, RADIO * 2);
        g2.setColor(Color.WHITE);
        g2.fillOval(xBola - RADIO, centroY - RADIO, RADIO * 2, RADIO * 2);
        g2.setColor(COLOR_BORDE_BOLA);
        g2.drawOval(xBola - RADIO, centroY - RADIO, RADIO * 2, RADIO * 2);

        g2.dispose();
    }
}
