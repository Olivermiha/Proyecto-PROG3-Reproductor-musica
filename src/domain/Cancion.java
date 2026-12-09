package domain;

//IAG (herramienta: Claude)

import java.util.Objects;

import util.FormatoTiempo;

public class Cancion {
    private int id = -1;   // id en la base de datos (-1 = todavía no guardada)
    private String titulo;
    private String artista;
    private String album;
    private Genero genero;
    private int duracionSegundos;

    public Cancion(String titulo, String artista, String album, Genero genero, int duracionSegundos) {
        this.titulo = titulo;
        this.artista = artista;
        this.album = album;
        this.genero = genero;
        this.duracionSegundos = duracionSegundos;
    }

    /** Canción suelta, sin álbum ni género. */
    public Cancion(String titulo, String artista, int duracionSegundos) {
        this(titulo, artista, "Single", Genero.OTRO, duracionSegundos);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public String getArtista() { return artista; }
    public String getAlbum() { return album; }
    public Genero getGenero() { return genero; }
    public int getDuracionSegundos() { return duracionSegundos; }

    public String getDuracionFormateada() {
        return FormatoTiempo.formatear(duracionSegundos);
    }

    /** Dos canciones son la misma si tienen el mismo título y el mismo artista. */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cancion)) {
            return false;
        }
        Cancion otra = (Cancion) o;
        return titulo.equalsIgnoreCase(otra.titulo) && artista.equalsIgnoreCase(otra.artista);
    }

    @Override
    public int hashCode() {
        return Objects.hash(titulo.toLowerCase(), artista.toLowerCase());
    }

    @Override
    public String toString() {
        return titulo + " - " + artista + "  (" + getDuracionFormateada() + ")";
    }
}
