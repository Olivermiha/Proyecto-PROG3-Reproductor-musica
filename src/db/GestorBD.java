package db;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import domain.Cancion;
import domain.Genero;
import domain.Reproduccion;
import domain.TipoCuenta;
import domain.Usuario;

//IAG (herramienta: Claude)
//ADAPTADO: estructura tomada del GestorBD de la práctica 03-jdbc-p01-clientes,
//cambiando Statement + String.format por PreparedStatement

/**
 * Acceso a la base de datos SQLite del reproductor (fichero db/reproductor.db).
 *
 * Tablas:
 *   USUARIO      (ID, NOMBRE, EMAIL, PASSWORD, TIPO)        PASSWORD = hash SHA-256
 *   CANCION      (ID, TITULO, ARTISTA, ALBUM, GENERO, DURACION)
 *   REPRODUCCION (ID, ID_USUARIO, ID_CANCION, FECHA)         historial de escuchas
 *
 * Operaciones: CREATE TABLE (crearBBDD), INSERT (insertar...), SELECT (obtener/buscar/cargar...),
 * UPDATE (actualizarTipoCuenta), DELETE (borrarHistorial, eliminarUsuario) y DROP TABLE (borrarBBDD).
 *
 * Todas las consultas usan PreparedStatement (con ?), así los textos con comillas
 * no rompen la sentencia y no se puede hacer inyección SQL desde el login.
 */
public class GestorBD {

    protected static final String CARPETA = "db";
    protected static final String DATABASE_FILE = CARPETA + "/reproductor.db";
    protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;

