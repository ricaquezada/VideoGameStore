package cl.duoc.videogamestore.dao;

import cl.duoc.videogamestore.model.Cliente;
import cl.duoc.videogamestore.model.Plataforma;
import cl.duoc.videogamestore.model.VideoJuego;

import java.util.List;

public interface VideoJuegoDAO {

    List<VideoJuego> obtenerTodos()
            throws PersistenciaException;

    List<Plataforma> obtenerPlataformas()
            throws PersistenciaException;

    List<Cliente> obtenerClientes()
            throws PersistenciaException;

    void insertar(VideoJuego videoJuego)
            throws PersistenciaException;

    void actualizar(VideoJuego videoJuego)
            throws PersistenciaException;

    void eliminar (int id)
            throws PersistenciaException;

    void insertarCliente(Cliente cliente)
            throws PersistenciaException;
}
