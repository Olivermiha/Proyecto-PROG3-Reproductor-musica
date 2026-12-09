package util;

//IAG (herramienta: Claude)

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import domain.Cancion;
import domain.Genero;
import domain.Reproduccion;

/** Cálculos sobre el historial de reproducciones de un usuario. */
public final class Estadisticas {

    private Estadisticas() {
    }

    /** Cuántas veces se ha escuchado cada canción. */
    public static Map<Cancion, Integer> contarPorCancion(List<Reproduccion> historial) {
        Map<Cancion, Integer> conteo = new HashMap<>();
        for (Reproduccion r : historial) {
            conteo.merge(r.getCancion(), 1, Integer::sum);
        }
        return conteo;
    }

    /** Cuántas canciones se han escuchado de cada artista. */
    public static Map<String, Integer> contarPorArtista(List<Reproduccion> historial) {
        Map<String, Integer> conteo = new HashMap<>();
        for (Reproduccion r : historial) {
            conteo.merge(r.getCancion().getArtista(), 1, Integer::sum);
        }
        return conteo;
    }

    /** Cuántas canciones se han escuchado de cada género. */
    public static Map<Genero, Integer> contarPorGenero(List<Reproduccion> historial) {
        Map<Genero, Integer> conteo = new HashMap<>();
        for (Reproduccion r : historial) {
            conteo.merge(r.getCancion().getGenero(), 1, Integer::sum);
        }
        return conteo;
    }

    /** Suma de las duraciones de todo lo escuchado. */
    public static int segundosEscuchados(List<Reproduccion> historial) {
        int total = 0;
        for (Reproduccion r : historial) {
            total += r.getCancion().getDuracionSegundos();
        }
        return total;
    }

    /**
     * Ordena un conteo de mayor a menor y devuelve los n primeros.
     * En caso de empate, se ordena alfabéticamente por el texto del elemento.
     */
    public static <T> List<Map.Entry<T, Integer>> ranking(Map<T, Integer> conteo, int n) {
        List<Map.Entry<T, Integer>> entradas = new ArrayList<>(conteo.entrySet());
        entradas.sort((a, b) -> {
            int porVeces = Integer.compare(b.getValue(), a.getValue());
            if (porVeces != 0) {
                return porVeces;
            }
            return a.getKey().toString().compareToIgnoreCase(b.getKey().toString());
        });
        return entradas.subList(0, Math.min(n, entradas.size()));
    }
}
