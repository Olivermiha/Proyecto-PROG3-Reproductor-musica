package player;

//IAG (herramienta: Claude)

import domain.Cancion;

/** Lo implementa quien quiera enterarse de lo que pasa en el reproductor (por ejemplo, la interfaz). */
public interface ReproductorListener {

    /** Empieza a sonar una canción (o null si ya no queda ninguna). */
    void cancionCambiada(Cancion cancion);

    /** Ha cambiado el segundo actual. */
    void progresoCambiado(int segundos, int duracion);

    /** Se ha pulsado play o pausa. */
    void estadoCambiado(boolean reproduciendo);
}
