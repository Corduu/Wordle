package wordle.ui;

import wordle.core.EstadoJuego;
import wordle.core.EstadoLetra;
import wordle.core.ResultadoTurno;

import java.util.Scanner;

public class InterfazConsola {
    private static final String RESET = "\u001B[0m";
    private static final String VERDE = "\u001B[32m";
    private static final String AMARILLO = "\u001B[33m";
    private static final String GRIS = "\u001B[90m";

    private final EstadoJuego estadoJuego;
    private final Scanner scanner = new Scanner(System.in);

    public InterfazConsola(EstadoJuego estadoJuego) {
        this.estadoJuego = estadoJuego;
    }

    public void jugar() {
        System.out.println("WORDLE (consola) - Adiviná una palabra de 5 letras.");
        System.out.println("Tenés " + estadoJuego.obtenerMaxIntentos() + " intentos.\n");

        while (!estadoJuego.estaGano() && !estadoJuego.estaPerdio()) {
            int intentoActual = estadoJuego.obtenerIntentosUsados() + 1;
            System.out.print("Intento " + intentoActual + "/" + estadoJuego.obtenerMaxIntentos() + ": ");

            String entrada = scanner.nextLine();
            try {
                ResultadoTurno turno = estadoJuego.intentar(entrada);
                imprimirTurno(turno);

                if (turno.gano()) {
                    System.out.println("\nGanaste. Felicitaciones.");
                } else if (turno.perdi()) {
                    System.out.println("\nPerdiste. La palabra secreta era: " + estadoJuego.obtenerPalabraSecretaParaDebug());
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("Entrada inválida: " + ex.getMessage());
                System.out.println("No se cuenta como intento. Probá de nuevo.\n");
            }
        }
    }

    private void imprimirTurno(ResultadoTurno turno) {
        String adivinanza = turno.resultadoAdivinanza().adivinanza();
        EstadoLetra[] estados = turno.resultadoAdivinanza().estados();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            char letra = adivinanza.charAt(i);
            sb.append(colorPara(estados[i])).append('[').append(letra).append(']').append(RESET);
            if (i < 4) sb.append(' ');
        }
        System.out.println("Resultado: " + sb);
    }

    private String colorPara(EstadoLetra estado) {
        return switch (estado) {
            case VERDE -> VERDE;
            case AMARILLO -> AMARILLO;
            case GRIS -> GRIS;
        };
    }
}

