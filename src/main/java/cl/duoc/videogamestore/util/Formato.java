package cl.duoc.videogamestore.util;

import java.util.Locale;

/**
 * Formatos de presentación reutilizables.
 */
public final class Formato {

    private static final Locale CHILE = Locale.forLanguageTag("es-CL");

    private Formato() {
    }

    /**
     * @param valor monto en pesos.
     * @return el monto con separador de miles, por ejemplo $59.990.
     */
    public static String pesos(int valor) {
        return String.format(CHILE, "$%,d", valor);
    }
}
