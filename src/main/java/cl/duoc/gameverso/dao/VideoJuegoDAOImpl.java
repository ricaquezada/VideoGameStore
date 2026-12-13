package cl.duoc.gameverso.dao;

import cl.duoc.gameverso.conexion.ConexionBD;
import cl.duoc.gameverso.model.Cliente;
import cl.duoc.gameverso.model.JuegoDeColeccion;
import cl.duoc.gameverso.model.JuegoDigital;
import cl.duoc.gameverso.model.JuegoFisico;
import cl.duoc.gameverso.model.Plataforma;
import cl.duoc.gameverso.model.VideoJuego;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VideoJuegoDAOImpl implements VideoJuegoDAO {

    @Override
    public List<VideoJuego> obtenerTodos() throws PersitenciaException {

        List<VideoJuego> lista = new ArrayList<>();

        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;

        try {
            conexion = ConexionBD.getConnection();

            String sql = "SELECT v.id, v.id_plataforma, v.id_cliente, v.codigo, "
                    + "v.nombre AS juego_nombre, v.precio, v.id_tipo, v.condicion, "
                    + "v.tamano_descarga, v.extras, v.reservado, "
                    + "p.nombre AS plataforma_nombre, "
                    + "c.rut, c.nombre AS cliente_nombre, c.correo "
                    + "FROM videojuego v "
                    + "JOIN plataforma p ON p.id_plataforma = v.id_plataforma "
                    + "JOIN cliente c ON c.id_cliente = v.id_cliente "
                    + "ORDER BY v.id";

            sentencia = conexion.prepareStatement(sql);
            resultado = sentencia.executeQuery();

            while (resultado.next()) {
                int tipo = resultado.getInt("id_tipo");
                String codigo = resultado.getString("codigo");
                String nombre = resultado.getString("juego_nombre");
                int precio = resultado.getInt("precio");

                Plataforma plataforma = new Plataforma(
                        resultado.getInt("id_plataforma"),
                        resultado.getString("plataforma_nombre"));

                Cliente cliente = new Cliente(
                        resultado.getInt("id_cliente"),
                        resultado.getString("rut"),
                        resultado.getString("cliente_nombre"),
                        resultado.getString("correo"));

                VideoJuego juego;
                if (tipo == 1) {
                    juego = new JuegoFisico(codigo, nombre, precio, plataforma, cliente,
                            resultado.getString("condicion"));
                } else if (tipo == 2) {
                    juego = new JuegoDigital(codigo, nombre, precio, plataforma, cliente,
                            resultado.getDouble("tamano_descarga"));
                } else {
                    juego = new JuegoDeColeccion(codigo, nombre, precio, plataforma, cliente,
                            resultado.getString("extras"),
                            resultado.getBoolean("reservado"));
                }

                juego.setId(resultado.getInt("id"));
                lista.add(juego);
            }

        } catch (SQLException e) {
            throw new PersitenciaException("Error al leer los videojuegos desde la base de datos", e);
        } finally {
            cerrar(resultado, sentencia, conexion);
        }

        return lista;
    }

    @Override
    public List<Plataforma> obtenerPlataformas() throws PersitenciaException {

        List<Plataforma> plataformas = new ArrayList<>();

        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;

        try {
            conexion = ConexionBD.getConnection();

            String sql = "SELECT id_plataforma, nombre FROM plataforma ORDER BY nombre";

            sentencia = conexion.prepareStatement(sql);
            resultado = sentencia.executeQuery();

            while (resultado.next()) {
                plataformas.add(new Plataforma(
                        resultado.getInt("id_plataforma"),
                        resultado.getString("nombre")));
            }

        } catch (SQLException e) {
            throw new PersitenciaException("Error al leer las plataformas desde la base de datos", e);
        } finally {
            cerrar(resultado, sentencia, conexion);
        }

        return plataformas;
    }

    @Override
    public List<Cliente> obtenerClientes() throws PersitenciaException {

        List<Cliente> clientes = new ArrayList<>();

        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;

        try {
            conexion = ConexionBD.getConnection();

            String sql = "SELECT id_cliente, rut, nombre, correo FROM cliente ORDER BY nombre";

            sentencia = conexion.prepareStatement(sql);
            resultado = sentencia.executeQuery();

            while (resultado.next()) {
                clientes.add(new Cliente(
                        resultado.getInt("id_cliente"),
                        resultado.getString("rut"),
                        resultado.getString("nombre"),
                        resultado.getString("correo")));
            }

        } catch (SQLException e) {
            throw new PersitenciaException("Error al leer los clientes desde la base de datos", e);
        } finally {
            cerrar(resultado, sentencia, conexion);
        }

        return clientes;
    }

    @Override
    public void insertar(VideoJuego juego) throws PersitenciaException {

        Connection conexion = null;
        PreparedStatement sentencia = null;

        try {
            conexion = ConexionBD.getConnection();

            String sql = "INSERT INTO videojuego (id_plataforma, id_cliente, codigo, nombre, precio, "
                    + "id_tipo, condicion, tamano_descarga, extras, reservado) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            sentencia = conexion.prepareStatement(sql);

            sentencia.setInt(1, juego.getPlataforma().getId());
            sentencia.setInt(2, juego.getCliente().getId());
            sentencia.setString(3, juego.getCodigo());
            sentencia.setString(4, juego.getNombre());
            sentencia.setInt(5, juego.getPrecio());

            if (juego instanceof JuegoFisico) {
                JuegoFisico fisico = (JuegoFisico) juego;
                sentencia.setInt(6, 1);
                sentencia.setString(7, fisico.getCondicion());
                sentencia.setObject(8, null);
                sentencia.setObject(9, null);
                sentencia.setObject(10, null);
            } else if (juego instanceof JuegoDigital) {
                JuegoDigital digital = (JuegoDigital) juego;
                sentencia.setInt(6, 2);
                sentencia.setObject(7, null);
                sentencia.setDouble(8, digital.getTamannoDescarga());
                sentencia.setObject(9, null);
                sentencia.setObject(10, null);
            } else {
                JuegoDeColeccion coleccion = (JuegoDeColeccion) juego;
                sentencia.setInt(6, 3);
                sentencia.setObject(7, null);
                sentencia.setObject(8, null);
                sentencia.setString(9, coleccion.getExtra());
                sentencia.setBoolean(10, coleccion.isReservado());
            }

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersitenciaException("No se pudo insertar el videojuego");
            }

        } catch (SQLException e) {
            throw new PersitenciaException("No se pudo registrar el videojuego en la base de datos", e);
        } finally {
            cerrar(null, sentencia, conexion);
        }
    }

    @Override
    public void actualizar(VideoJuego juego) throws PersitenciaException {

        Connection conexion = null;
        PreparedStatement sentencia = null;

        try {
            conexion = ConexionBD.getConnection();

            String sql = "UPDATE videojuego SET id_plataforma = ?, id_cliente = ?, codigo = ?, "
                    + "nombre = ?, precio = ?, id_tipo = ?, condicion = ?, tamano_descarga = ?, "
                    + "extras = ?, reservado = ? WHERE id = ?";

            sentencia = conexion.prepareStatement(sql);

            sentencia.setInt(1, juego.getPlataforma().getId());
            sentencia.setInt(2, juego.getCliente().getId());
            sentencia.setString(3, juego.getCodigo());
            sentencia.setString(4, juego.getNombre());
            sentencia.setInt(5, juego.getPrecio());

            if (juego instanceof JuegoFisico) {
                JuegoFisico fisico = (JuegoFisico) juego;
                sentencia.setInt(6, 1);
                sentencia.setString(7, fisico.getCondicion());
                sentencia.setObject(8, null);
                sentencia.setObject(9, null);
                sentencia.setObject(10, null);
            } else if (juego instanceof JuegoDigital) {
                JuegoDigital digital = (JuegoDigital) juego;
                sentencia.setInt(6, 2);
                sentencia.setObject(7, null);
                sentencia.setDouble(8, digital.getTamannoDescarga());
                sentencia.setObject(9, null);
                sentencia.setObject(10, null);
            } else {
                JuegoDeColeccion coleccion = (JuegoDeColeccion) juego;
                sentencia.setInt(6, 3);
                sentencia.setObject(7, null);
                sentencia.setObject(8, null);
                sentencia.setString(9, coleccion.getExtra());
                sentencia.setBoolean(10, coleccion.isReservado());
            }

            sentencia.setInt(11, juego.getId());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersitenciaException("No existe un videojuego con el id " + juego.getId());
            }

        } catch (SQLException e) {
            throw new PersitenciaException("No se pudo actualizar el videojuego", e);
        } finally {
            cerrar(null, sentencia, conexion);
        }
    }

    @Override
    public void eliminar(int id) throws PersitenciaException {

        Connection conexion = null;
        PreparedStatement sentencia = null;

        try {
            conexion = ConexionBD.getConnection();

            String sql = "DELETE FROM videojuego WHERE id = ?";

            sentencia = conexion.prepareStatement(sql);
            sentencia.setInt(1, id);

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersitenciaException("No existe un videojuego con el id " + id);
            }

        } catch (SQLException e) {
            throw new PersitenciaException("No se pudo eliminar el videojuego", e);
        } finally {
            cerrar(null, sentencia, conexion);
        }
    }

    @Override
    public void insertarCliente(Cliente cliente) throws PersitenciaException {

        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet claves = null;

        try {
            conexion = ConexionBD.getConnection();

            String sql = "INSERT INTO cliente (rut, nombre, correo) VALUES (?, ?, ?)";

            sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombre());
            sentencia.setString(3, cliente.getCorreo());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersitenciaException("No se pudo insertar el cliente");
            }

            claves = sentencia.getGeneratedKeys();
            if (claves.next()) {
                cliente.setId(claves.getInt(1));
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersitenciaException("Ya existe un cliente con ese RUT", e);
        } catch (SQLException e) {
            throw new PersitenciaException("No se pudo registrar el cliente en la base de datos", e);
        } finally {
            cerrar(claves, sentencia, conexion);
        }
    }

    private void cerrar(ResultSet resultado, PreparedStatement sentencia, Connection conexion) {
        if (resultado != null) {
            try {
                resultado.close();
            } catch (SQLException e) {
            }
        }
        if (sentencia != null) {
            try {
                sentencia.close();
            } catch (SQLException e) {
            }
        }
        ConexionBD.cerrar(conexion);
    }
}
