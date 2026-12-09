package util;

//IAG (herramienta: Claude)

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Resumen (hash) SHA-256 de las contraseñas.
 * En la base de datos no se guarda la contraseña, sino su hash: al iniciar sesión
 * se calcula el hash de lo que escribe el usuario y se compara con el guardado.
 */
public final class Hash {

    private Hash() {
    }

    /** Devuelve el SHA-256 del texto en hexadecimal (64 caracteres). */
    public static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] resumen = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : resumen) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // Todas las JVM traen SHA-256, así que esto no debería pasar nunca
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
