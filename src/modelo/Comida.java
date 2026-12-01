package modelo;

public class Comida extends Producto {

    private final boolean vegetariana;

    public Comida(String nombre, double precio, boolean vegetariana) {
        this(0, nombre, precio, vegetariana);
    }

    /** Constructor usado al leer una comida ya guardada en la base de datos. */
    public Comida(int id, String nombre, double precio, boolean vegetariana) {
        super(id, nombre, precio);
        this.vegetariana = vegetariana;
    }

    public boolean esVegetariana() {
        return vegetariana;
    }

    @Override
    public String descripcion() {
        return String.format("Comida: %s%s - $%.2f", getNombre(),
                vegetariana ? " (vegetariana)" : "", getPrecio());
    }
}
