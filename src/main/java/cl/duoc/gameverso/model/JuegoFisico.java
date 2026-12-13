package cl.duoc.gameverso.model;

public class JuegoFisico extends VideoJuego {

    public static final int costo_envio = 2990;

    private static final String[] IDIOMAS = {
            "Español", "Inglés", "Multilenguaje"
    };

    private String condicion;
    private String idioma;

    public JuegoFisico(String codigo, String nombre, int precio, Plataforma plataforma,
                       Cliente cliente, String condicion, String idioma) {
        super(codigo, nombre, precio, plataforma, cliente);
        setCondicion(condicion);
        setIdioma(idioma);
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        if (condicion == null || condicion.isBlank()) {
            throw new IllegalArgumentException("La condición no puede estar vacía");
        }
        this.condicion = condicion.trim();
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        if (idioma == null || idioma.isBlank()) {
            throw new IllegalArgumentException("El idioma no puede estar vacío");
        }

        String limpio = idioma.trim();
        boolean valido = false;
        for (String opcion : IDIOMAS) {
            if (opcion.equals(limpio)) {
                valido = true;
                break;
            }
        }

        if (!valido) {
            throw new IllegalArgumentException(
                    "El idioma debe ser Español, Inglés o Multilenguaje");
        }
        this.idioma = limpio;
    }

    @Override
    public String getTipo() {
        return "Fisico";
    }

    @Override
    public int calcularPrecioFinal() {
        return getPrecio() + costo_envio;
    }
}
