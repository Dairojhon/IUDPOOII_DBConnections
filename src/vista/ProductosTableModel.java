package vista;

import modelo.Bebida;
import modelo.Comida;
import modelo.Producto;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Modelo de la tabla de productos: cada fila es un producto de la base de
 * datos con una casilla para seleccionarlo y una cantidad.
 */
public class ProductosTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    /** Producto marcado por el usuario y cuantas unidades quiere. */
    public record Seleccion(Producto producto, int cantidad) {
    }

    private static class Fila {
        private final Producto producto;
        private boolean seleccionado;
        private int cantidad = 1;

        private Fila(Producto producto) {
            this.producto = producto;
        }
    }

    private static final String[] COLUMNAS = {"Sel.", "Tipo", "Nombre", "Detalle", "Precio", "Cantidad"};
    private static final int COL_SELECCION = 0;
    private static final int COL_CANTIDAD = 5;

    private final transient List<Fila> filas = new ArrayList<>();

    /** Reemplaza la lista; conserva la selección y cantidad de los productos que siguen existiendo. */
    public void setProductos(List<Producto> productos) {
        Map<Integer, Fila> anteriores = new HashMap<>();
        for (Fila fila : filas) {
            anteriores.put(fila.producto.getId(), fila);
        }

        filas.clear();
        for (Producto producto : productos) {
            Fila fila = new Fila(producto);
            Fila previa = anteriores.get(producto.getId());
            if (previa != null) {
                fila.seleccionado = previa.seleccionado;
                fila.cantidad = previa.cantidad;
            }
            filas.add(fila);
        }
        fireTableDataChanged();
    }

    public void limpiar() {
        filas.clear();
        fireTableDataChanged();
    }

    public List<Seleccion> getSeleccionados() {
        List<Seleccion> seleccion = new ArrayList<>();
        for (Fila fila : filas) {
            if (fila.seleccionado) {
                seleccion.add(new Seleccion(fila.producto, fila.cantidad));
            }
        }
        return seleccion;
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return switch (columna) {
            case COL_SELECCION -> Boolean.class;
            case COL_CANTIDAD -> Integer.class;
            default -> String.class;
        };
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return columna == COL_SELECCION || columna == COL_CANTIDAD;
    }

    @Override
    public Object getValueAt(int indice, int columna) {
        Fila fila = filas.get(indice);
        Producto producto = fila.producto;
        return switch (columna) {
            case 0 -> fila.seleccionado;
            case 1 -> (producto instanceof Bebida) ? "Bebida" : "Comida";
            case 2 -> producto.getNombre();
            case 3 -> detalle(producto);
            case 4 -> String.format("$%.2f", producto.getPrecio());
            case 5 -> fila.cantidad;
            default -> null;
        };
    }

    @Override
    public void setValueAt(Object valor, int indice, int columna) {
        Fila fila = filas.get(indice);
        if (columna == COL_SELECCION) {
            fila.seleccionado = (Boolean) valor;
        } else if (columna == COL_CANTIDAD && valor instanceof Integer cantidad && cantidad >= 1) {
            fila.cantidad = cantidad;
        }
        fireTableRowsUpdated(indice, indice);
    }

    private String detalle(Producto producto) {
        if (producto instanceof Bebida bebida) {
            return bebida.getMililitros() + " ml";
        }
        if (producto instanceof Comida comida) {
            return comida.esVegetariana() ? "Vegetariana" : "No vegetariana";
        }
        return "";
    }
}
