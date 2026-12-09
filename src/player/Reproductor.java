package player;

//IAG (herramienta: Claude)

import java.util.ArrayList;
import java.util.List;

import javax.swing.Timer;

import domain.Cancion;

/**
 * Lógica del reproductor, separada de la interfaz: qué canción suena, en qué segundo va,
 * play/pausa, siguiente/anterior y qué pasa al terminar una canción.
 * Avisa de los cambios a los ReproductorListener registrados.
 */
public class Reproductor {
    private final ColaReproduccion cola;
    private final List<ReproductorListener> listeners = new ArrayList<>();
    private final Timer temporizador;   // Timer de Swing: simula el paso del tiempo (1 tic por segundo)

    private int segundos;
    private boolean reproduciendo;

    public Reproductor() {
        this(new ColaReproduccion(), true);
    }

    /** Sin temporizador el tiempo solo avanza llamando a avanzarUnSegundo() (para los tests). */
    Reproductor(ColaReproduccion cola, boolean usarTemporizador) {
        this.cola = cola;
        this.temporizador = usarTemporizador ? new Timer(1000, e -> avanzarUnSegundo()) : null;
    }

    public void addListener(ReproductorListener listener) {
        listeners.add(listener);
    }

    public ColaReproduccion getCola() { return cola; }
    public Cancion getCancionActual() { return cola.getActual(); }
    public int getSegundos() { return segundos; }
    public boolean isReproduciendo() { return reproduciendo; }

    /** Reproduce una canción dentro de un contexto (la lista, el artista...) para poder seguir con las demás. */
    public void reproducir(List<Cancion> contexto, Cancion cancion) {
        cola.cargar(contexto, cancion);
        empezar(cola.getActual());
    }

    private void empezar(Cancion cancion) {
        segundos = 0;
        for (ReproductorListener l : listeners) {
            l.cancionCambiada(cancion);
        }
        if (cancion == null) {
            setReproduciendo(false);
        } else {
            notificarProgreso();
            setReproduciendo(true);
        }
    }

    /** Alterna entre play y pausa. Devuelve false si no hay ninguna canción cargada. */
    public boolean alternarPlayPausa() {
        if (getCancionActual() == null) {
            return false;
        }
        setReproduciendo(!reproduciendo);
        return true;
    }

    public void pausar() {
        setReproduciendo(false);
    }

    public void siguiente() {
        Cancion siguiente = cola.siguiente();
        if (siguiente == null) {
            // Fin de la cola: se queda parada al principio de la última canción
            segundos = 0;
            notificarProgreso();
            setReproduciendo(false);
        } else {
            empezar(siguiente);
        }
    }

    /** Como en Spotify: si la canción lleva más de 3 segundos, vuelve a empezarla; si no, va a la anterior. */
    public void anterior() {
        if (getCancionActual() == null) {
            return;
        }
        if (segundos > 3) {
            segundos = 0;
            notificarProgreso();
        } else {
            empezar(cola.anterior());
        }
    }

    public void saltarA(int segundo) {
        Cancion actual = getCancionActual();
        if (actual == null) {
            return;
        }
        segundos = Math.max(0, Math.min(segundo, actual.getDuracionSegundos()));
        notificarProgreso();
    }

    public void setAleatorio(boolean aleatorio) {
        cola.setAleatorio(aleatorio);
    }

    public ModoRepeticion cambiarModoRepeticion() {
        return cola.cambiarModo();
    }

    /** Lo llama el temporizador cada segundo. */
    void avanzarUnSegundo() {
        Cancion actual = getCancionActual();
        if (actual == null || !reproduciendo) {
            return;
        }
        segundos++;
        notificarProgreso();
        if (segundos >= actual.getDuracionSegundos()) {
            if (cola.getModo() == ModoRepeticion.UNA) {
                empezar(actual);
            } else {
                siguiente();
            }
        }
    }

    /** Para el temporizador (al cerrar la ventana). */
    public void detener() {
        setReproduciendo(false);
    }

    private void setReproduciendo(boolean valor) {
        reproduciendo = valor;
        if (temporizador != null) {
            if (valor) {
                temporizador.start();
            } else {
                temporizador.stop();
            }
        }
        for (ReproductorListener l : listeners) {
            l.estadoCambiado(valor);
        }
    }

    private void notificarProgreso() {
        Cancion actual = getCancionActual();
        int duracion = actual == null ? 0 : actual.getDuracionSegundos();
        for (ReproductorListener l : listeners) {
            l.progresoCambiado(segundos, duracion);
        }
    }
}
