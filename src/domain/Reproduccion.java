package domain;

//IAG (herramienta: Claude)

import java.time.LocalDateTime;

/** Una escucha de una canción en un momento concreto (para el historial y las estadísticas). */
public class Reproduccion {
    private final Cancion cancion;
    private final LocalDateTime fecha;

    public Reproduccion(Cancion cancion, LocalDateTime fecha) {
        this.cancion = cancion;
        this.fecha = fecha;
    }

    public Cancion getCancion() { return cancion; }
    public LocalDateTime getFecha() { return fecha; }

    @Override
    public String toString() {
        return fecha + " " + cancion;
    }
}
