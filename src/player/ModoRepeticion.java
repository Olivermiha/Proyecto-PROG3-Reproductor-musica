package player;

//IAG (herramienta: Claude)

public enum ModoRepeticion {
    NINGUNO("Sin repetición"),
    TODAS("Repetir lista"),
    UNA("Repetir canción");

    private final String descripcion;

    ModoRepeticion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** Siguiente modo al pulsar el botón: NINGUNO -> TODAS -> UNA -> NINGUNO. */
    public ModoRepeticion siguiente() {
        ModoRepeticion[] modos = values();
        return modos[(ordinal() + 1) % modos.length];
    }
}
