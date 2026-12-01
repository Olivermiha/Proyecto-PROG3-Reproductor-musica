package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import db.GestorBD;
import domain.Biblioteca;
import domain.Usuario;

// Primera ventana: iniciar sesión o crear una cuenta nueva. Los usuarios están en la base de datos. 
public class VentanaLogin extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient GestorBD gestorBD;
    private final transient Biblioteca biblioteca;

    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtContrasena = new JPasswordField(18);
    private final JLabel lblError = new JLabel(" ");

    public VentanaLogin(GestorBD gestorBD, Biblioteca biblioteca) {
        this.gestorBD = gestorBD;
        this.biblioteca = biblioteca;

        setTitle("REPRODUCTOR DE MÚSICA - Iniciar sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(new ImageIcon("images/play.jpg").getImage());
        setLayout(new BorderLayout());

        // Cabecera oscura
        JLabel lblTitulo = new JLabel("♫ Simulador de música");
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 20f));
        lblTitulo.setForeground(Color.WHITE);
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(Estilo.COLOR_BARRA);
        cabecera.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        cabecera.add(lblTitulo, BorderLayout.CENTER);
        add(cabecera, BorderLayout.NORTH);

        // Formulario
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        formulario.add(new JLabel("Usuario:"), c);
        c.gridx = 1;
        formulario.add(txtUsuario, c);
        c.gridx = 0; c.gridy = 1;
        formulario.add(new JLabel("Contraseña:"), c);
        c.gridx = 1;
        formulario.add(txtContrasena, c);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        lblError.setForeground(new Color(190, 30, 45));
        formulario.add(lblError, c);
        add(formulario, BorderLayout.CENTER);

        // Botones
        JButton btnEntrar = Estilo.crearBoton("Entrar");
        JButton btnRegistro = Estilo.crearBoton("Crear cuenta");
        btnEntrar.addActionListener(e -> entrar());
        btnRegistro.addActionListener(e -> abrirRegistro());

        JPanel botones = new JPanel();
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        botones.add(btnRegistro);
        botones.add(btnEntrar);
        add(botones, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnEntrar);   // ENTER = Entrar
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void entrar() {
        String nombre = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());
        if (nombre.isEmpty() || contrasena.isEmpty()) {
            lblError.setText("Escribe el usuario y la contraseña.");
            return;
        }

        Usuario usuario = gestorBD.buscarUsuario(nombre);
        if (usuario == null || !usuario.comprobarContrasena(contrasena)) {
            lblError.setText("Usuario o contraseña incorrectos.");
            txtContrasena.setText("");
            return;
        }

        // Historial guardado
        gestorBD.cargarHistorial(usuario, biblioteca.getCanciones());
        new VentanaPrincipal(usuario, biblioteca, gestorBD).setVisible(true);
        dispose();
    }

    private void abrirRegistro() {
        VentanaRegistro registro = new VentanaRegistro(this, gestorBD);
        registro.setVisible(true);   // modal: espera a que se cierre
        Usuario nuevo = registro.getUsuarioCreado();
        if (nuevo != null) {
            txtUsuario.setText(nuevo.getNombre());
            txtContrasena.setText("");
            txtContrasena.requestFocusInWindow();
            lblError.setText(" ");
            JOptionPane.showMessageDialog(this, "Cuenta creada. Ya puedes iniciar sesión.");
        }
    }
}
