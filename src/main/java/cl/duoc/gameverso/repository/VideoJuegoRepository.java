package cl.duoc.gameverso.repository;

import cl.duoc.gameverso.dao.PersitenciaException;
import cl.duoc.gameverso.dao.VideoJuegoDAO;
import cl.duoc.gameverso.model.Cliente;
import cl.duoc.gameverso.model.Plataforma;
import cl.duoc.gameverso.model.VideoJuego;

import java.util.ArrayList;
import java.util.List;

public class VideoJuegoRepository {

    private final VideoJuegoDAO dao;
    private final List<VideoJuego> videoJuegos;

    public VideoJuegoRepository(VideoJuegoDAO dao) {
        this.dao = dao;
        this.videoJuegos = new ArrayList<>();
    }

    public void cargar() throws PersitenciaException {
        videoJuegos.clear();
        videoJuegos.addAll(dao.obtenerTodos());
    }

    public List<Plataforma> obtenerPlataformas() throws PersitenciaException {
        return dao.obtenerPlataformas();
    }

    public List<Cliente> obtenerClientes() throws PersitenciaException {
        return dao.obtenerClientes();
    }

    public List<VideoJuego> obtenerTodos() {
        return new ArrayList<>(videoJuegos);
    }

    public void agregar(VideoJuego juego) throws PersitenciaException {
        for (VideoJuego existente : videoJuegos) {
            if (existente.getCodigo().equals(juego.getCodigo())) {
                throw new IllegalArgumentException(
                        "Ya existe un videojuego con el código " + juego.getCodigo()
                                + ". Usa otro código.");
            }
        }
        dao.insertar(juego);
        cargar();
    }

    public void actualizar(VideoJuego juego) throws PersitenciaException {
        dao.actualizar(juego);
        cargar();
    }

    public void eliminar(int id) throws PersitenciaException {
        dao.eliminar(id);
        cargar();
    }


    public void agregarCliente(Cliente cliente) throws PersitenciaException {
        for (Cliente existente : dao.obtenerClientes()) {
            if (existente.getRut().equals(cliente.getRut())) {
                throw new IllegalArgumentException("Ya existe un cliente con ese RUT");
            }
        }
        dao.insertarCliente(cliente);
    }

    public List<VideoJuego> buscarPorNombre(String texto) {
        List<VideoJuego> encontrados = new ArrayList<>();
        for (VideoJuego juego : videoJuegos) {
            if (juego.getNombre().toLowerCase().contains(texto.toLowerCase())) {
                encontrados.add(juego);
            }
        }
        return encontrados;
    }
}
