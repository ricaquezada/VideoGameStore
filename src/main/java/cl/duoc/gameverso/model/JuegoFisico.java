package cl.duoc.gameverso.model;

public class JuegoFisico extends VideoJuego{

    public static final int costo_envio = 2990;

    private String condicion;

    public JuegoFisico(String codigo, String nombre, int precio, Plataforma plataforma,
                       Cliente cliente, String condicion) {
        super (codigo, nombre, precio, plataforma, cliente);
        setCondicion(condicion);
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        if (condicion == null || condicion.isBlank()) {
            throw  new IllegalArgumentException("La condicion no puede estar vacia");
        }
        this.condicion = condicion.trim();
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
