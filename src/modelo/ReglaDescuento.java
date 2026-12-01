package modelo;

/**
 * Contrato para cualquier regla de descuento.
 *
 * Es ademas una interfaz funcional: una regla se puede escribir como
 * expresion lambda, o como clase que la implementa. Gracias a esto el sistema
 * cumple el principio abierto/cerrado (SOLID): se agregan reglas nuevas sin
 * modificar el codigo existente.
 */
@FunctionalInterface
public interface ReglaDescuento {

    /**
     * @param total monto antes del descuento
     * @return monto final despues de aplicar el descuento
     */
    double aplicar(double total);
}
