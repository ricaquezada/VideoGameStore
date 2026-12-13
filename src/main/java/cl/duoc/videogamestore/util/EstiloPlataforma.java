package cl.duoc.videogamestore.util;

import cl.duoc.videogamestore.model.Plataforma;
import javafx.scene.paint.Color;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Relaciona cada plataforma con su color y sus variantes para la interfaz.
 */
public final class EstiloPlataforma {

    private static final Color PC = Color.web("#F6E3A7");
    private static final Color PS5 = Color.web("#A8CFEA");
    private static final Color XBOX = Color.web("#9FDBA0");
    private static final Color SWITCH = Color.web("#F6A7A2");

    private EstiloPlataforma() {
    }

    public static Color colorDe(Plataforma plataforma) {
        if (plataforma == null || plataforma.getNombre() == null) {
            return null;
        }

        String nombre = normalizar(plataforma.getNombre());

        if (nombre.contains("xbox")) {
            return XBOX;
        }
        if (nombre.contains("switch")) {
            return SWITCH;
        }
        if (nombre.contains("ps5") || nombre.contains("playstation")) {
            return PS5;
        }
        if (nombre.equals("pc") || nombre.contains("comput")) {
            return PC;
        }
        return null;
    }

    /**
     * @return la clase CSS que pinta la fila de la tabla según la plataforma.
     */
    public static String claseDe(Plataforma plataforma) {
        Color color = colorDe(plataforma);
        if (color == null) {
            return null;
        }
        if (color.equals(XBOX)) {
            return "fila-xbox";
        }
        if (color.equals(SWITCH)) {
            return "fila-switch";
        }
        if (color.equals(PS5)) {
            return "fila-ps5";
        }
        return "fila-pc";
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("\\s+", " ");
    }
}
