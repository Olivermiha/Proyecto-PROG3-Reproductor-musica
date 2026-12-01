package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import db.GestorBD;
import domain.TipoCuenta;
import domain.Usuario;

//Ventana para crear una cuenta nueva. La cuenta se guarda en la base de datos. 
public class VentanaRegistro extends JDialog {
    private static final long serialVersionUID = 1L;

    private static final int MIN_CONTRASENA = 4;

    private final transient GestorBD gestorBD;
    private transient Usuario usuarioCreado;

    private final JTextField txtNombre = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JPasswordField txtContrasena = new JPasswordField(18);
    private final JPasswordField txtRepetir = new JPasswordField(18);
    private final JComboBox<TipoCuenta> cbPlan = new JComboBox<>(TipoCuenta.values());
    private final JLabel lblError = new JLabel(" ");

    public VentanaRegistro(JFrame padre, GestorBD gestorBD) {
        super(padre, "Crear cuenta", true);
        this.gestorBD = gestorBD;

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        String[] etiquetas = { "Usuario:", "Email:", "Contraseña:", "Repetir contraseña:", "Plan:" };
        java.awt.Component[] campos = { txtNombre, txtEmail, txtContrasena, txtRepetir, cbPlan };
        for (int i = 0; i < etiquetas.length; i++) {
            c.gridx = 0; c.gridy = i;
            formulario.add(new JLabel(etiquetas[i]), c);
            c.gridx = 1;
            formulario.add(campos[i], c);
        }
        c.gridx = 0; c.gridy = etiquetas.length; c.gridwidth = 2;
        lblError.setForeground(new Color(190, 30, 45));
        formulario.add(lblError, c);

        JButton btnCrear = Estilo.crearBoton("Crear cuenta");
        JButton btnCancelar = Estilo.crearBoton("Cancelar");
        btnCrear.addActionListener(e -> crear());
        btnCancelar.addActionListener(e -> dispose());

        JPanel botones = new JPanel();
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        botones.add(btnCancelar);
        botones.add(btnCrear);

        setLayout(new BorderLayout());
        add(formulario, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnCrear);

        pack();
        setResizable(false);
        setLocationRelativeTo(padre);
    }

    private void crear() {
        String nombre = txtNombre.getText().trim();
        String email = txtEmail.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());
        String repetir = new String(txtRepetir.getPassword());

        String error = validar(nombre, email, contrasena, repetir);
        if (error != null) {
            lblError.setText(error);
            pack();
            return;
        }

        Usuario nuevo = Usuario.conContrasena(nombre, email, contrasena, (TipoCuenta) cbPlan.getSelectedItem());
        if (!gestorBD.insertarUsuario(nuevo)) {
            lblError.setText("No se pudo guardar la cuenta en la base de datos.");
            pack();
            return;
        }
        usuarioCreado = nuevo;
        dispose();
    }

    //Devuelve el mensaje de error, o null si todo es correcto. 
    private String validar(String nombre, String email, String contrasena, String repetir) {
        if (nombre.isEmpty() || email.isEmpty() || contrasena.isEmpty()) {
            return "Rellena todos los campos.";
        }
        if (gestorBD.existeUsuario(nombre)) {
            return "Ya existe un usuario con ese nombre.";
        }
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return "El email no es válido.";
        }
        if (contrasena.length() < MIN_CONTRASENA) {
            return "La contraseña debe tener al menos " + MIN_CONTRASENA + " caracteres.";
        }
        if (!contrasena.equals(repetir)) {
            return "Las contraseñas no coinciden.";
        }
        return null;
    }

    //El usuario creado, o null si se ha cancelado.
    public Usuario getUsuarioCreado() {
        return usuarioCreado;
    }
}