    /** Abre una conexión con las claves ajenas activadas (en SQLite vienen desactivadas). */
    private Connection conectar() throws SQLException {
        Connection con = DriverManager.getConnection(CONNECTION_STRING);
        try (Statement stmt = con.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return con;
    }

    // ---------- Creación y borrado ----------

    /** Crea el fichero y las tablas si no existen. Devuelve false si algo falla. */
    public boolean crearBBDD() {
        new File(CARPETA).mkdirs();

        String sqlUsuario = "CREATE TABLE IF NOT EXISTS USUARIO (\n"
                + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + " NOMBRE TEXT NOT NULL UNIQUE COLLATE NOCASE,\n"
                + " EMAIL TEXT NOT NULL,\n"
                + " PASSWORD TEXT NOT NULL,\n"
                + " TIPO TEXT NOT NULL\n"
                + ");";
        String sqlCancion = "CREATE TABLE IF NOT EXISTS CANCION (\n"
                + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + " TITULO TEXT NOT NULL,\n"
                + " ARTISTA TEXT NOT NULL,\n"
                + " ALBUM TEXT,\n"
                + " GENERO TEXT,\n"
                + " DURACION INTEGER NOT NULL,\n"
                + " UNIQUE (TITULO, ARTISTA)\n"
                + ");";
        String sqlReproduccion = "CREATE TABLE IF NOT EXISTS REPRODUCCION (\n"
                + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + " ID_USUARIO INTEGER NOT NULL REFERENCES USUARIO(ID) ON DELETE CASCADE,\n"
                + " ID_CANCION INTEGER NOT NULL REFERENCES CANCION(ID) ON DELETE CASCADE,\n"
                + " FECHA TEXT NOT NULL\n"
                + ");";

        try (Connection con = conectar(); Statement stmt = con.createStatement()) {
            stmt.execute(sqlUsuario);
            stmt.execute(sqlCancion);
            stmt.execute(sqlReproduccion);
            return true;
        } catch (Exception ex) {
            System.err.format("* Error al crear la BBDD: %s%n", ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    /** Borra las tablas y el fichero (para empezar de cero). */
    public void borrarBBDD() {
        if (!new File(DATABASE_FILE).exists()) {
            return;   // no hay nada que borrar
        }
        try (Connection con = conectar(); Statement stmt = con.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS REPRODUCCION");
            stmt.execute("DROP TABLE IF EXISTS CANCION");
            stmt.execute("DROP TABLE IF EXISTS USUARIO");
        } catch (Exception ex) {
            System.err.format("* Error al borrar las tablas: %s%n", ex.getMessage());
        }
        try {
            Files.deleteIfExists(Paths.get(DATABASE_FILE));
            System.out.println("- Se ha borrado el fichero de la BBDD");
        } catch (Exception ex) {
            System.err.format("* Error al borrar el fichero de la BBDD: %s%n", ex.getMessage());
        }
    }

    /**
     * Solo la primera vez (base de datos recién creada, sin canciones) mete las
     * canciones y los usuarios de prueba. Así, si alguien elimina su cuenta
     * (aunque sea un usuario de prueba), no vuelve a aparecer al reiniciar.
     */
    public void inicializarDatos(List<Cancion> canciones, List<Usuario> usuarios) {
        if (contarCanciones() > 0) {
            return;   // ya estaba inicializada
        }
        insertarCanciones(canciones);
        System.out.format("- Insertadas %d canciones de prueba%n", canciones.size());
        for (Usuario u : usuarios) {
            if (!existeUsuario(u.getNombre())) {
                insertarUsuario(u);
            }
        }
    }

    // ---------- Canciones ----------

    public int contarCanciones() {
        try (Connection con = conectar();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM CANCION")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception ex) {
            System.err.format("* Error al contar canciones: %s%n", ex.getMessage());
            return 0;
        }
    }

    /** Inserta las canciones en una sola transacción (mucho más rápido que una a una). */
    public void insertarCanciones(List<Cancion> canciones) {
        String sql = "INSERT OR IGNORE INTO CANCION (TITULO, ARTISTA, ALBUM, GENERO, DURACION) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            con.setAutoCommit(false);
            for (Cancion c : canciones) {
                ps.setString(1, c.getTitulo());
                ps.setString(2, c.getArtista());
                ps.setString(3, c.getAlbum());
                ps.setString(4, c.getGenero().name());
                ps.setInt(5, c.getDuracionSegundos());
                ps.addBatch();
            }
            ps.executeBatch();
            con.commit();
        } catch (Exception ex) {
            System.err.format("* Error al insertar canciones: %s%n", ex.getMessage());
            ex.printStackTrace();
        }
    }

    public List<Cancion> obtenerCanciones() {
        List<Cancion> canciones = new ArrayList<>();
        String sql = "SELECT ID, TITULO, ARTISTA, ALBUM, GENERO, DURACION FROM CANCION ORDER BY ID";
        try (Connection con = conectar();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Cancion c = new Cancion(rs.getString("TITULO"), rs.getString("ARTISTA"), rs.getString("ALBUM"),
                        Genero.desdeTexto(rs.getString("GENERO")), rs.getInt("DURACION"));
                c.setId(rs.getInt("ID"));
                canciones.add(c);
            }
        } catch (Exception ex) {
            System.err.format("* Error al obtener canciones: %s%n", ex.getMessage());
            ex.printStackTrace();
        }
        return canciones;
    }

    // ---------- Usuarios ----------

    /** Guarda un usuario nuevo y le pone su id. Devuelve false si no se ha podido (p. ej. nombre repetido). */
    public boolean insertarUsuario(Usuario usuario) {
        String sql = "INSERT INTO USUARIO (NOMBRE, EMAIL, PASSWORD, TIPO) VALUES (?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getHashContrasena());
            ps.setString(4, usuario.getTipoCuenta().name());
            ps.executeUpdate();
        } catch (Exception ex) {
            System.err.format("* Error al insertar el usuario %s: %s%n", usuario.getNombre(), ex.getMessage());
            return false;
        }
        Usuario guardado = buscarUsuario(usuario.getNombre());
        if (guardado != null) {
            usuario.setId(guardado.getId());
        }
        return true;
    }

    public boolean existeUsuario(String nombre) {
        return buscarUsuario(nombre) != null;
    }

    /** Busca un usuario por nombre (sin distinguir mayúsculas). Devuelve null si no existe. */
    public Usuario buscarUsuario(String nombre) {
        String sql = "SELECT ID, NOMBRE, EMAIL, PASSWORD, TIPO FROM USUARIO WHERE NOMBRE = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario(rs.getString("NOMBRE"), rs.getString("EMAIL"),
                            rs.getString("PASSWORD"), TipoCuenta.valueOf(rs.getString("TIPO")));
                    u.setId(rs.getInt("ID"));
                    return u;
                }
            }
        } catch (Exception ex) {
            System.err.format("* Error al buscar el usuario %s: %s%n", nombre, ex.getMessage());
        }
        return null;
    }

    /** Guarda el cambio de plan Free/Premium. */
    public boolean actualizarTipoCuenta(Usuario usuario) {
        String sql = "UPDATE USUARIO SET TIPO = ? WHERE ID = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getTipoCuenta().name());
            ps.setInt(2, usuario.getId());
            return ps.executeUpdate() == 1;
        } catch (Exception ex) {
            System.err.format("* Error al actualizar el plan: %s%n", ex.getMessage());
            return false;
        }
    }

    /**
     * Borra la cuenta del usuario. Como REPRODUCCION tiene ON DELETE CASCADE,
     * SQLite borra también automáticamente todo su historial.
     */
    public boolean eliminarUsuario(Usuario usuario) {
        String sql = "DELETE FROM USUARIO WHERE ID = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            return ps.executeUpdate() == 1;
        } catch (Exception ex) {
            System.err.format("* Error al eliminar el usuario: %s%n", ex.getMessage());
            return false;
        }
    }

    // ---------- Historial de reproducciones ----------

    /** Borra todo el historial del usuario. Devuelve cuántas reproducciones se han borrado (-1 si falla). */
    public int borrarHistorial(Usuario usuario) {
        String sql = "DELETE FROM REPRODUCCION WHERE ID_USUARIO = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            return ps.executeUpdate();
        } catch (Exception ex) {
            System.err.format("* Error al borrar el historial: %s%n", ex.getMessage());
            return -1;
        }
    }

    public boolean insertarReproduccion(Usuario usuario, Reproduccion reproduccion) {
        String sql = "INSERT INTO REPRODUCCION (ID_USUARIO, ID_CANCION, FECHA) VALUES (?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            ps.setInt(2, reproduccion.getCancion().getId());
            ps.setString(3, reproduccion.getFecha().toString());
            return ps.executeUpdate() == 1;
        } catch (Exception ex) {
            System.err.format("* Error al guardar la reproducción: %s%n", ex.getMessage());
            return false;
        }
    }

    /**
     * Lee el historial del usuario y lo añade a su lista de reproducciones.
     * Las canciones se buscan por id en la lista de canciones ya cargada.
     */
    public void cargarHistorial(Usuario usuario, List<Cancion> canciones) {
        Map<Integer, Cancion> porId = new HashMap<>();
        for (Cancion c : canciones) {
            porId.put(c.getId(), c);
        }

        String sql = "SELECT ID_CANCION, FECHA FROM REPRODUCCION WHERE ID_USUARIO = ? ORDER BY ID";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cancion c = porId.get(rs.getInt("ID_CANCION"));
                    if (c != null) {
                        usuario.anadirReproduccion(new Reproduccion(c, LocalDateTime.parse(rs.getString("FECHA"))));
                    }
                }
            }
        } catch (Exception ex) {
            System.err.format("* Error al cargar el historial: %s%n", ex.getMessage());
            ex.printStackTrace();
        }
    }
}
