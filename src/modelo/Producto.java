package modelo;

/**
 * Clase base de los productos que se pueden vender.
 * Las subclases (Bebida, Comida) especializan la descripcion (polimorfismo).
 */
public abstract class Producto {

    /** Identificador en la base de datos; es 0 mientras el producto no se haya guardado. */
    private final int id;
    private final String nombre;
    private final double precio;

    protected Producto(String nombre, double precio) {
        this(0, nombre, precio);
    }

    /** Constructor usado al leer un producto ya guardado en la base de datos. */
    protected Producto(int id, String nombre, double precio) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (Double.isNaN(precio) || Double.isInfinite(precio)) {
            throw new IllegalArgumentException("El precio debe ser un número válido");
        }
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        this.id = id;
        this.nombre = nombre.trim();
        this.precio = precio;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    /** Cada tipo de producto describe a si mismo de forma distinta. */
    public abstract String descripcion();

    @Override
    public String toString() {
        return descripcion();
    }
}
