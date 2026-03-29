package wordle.Modelo;

import java.util.Arrays;
import java.util.List;

/**
 * Listas de palabras de 5 letras (A-Z) por dificultad.
 */
public final class ListasPalabras {

    private ListasPalabras() {
    }

    /** Palabras más comunes / familiares. */
    public static final List<String> FACIL = Arrays.asList(
            "CASAS", "HIELO", "MUNDO", "CAMPO", "TARDE", "NIEVE", "LUCES", "ROCAS",
            "VOLAR", "RUIDO", "PLAYA", "SUELO", "PLAZA", "ARBOL", "NUBES", "PARED",
            "SILLA", "MESAS", "PUERTA", "VENTA", "CARTA", "PUNTO", "CLARO", "FUEGO"
    );

    /** Mezcla amplia (incluye nombres propios cortos y variantes). */
    public static final List<String> NORMAL = Arrays.asList(
            "CASAS", "HIELO", "MUNDO", "CAMPO", "TARDE", "NIEVE", "LUCES", "ROCAS",
            "VOLAR", "RUIDO", "RIVER", "CORDU", "MESSI", "PLAYA", "FIBRA", "CRUDO",
            "VIRUS", "PIANO", "DULCE", "BRAVO", "CIFRA", "HUMOR", "JOVEN", "LISTA",
            "METRO", "NORTE", "OBRAS", "PACTO", "RAMPA", "SABOR", "TAPAS", "UNICO"
    );

    /** Menos patrones comunes, más letras raras o formas menos obvias. */
    public static final List<String> DIFICIL = Arrays.asList(
            "ZONAL", "YERBA", "VIVAZ", "USUAL", "TIZNE", "SAQUE", "RASGO", "QUESO",
            "PIXEL", "OJEAR", "NIEVE", "MIOPE", "LAPIS", "JEFES", "HINDU", "GOTEO",
            "FOSIL", "EXODO", "DARDO", "CIFRA", "BRUJO", "AXIAL", "YATES", "ZARPA"
    );

    public static List<String> palabrasPara(Dificultad d) {
        return switch (d) {
            case FACIL -> FACIL;
            case NORMAL -> NORMAL;
            case DIFICIL -> DIFICIL;
        };
    }
}
