package main;

//IAG (herramienta: Claude)

import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import db.GestorBD;
import domain.Biblioteca;
import domain.Cancion;
import domain.Genero;
import domain.TipoCuenta;
import domain.Usuario;
import gui.VentanaLogin;

public class Main {

    /** Ponlo a true para borrar la base de datos y empezar de cero en el siguiente arranque. */
    private static final boolean BORRAR_BD_AL_INICIAR = false;

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("No se pudo aplicar el aspecto del sistema: " + e.getMessage());
            }

            // Base de datos: se crea si no existe y la primera vez se rellena con los datos de prueba
            GestorBD gestorBD = new GestorBD();
            if (BORRAR_BD_AL_INICIAR) {
                gestorBD.borrarBBDD();
            }
            if (!gestorBD.crearBBDD()) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo abrir la base de datos (db/reproductor.db).\n"
                        + "Comprueba que los .jar de la carpeta lib están en el Build Path.",
                        "Error al arrancar", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            gestorBD.inicializarDatos(crearCancionesDemo(), crearUsuariosDemo());

            Biblioteca biblioteca = new Biblioteca(gestorBD.obtenerCanciones());
            new VentanaLogin(gestorBD, biblioteca).setVisible(true);
        });
    }

    /** Usuarios de prueba (se guardan en la BD la primera vez). */
    private static List<Usuario> crearUsuariosDemo() {
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(Usuario.conContrasena("Ana", "ana@mail.com", "1234", TipoCuenta.FREE));
        return usuarios;
    }

    /** Canciones de prueba (se guardan en la BD la primera vez). */
    private static List<Cancion> crearCancionesDemo() {
        List<Cancion> lista = new ArrayList<>();
        lista.add(new Cancion("Noche de verano", "Los Faroles", "Carretera secundaria", Genero.POP, 15));
        lista.add(new Cancion("Camino a casa", "Marta Vega", "Raíces", Genero.FOLK, 20));
        lista.add(new Cancion("Eco", "Neon Lights", "Pulso", Genero.ELECTRONICA, 12));
        lista.add(new Cancion("Lluvia en Bilbao", "Aitor Sendas", "Norte", Genero.INDIE, 18));
        lista.add(new Cancion("Última parada", "Los Faroles", "Carretera secundaria", Genero.POP, 25));
        lista.add(new Cancion("Mareas", "Lucía Arrieta", "Costa", Genero.FOLK, 22));
        lista.add(new Cancion("Ciudad dormida", "Kai Moreno", "Asfalto", Genero.URBANO, 28));
        lista.add(new Cancion("Brisa del norte", "Iker Zabala", "Cantábrico", Genero.INDIE, 16));
        lista.add(new Cancion("Luces de neón", "Sara Oliva", "Neón", Genero.ELECTRONICA, 24));
        lista.add(new Cancion("Tormenta", "Los Vientos", "Temporal", Genero.ROCK, 19));
        lista.add(new Cancion("Kilómetro cero", "Daniel Ruiz", "Kilómetro cero", Genero.POP, 27));
        lista.add(new Cancion("Azul eléctrico", "Nora Luz", "Voltios", Genero.ELECTRONICA, 14));
        lista.add(new Cancion("Sin frenos", "Motor 77", "Gasolina", Genero.ROCK, 21));
        lista.add(new Cancion("Hojas de otoño", "Elena Sáez", "Estaciones", Genero.FOLK, 30));
        lista.add(new Cancion("Medianoche", "Pablo Ibarra", "Madrugada", Genero.URBANO, 17));
        lista.add(new Cancion("Faro", "Los Faroles", "Carretera secundaria", Genero.POP, 22));
        lista.add(new Cancion("Rayo", "Neon Lights", "Pulso", Genero.ELECTRONICA, 18));
        lista.add(new Cancion("Asfalto mojado", "Kai Moreno", "Asfalto", Genero.URBANO, 26));
        lista.add(new Cancion("Ruta 66", "Motor 77", "Gasolina", Genero.ROCK, 24));
        lista.add(new Cancion("Primavera", "Elena Sáez", "Estaciones", Genero.FOLK, 20));
        return lista;
    }
}
