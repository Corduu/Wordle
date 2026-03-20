package wordle.app;

import wordle.core.EvaluadorAdivinanza;
import wordle.core.EstadoJuego;
import wordle.core.RepositorioPalabras;
//import wordle.ui.InterfazConsola;
import wordle.ui.InterfazVisual;

import java.util.Arrays;

public class Principal {
    public static void main(String[] args) {
        // Lista inventada por vos (ajustala si querés).
        // Requisito para este mini-proyecto: 5 letras, sin acentos, solo A-Z.
        var palabras = Arrays.asList(
                "CASAS",
                "HIELO",
                "MUNDO",
                "CAMPO",
                "TARDE",
                "NIEVE",
                "LUCES",
                "ROCAS",
                "VOLAR",
                "RUIDO"
        );

        var repositorio = new RepositorioPalabras(palabras);
        var evaluador = new EvaluadorAdivinanza();
        var juego = new EstadoJuego(repositorio, 6, evaluador);

        //var consola = new InterfazConsola(juego);
        //consola.jugar();
        InterfazVisual.iniciar(juego);
    }
}

