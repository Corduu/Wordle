package wordle.app;

import wordle.Modelo.EstadoJuego;
import wordle.Modelo.EvaluadorAdivinanza;
import wordle.Modelo.ListasPalabras;
import wordle.Modelo.RepositorioPalabras;
import wordle.Vista.InterfazVisual;
import wordle.controlador.ControladorJuego;

public class Principal {
    public static void main(String[] args) {
        var vista = new InterfazVisual();
        var evaluador = new EvaluadorAdivinanza();

        Runnable iniciarPartida = () -> {
            var dificultad = vista.getDificultadSeleccionada();
            var palabras = ListasPalabras.palabrasPara(dificultad);
            var repositorio = new RepositorioPalabras(palabras);
            var juego = new EstadoJuego(repositorio, dificultad.getIntentosMaximos(), evaluador);
            var controlador = new ControladorJuego(juego, vista);
            vista.setControladorJuego(controlador);
            controlador.iniciarJuego();
        };

        vista.setAccionNuevaPartida(iniciarPartida);
        iniciarPartida.run();
        vista.mostrar();
    }
}

