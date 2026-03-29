package wordle.Modelo;

import wordle.i18n.Mensajes;

import java.util.ArrayList;
import java.util.List;

public class EstadoJuego {
    private final EvaluadorAdivinanza evaluador;
    private final int maxIntentos;

    private final String palabraSecreta;

    private final List<ResultadoTurno> historial = new ArrayList<>();

    private boolean gano = false;
    private boolean perdi = false;

    public EstadoJuego(RepositorioPalabras repositorioPalabras, int maxIntentos, EvaluadorAdivinanza evaluador) {
        if (maxIntentos <= 0) {
            throw new IllegalArgumentException(Mensajes.get("err_max_intents"));
        }
        this.evaluador = evaluador;
        this.maxIntentos = maxIntentos;
        this.palabraSecreta = repositorioPalabras.seleccionarPalabraSecreta();
    }

    public int obtenerMaxIntentos() {
        return maxIntentos;
    }

    public int obtenerIntentosUsados() {
        return historial.size();
    }

    public boolean estaGano() {
        return gano;
    }

    public boolean estaPerdio() {
        return perdi;
    }

    public boolean estaFinalizado() {
        return gano || perdi;
    }

    public List<ResultadoTurno> obtenerHistorial() {
        return List.copyOf(historial);
    }

    // Devuelve el resultado del turno.
    public ResultadoTurno intentar(String adivinanza) {
        if (estaFinalizado()) {
            throw new IllegalStateException(Mensajes.get("err_finalized"));
        }

        String normalizada = normalizarYValidarAdivinanza(adivinanza);

        EstadoLetra[] estados = evaluador.evaluar(palabraSecreta, normalizada);
        boolean ganoTurno = normalizada.equals(palabraSecreta);

        int indiceIntento = historial.size();
        ResultadoAdivinanza resultadoAdivinanza = new ResultadoAdivinanza(normalizada, estados);

        if (ganoTurno) {
            gano = true;
        } else {
            if (indiceIntento + 1 >= maxIntentos) {
                perdi = true;
            }
        }

        ResultadoTurno resultadoTurno = new ResultadoTurno(
                indiceIntento,
                resultadoAdivinanza,
                ganoTurno,
                perdi
        );
        historial.add(resultadoTurno);
        return resultadoTurno;
    }

    private String normalizarYValidarAdivinanza(String adivinanza) {
        if (adivinanza == null) {
            throw new IllegalArgumentException(Mensajes.get("err_null"));
        }
        String g = adivinanza.trim().toUpperCase();

        if (g.length() != 5) {
            throw new IllegalArgumentException(Mensajes.get("err_length"));
        }

        for (int i = 0; i < g.length(); i++) {
            char c = g.charAt(i);
            if (c < 'A' || c > 'Z') {
                throw new IllegalArgumentException(Mensajes.get("err_chars"));
            }
        }

        return g;
    }

    // Solo para mostrar la palabra en caso de derrota (podés removerlo luego).
    public String obtenerPalabraSecretaParaDebug() {
        return palabraSecreta;
    }
}

