package domain;

//IAG (herramienta: Claude)

/** Géneros musicales de las canciones. */
public enum Genero {
    POP("Pop"),
    ROCK("Rock"),
    INDIE("Indie"),
    ELECTRONICA("Electrónica"),
    FOLK("Folk"),
    URBANO("Urbano"),
    OTRO("Otro");

    private final String nombre;

    Genero(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    /** Convierte un texto (por ejemplo, leído de un CSV) en un género. Si no existe, devuelve OTRO. */
    public static Genero desdeTexto(String texto) {
        try {
            return valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return OTRO;
        }
    }

    @Override
    public String toString() {
        return nombre;
    }
}
