package cl.duoc.videogamestore.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String url = "jdbc:mysql://localhost:3306/videogamestore_db";
    private static final String usuario = "root";
    private static final String clave = "";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    public static void cerrar(Connection conexion) {
        if(conexion != null){
            try{
                conexion.close();
            }catch(SQLException e){
            }
        }
    }
}
