package cl.duoc.videogamestore.model;

public class JuegoFisico extends VideoJuego {

    public static final int costo_envio = 2990;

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
            throw new IllegalArgumentException(
                    "La condición es obligatoria: debe ser Nuevo o Usado.");
        }

        String texto = condicion.trim();
        switch (texto) {
            case "Nuevo":
            case "Usado":
                this.condicion = texto;
                break;
            default:
                throw new IllegalArgumentException("La condición debe ser Nuevo o Usado.");
        }
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        if (idioma == null || idioma.isBlank()) {
            throw new IllegalArgumentException(
                    "El idioma es obligatorio: debe ser Español, Inglés o Multilenguaje.");
        }

        String texto = idioma.trim();
        switch (texto) {
            case "Español":
            case "Inglés":
            case "Multilenguaje":
                this.idioma = texto;
                break;
            default:
                throw new IllegalArgumentException(
                        "El idioma debe ser Español, Inglés o Multilenguaje.");
        }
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
