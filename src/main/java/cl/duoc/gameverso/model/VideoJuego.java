package cl.duoc.gameverso.model;

public abstract class VideoJuego implements Calculable {

    public static final String ESTADO_INICIAL = "Ingresado";

    private static final String MENSAJE_CODIGO =
            "El código debe tener 3 letras de A a Z y 3 números, por ejemplo ZEL001.";

    private int id;
    private final String codigo;
    private String nombre;
    private int precio;
    private String estado;
    private Plataforma plataforma;
    private Cliente cliente;

    protected VideoJuego(String codigo, String nombre, int precio,
                         Plataforma plataforma, Cliente cliente) {
        this.codigo = validarCodigo(codigo);
        this.estado = ESTADO_INICIAL;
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

    private static String validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }

        String texto = codigo.trim().toUpperCase();

        if (texto.length() != 6) {
            throw new IllegalArgumentException(MENSAJE_CODIGO);
        }

        for (int i = 0; i < 3; i++) {
            char letra = texto.charAt(i);
            if (letra < 'A' || letra > 'Z') {
                throw new IllegalArgumentException(MENSAJE_CODIGO);
            }
        }

        for (int i = 3; i < 6; i++) {
            char numero = texto.charAt(i);
            if (numero < '0' || numero > '9') {
                throw new IllegalArgumentException(MENSAJE_CODIGO);
            }
        }

        return texto;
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }

        String texto = estado.trim();
        switch (texto) {
            case "Ingresado":
            case "Disponible":
            case "Vendido":
                this.estado = texto;
                break;
            default:
                throw new IllegalArgumentException(
                        "El estado debe ser Ingresado, Disponible o Vendido.");
        }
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

    public int calculaPrecioFinal(int cantidad){
        return calcularPrecioFinal() * cantidad;
    }
}
