package wordle.Modelo;

public record ResultadoTurno(
        int indiceIntento,
        ResultadoAdivinanza resultadoAdivinanza,
        boolean gano,
        boolean perdi
) {
}

