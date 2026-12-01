package vista;

import modelo.Producto;
import modelo.Bebida;
import modelo.CalculadoraDescuento;
import persistencia.ConexionBD;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import java.awt.*;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private final CalculadoraDescuento calculadora;
    private final ConexionBD conexionBD;
    private final List<Producto> productos;
    private final int[] cantidades;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenedor = new JPanel(cardLayout);

    private final JTextField txtUrl =
            new JTextField(ConexionBD.URL_POR_DEFECTO, 25);

    private final JTextField txtUsuario = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);

    private final JTextArea txtResultadoConexion = new JTextArea();
    private final JTextArea txtResumen = new JTextArea();

    private final JTextField txtMonto = new JTextField(15);

    private final JLabel lblSubtotal = new JLabel("Subtotal: $0");
    private final JLabel lblDescuento =
            new JLabel("Descuento aplicado: $0 (0%)");
    private final JLabel lblTotal =
            new JLabel("TOTAL A PAGAR: $0");

    private final JLabel lblResultadoCalculo =
            new JLabel("Ingresa el monto para calcular el descuento.");

    private final String[] pantallas = {
            "conexion", "comidas", "bebidas", "pagar"
    };

    public VentanaPrincipal(
            CalculadoraDescuento calculadora,
            ConexionBD conexionBD,
            List<Producto> productos) {

        this.calculadora = calculadora;
        this.conexionBD = conexionBD;
        this.productos = productos;
        this.cantidades = new int[productos.size()];

        setTitle("Cafeteria - Sistema de pedidos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);

        contenedor.add(crearPanelConexion(), pantallas[0]);
        contenedor.add(crearPanelComidas(), pantallas[1]);
        contenedor.add(crearPanelBebidas(), pantallas[2]);
        contenedor.add(crearPanelPago(), pantallas[3]);

        setContentPane(contenedor);

        probarConexionInicial();
    }

    private JPanel crearPanelBase(String tituloTexto) {

        JPanel panel = new JPanel(new BorderLayout(15, 15));

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel titulo = new JLabel(
                tituloTexto,
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 22));

        panel.add(titulo, BorderLayout.NORTH);

        return panel;
    }

    private void configurarArea(JTextArea area) {

        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Arial", Font.PLAIN, 13));
        area.setBackground(new Color(250, 250, 250));
    }

    private JScrollPane crearScroll(JTextArea area) {
        return new JScrollPane(area);
    }

    private void agregarCampo(
            JPanel panel,
            GridBagConstraints gbc,
            int fila,
            String texto,
            JComponent campo) {

        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0;

        panel.add(new JLabel(texto), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(campo, gbc);
    }

    private JPanel crearPanelConexion() {

        JPanel panel = crearPanelBase(
                "CONEXION A LA BASE DE DATOS"
        );

        JPanel formulario = new JPanel(new GridBagLayout());

        formulario.setBorder(
                BorderFactory.createTitledBorder("Datos de conexion")
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        Dimension campo = new Dimension(350, 32);

        txtUrl.setPreferredSize(campo);
        txtUsuario.setPreferredSize(campo);
        txtPassword.setPreferredSize(campo);

        agregarCampo(formulario, gbc, 0, "URL de conexion:", txtUrl);
        agregarCampo(formulario, gbc, 1, "Usuario:", txtUsuario);
        agregarCampo(formulario, gbc, 2, "Password:", txtPassword);

        JButton btnConectar = new JButton("Conectar y continuar");
        btnConectar.addActionListener(e -> conectar());

        configurarArea(txtResultadoConexion);

        JPanel inferior = new JPanel(new BorderLayout(10, 10));

        inferior.add(btnConectar, BorderLayout.NORTH);
        inferior.add(
                crearScroll(txtResultadoConexion),
                BorderLayout.CENTER
        );

        panel.add(formulario, BorderLayout.CENTER);
        panel.add(inferior, BorderLayout.SOUTH);

        return panel;
    }

    private void probarConexionInicial() {

        String mensaje = conexionBD.probarConexion(
                txtUrl.getText().trim(),
                txtUsuario.getText().trim(),
                new String(txtPassword.getPassword())
        );

        txtResultadoConexion.append(mensaje + "\n");
    }

    private void conectar() {

        String mensaje = conexionBD.probarConexion(
                txtUrl.getText().trim(),
                txtUsuario.getText().trim(),
                new String(txtPassword.getPassword())
        );

        txtResultadoConexion.append(mensaje + "\n");

        if (mensaje.startsWith("Conexion exitosa")) {

            mostrarMensaje(
                    "¡Conexion exitosa!",
                    "La base de datos esta conectada.",
                    true
            );

            mostrarPantalla(pantallas[1]);

        } else {

            mostrarMensaje(
                    "Error de conexion",
                    mensaje,
                    false
            );
        }
    }

    private void mostrarMensaje(
            String titulo,
            String texto,
            boolean exitoso) {

        String color = exitoso ? "#16A34A" : "#DC2626";
        String simbolo = exitoso ? "&#10004;" : "&#10006;";

        JLabel mensaje = new JLabel(
                "<html><div style='text-align:center;'>"
                + "<span style='font-size:42px;color:" + color + ";'>"
                + simbolo + "</span><br><br>"
                + "<b style='font-size:16px;'>" + titulo + "</b><br><br>"
                + texto
                + "</div></html>"
        );

        mensaje.setHorizontalAlignment(SwingConstants.CENTER);

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                titulo,
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void mostrarPantalla(String pantalla) {

        if (pantalla.equals(pantallas[3])) {
            actualizarResumen();
        }

        cardLayout.show(contenedor, pantalla);
    }

    private JPanel crearPanelComidas() {

        JPanel panel = crearPanelProductos(
                "CAFETERIA: SELECCIONA TUS COMIDAS",
                false
        );

        JButton btnContinuar = new JButton("Continuar a bebidas");

        btnContinuar.addActionListener(
                e -> mostrarPantalla(pantallas[2])
        );

        panel.add(btnContinuar, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelBebidas() {

        JPanel panel = crearPanelProductos(
                "CAFETERIA: SELECCIONA TUS BEBIDAS",
                true
        );

        JButton btnRegresar = new JButton("Regresar a comidas");
        JButton btnContinuar = new JButton("Ir a pagar");

        btnRegresar.addActionListener(
                e -> mostrarPantalla(pantallas[1])
        );

        btnContinuar.addActionListener(
                e -> mostrarPantalla(pantallas[3])
        );

        JPanel botones = new JPanel();

        botones.add(btnRegresar);
        botones.add(btnContinuar);

        panel.add(botones, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelProductos(
            String titulo,
            boolean mostrarBebidas) {

        JPanel panel = crearPanelBase(titulo);

        JScrollPane scroll = new JScrollPane(
                crearListaProductos(mostrarBebidas)
        );

        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearListaProductos(boolean mostrarBebidas) {

        JPanel lista = new JPanel();

        lista.setLayout(
                new BoxLayout(lista, BoxLayout.Y_AXIS)
        );

        lista.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        for (int i = 0; i < productos.size(); i++) {

            if ((productos.get(i) instanceof Bebida) != mostrarBebidas) {
                continue;
            }

            final int indice = i;
            Producto producto = productos.get(i);

            JLabel lblNombre = new JLabel(producto.getNombre());

            JLabel lblPrecio = new JLabel(
                    String.format("$%,.0f", producto.getPrecio())
            );

            JTextField txtCantidad = new JTextField(
                    String.valueOf(cantidades[indice]), 3
            );

            txtCantidad.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            txtCantidad.setFont(
                    new Font("Arial", Font.BOLD, 15)
            );

            txtCantidad.setPreferredSize(
                    new Dimension(45, 30)
            );

            txtCantidad.setMinimumSize(
                    new Dimension(45, 30)
            );

            configurarCantidad(txtCantidad, indice);

            lblNombre.setFont(
                    new Font("Arial", Font.BOLD, 16)
            );

            JButton btnMenos = new JButton("-");
            JButton btnMas = new JButton("+");

            btnMenos.addActionListener(e -> {

                int cantidad = cantidades[indice];

                if (cantidad > 0) {
                    txtCantidad.setText(
                            String.valueOf(cantidad - 1)
                    );
                }
            });

            btnMas.addActionListener(e -> {

                int cantidad = cantidades[indice];

                if (cantidad < Integer.MAX_VALUE) {
                    txtCantidad.setText(
                            String.valueOf(cantidad + 1)
                    );
                }
            });

            JPanel informacion = new JPanel();

            informacion.setLayout(
                    new BoxLayout(informacion, BoxLayout.Y_AXIS)
            );

            informacion.add(lblNombre);
            informacion.add(lblPrecio);

            JPanel controles = new JPanel(
                    new FlowLayout(FlowLayout.CENTER, 5, 5)
            );

            controles.add(btnMenos);
            controles.add(txtCantidad);
            controles.add(btnMas);

            JPanel fila = new JPanel(new BorderLayout(10, 5));

            fila.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createEmptyBorder(5, 5, 5, 5),
                            BorderFactory.createLineBorder(Color.LIGHT_GRAY)
                    )
            );

            fila.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 65)
            );

            fila.add(informacion, BorderLayout.CENTER);
            fila.add(controles, BorderLayout.EAST);

            lista.add(fila);
            lista.add(Box.createVerticalStrut(8));
        }

        return lista;
    }

    private void configurarCantidad(
            JTextField campo,
            int indice) {

        AbstractDocument documento =
                (AbstractDocument) campo.getDocument();

        documento.setDocumentFilter(new DocumentFilter() {

            @Override
            public void insertString(
                    FilterBypass fb,
                    int offset,
                    String texto,
                    AttributeSet attr)
                    throws BadLocationException {

                if (texto != null && texto.matches("[0-9]+")) {
                    super.insertString(fb, offset, texto, attr);
                }
            }

            @Override
            public void replace(
                    FilterBypass fb,
                    int offset,
                    int longitud,
                    String texto,
                    AttributeSet attr)
                    throws BadLocationException {

                if (texto == null || texto.isEmpty()
                        || texto.matches("[0-9]+")) {

                    super.replace(
                            fb, offset, longitud, texto, attr
                    );
                }
            }
        });

        campo.getDocument().addDocumentListener(
                new DocumentListener() {

                    private void actualizar() {

                        String texto = campo.getText().trim();

                        if (texto.isEmpty()) {
                            cantidades[indice] = 0;
                            return;
                        }

                        try {

                            long cantidad = Long.parseLong(texto);

                            if (cantidad <= Integer.MAX_VALUE) {
                                cantidades[indice] = (int) cantidad;
                            } else {
                                cantidades[indice] = Integer.MAX_VALUE;

                                campo.setText(
                                        String.valueOf(Integer.MAX_VALUE)
                                );
                            }

                        } catch (NumberFormatException ex) {

                            cantidades[indice] = Integer.MAX_VALUE;

                            campo.setText(
                                    String.valueOf(Integer.MAX_VALUE)
                            );
                        }
                    }

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        actualizar();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        actualizar();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        actualizar();
                    }
                }
        );
    }

    private JPanel crearPanelPago() {

        JPanel panel = crearPanelBase("RESUMEN DE TU PEDIDO");

        JPanel contenido = new JPanel(new BorderLayout(15, 15));

        JSplitPane division = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                crearPanelCalculadora(),
                crearPanelInformacionPedido()
        );

        division.setResizeWeight(0.42);
        division.setDividerLocation(0.42);
        division.setOneTouchExpandable(true);
        division.setBorder(null);

        contenido.add(division, BorderLayout.CENTER);
        contenido.add(crearPanelTotales(), BorderLayout.SOUTH);

        panel.add(contenido, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelCalculadora() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                "Calcular descuento"
                        ),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                )
        );

        JPanel formulario = new JPanel(
                new GridLayout(0, 1, 8, 8)
        );

        formulario.add(new JLabel("Monto total:"));

        txtMonto.setPreferredSize(
                new Dimension(180, 32)
        );

        formulario.add(txtMonto);

        JButton btnCalcular = new JButton("Calcular Descuento");

        btnCalcular.addActionListener(
                e -> calcularDescuento()
        );

        formulario.add(btnCalcular);

        lblResultadoCalculo.setForeground(
                new Color(22, 101, 52)
        );

        lblResultadoCalculo.setVerticalAlignment(
                SwingConstants.TOP
        );

        panel.add(formulario, BorderLayout.NORTH);
        panel.add(lblResultadoCalculo, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelInformacionPedido() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Información de factura"
                )
        );

        configurarArea(txtResumen);

        txtResumen.setFont(
                new Font("Monospaced", Font.PLAIN, 13)
        );

        panel.add(crearScroll(txtResumen), BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelTotales() {

        JPanel panel = new JPanel(new BorderLayout(15, 10));

        panel.setBorder(
                BorderFactory.createTitledBorder("Resumen de pago")
        );

        JPanel valores = new JPanel(
                new GridLayout(1, 3, 15, 5)
        );

        lblSubtotal.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        lblDescuento.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        lblTotal.setFont(
                new Font("Arial", Font.BOLD, 17)
        );

        valores.add(lblSubtotal);
        valores.add(lblDescuento);
        valores.add(lblTotal);

        JButton btnRegresar = new JButton("Regresar");
        JButton btnConfirmar = new JButton("Confirmar pedido");

        btnRegresar.addActionListener(
                e -> mostrarPantalla(pantallas[2])
        );

        btnConfirmar.addActionListener(
                e -> confirmarPedido()
        );

        JPanel botones = new JPanel();

        botones.add(btnRegresar);
        botones.add(btnConfirmar);

        panel.add(valores, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        return panel;
    }

    private void calcularDescuento() {

        try {

            String textoMonto = txtMonto.getText().trim();

            if (textoMonto.isEmpty()) {
                mostrarError("Ingresa el monto total.");
                return;
            }

            double monto = Double.parseDouble(
                    textoMonto.replace(",", ".")
            );

            if (!Double.isFinite(monto) || monto < 0) {
                mostrarError(
                        "Ingresa un monto valido mayor o igual a cero."
                );
                return;
            }

            double totalFinal = calculadora.calcularTotalFinal(monto);
            double descuento = monto - totalFinal;

            int porcentaje = calcularPorcentaje(monto, descuento);

            actualizarTotales(monto);

            lblResultadoCalculo.setText(
                    "<html><b>Calculo realizado correctamente.</b><br><br>"
                    + String.format("Monto ingresado: $%,.2f<br>", monto)
                    + String.format(
                            "Descuento aplicado: $%,.2f (%d%%)<br>",
                            descuento,
                            porcentaje
                    )
                    + String.format("Total final: $%,.2f", totalFinal)
                    + "</html>"
            );

        } catch (NumberFormatException ex) {

            mostrarError("Ingresa un monto numerico valido.");
        }
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Dato invalido",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private int calcularPorcentaje(
            double subtotal,
            double descuento) {

        if (subtotal <= 0 || descuento <= 0) {
            return 0;
        }

        int porcentaje = (int) Math.round(
                (descuento / subtotal) * 100
        );

        return Math.max(1, Math.min(100, porcentaje));
    }

    private double obtenerSubtotalTotal() {

        double subtotal = 0;

        for (int i = 0; i < productos.size(); i++) {
            subtotal += productos.get(i).getPrecio() * cantidades[i];
        }

        return subtotal;
    }

    private void actualizarTotales(double subtotal) {

        double totalFinal = calculadora.calcularTotalFinal(subtotal);
        double descuento = subtotal - totalFinal;

        int porcentaje = calcularPorcentaje(subtotal, descuento);

        lblSubtotal.setText(
                String.format("Subtotal: $%,.0f", subtotal)
        );

        lblDescuento.setText(
                String.format(
                        "Descuento aplicado: $%,.0f (%d%%)",
                        descuento,
                        porcentaje
                )
        );

        lblTotal.setText(
                String.format("TOTAL A PAGAR: $%,.0f", totalFinal)
        );
    }

    private void actualizarResumen() {

        double subtotal = obtenerSubtotalTotal();

        double totalFinal = calculadora.calcularTotalFinal(subtotal);
        double descuento = subtotal - totalFinal;

        int porcentaje = calcularPorcentaje(subtotal, descuento);

        int totalProductos = 0;

        StringBuilder resumen = new StringBuilder(
                "DETALLE DEL PEDIDO\n\n"
        );

        for (int i = 0; i < productos.size(); i++) {

            if (cantidades[i] > 0) {

                Producto producto = productos.get(i);

                double importe =
                        producto.getPrecio() * cantidades[i];

                totalProductos += cantidades[i];

                resumen.append(producto.getNombre())
                        .append(" x ")
                        .append(cantidades[i])
                        .append(" = $")
                        .append(String.format("%,.0f", importe))
                        .append("\n\n");
            }
        }

        if (totalProductos == 0) {
            resumen.append("No has seleccionado productos.\n");
        }

        resumen.append("\nTOTAL DE PRODUCTOS: ")
                .append(totalProductos)
                .append(totalProductos == 1 ? " unidad" : " unidades");

        resumen.append("\n\nSUBTOTAL: $")
                .append(String.format("%,.0f", subtotal));

        resumen.append("\nDESCUENTO APLICADO: $")
                .append(String.format("%,.0f", descuento))
                .append(" (")
                .append(porcentaje)
                .append("%)");

        resumen.append("\nTOTAL A PAGAR: $")
                .append(String.format("%,.0f", totalFinal));

        txtResumen.setText(resumen.toString());

        txtMonto.setText(String.format("%.0f", subtotal));

        actualizarTotales(subtotal);

        lblResultadoCalculo.setText(
                "El monto del pedido se ha cargado automaticamente."
        );
    }

    private void confirmarPedido() {

        if (obtenerSubtotalTotal() <= 0) {
            mostrarError("Debes seleccionar al menos un producto.");
            return;
        }

        actualizarResumen();

        mostrarMensaje(
                "¡Pedido confirmado!",
                "Gracias por tu compra.",
                true
        );

        System.exit(0);
    }
}