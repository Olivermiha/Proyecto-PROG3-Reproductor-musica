package util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import domain.Biblioteca;
import domain.Cancion;
import domain.Genero;
import domain.Reproduccion;

// Recomienda canciones según lo que el usuario ha escuchado: puntúa más los artistas y géneros que más escucha, y deja al final las canciones que acaba de escuchar.

public final class Recomendador {

    /** Cuántas de las últimas reproducciones se consideran "recientes". */
    private static final int RECIENTES = 5;

    private Recomendador() {
    }

    public static List<Cancion> recomendar(Biblioteca biblioteca, List<Reproduccion> historial, int n) {
        List<Cancion> candidatas = new ArrayList<>(biblioteca.getCanciones());
        if (historial.isEmpty()) {
            return candidatas.subList(0, Math.min(n, candidatas.size()));
        }

        Map<String, Integer> porArtista = Estadisticas.contarPorArtista(historial);
        Map<Genero, Integer> porGenero = Estadisticas.contarPorGenero(historial);
        Map<Cancion, Integer> porCancion = Estadisticas.contarPorCancion(historial);

        Set<Cancion> recientes = new HashSet<>();
        for (int i = Math.max(0, historial.size() - RECIENTES); i < historial.size(); i++) {
            recientes.add(historial.get(i).getCancion());
        }

        candidatas.sort((a, b) -> {
            int porPuntos = Integer.compare(
                    puntuar(b, porArtista, porGenero, porCancion, recientes),
                    puntuar(a, porArtista, porGenero, porCancion, recientes));
            return porPuntos != 0 ? porPuntos : a.getTitulo().compareToIgnoreCase(b.getTitulo());
        });
        return candidatas.subList(0, Math.min(n, candidatas.size()));
    }

    static int puntuar(Cancion c, Map<String, Integer> porArtista, Map<Genero, Integer> porGenero,
            Map<Cancion, Integer> porCancion, Set<Cancion> recientes) {
        int puntos = 3 * porArtista.getOrDefault(c.getArtista(), 0)
                + 2 * porGenero.getOrDefault(c.getGenero(), 0);
        if (!porCancion.containsKey(c)) {
            puntos += 2;            // bonus por descubrir algo nuevo
        }
        if (recientes.contains(c)) {
            puntos -= 100;          // lo que acaba de sonar, al final
        }
        return puntos;
    }
}
