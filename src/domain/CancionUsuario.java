package domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Une un Usuario con una Cancion: cuántas veces la ha escuchado y cuándo fue la última vez.
 * Sirve para saber las canciones favoritas de cada usuario.
 */
public class CancionUsuario {
    private final Usuario usuario;
    private final Cancion cancion;
    private int vecesEscuchada;
    private LocalDateTime ultimaEscucha;

    public CancionUsuario(Usuario usuario, Cancion cancion) {
        this.usuario = usuario;
        this.cancion = cancion;
    }

    public Usuario getUsuario() { return usuario; }
    public Cancion getCancion() { return cancion; }
    public int getVecesEscuchada() { return vecesEscuchada; }
    public LocalDateTime getUltimaEscucha() { return ultimaEscucha; }

    // Suma una escucha, quedándose con la fecha más reciente. 
    private void sumar(LocalDateTime fecha) {
        vecesEscuchada++;
        if (ultimaEscucha == null || fecha.isAfter(ultimaEscucha)) {
            ultimaEscucha = fecha;
        }
    }

    // Cálculo a partir del historial
    // Todas las canciones que ha escuchado el usuario, de más a menos escuchada. 
    public static List<CancionUsuario> deUsuario(Usuario usuario) {
        Map<Cancion, CancionUsuario> porCancion = new LinkedHashMap<>();
        for (Reproduccion r : usuario.getHistorial()) {
            porCancion.computeIfAbsent(r.getCancion(), c -> new CancionUsuario(usuario, c)).sumar(r.getFecha());
        }

        List<CancionUsuario> lista = new ArrayList<>(porCancion.values());
        lista.sort((a, b) -> {
            int porVeces = Integer.compare(b.vecesEscuchada, a.vecesEscuchada);
            if (porVeces != 0) {
                return porVeces;
            }
            // Si empatan, primero la escuchada más recientemente
            return b.ultimaEscucha.compareTo(a.ultimaEscucha);
        });
        return lista;
    }

    // Las canciones favoritas del usuario.
    public static List<CancionUsuario> favoritas(Usuario usuario, int n) {
        List<CancionUsuario> todas = deUsuario(usuario);
        return new ArrayList<>(todas.subList(0, Math.min(n, todas.size())));
    }

    // Las favoritas de cada usuario de la lista, en el mismo orden de la lista. 
    public static Map<Usuario, List<CancionUsuario>> favoritasDeCada(List<Usuario> usuarios, int n) {
        Map<Usuario, List<CancionUsuario>> resultado = new LinkedHashMap<>();
        for (Usuario u : usuarios) {
            resultado.put(u, favoritas(u, n));
        }
        return resultado;
    }

    @Override
    public String toString() {
        return usuario.getNombre() + " -> " + cancion.getTitulo() + " (" + vecesEscuchada + " veces)";
    }
}
