package vista;

import modelo.CalculadoraDescuento;
import persistencia.ConexionBD;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    private final CalculadoraDescuento calculadora;
    private final ConexionBD conexionBD;

    private final JTextField txtUrl = new JTextField(ConexionBD.URL_POR_DEFECTO, 20);
    private final JTextField txtUser = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JTextField txtMonto = new JTextField(10);
    private final JTextArea txtResultado = new JTextArea(10, 45);

    /** La ventana recibe sus dependencias: no conoce reglas ni SQL concretos. */
    public VentanaPrincipal(CalculadoraDescuento calculadora, ConexionBD conexionBD) {
        this.calculadora = calculadora;
        this.conexionBD = conexionBD;

        setTitle("DBConnections");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        add(crearPanel());
        pack();
        setLocationRelativeTo(null);

        // Conexion inicial al abrir la aplicacion
        conectar();
    }

    private JPanel crearPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filaConexion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaConexion.add(new JLabel("URL Conexion:"));
        filaConexion.add(txtUrl);
        filaConexion.add(new JLabel("Nombre de usuario"));
        filaConexion.add(txtUser);
        filaConexion.add(new JLabel("Password"));
        filaConexion.add(txtPassword);
        JButton btnConectar = new JButton("Conectar");
        btnConectar.addActionListener(e -> conectar());
        filaConexion.add(btnConectar);

        JPanel filaMonto = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaMonto.add(new JLabel("Monto total ($):"));
        filaMonto.add(txtMonto);
        JButton btnCalcular = new JButton("Calcular Descuento");
        btnCalcular.addActionListener(e -> calcularDescuento());
        filaMonto.add(btnCalcular);

        txtResultado.setEditable(false);
        txtResultado.setLineWrap(true);
        txtResultado.setWrapStyleWord(true);

        panel.add(filaConexion);
        panel.add(filaMonto);
        panel.add(new JScrollPane(txtResultado));
        return panel;
    }

    private void conectar() {
        String mensaje = conexionBD.probarConexion(
                txtUrl.getText().trim(), txtUser.getText().trim(),
                new String(txtPassword.getPassword()));
        txtResultado.append(mensaje + "\n");
    }

    /** 1. Obtiene el monto, 2. aplica la logica lambda, 3. muestra el resultado. */
    private void calcularDescuento() {
        try {
            double monto = Double.parseDouble(txtMonto.getText().trim().replace(',', '.'));
            if (monto < 0) {
                txtResultado.append("El monto no puede ser negativo.\n");
                return;
            }
            double total = calculadora.calcularTotalFinal(monto);
            txtResultado.append(String.format("Monto: $%.2f -> Total final: $%.2f (ahorro: $%.2f)%n",
                    monto, total, monto - total));
        } catch (NumberFormatException ex) {
            txtResultado.append("Monto invalido: escribe un numero, por ejemplo 12.50\n");
        }
    }
}
