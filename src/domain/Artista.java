package domain;

//IAG (herramienta: Claude)

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Un artista con todas sus canciones de la biblioteca. */
public class Artista implements Comparable<Artista> {
    private final String nombre;
    private final List<Cancion> canciones = new ArrayList<>();

    public Artista(String nombre) {
        this.nombre = nombre;
    }

    public void anadirCancion(Cancion cancion) {
        if (!canciones.contains(cancion)) {
            canciones.add(cancion);
        }
    }

    public String getNombre() { return nombre; }

    public List<Cancion> getCanciones() {
        return Collections.unmodifiableList(canciones);
    }

    public int getNumCanciones() {
        return canciones.size();
    }

    public int getDuracionTotal() {
        int total = 0;
        for (Cancion c : canciones) {
            total += c.getDuracionSegundos();
        }
        return total;
    }

    /** Títulos de los álbumes del artista, sin repetir y en orden de aparición. */
    public List<String> getAlbumes() {
        Set<String> albumes = new LinkedHashSet<>();
        for (Cancion c : canciones) {
            albumes.add(c.getAlbum());
        }
        return new ArrayList<>(albumes);
    }

    @Override
    public int compareTo(Artista otro) {
        return nombre.compareToIgnoreCase(otro.nombre);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
