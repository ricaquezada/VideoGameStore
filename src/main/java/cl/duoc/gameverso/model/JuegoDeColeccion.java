package cl.duoc.gameverso.model;

public class JuegoDeColeccion extends VideoJuego implements Reservable{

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
        if(extra == null || extra.isBlank()){
            throw new IllegalArgumentException("Los extras no pueden estar vacios");
        }
        this.extra = extra.trim();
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
