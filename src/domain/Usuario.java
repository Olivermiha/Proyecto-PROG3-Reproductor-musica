package domain;

//IAG (herramienta: Claude)

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import util.Hash;

public class Usuario {
    private int id = -1;              // id en la base de datos (-1 = todavía no guardado)
    private String nombre;
    private String email;
    private String hashContrasena;    // nunca se guarda la contraseña, solo su hash SHA-256
    private TipoCuenta tipoCuenta;

    private final List<Reproduccion> historial = new ArrayList<>();

    /** @param hashContrasena hash SHA-256 de la contraseña (ver util.Hash) */
    public Usuario(String nombre, String email, String hashContrasena, TipoCuenta tipoCuenta) {
        this.nombre = nombre;
        this.email = email;
        this.hashContrasena = hashContrasena;
        this.tipoCuenta = tipoCuenta;
    }

    /** Crea un usuario a partir de la contraseña escrita (calcula el hash). */
    public static Usuario conContrasena(String nombre, String email, String contrasena, TipoCuenta tipoCuenta) {
        return new Usuario(nombre, email, Hash.sha256(contrasena), tipoCuenta);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getHashContrasena() { return hashContrasena; }
    public TipoCuenta getTipoCuenta() { return tipoCuenta; }
    public void setTipoCuenta(TipoCuenta tipoCuenta) { this.tipoCuenta = tipoCuenta; }

    public boolean esPremium() {
        return tipoCuenta == TipoCuenta.PREMIUM;
    }

    public boolean comprobarContrasena(String intento) {
        return hashContrasena.equals(Hash.sha256(intento));
    }

    // ---------- Historial ----------

    public List<Reproduccion> getHistorial() {
        return Collections.unmodifiableList(historial);
    }

    /** Apunta una escucha nueva y la devuelve (para guardarla en la base de datos). */
    public Reproduccion registrarReproduccion(Cancion cancion) {
        Reproduccion r = new Reproduccion(cancion, LocalDateTime.now());
        historial.add(r);
        return r;
    }

    /** Vacía el historial en memoria (tras borrarlo de la base de datos). */
    public void vaciarHistorial() {
        historial.clear();
    }

    /** Añade una escucha leída de la base de datos. */
    public void anadirReproduccion(Reproduccion reproduccion) {
        historial.add(reproduccion);
    }

    @Override
    public String toString() {
        return nombre + " (" + tipoCuenta.getNombre() + ")";
    }
}
