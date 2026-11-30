import modelo.CalculadoraDescuento;
import modelo.ReglasPredefinidas;
import persistencia.ConexionBD;
import vista.VentanaPrincipal;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        // Aqui se componen las piezas. Para una regla nueva basta con
        // agregarla: .agregarRegla(nuevaRegla), sin tocar las demas clases.
        CalculadoraDescuento calculadora = new CalculadoraDescuento()
                .agregarRegla(ReglasPredefinidas.DESCUENTO_MAYOR_A_10);

        SwingUtilities.invokeLater(() -> new VentanaPrincipal(calculadora, new ConexionBD()).setVisible(true));
    }
}
