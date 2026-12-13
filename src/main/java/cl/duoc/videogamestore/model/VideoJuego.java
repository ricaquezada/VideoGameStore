package cl.duoc.videogamestore.model;

public abstract class VideoJuego implements Calculable {

    public static final String estado_inicial = "Ingresado";
    public static final int precio_minimo = 1000;
    public static final int precio_maximo = 10000000;

    private static final int nombre_maximo = 100;

    private int id;
    private final String codigo;
    private String nombre;
    private int precio;
    private String estado;
    private Plataforma plataforma;
    private Cliente cliente;

    protected VideoJuego(String codigo, String nombre, int precio, Plataforma plataforma, Cliente cliente) {
        this.codigo = validarCodigo(codigo);
        this.estado = estado_inicial;
        setNombre(nombre);
        setPrecio(precio);
        setPlataforma(plataforma);
        setCliente(cliente);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El id no puede ser negativo.");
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
            throw new IllegalArgumentException("El código debe tener 3 letras de A a Z y 3 números, por ejemplo ZEL001");
        }

        for (int i = 0; i < 3; i++) {
            char letra = texto.charAt(i);
            if (letra < 'A' || letra > 'Z') {
                throw new IllegalArgumentException("El código debe tener 3 letras de A a Z y 3 números, por ejemplo ZEL001");
            }
        }

        for (int i = 3; i < 6; i++) {
            char numero = texto.charAt(i);
            if (numero < '0' || numero > '9') {
                throw new IllegalArgumentException("El código debe tener 3 letras de A a Z y 3 números, por ejemplo ZEL001");
            }
        }

        return texto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        String texto = nombre.trim();
        if (texto.length() > nombre_maximo) {
            throw new IllegalArgumentException("El nombre no puede superar los " + nombre_maximo + " caracteres.");
        }
        this.nombre = texto;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        if (precio < precio_minimo || precio > precio_maximo) {
            throw new IllegalArgumentException("El precio debe estar entre $1.000 y $10.000.000.");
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
                throw new IllegalArgumentException("El estado debe ser Ingresado, Disponible o Vendido.");
        }
    }

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(Plataforma plataforma) {
        if (plataforma == null) {
            throw new IllegalArgumentException("La plataforma no puede ir nula");
        }
        this.plataforma = plataforma;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public int calcularPrecioFinal(int cantidad) {
        return calcularPrecioFinal() * cantidad;
    }
}
