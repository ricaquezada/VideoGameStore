package cl.duoc.gameverso.model;

public class JuegoDigital extends VideoJuego {

    public static final double TAMANO_MINIMO = 0.1;
    public static final double TAMANO_MAXIMO = 500.0;

    private double tamannoDescarga;
    private String tiendaDigital;

    public JuegoDigital(String codigo, String nombre, int precio, Plataforma plataforma,
                        Cliente cliente, double tamannoDescarga, String tiendaDigital) {
        super(codigo, nombre, precio, plataforma, cliente);
        setTamannoDescarga(tamannoDescarga);
        setTiendaDigital(tiendaDigital);
    }

    public double getTamannoDescarga() {
        return tamannoDescarga;
    }

    public void setTamannoDescarga(double tamannoDescarga) {
        if (!(tamannoDescarga >= TAMANO_MINIMO && tamannoDescarga <= TAMANO_MAXIMO)) {
            throw new IllegalArgumentException(
                    "El tamaño de descarga debe estar entre 0.1 y 500 GB.");
        }
        this.tamannoDescarga = tamannoDescarga;
    }

    public String getTiendaDigital() {
        return tiendaDigital;
    }

    public void setTiendaDigital(String tiendaDigital) {
        if (tiendaDigital == null || tiendaDigital.isBlank()) {
            throw new IllegalArgumentException("La tienda digital es obligatoria.");
        }

        String texto = tiendaDigital.trim();
        switch (texto) {
            case "Steam":
            case "Epic Games":
            case "PlayStation Store":
            case "Xbox Store":
            case "Nintendo eShop":
                this.tiendaDigital = texto;
                break;
            default:
                throw new IllegalArgumentException(
                        "La tienda debe ser Steam, Epic Games, PlayStation Store, Xbox Store o Nintendo eShop.");
        }
    }

    @Override
    public String getTipo() {
        return "Digital";
    }

    @Override
    public int calcularPrecioFinal() {
        return getPrecio() * 90 / 100;
    }
}
