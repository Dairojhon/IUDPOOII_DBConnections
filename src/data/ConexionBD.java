package data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Encapsula la conexion JDBC; la vista solo recibe un mensaje de texto. */
public class ConexionBD {

    public static final String URL_POR_DEFECTO = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=MiBaseDatos;"
            + "encrypt=true;"
            + "trustServerCertificate=true;";;

    /**
     * Intenta conectar y ejecutar una consulta simple. La conexion, el
     * Statement y el ResultSet se cierran solos (try-with-resources).
     *
     * @return mensaje de exito o de error listo para mostrar en pantalla
     */
    public String probarConexion(String url, String usuario, String password) {
        try (Connection conexion = abrir(url, usuario, password);
             Statement consulta = conexion.createStatement();
             ResultSet resultado = consulta.executeQuery("SELECT 1")) {

            if (resultado.next()) {
                return "Conexion exitosa a: " + url;
            }
            return "Conexion abierta, pero la consulta de prueba no devolvio datos.";

        } catch (SQLException e) {
            return "ERROR de conexion: " + e.getMessage();
        }
    }

    private Connection abrir(String url, String usuario, String password) throws SQLException {
        if (usuario == null || usuario.isBlank()) {
            return DriverManager.getConnection(url);
        }
        return DriverManager.getConnection(url, usuario, password);
    }
}
