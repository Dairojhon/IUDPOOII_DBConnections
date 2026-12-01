package modelo;

public class Bebida extends Producto {

    private final int mililitros;

    public Bebida(String nombre, double precio, int mililitros) {
        this(0, nombre, precio, mililitros);
    }

    /** Constructor usado al leer una bebida ya guardada en la base de datos. */
    public Bebida(int id, String nombre, double precio, int mililitros) {
        super(id, nombre, precio);
        if (mililitros <= 0) {
            throw new IllegalArgumentException("Los mililitros deben ser mayores que cero");
        }
        this.mililitros = mililitros;
    }

    public int getMililitros() {
        return mililitros;
    }

    @Override
    public String descripcion() {
        return String.format("Bebida: %s (%d ml) - $%.2f", getNombre(), mililitros, getPrecio());
    }
}
