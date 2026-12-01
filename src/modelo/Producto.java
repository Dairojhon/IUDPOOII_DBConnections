package modelo;

/**
 * Clase base de los productos que se pueden vender.
 * Las subclases (Bebida, Comida) especializan la descripcion (polimorfismo).
 */
public abstract class Producto {

    private final String nombre;
    private final double precio;

    protected Producto(String nombre, double precio) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        this.nombre = nombre;
        this.precio = precio;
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
