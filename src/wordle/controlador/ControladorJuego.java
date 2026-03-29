package wordle.controlador;

import wordle.Modelo.EstadoJuego;
import wordle.Modelo.ResultadoTurno;
import wordle.Vista.VistaJuego;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ControladorJuego {
    private static final Path ARCHIVO_MEJOR_TIEMPO = Path.of(System.getProperty("user.home"), ".wordle_mejor_tiempo.txt");
    private static Long mejorTiempoMilis = cargarMejorTiempo();

    private final EstadoJuego estadoJuego;
    private final VistaJuego vista;
    private final long inicioPartidaNanos;
    /** Al terminar la partida deja de avanzar el reloj (evita que cambie al refrescar idioma, etc.). */
    private Long tiempoCongeladoMilis;

    public ControladorJuego(EstadoJuego estadoJuego, VistaJuego vista) {
        this.estadoJuego = estadoJuego;
        this.vista = vista;
        this.inicioPartidaNanos = System.nanoTime();
    }

    public void iniciarJuego() {
        vista.mostrarEstadoInicial(estadoJuego.obtenerMaxIntentos(), mejorTiempoMilis);
    }

    public void procesarIntento(String entradaUsuario) {
        if (estadoJuego.estaFinalizado()) {
            vista.deshabilitarEntrada();
            return;
        }

        try {
            ResultadoTurno turno = estadoJuego.intentar(entradaUsuario);
            vista.mostrarResultadoTurno(turno, estadoJuego.obtenerIntentosUsados(), estadoJuego.obtenerMaxIntentos());
            long tiempoActualMilis = obtenerTiempoActualMilis();

            if (turno.gano()) {
                actualizarMejorTiempoSiCorresponde(tiempoActualMilis);
                vista.actualizarMejorTiempo(mejorTiempoMilis);
                congelarTiempoPartida(tiempoActualMilis);
                // Detener cronómetro antes del diálogo modal (si no, el Timer sigue y el tiempo en pantalla crece).
                vista.deshabilitarEntrada();
                vista.mostrarMensajeVictoria(estadoJuego.obtenerIntentosUsados(), tiempoActualMilis, mejorTiempoMilis);
            } else if (turno.perdi()) {
                congelarTiempoPartida(tiempoActualMilis);
                vista.deshabilitarEntrada();
                vista.mostrarMensajeDerrota(estadoJuego.obtenerPalabraSecretaParaDebug());
            }
        } catch (IllegalArgumentException ex) {
            vista.mostrarErrorValidacion(ex.getMessage());
        }
    }

    private void congelarTiempoPartida(long milis) {
        this.tiempoCongeladoMilis = milis;
    }

    /** Tiempo de la partida: en curso es en vivo; al terminar queda fijo. */
    public long obtenerTiempoActualMilis() {
        if (tiempoCongeladoMilis != null) {
            return tiempoCongeladoMilis;
        }
        return (System.nanoTime() - inicioPartidaNanos) / 1_000_000;
    }

    public boolean partidaTerminada() {
        return estadoJuego.estaFinalizado();
    }

    public boolean ganoLaPartida() {
        return estadoJuego.estaGano();
    }

    private void actualizarMejorTiempoSiCorresponde(long tiempoActualMilis) {
        if (mejorTiempoMilis == null || tiempoActualMilis < mejorTiempoMilis) {
            mejorTiempoMilis = tiempoActualMilis;
            guardarMejorTiempo(mejorTiempoMilis);
        }
    }

    private static Long cargarMejorTiempo() {
        try {
            if (!Files.exists(ARCHIVO_MEJOR_TIEMPO)) {
                return null;
            }
            String contenido = Files.readString(ARCHIVO_MEJOR_TIEMPO).trim();
            if (contenido.isEmpty()) return null;
            return Long.parseLong(contenido);
        } catch (IOException | NumberFormatException ex) {
            return null;
        }
    }

    private static void guardarMejorTiempo(long mejorTiempo) {
        try {
            Files.writeString(ARCHIVO_MEJOR_TIEMPO, Long.toString(mejorTiempo));
        } catch (IOException ignored) {
            // Si no se puede guardar, el juego sigue funcionando.
        }
    }
}

