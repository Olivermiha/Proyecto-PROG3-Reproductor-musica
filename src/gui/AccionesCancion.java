package gui;

//IAG (herramienta: Claude)

import java.util.List;

import domain.Cancion;

/**
 * Lo que se puede hacer con una canción desde cualquier pantalla.
 * Lo implementa VentanaPrincipal, así los paneles no necesitan conocerse entre ellos.
 */
public interface AccionesCancion {

    /** Reproduce la canción y deja en la cola el resto del contexto (la tabla, la lista, el artista...). */
    void reproducir(List<Cancion> contexto, Cancion cancion);

    /** Abre la página del artista. */
    void verArtista(String nombreArtista);
}
