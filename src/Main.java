import modelo.CalculadoraDescuento;
import modelo.ReglasPredefinidas;
import modelo.Producto;
import modelo.Bebida;
import modelo.Comida;

import persistencia.ConexionBD;
import vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // lista de productos para la cafeteria.

            List<Producto> productos = List.of(

                // 15 productos de bebidas.

                new Bebida("Coca Cola", 3500, 400),
                new Bebida("Agua", 2000, 500),
                new Bebida("Jugo Natural", 5000, 350),
                new Bebida("Limonada", 4000, 400),
                new Bebida("Pepsi", 3500, 400),
                new Bebida("Sprite", 3500, 400),
                new Bebida("Gaseosa de Manzana", 3500, 400),
                new Bebida("Nestea", 4000, 400),
                new Bebida("Jugo de Mango", 5000, 350),
                new Bebida("Jugo de Mora", 5000, 350),
                new Bebida("Jugo de Maracuya", 5000, 350),
                new Bebida("Avena", 4500, 350),
                new Bebida("Cafe Negro", 3000, 200),
                new Bebida("Chocolate Caliente", 4500, 250),
                new Bebida("Te Frio", 4000, 400),

                // 15 productos de comidas.
                new Comida("Hamburguesa", 18000, false),
                new Comida("Perro Caliente", 12000, false),
                new Comida("Ensalada", 10000, true),
                new Comida("Sandwich Vegetariano", 9000, true),
                new Comida("Arepa con Queso", 7000, true),
                new Comida("Empanada de Carne", 3500, false),
                new Comida("Empanada de Pollo", 4000, false),
                new Comida("Salchipapa", 14000, false),
                new Comida("Papas Fritas", 8000, true),
                new Comida("Pizza Personal", 13000, true),
                new Comida("Panini de Pollo", 14000, false),
                new Comida("Wrap de Vegetales", 11000, true),
                new Comida("Pastel de Pollo", 6000, false),
                new Comida("Tostadas con Aguacate", 10000, true),
                new Comida("Burrito de Carne", 15000, false)
            );

            // Configuración para los descuentos.

            CalculadoraDescuento calculadora =
                    new CalculadoraDescuento()
                    .agregarRegla(
                            ReglasPredefinidas.DESCUENTO_MAYOR_A_10
                    );

            // Conexion a base de datos

            ConexionBD conexionBD = new ConexionBD();

            // iniciar aplicación

            VentanaPrincipal ventana = new VentanaPrincipal(
                    calculadora,
                    conexionBD,
                    productos
            );

            ventana.setVisible(true);
        });
    }
}