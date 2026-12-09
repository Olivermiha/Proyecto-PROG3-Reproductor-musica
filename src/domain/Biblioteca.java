package domain;

//IAG (herramienta: Claude)

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Todas las canciones disponibles, con búsquedas por artista y álbum. */
public class Biblioteca {
    private final List<Cancion> canciones;

    public Biblioteca(List<Cancion> canciones) {
        this.canciones = new ArrayList<>(canciones);
    }

    public List<Cancion> getCanciones() {
        return Collections.unmodifiableList(canciones);
    }

    /** Busca una canción por título y artista (sin distinguir mayúsculas). Devuelve null si no está. */
    public Cancion buscar(String titulo, String artista) {
        for (Cancion c : canciones) {
            if (c.getTitulo().equalsIgnoreCase(titulo) && c.getArtista().equalsIgnoreCase(artista)) {
                return c;
            }
        }
        return null;
    }

    /** Artistas ordenados alfabéticamente, cada uno con sus canciones. */
    public List<Artista> getArtistas() {
        Map<String, Artista> mapa = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Cancion c : canciones) {
            mapa.computeIfAbsent(c.getArtista(), Artista::new).anadirCancion(c);
        }
        return new ArrayList<>(mapa.values());
    }

    public Artista getArtista(String nombre) {
        for (Artista a : getArtistas()) {
            if (a.getNombre().equalsIgnoreCase(nombre)) {
                return a;
            }
        }
        return null;
    }

    /** Álbumes en orden de aparición. Un álbum se identifica por su título y su artista. */
    public List<Album> getAlbumes() {
        Map<String, Album> mapa = new LinkedHashMap<>();
        for (Cancion c : canciones) {
            String clave = (c.getArtista() + "|" + c.getAlbum()).toLowerCase();
            mapa.computeIfAbsent(clave, k -> new Album(c.getAlbum(), c.getArtista())).anadirCancion(c);
        }
        return new ArrayList<>(mapa.values());
    }
}
