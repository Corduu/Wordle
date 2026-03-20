package wordle.core;

public record ResultadoTurno(
        int indiceIntento,
        ResultadoAdivinanza resultadoAdivinanza,
        boolean gano,
        boolean perdi
) {
}

