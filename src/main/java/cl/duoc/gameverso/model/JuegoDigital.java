package cl.duoc.gameverso.model;

public class JuegoDigital extends VideoJuego {

    private static final String[] TIENDAS = {
            "Steam", "Epic Games", "PlayStation Store", "Xbox Store", "Nintendo eShop"
    };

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
        if (tamannoDescarga <= 0) {
            throw new IllegalArgumentException("El tamaño de descarga debe ser mayor a 0");
        }
        this.tamannoDescarga = tamannoDescarga;
    }

    public String getTiendaDigital() {
        return tiendaDigital;
    }

    public void setTiendaDigital(String tiendaDigital) {
        if (tiendaDigital == null || tiendaDigital.isBlank()) {
            throw new IllegalArgumentException("La tienda digital no puede estar vacía");
        }

        String limpio = tiendaDigital.trim();
        boolean valido = false;
        for (String opcion : TIENDAS) {
            if (opcion.equals(limpio)) {
                valido = true;
                break;
            }
        }

        if (!valido) {
            throw new IllegalArgumentException(
                    "La tienda debe ser Steam, Epic Games, PlayStation Store, Xbox Store o Nintendo eShop");
        }
        this.tiendaDigital = limpio;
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
