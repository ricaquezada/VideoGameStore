package cl.duoc.videogamestore.model;

public class Cliente {

    private static final int rut_maximo = 20;
    private static final int nombre_maximo = 80;
    private static final int correo_maximo = 100;

    private int id;
    private String rut;
    private String nombre;
    private String correo;

    public Cliente() {
    }

    public Cliente(String rut, String nombre, String correo) {
        setRut(rut);
        setNombre(nombre);
        setCorreo(correo);
    }

    public Cliente(int id, String rut, String nombre, String correo) {
        this(rut, nombre, correo);
        setId(id);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El id del cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }

        String texto = rut.trim();
        if (texto.length() > rut_maximo) {
            throw new IllegalArgumentException(
                    "El RUT no puede superar los " + rut_maximo + " caracteres.");
        }
        this.rut = texto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }

        String texto = nombre.trim();
        if (texto.length() > nombre_maximo) {
            throw new IllegalArgumentException(
                    "El nombre del cliente no puede superar los " + nombre_maximo + " caracteres.");
        }
        this.nombre = texto;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo del cliente es obligatorio.");
        }

        String limpio = correo.trim();
        if (limpio.length() > correo_maximo) {
            throw new IllegalArgumentException(
                    "El correo no puede superar los " + correo_maximo + " caracteres.");
        }

        int arroba = limpio.indexOf('@');
        int ultimoPunto = limpio.lastIndexOf('.');
        if (arroba <= 0 || arroba != limpio.lastIndexOf('@')
                || ultimoPunto <= arroba + 1 || ultimoPunto == limpio.length() - 1
                || limpio.contains(" ")) {
            throw new IllegalArgumentException(
                    "El correo debe tener un formato válido, por ejemplo nombre@example.com.");
        }
        this.correo = limpio;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
