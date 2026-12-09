package util;

//IAG (herramienta: Claude)

/** Utilidades para mostrar duraciones en pantalla. */
public final class FormatoTiempo {

    private FormatoTiempo() {
    }

    /** 75 -> "1:15". A partir de una hora: 3725 -> "1:02:05". */
    public static String formatear(int segundos) {
        segundos = Math.max(0, segundos);
        int horas = segundos / 3600;
        int minutos = (segundos % 3600) / 60;
        int resto = segundos % 60;
        if (horas > 0) {
            return String.format("%d:%02d:%02d", horas, minutos, resto);
        }
        return String.format("%d:%02d", minutos, resto);
    }

    /** Formato para textos: 45 -> "45 s", 125 -> "2 min 5 s", 3900 -> "1 h 5 min". */
    public static String formatearLargo(int segundos) {
        segundos = Math.max(0, segundos);
        int horas = segundos / 3600;
        int minutos = (segundos % 3600) / 60;
        int resto = segundos % 60;
        if (horas > 0) {
            return horas + " h " + minutos + " min";
        }
        if (minutos > 0) {
            return resto > 0 ? minutos + " min " + resto + " s" : minutos + " min";
        }
        return resto + " s";
    }
}
