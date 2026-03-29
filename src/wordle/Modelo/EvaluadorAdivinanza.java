package wordle.Modelo;

import wordle.i18n.Mensajes;

public class EvaluadorAdivinanza {

    // Evalúa como Wordle real, respetando letras repetidas.
    // Pasada 1: verdes (posición correcta).
    // Pasada 2: amarillos/grises usando "cuántas letras quedan" en el secreto.
    public EstadoLetra[] evaluar(String palabraSecreta, String adivinanza) {
        palabraSecreta = palabraSecreta.toUpperCase();
        adivinanza = adivinanza.toUpperCase();

        if (palabraSecreta.length() != 5 || adivinanza.length() != 5) {
            throw new IllegalArgumentException(Mensajes.get("err_eval_length"));
        }

        EstadoLetra[] resultado = new EstadoLetra[5];
        int[] restantes = new int[26]; // letras del secreto que NO quedaron como verdes

        // Pasada 1: verdes + contar lo restante del secreto (solo no-verdes)
        for (int i = 0; i < 5; i++) {
            char s = palabraSecreta.charAt(i);
            char g = adivinanza.charAt(i);

            if (g == s) {
                resultado[i] = EstadoLetra.VERDE;
            } else {
                // esa letra del secreto queda disponible para amarillos
                restantes[s - 'A']++;
            }
        }

        // Pasada 2: amarillos o grises para posiciones no verdes
        for (int i = 0; i < 5; i++) {
            if (resultado[i] == EstadoLetra.VERDE) continue;

            char g = adivinanza.charAt(i);
            int idx = g - 'A';

            if (restantes[idx] > 0) {
                resultado[i] = EstadoLetra.AMARILLO;
                restantes[idx]--;
            } else {
                resultado[i] = EstadoLetra.GRIS;
            }
        }

        return resultado;
    }
}

