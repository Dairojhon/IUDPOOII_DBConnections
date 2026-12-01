package data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Maneja la sesion con la base de datos.
 *
 * Nadie puede usar la base de datos sin haber iniciado sesion antes: las
 * conexiones solo se entregan (abrirConexion) cuando el usuario y la
 * contrasena fueron validados por el servidor en iniciarSesion.
 */
public class ConexionBD {

    public static final String URL_SQLSERVER = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=ProductosDB;"
            + "encrypt=true;"
            + "trustServerCertificate=true;";

    public static final String URL_MYSQL = "jdbc:mysql://localhost:3306/ProductosDB"
            + "?allowPublicKeyRetrieval=true";

    public static final String URL_POR_DEFECTO = URL_SQLSERVER;

    private static final int TIEMPO_ESPERA_SEGUNDOS = 5;

    // Datos de la sesion activa (null mientras no se haya iniciado sesion)
    private String url;
    private String usuario;
    private String password;

    /**
     * Valida las credenciales abriendo una conexion y ejecutando una consulta
     * simple. Si el servidor las rechaza, lanza SQLException y no queda sesion.
     * La conexion, el Statement y el ResultSet se cierran solos (try-with-resources).
     *
     * @throws IllegalArgumentException si falta la URL o el usuario
     * @throws SQLException             si el servidor rechaza la conexion o las credenciales
     */
    public void iniciarSesion(String url, String usuario, String password) throws SQLException {
        cerrarSesion();

        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Debe escribir la URL de conexión.");
        }
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("Debe escribir el usuario y la contraseña para iniciar sesión.");
        }
        String urlLimpia = url.trim();
        String usuarioLimpio = usuario.trim();
        String clave = (password == null) ? "" : password;

        DriverManager.setLoginTimeout(TIEMPO_ESPERA_SEGUNDOS);
        try (Connection conexion = DriverManager.getConnection(urlLimpia, usuarioLimpio, clave);
             Statement consulta = conexion.createStatement();
             ResultSet resultado = consulta.executeQuery("SELECT 1")) {

            if (!resultado.next()) {
                throw new SQLException("La conexión se abrió, pero la consulta de prueba no devolvió datos.");
            }
        }

        // Solo si todo salio bien se guarda la sesion.
        this.url = urlLimpia;
        this.usuario = usuarioLimpio;
        this.password = clave;
    }

    public void cerrarSesion() {
        this.url = null;
        this.usuario = null;
        this.password = null;
    }

    public boolean estaAutenticado() {
        return url != null;
    }

    public String getUsuario() {
        return usuario;
    }

    /**
     * Entrega una conexion nueva con las credenciales de la sesion. Quien la
     * pida debe cerrarla (try-with-resources).
     *
     * @throws IllegalStateException si todavia no se ha iniciado sesion
     */
    public Connection abrirConexion() throws SQLException {
        if (!estaAutenticado()) {
            throw new IllegalStateException("Debe iniciar sesión en la base de datos primero.");
        }
        return DriverManager.getConnection(url, usuario, password);
    }
}
