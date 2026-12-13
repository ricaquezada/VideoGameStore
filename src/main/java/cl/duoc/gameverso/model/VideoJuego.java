package cl.duoc.gameverso.model;

public abstract class VideoJuego {
    private int id;
    private String codigo;
    private String nombre;
    private int precio;
    private Plataforma plataforma;
    private Cliente cliente;

    public VideoJuego() {
    }

    protected VideoJuego(String codigo, String nombre, int precio,
                         Plataforma plataforma, Cliente cliente) {
        setCodigo(codigo);
        setNombre(nombre);
        setPrecio(precio);
        setPlataforma(plataforma);
        setCliente(cliente);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if(id < 0) {
            throw new IllegalArgumentException("Id no puede ser negativo");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if(codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Codigo no puede estar vacio");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Nombre no puede estar vacio");
        }
        this.nombre = nombre;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        if(precio <= 0 ) {
            throw new IllegalArgumentException("Precio debe ser mayor a 0");
        }
        this.precio = precio;
    }

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(Plataforma plataforma) {
        if(plataforma == null) {
            throw new IllegalArgumentException("La plataforma es obligatoria");
        }
        this.plataforma = plataforma;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if(cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract int calcularPrecioFinal();

    public int calculaPrecioFinal(int cantidad){
        return calcularPrecioFinal() * cantidad;
    }
}
