package cl.duoc.gameverso.model;

public class JuegoDigital extends VideoJuego {

    private double tamannoDescarga;

    public JuegoDigital(String codigo, String nombre, int precio, Plataforma plataforma,
                        Cliente cliente, double tamannoDescarga) {
        super (codigo, nombre, precio, plataforma, cliente);
        setTamannoDescarga(tamannoDescarga);
    }

    public double getTamannoDescarga() {
        return tamannoDescarga;
    }

    public void setTamannoDescarga(double tamannoDescarga) {
        if(tamannoDescarga <= 0 ) {
            throw new IllegalArgumentException("El tamaño de descarga debe ser mayor a 0");
        }
        this.tamannoDescarga = tamannoDescarga;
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
