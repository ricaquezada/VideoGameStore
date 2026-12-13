package cl.duoc.gameverso.dao;

import cl.duoc.gameverso.model.Cliente;
import cl.duoc.gameverso.model.Plataforma;
import cl.duoc.gameverso.model.VideoJuego;

import java.util.List;

public interface VideoJuegoDAO {

    List<VideoJuego> obtenerTodos()
            throws PersitenciaException;

    List<Plataforma> obtenerPlataformas()
            throws PersitenciaException;

    List<Cliente> obtenerClientes()
            throws PersitenciaException;

    void insertar(VideoJuego videoJuego)
            throws PersitenciaException;

    void actualizar(VideoJuego videoJuego)
            throws PersitenciaException;

    void eliminar (int id)
            throws PersitenciaException;

    void insertarCliente(Cliente cliente)
            throws PersitenciaException;
}
