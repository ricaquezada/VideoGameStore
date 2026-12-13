package cl.duoc.videogamestore.model;

public class Plataforma {
    private int id;
    private String nombre;

    public Plataforma() {
    }

    public Plataforma(int id, String nombre) {
        this.id = id;
        setNombre(nombre);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la plataforma no puede estar vacio. ");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
