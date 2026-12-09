package player;

//IAG (herramienta: Claude)

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import domain.Cancion;

/**
 * Orden en el que se van a reproducir las canciones.
 * Gestiona el modo aleatorio y la repetición de la lista.
 */
public class ColaReproduccion {
    private List<Cancion> original = new ArrayList<>();
    private List<Cancion> orden = new ArrayList<>();
    private int indice = -1;
    private boolean aleatorio;
    private ModoRepeticion modo = ModoRepeticion.NINGUNO;
    private final Random random;

    public ColaReproduccion() {
        this(new Random());
    }

    /** Permite fijar la semilla del aleatorio (útil en los tests). */
    public ColaReproduccion(Random random) {
        this.random = random;
    }

    /** Carga las canciones del contexto (una lista, un artista...) y se coloca en la canción indicada. */
    public void cargar(List<Cancion> canciones, Cancion primera) {
        original = new ArrayList<>(canciones);
        if (primera != null && !original.contains(primera)) {
            original.add(0, primera);
        }
        reconstruirOrden(primera);
    }

    private void reconstruirOrden(Cancion actual) {
        orden = new ArrayList<>(original);
        if (aleatorio) {
            Collections.shuffle(orden, random);
            if (actual != null) {
                // La canción que suena pasa a ser la primera de la nueva cola
                orden.remove(actual);
                orden.add(0, actual);
            }
        }
        if (orden.isEmpty()) {
            indice = -1;
        } else if (actual == null) {
            indice = 0;
        } else {
            indice = orden.indexOf(actual);
        }
    }

    public Cancion getActual() {
        return (indice >= 0 && indice < orden.size()) ? orden.get(indice) : null;
    }

    /** Avanza a la siguiente canción. Devuelve null si se ha llegado al final sin repetir. */
    public Cancion siguiente() {
        if (orden.isEmpty()) {
            return null;
        }
        if (indice + 1 < orden.size()) {
            indice++;
        } else if (modo == ModoRepeticion.TODAS) {
            indice = 0;
        } else {
            return null;
        }
        return getActual();
    }

    /** Vuelve a la canción anterior (o a la última si se repite la lista). */
    public Cancion anterior() {
        if (orden.isEmpty()) {
            return null;
        }
        if (indice > 0) {
            indice--;
        } else if (modo == ModoRepeticion.TODAS) {
            indice = orden.size() - 1;
        }
        return getActual();
    }

    public void setAleatorio(boolean aleatorio) {
        if (this.aleatorio != aleatorio) {
            this.aleatorio = aleatorio;
            reconstruirOrden(getActual());
        }
    }

    public boolean isAleatorio() { return aleatorio; }

    public ModoRepeticion getModo() { return modo; }
    public void setModo(ModoRepeticion modo) { this.modo = modo; }

    public ModoRepeticion cambiarModo() {
        modo = modo.siguiente();
        return modo;
    }

    public List<Cancion> getOrden() {
        return Collections.unmodifiableList(orden);
    }

    public int getIndice() { return indice; }

    public boolean estaVacia() {
        return orden.isEmpty();
    }

    /** Canciones que quedan por sonar después de la actual. */
    public List<Cancion> getProximas() {
        if (indice < 0) {
            return new ArrayList<>();
        }
        return new ArrayList<>(orden.subList(indice + 1, orden.size()));
    }
}
