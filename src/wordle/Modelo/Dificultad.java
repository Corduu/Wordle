package wordle.Modelo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Niveles de dificultad: distinto número de intentos y/o listas de palabras.
 */
public enum Dificultad {
    /** 6 intentos, palabras comunes. */
    FACIL(6),
    /** 6 intentos, mezcla de palabras. */
    NORMAL(6),
    /** 4 intentos, palabras más difíciles / menos obvias. */
    DIFICIL(4);

    private static final Path ARCHIVO = Path.of(System.getProperty("user.home"), ".wordle_dificultad");

    private final int intentosMaximos;

    Dificultad(int intentosMaximos) {
        this.intentosMaximos = intentosMaximos;
    }

    public int getIntentosMaximos() {
        return intentosMaximos;
    }

    public static Dificultad porDefecto() {
        return NORMAL;
    }

    public static Dificultad cargarGuardada() {
        try {
            if (!Files.exists(ARCHIVO)) {
                return porDefecto();
            }
            String t = Files.readString(ARCHIVO).trim().toUpperCase();
            return parsear(t);
        } catch (IOException e) {
            return porDefecto();
        }
    }

    public static Dificultad parsear(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return porDefecto();
        }
        try {
            return Dificultad.valueOf(nombre.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return porDefecto();
        }
    }

    public void guardar() {
        try {
            Files.writeString(ARCHIVO, name(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }
}
