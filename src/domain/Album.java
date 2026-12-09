package domain;

//IAG (herramienta: Claude)

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Un álbum: título, artista y sus canciones. */
public class Album {
    private final String titulo;
    private final String artista;
    private final List<Cancion> canciones = new ArrayList<>();

    public Album(String titulo, String artista) {
        this.titulo = titulo;
        this.artista = artista;
    }

    public void anadirCancion(Cancion cancion) {
        if (!canciones.contains(cancion)) {
            canciones.add(cancion);
        }
    }

    public String getTitulo() { return titulo; }
    public String getArtista() { return artista; }

    public List<Cancion> getCanciones() {
        return Collections.unmodifiableList(canciones);
    }

    public int getDuracionTotal() {
        int total = 0;
        for (Cancion c : canciones) {
            total += c.getDuracionSegundos();
        }
        return total;
    }

    @Override
    public String toString() {
        return titulo + " — " + artista;
    }
}
