package wordle.Modelo;

import java.util.List;
import java.util.Random;

public class RepositorioPalabras {
    private final List<String> palabras;
    private final Random random = new Random();

    public RepositorioPalabras(List<String> palabras) {
        this.palabras = List.copyOf(palabras);
        if (this.palabras.isEmpty()) {
            throw new IllegalArgumentException("La lista de palabras no puede estar vacía.");
        }
    }

    public String seleccionarPalabraSecreta() {
        return palabras.get(random.nextInt(palabras.size())).toUpperCase();
    }
}

