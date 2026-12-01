package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Aplica las reglas registradas y se queda con el mejor precio para el cliente.
 * No conoce ninguna regla concreta ni la interfaz grafica (bajo acoplamiento).
 */
public class CalculadoraDescuento {

    private final List<ReglaDescuento> reglas = new ArrayList<>();

    public CalculadoraDescuento agregarRegla(ReglaDescuento regla) {
        reglas.add(regla);
        return this;
    }

    public double calcularTotalFinal(double total) {
        return reglas.stream()
                .mapToDouble(regla -> regla.aplicar(total))
                .min()
                .orElse(total);
    }
}
