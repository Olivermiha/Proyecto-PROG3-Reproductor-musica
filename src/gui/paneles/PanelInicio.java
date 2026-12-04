package gui.paneles;

//IAG (herramienta: Claude)

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;

import domain.Cancion;
import domain.Usuario;
import gui.AccionesCancion;

public class PanelInicio extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient Usuario usuario;
    private final JLabel lblPlan = new JLabel();
    private final DefaultListModel<Cancion> modelo = new DefaultListModel<>();
    private JList<Cancion> listaRecomendadas;


    public PanelInicio(Usuario usuario, List<Cancion> recomendadas, AccionesCancion acciones) {
        this.usuario = usuario;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Cabecera
        JPanel cabecera = new JPanel(new BorderLayout());
        JLabel lblBienvenida = new JLabel("¡Hola, " + usuario.getNombre() + "!");
        lblBienvenida.setFont(new Font("SansSerif", Font.BOLD, 26));
        cabecera.add(lblBienvenida, BorderLayout.NORTH);
        cabecera.add(lblPlan, BorderLayout.SOUTH);
        add(cabecera, BorderLayout.NORTH);

        // Lista de canciones recomendadas
        listaRecomendadas = new JList<>(modelo);
        listaRecomendadas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaRecomendadas.setCellRenderer(new RendererCancion());

        // Doble clic -> reproducir (el resto de recomendadas quedan en la cola)
        listaRecomendadas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Cancion seleccionada = listaRecomendadas.getSelectedValue();
                    if (seleccionada != null) {
                        acciones.reproducir(getRecomendadas(), seleccionada);
                    }
                }
            }
        });

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(new JLabel("Recomendado para ti (doble clic para reproducir)"), BorderLayout.NORTH);
        centro.add(new JScrollPane(listaRecomendadas), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        actualizar(recomendadas);
    }

    /** Refresca el plan y las recomendaciones (por ejemplo, al cambiar de plan o tras escuchar canciones). */
    public void actualizar(List<Cancion> recomendadas) {
        lblPlan.setText("Tu plan: " + usuario.getTipoCuenta().getNombre()
                + (usuario.esPremium() ? " (sin anuncios)" : " (con anuncios)"));
        modelo.clear();
        for (Cancion c : recomendadas) {
            modelo.addElement(c);
        }
    }

    private List<Cancion> getRecomendadas() {
        List<Cancion> lista = new ArrayList<>();
        for (int i = 0; i < modelo.size(); i++) {
            lista.add(modelo.get(i));
        }
        return lista;
    }


    private static class RendererCancion extends JPanel implements ListCellRenderer<Cancion> {
        private static final long serialVersionUID = 1L;

        private static final Color COLOR_PAR = Color.WHITE;
        private static final Color COLOR_IMPAR = new Color(245, 247, 250);

        private final JLabel lblTitulo = new JLabel();
        private final JLabel lblArtista = new JLabel();
        private final JLabel lblDuracion = new JLabel();

        public RendererCancion() {
            setLayout(new BorderLayout(10, 0));
            setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

            lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 15));
            lblArtista.setFont(new Font("SansSerif", Font.PLAIN, 13));
            lblDuracion.setFont(new Font("SansSerif", Font.PLAIN, 13));

            JPanel textos = new JPanel(new GridLayout(2, 1));
            textos.setOpaque(false);
            textos.add(lblTitulo);
            textos.add(lblArtista);

            add(textos, BorderLayout.CENTER);
            add(lblDuracion, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Cancion> lista, Cancion cancion,
                int indice, boolean seleccionada, boolean conFoco) {
            lblTitulo.setText(cancion.getTitulo());
            lblArtista.setText(cancion.getArtista() + "  ·  " + cancion.getGenero());
            lblDuracion.setText(cancion.getDuracionFormateada());

            if (seleccionada) {
                setBackground(lista.getSelectionBackground());
                lblTitulo.setForeground(lista.getSelectionForeground());
                lblArtista.setForeground(lista.getSelectionForeground());
                lblDuracion.setForeground(lista.getSelectionForeground());
            } else {
                setBackground(indice % 2 == 0 ? COLOR_PAR : COLOR_IMPAR);
                lblTitulo.setForeground(lista.getForeground());
                lblArtista.setForeground(Color.GRAY);
                lblDuracion.setForeground(Color.GRAY);
            }
            return this;
        }
    }
}
