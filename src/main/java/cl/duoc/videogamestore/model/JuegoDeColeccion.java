package cl.duoc.videogamestore.model;

public class JuegoDeColeccion extends VideoJuego implements Reservable{

    private static final int extras_maximos = 150;

    private String extra;
    private boolean reservado;


    public JuegoDeColeccion(String codigo, String nombre, int precio, Plataforma plataforma,
                            Cliente cliente, String extra, boolean reservado) {
        super(codigo, nombre, precio, plataforma, cliente);
        setExtra(extra);
        this.reservado = reservado;
    }


    public String getExtra() {
        return extra;
    }

    public void setExtra(String extra) {
        if (extra == null || extra.isBlank()) {
            throw new IllegalArgumentException("Los extras son obligatorios.");
        }

        String texto = extra.trim();
        if (texto.length() > extras_maximos) {
            throw new IllegalArgumentException(
                    "Los extras no pueden superar los " + extras_maximos + " caracteres.");
        }
        this.extra = texto;
    }

    @Override
    public boolean isReservado(){
        return reservado;
    }

    @Override
    public void setReservado(boolean reservado){
        this.reservado = reservado;
    }

    @Override
    public String getTipo() {
        return "Coleccionista";
    }

    @Override
    public int calcularPrecioFinal() {
        return getPrecio() * 120 / 100;
    }
}
