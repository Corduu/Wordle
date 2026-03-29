package wordle.i18n;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Textos de la interfaz en español, inglés y portugués.
 * El idioma se persiste en ~/.wordle_idioma (código: es, en, pt).
 */
public final class Mensajes {

    private static final Path ARCHIVO_IDIOMA = Path.of(System.getProperty("user.home"), ".wordle_idioma");

    private static String codigoIdioma = cargarIdiomaGuardado();

    private static final Map<String, Map<String, String>> TABLAS = new HashMap<>();

    static {
        TABLAS.put("es", crearEs());
        TABLAS.put("en", crearEn());
        TABLAS.put("pt", crearPt());
    }

    private Mensajes() {
    }

    private static String cargarIdiomaGuardado() {
        try {
            if (Files.exists(ARCHIVO_IDIOMA)) {
                String c = Files.readString(ARCHIVO_IDIOMA).trim().toLowerCase();
                if ("es".equals(c) || "en".equals(c) || "pt".equals(c)) {
                    return c;
                }
            }
        } catch (IOException ignored) {
        }
        return "es";
    }

    public static String getCodigoIdioma() {
        return codigoIdioma;
    }

    public static void setCodigoIdioma(String codigo) {
        if (codigo == null) return;
        String c = codigo.trim().toLowerCase();
        if (!TABLAS.containsKey(c)) {
            c = "es";
        }
        codigoIdioma = c;
        try {
            Files.writeString(ARCHIVO_IDIOMA, codigoIdioma, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public static Locale getLocale() {
        return switch (codigoIdioma) {
            case "en" -> Locale.ENGLISH;
            case "pt" -> Locale.of("pt", "BR");
            default -> Locale.of("es", "ES");
        };
    }

    public static String get(String clave) {
        Map<String, String> tabla = TABLAS.getOrDefault(codigoIdioma, TABLAS.get("es"));
        return tabla.getOrDefault(clave, TABLAS.get("es").getOrDefault(clave, clave));
    }

    private static Map<String, String> crearEs() {
        Map<String, String> m = new HashMap<>();
        m.put("window.title", "Wordle");
        m.put("subtitle", "Adiviná la palabra de 5 letras");
        m.put("attempt", "Intento %d/%d");
        m.put("send", "Enviar");
        m.put("new_game", "Nueva partida");
        m.put("close_game", "Cerrar juego");
        m.put("time_label", "Tiempo: %s");
        m.put("best_label", "Mejor Tiempo: %s");
        m.put("best_none", "--:--.---");
        m.put("legend_correct", "Correcta");
        m.put("legend_present", "Presente");
        m.put("legend_absent", "Ausente");
        m.put("status_won", "Ganaste");
        m.put("status_lost", "Perdiste");
        m.put("win_dialog", "Ganaste en %d intentos.\nTiempo: %s\nMejor tiempo: %s");
        m.put("lose_dialog", "Perdiste. La palabra secreta era: %s");
        m.put("confirm_new_title", "Confirmar nueva partida");
        m.put("confirm_new_message", "¿Seguro que querés empezar una nueva partida?\nSe perderá el progreso actual.");
        m.put("invalid_title", "Entrada inválida");
        m.put("language", "Idioma");
        m.put("difficulty", "Dificultad");
        m.put("diff_easy", "Fácil");
        m.put("diff_normal", "Normal");
        m.put("diff_hard", "Difícil");
        m.put("confirm_diff_title", "Cambiar dificultad");
        m.put("confirm_diff_message", "Cambiar la dificultad reinicia la partida.\n¿Continuar?");
        m.put("lang_es", "Español");
        m.put("lang_en", "English");
        m.put("lang_pt", "Português");
        m.put("err_null", "La adivinanza no puede ser nula.");
        m.put("err_length", "La adivinanza debe tener exactamente 5 letras.");
        m.put("err_chars", "La adivinanza debe contener solo letras A-Z (sin acentos).");
        m.put("err_finalized", "La partida ya está finalizada.");
        m.put("err_max_intents", "maxIntentos debe ser mayor que 0.");
        m.put("err_eval_length", "La palabra secreta y la adivinanza deben tener 5 letras.");
        return m;
    }

    private static Map<String, String> crearEn() {
        Map<String, String> m = new HashMap<>();
        m.put("window.title", "Wordle");
        m.put("subtitle", "Guess the 5-letter word");
        m.put("attempt", "Attempt %d/%d");
        m.put("send", "Send");
        m.put("new_game", "New game");
        m.put("close_game", "Quit");
        m.put("time_label", "Time: %s");
        m.put("best_label", "Best Time: %s");
        m.put("best_none", "--:--.---");
        m.put("legend_correct", "Correct");
        m.put("legend_present", "Present");
        m.put("legend_absent", "Absent");
        m.put("status_won", "You won");
        m.put("status_lost", "You lost");
        m.put("win_dialog", "You won in %d attempts.\nTime: %s\nBest time: %s");
        m.put("lose_dialog", "You lost. The secret word was: %s");
        m.put("confirm_new_title", "Confirm new game");
        m.put("confirm_new_message", "Are you sure you want to start a new game?\nCurrent progress will be lost.");
        m.put("invalid_title", "Invalid input");
        m.put("language", "Language");
        m.put("difficulty", "Difficulty");
        m.put("diff_easy", "Easy");
        m.put("diff_normal", "Normal");
        m.put("diff_hard", "Hard");
        m.put("confirm_diff_title", "Change difficulty");
        m.put("confirm_diff_message", "Changing difficulty will restart the game.\nContinue?");
        m.put("lang_es", "Español");
        m.put("lang_en", "English");
        m.put("lang_pt", "Português");
        m.put("err_null", "Guess cannot be null.");
        m.put("err_length", "Guess must be exactly 5 letters.");
        m.put("err_chars", "Guess must contain only A-Z letters (no accents).");
        m.put("err_finalized", "The game is already over.");
        m.put("err_max_intents", "maxAttempts must be greater than 0.");
        m.put("err_eval_length", "Secret word and guess must have 5 letters.");
        return m;
    }

    private static Map<String, String> crearPt() {
        Map<String, String> m = new HashMap<>();
        m.put("window.title", "Wordle");
        m.put("subtitle", "Adivinhe a palavra de 5 letras");
        m.put("attempt", "Tentativa %d/%d");
        m.put("send", "Enviar");
        m.put("new_game", "Nova partida");
        m.put("close_game", "Fechar jogo");
        m.put("time_label", "Tempo: %s");
        m.put("best_label", "Melhor Tempo: %s");
        m.put("best_none", "--:--.---");
        m.put("legend_correct", "Correta");
        m.put("legend_present", "Presente");
        m.put("legend_absent", "Ausente");
        m.put("status_won", "Venceu");
        m.put("status_lost", "Perdeu");
        m.put("win_dialog", "Você venceu em %d tentativas.\nTempo: %s\nMelhor tempo: %s");
        m.put("lose_dialog", "Você perdeu. A palavra secreta era: %s");
        m.put("confirm_new_title", "Confirmar nova partida");
        m.put("confirm_new_message", "Tem certeza de que deseja começar uma nova partida?\nO progresso atual será perdido.");
        m.put("invalid_title", "Entrada inválida");
        m.put("language", "Idioma");
        m.put("difficulty", "Dificuldade");
        /* PT-BR: distinto del ES (Normal → Médio) para que se note el idioma activo */
        m.put("diff_easy", "Fácil");
        m.put("diff_normal", "Médio");
        m.put("diff_hard", "Difícil");
        m.put("confirm_diff_title", "Alterar dificuldade");
        m.put("confirm_diff_message", "Alterar a dificuldade reinicia a partida.\nContinuar?");
        m.put("lang_es", "Español");
        m.put("lang_en", "English");
        m.put("lang_pt", "Português");
        m.put("err_null", "O palpite não pode ser nulo.");
        m.put("err_length", "O palpite deve ter exatamente 5 letras.");
        m.put("err_chars", "O palpite deve conter apenas letras A-Z (sem acentos).");
        m.put("err_finalized", "A partida já terminou.");
        m.put("err_max_intents", "maxIntentos deve ser maior que 0.");
        m.put("err_eval_length", "A palavra secreta e o palpite devem ter 5 letras.");
        return m;
    }
}
