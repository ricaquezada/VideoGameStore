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

            String sql = "SELECT id, id_plataforma, id_cliente, codigo, nombre, precio, "
                    + "id_tipo, estado, condicion, tamano_descarga, extras, reservado, "
                    + "idioma, tienda_digital "
                    + "FROM videojuego ORDER BY id";

            sentencia = conexion.prepareStatement(sql);
            resultado = sentencia.executeQuery();

            while (resultado.next()) {
                int tipo = resultado.getInt("id_tipo");
                String codigo = resultado.getString("codigo");
                String nombre = resultado.getString("nombre");
                int precio = resultado.getInt("precio");

                Plataforma plataforma = buscarPlataforma(
                        conexion, resultado.getInt("id_plataforma"));

                Cliente cliente = buscarCliente(
                        conexion, resultado.getInt("id_cliente"));

                VideoJuego juego;
                if (tipo == 1) {
                    juego = new JuegoFisico(codigo, nombre, precio, plataforma, cliente,
                            resultado.getString("condicion"),
                            resultado.getString("idioma"));
                } else if (tipo == 2) {
                    juego = new JuegoDigital(codigo, nombre, precio, plataforma, cliente,
                            resultado.getDouble("tamano_descarga"),
                            resultado.getString("tienda_digital"));
                } else {
                    juego = new JuegoDeColeccion(codigo, nombre, precio, plataforma, cliente,
                            resultado.getString("extras"),
                            resultado.getBoolean("reservado"));
                }

                juego.setId(resultado.getInt("id"));
                juego.setEstado(resultado.getString("estado"));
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
                    + "id_tipo, estado, condicion, tamano_descarga, extras, reservado, idioma, tienda_digital) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            sentencia = conexion.prepareStatement(sql);

            sentencia.setInt(1, juego.getPlataforma().getId());
            sentencia.setInt(2, juego.getCliente().getId());
            sentencia.setString(3, juego.getCodigo());
            sentencia.setString(4, juego.getNombre());
            sentencia.setInt(5, juego.getPrecio());

            if (juego instanceof JuegoFisico) {
                JuegoFisico fisico = (JuegoFisico) juego;
                sentencia.setInt(6, 1);
                sentencia.setString(7, juego.getEstado());
                sentencia.setString(8, fisico.getCondicion());
                sentencia.setObject(9, null);
                sentencia.setObject(10, null);
                sentencia.setObject(11, null);
                sentencia.setString(12, fisico.getIdioma());
                sentencia.setObject(13, null);
            } else if (juego instanceof JuegoDigital) {
                JuegoDigital digital = (JuegoDigital) juego;
                sentencia.setInt(6, 2);
                sentencia.setString(7, juego.getEstado());
                sentencia.setObject(8, null);
                sentencia.setDouble(9, digital.getTamannoDescarga());
                sentencia.setObject(10, null);
                sentencia.setObject(11, null);
                sentencia.setObject(12, null);
                sentencia.setString(13, digital.getTiendaDigital());
            } else {
                JuegoDeColeccion coleccion = (JuegoDeColeccion) juego;
                sentencia.setInt(6, 3);
                sentencia.setString(7, juego.getEstado());
                sentencia.setObject(8, null);
                sentencia.setObject(9, null);
                sentencia.setString(10, coleccion.getExtra());
                sentencia.setBoolean(11, coleccion.isReservado());
                sentencia.setObject(12, null);
                sentencia.setObject(13, null);
            }

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersitenciaException("No se pudo insertar el videojuego");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersitenciaException(
                        "Ya existe un videojuego con el código " + juego.getCodigo()
                                + ". Usa otro código.", e);
            }
            throw new PersitenciaException(
                    "No se pudo registrar el videojuego en la base de datos", e);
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

            String sql = "UPDATE videojuego SET id_plataforma = ?, id_cliente = ?, "
                    + "nombre = ?, precio = ?, id_tipo = ?, estado = ?, condicion = ?, tamano_descarga = ?, "
                    + "extras = ?, reservado = ?, idioma = ?, tienda_digital = ? WHERE id = ?";

            sentencia = conexion.prepareStatement(sql);

            sentencia.setInt(1, juego.getPlataforma().getId());
            sentencia.setInt(2, juego.getCliente().getId());
            sentencia.setString(3, juego.getNombre());
            sentencia.setInt(4, juego.getPrecio());

            if (juego instanceof JuegoFisico) {
                JuegoFisico fisico = (JuegoFisico) juego;
                sentencia.setInt(5, 1);
                sentencia.setString(6, juego.getEstado());
                sentencia.setString(7, fisico.getCondicion());
                sentencia.setObject(8, null);
                sentencia.setObject(9, null);
                sentencia.setObject(10, null);
                sentencia.setString(11, fisico.getIdioma());
                sentencia.setObject(12, null);
            } else if (juego instanceof JuegoDigital) {
                JuegoDigital digital = (JuegoDigital) juego;
                sentencia.setInt(5, 2);
                sentencia.setString(6, juego.getEstado());
                sentencia.setObject(7, null);
                sentencia.setDouble(8, digital.getTamannoDescarga());
                sentencia.setObject(9, null);
                sentencia.setObject(10, null);
                sentencia.setObject(11, null);
                sentencia.setString(12, digital.getTiendaDigital());
            } else {
                JuegoDeColeccion coleccion = (JuegoDeColeccion) juego;
                sentencia.setInt(5, 3);
                sentencia.setString(6, juego.getEstado());
                sentencia.setObject(7, null);
                sentencia.setObject(8, null);
                sentencia.setString(9, coleccion.getExtra());
                sentencia.setBoolean(10, coleccion.isReservado());
                sentencia.setObject(11, null);
                sentencia.setObject(12, null);
            }

            sentencia.setInt(13, juego.getId());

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

    private Plataforma buscarPlataforma(Connection conexion, int idPlataforma) throws SQLException {

        String sql = "SELECT nombre FROM plataforma WHERE id_plataforma = ?";

        PreparedStatement sentencia = null;
        ResultSet resultado = null;

        try {
            sentencia = conexion.prepareStatement(sql);
            sentencia.setInt(1, idPlataforma);
            resultado = sentencia.executeQuery();

            if (resultado.next()) {
                return new Plataforma(idPlataforma, resultado.getString("nombre"));
            }
            return new Plataforma(idPlataforma, "Sin plataforma");

        } finally {
            cerrar(resultado, sentencia, null);
        }
    }

    private Cliente buscarCliente(Connection conexion, int idCliente) throws SQLException {

        String sql = "SELECT rut, nombre, correo FROM cliente WHERE id_cliente = ?";

        PreparedStatement sentencia = null;
        ResultSet resultado = null;

        try {
            sentencia = conexion.prepareStatement(sql);
            sentencia.setInt(1, idCliente);
            resultado = sentencia.executeQuery();

            if (resultado.next()) {
                return new Cliente(
                        idCliente,
                        resultado.getString("rut"),
                        resultado.getString("nombre"),
                        resultado.getString("correo"));
            }
            return new Cliente(idCliente, "Sin RUT", "Sin cliente", "sin@correo.cl");

        } finally {
            cerrar(resultado, sentencia, null);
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
