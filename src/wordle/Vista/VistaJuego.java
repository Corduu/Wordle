package wordle.Vista;

import wordle.Modelo.ResultadoTurno;

public interface VistaJuego {
    void mostrarEstadoInicial(int maxIntentos, Long mejorTiempoMilis);

    void mostrarResultadoTurno(ResultadoTurno turno, int intentosUsados, int maxIntentos);

    void mostrarErrorValidacion(String mensaje);

    void mostrarMensajeVictoria(int intentosUsados, long tiempoActualMilis, Long mejorTiempoMilis);

    void mostrarMensajeDerrota(String palabraSecreta);

    void actualizarTiempoActual(long tiempoMilis);

    void actualizarMejorTiempo(Long mejorTiempoMilis);

    void deshabilitarEntrada();
}

