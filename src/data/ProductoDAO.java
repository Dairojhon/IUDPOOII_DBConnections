package data;

import modelo.Bebida;
import modelo.Comida;
import modelo.Producto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Acceso a datos de los productos (patron DAO).
 *
 * Cada clase del modelo tiene su tabla: Producto (datos comunes), Bebida y
 * Comida. Solo usa SQL estandar, por lo que funciona igual en MySQL y en
 * SQL Server. Todas las operaciones piden la conexion a ConexionBD, que se
 * niega a entregarla si no hay sesion iniciada.
 */
public class ProductoDAO {

    private static final String TIPO_BEBIDA = "BEBIDA";
    private static final String TIPO_COMIDA = "COMIDA";

    private final ConexionBD conexion;

    public ProductoDAO(ConexionBD conexion) {
        this.conexion = conexion;
    }

    /**
     * Guarda un producto en la tabla Producto y en la de su tipo. Las dos
     * inserciones van en una transaccion: o se guardan ambas o ninguna.
     */
    public void insertar(Producto producto) throws SQLException {
        try (Connection con = conexion.abrirConexion()) {
            con.setAutoCommit(false);
            try {
                int id = insertarProductoBase(con, producto);
                if (producto instanceof Bebida bebida) {
                    insertarBebida(con, id, bebida);
                } else if (producto instanceof Comida comida) {
                    insertarComida(con, id, comida);
                } else {
                    throw new IllegalArgumentException("Tipo de producto no soportado");
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Devuelve todos los productos (con los datos de su subclase), ordenados por tipo y nombre. */
    public List<Producto> listar() throws SQLException {
        String sql = "SELECT p.IdProducto, p.Nombre, p.Precio, p.Tipo, b.Mililitros, c.EsVegetariana "
                + "FROM Producto p "
                + "LEFT JOIN Bebida b ON b.IdProducto = p.IdProducto "
                + "LEFT JOIN Comida c ON c.IdProducto = p.IdProducto "
                + "ORDER BY p.Tipo, p.Nombre";

        List<Producto> productos = new ArrayList<>();
        try (Connection con = conexion.abrirConexion();
             PreparedStatement consulta = con.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {
                productos.add(construirProducto(resultado));
            }
        }
        return productos;
    }

    /**
     * Consulta en la base de datos el precio actual de los productos indicados.
     *
     * @return mapa IdProducto -> precio (si un id no existe, no aparece en el mapa)
     */
    public Map<Integer, Double> obtenerPrecios(Collection<Integer> ids) throws SQLException {
        Map<Integer, Double> precios = new HashMap<>();
        if (ids.isEmpty()) {
            return precios;
        }

        String marcas = String.join(", ", java.util.Collections.nCopies(ids.size(), "?"));
        String sql = "SELECT IdProducto, Precio FROM Producto WHERE IdProducto IN (" + marcas + ")";

        try (Connection con = conexion.abrirConexion();
             PreparedStatement consulta = con.prepareStatement(sql)) {

            int posicion = 1;
            for (Integer id : ids) {
                consulta.setInt(posicion++, id);
            }
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    precios.put(resultado.getInt("IdProducto"), resultado.getDouble("Precio"));
                }
            }
        }
        return precios;
    }

    // ------------------------------------------------------------------

    private int insertarProductoBase(Connection con, Producto producto) throws SQLException {
        String sql = "INSERT INTO Producto (Nombre, Precio, Tipo) VALUES (?, ?, ?)";
        String tipo = (producto instanceof Bebida) ? TIPO_BEBIDA : TIPO_COMIDA;

        try (PreparedStatement insert = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            insert.setString(1, producto.getNombre());
            insert.setBigDecimal(2, BigDecimal.valueOf(producto.getPrecio()).setScale(2, RoundingMode.HALF_UP));
            insert.setString(3, tipo);
            insert.executeUpdate();

            try (ResultSet llaves = insert.getGeneratedKeys()) {
                if (llaves.next()) {
                    return llaves.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el id del producto insertado.");
    }

    private void insertarBebida(Connection con, int id, Bebida bebida) throws SQLException {
        try (PreparedStatement insert = con.prepareStatement(
                "INSERT INTO Bebida (IdProducto, Mililitros) VALUES (?, ?)")) {
            insert.setInt(1, id);
            insert.setInt(2, bebida.getMililitros());
            insert.executeUpdate();
        }
    }

    private void insertarComida(Connection con, int id, Comida comida) throws SQLException {
        try (PreparedStatement insert = con.prepareStatement(
                "INSERT INTO Comida (IdProducto, EsVegetariana) VALUES (?, ?)")) {
            insert.setInt(1, id);
            insert.setBoolean(2, comida.esVegetariana());
            insert.executeUpdate();
        }
    }

    private Producto construirProducto(ResultSet fila) throws SQLException {
        int id = fila.getInt("IdProducto");
        String nombre = fila.getString("Nombre");
        double precio = fila.getDouble("Precio");

        if (TIPO_BEBIDA.equals(fila.getString("Tipo"))) {
            return new Bebida(id, nombre, precio, fila.getInt("Mililitros"));
        }
        return new Comida(id, nombre, precio, fila.getBoolean("EsVegetariana"));
    }
}
