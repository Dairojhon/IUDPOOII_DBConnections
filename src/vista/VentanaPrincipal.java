package vista;

import data.ConexionBD;
import data.ProductoDAO;
import modelo.Bebida;
import modelo.CalculadoraDescuento;
import modelo.Comida;
import modelo.Producto;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Ventana principal. Flujo:
 *   1. El usuario inicia sesion en la base de datos (usuario y contrasena).
 *   2. Solo con la sesion iniciada se habilita agregar productos y calcular.
 *   3. El total se calcula marcando productos de la tabla; el precio de cada
 *      uno se consulta en la base de datos.
 * Recibe sus dependencias: no conoce reglas de descuento ni SQL concretos.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color COLOR_EXITO = new Color(0, 128, 0);
    private static final Color COLOR_ERROR = new Color(200, 0, 0);

    /** Motor de base de datos con su URL de ejemplo. */
    private record Motor(String nombre, String url) {
        @Override
        public String toString() {
            return nombre;
        }
    }

    private static final Motor[] MOTORES = {
            new Motor("SQL Server", ConexionBD.URL_SQLSERVER),
            new Motor("MySQL", ConexionBD.URL_MYSQL)
    };

    private final transient CalculadoraDescuento calculadora;
    private final transient ConexionBD conexionBD;
    private final transient ProductoDAO productoDAO;
    private final ProductosTableModel modeloTabla = new ProductosTableModel();

    // Sesion
    private final JComboBox<Motor> cmbMotor = new JComboBox<>(MOTORES);
    private final JTextField txtUrl = new JTextField(ConexionBD.URL_POR_DEFECTO, 38);
    private final JTextField txtUser = new JTextField(12);
    private final JPasswordField txtPassword = new JPasswordField(12);
    private final JButton btnSesion = new JButton("Iniciar sesión");
    private final JLabel lblEstado = new JLabel();

    // Tabla de productos
    private final JTable tabla = new JTable(modeloTabla);
    private final JButton btnRecargar = new JButton("Actualizar lista");

    // Agregar producto
    private final JPanel panelAgregar = new JPanel(new GridLayout(5, 2, 6, 6));
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"Bebida", "Comida"});
    private final JTextField txtNombre = new JTextField(15);
    private final JTextField txtPrecio = new JTextField(15);
    private final JTextField txtMililitros = new JTextField(15);
    private final JCheckBox chkVegetariana = new JCheckBox("Es vegetariana");
    private final CardLayout cartasExtra = new CardLayout();
    private final JPanel panelExtra = new JPanel(cartasExtra);
    private final JLabel lblExtra = new JLabel("Mililitros:");
    private final JButton btnAgregar = new JButton("Agregar producto");

    // Calculo y mensajes
    private final JButton btnCalcular = new JButton("Calcular total");
    private final JButton btnLimpiar = new JButton("Limpiar mensajes");
    private final JTextArea txtResultado = new JTextArea(9, 34);

    public VentanaPrincipal(CalculadoraDescuento calculadora, ConexionBD conexionBD, ProductoDAO productoDAO) {
        this.calculadora = calculadora;
        this.conexionBD = conexionBD;
        this.productoDAO = productoDAO;

        setTitle("DBConnections - Productos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearPanelSesion(), BorderLayout.NORTH);
        add(crearPanelTabla(), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);

        actualizarEstadoSesion();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // Construccion de la interfaz
    // ------------------------------------------------------------------

    private JPanel crearPanelSesion() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Sesión en la base de datos"));

        cmbMotor.addActionListener(e -> txtUrl.setText(((Motor) cmbMotor.getSelectedItem()).url()));
        btnSesion.addActionListener(e -> alternarSesion());
        getRootPane().setDefaultButton(btnSesion);

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(new JLabel("Motor:"));
        fila1.add(cmbMotor);
        fila1.add(new JLabel("URL:"));
        fila1.add(txtUrl);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila2.add(new JLabel("Usuario:"));
        fila2.add(txtUser);
        fila2.add(new JLabel("Contraseña:"));
        fila2.add(txtPassword);
        fila2.add(btnSesion);
        fila2.add(lblEstado);

        fila1.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila2.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(fila1);
        panel.add(fila2);
        return panel;
    }

    private JPanel crearPanelTabla() {
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        tabla.getColumnModel().getColumn(5).setMaxWidth(80);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(760, 190));
        scroll.setBorder(BorderFactory.createTitledBorder("Productos (marque los que desea calcular)"));

        btnRecargar.addActionListener(e -> cargarProductos());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pie.add(btnRecargar);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        panel.add(crearPanelAgregar());
        panel.add(crearPanelCalculo());
        return panel;
    }

    private JPanel crearPanelAgregar() {
        panelAgregar.setBorder(BorderFactory.createTitledBorder("Agregar producto (requiere sesión)"));

        panelExtra.add(txtMililitros, "Bebida");
        panelExtra.add(chkVegetariana, "Comida");
        cmbTipo.addActionListener(e -> cambiarTipoProducto());
        btnAgregar.addActionListener(e -> agregarProducto());

        panelAgregar.add(new JLabel("Tipo:"));
        panelAgregar.add(cmbTipo);
        panelAgregar.add(new JLabel("Nombre:"));
        panelAgregar.add(txtNombre);
        panelAgregar.add(new JLabel("Precio ($):"));
        panelAgregar.add(txtPrecio);
        panelAgregar.add(lblExtra);
        panelAgregar.add(panelExtra);
        panelAgregar.add(new JLabel());
        panelAgregar.add(btnAgregar);
        return panelAgregar;
    }

    private JPanel crearPanelCalculo() {
        btnCalcular.addActionListener(e -> calcularTotal());
        btnLimpiar.addActionListener(e -> txtResultado.setText(""));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnCalcular);
        botones.add(btnLimpiar);

        txtResultado.setEditable(false);
        txtResultado.setLineWrap(true);
        txtResultado.setWrapStyleWord(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Cálculo del total y mensajes"));
        panel.add(botones, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtResultado), BorderLayout.CENTER);
        return panel;
    }

    // ------------------------------------------------------------------
    // Sesion
    // ------------------------------------------------------------------

    private void alternarSesion() {
        if (conexionBD.estaAutenticado()) {
            conexionBD.cerrarSesion();
            modeloTabla.limpiar();
            registrar("Sesión cerrada.");
        } else {
            iniciarSesion();
        }
        actualizarEstadoSesion();
    }

    private void iniciarSesion() {
        try {
            conexionBD.iniciarSesion(txtUrl.getText(), txtUser.getText(),
                    new String(txtPassword.getPassword()));
            registrar("Sesión iniciada como " + conexionBD.getUsuario() + ".");
            cargarProductos();
        } catch (IllegalArgumentException ex) {
            registrar(ex.getMessage());
        } catch (SQLException ex) {
            registrar("ERROR de conexión: " + ex.getMessage());
        }
    }

    /** Habilita o bloquea todo lo que necesita sesion segun el estado actual. */
    private void actualizarEstadoSesion() {
        boolean activa = conexionBD.estaAutenticado();

        btnSesion.setText(activa ? "Cerrar sesión" : "Iniciar sesión");
        cmbMotor.setEnabled(!activa);
        txtUrl.setEnabled(!activa);
        txtUser.setEnabled(!activa);
        txtPassword.setEnabled(!activa);

        habilitar(panelAgregar, activa);
        tabla.setEnabled(activa);
        btnRecargar.setEnabled(activa);
        btnCalcular.setEnabled(activa);

        if (activa) {
            lblEstado.setText("Sesión iniciada como " + conexionBD.getUsuario());
            lblEstado.setForeground(COLOR_EXITO);
        } else {
            lblEstado.setText("Sin sesión: inicie sesión para agregar y calcular");
            lblEstado.setForeground(COLOR_ERROR);
        }
    }

    private void habilitar(Container contenedor, boolean habilitado) {
        contenedor.setEnabled(habilitado);
        for (Component componente : contenedor.getComponents()) {
            if (componente instanceof Container hijo) {
                habilitar(hijo, habilitado);
            } else {
                componente.setEnabled(habilitado);
            }
        }
    }

    // ------------------------------------------------------------------
    // Productos
    // ------------------------------------------------------------------

    private void cargarProductos() {
        try {
            modeloTabla.setProductos(productoDAO.listar());
        } catch (SQLException ex) {
            registrar("ERROR al cargar los productos: " + ex.getMessage());
        } catch (IllegalStateException ex) {
            registrar(ex.getMessage());
        }
    }

    private void cambiarTipoProducto() {
        String tipo = (String) cmbTipo.getSelectedItem();
        cartasExtra.show(panelExtra, tipo);
        lblExtra.setText("Bebida".equals(tipo) ? "Mililitros:" : "Opción:");
    }

    private void agregarProducto() {
        if (!conexionBD.estaAutenticado()) {
            registrar("Debe iniciar sesión en la base de datos para agregar productos.");
            return;
        }
        try {
            Producto producto = construirProductoDelFormulario();
            productoDAO.insertar(producto);
            registrar("Producto agregado: " + producto.descripcion());
            limpiarFormulario();
            cargarProductos();
        } catch (NumberFormatException ex) {
            registrar("Precio o mililitros inválidos: escriba números, por ejemplo 2.50 y 350.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            registrar(ex.getMessage());
        } catch (SQLException ex) {
            registrar("ERROR al guardar el producto: " + ex.getMessage());
        }
    }

    /** Las clases del modelo validan los datos y lanzan IllegalArgumentException si son invalidos. */
    private Producto construirProductoDelFormulario() {
        String nombre = txtNombre.getText().trim();
        double precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));

        if ("Bebida".equals(cmbTipo.getSelectedItem())) {
            int mililitros = Integer.parseInt(txtMililitros.getText().trim());
            return new Bebida(nombre, precio, mililitros);
        }
        return new Comida(nombre, precio, chkVegetariana.isSelected());
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtPrecio.setText("");
        txtMililitros.setText("");
        chkVegetariana.setSelected(false);
        txtNombre.requestFocusInWindow();
    }

    // ------------------------------------------------------------------
    // Calculo
    // ------------------------------------------------------------------

    /**
     * 1. Toma los productos marcados, 2. consulta su precio actual en la base
     * de datos, 3. suma precio x cantidad, 4. aplica la regla de descuento.
     */
    private void calcularTotal() {
        if (!conexionBD.estaAutenticado()) {
            registrar("Debe iniciar sesión en la base de datos para calcular.");
            return;
        }
        if (tabla.isEditing()) {
            tabla.getCellEditor().stopCellEditing(); // confirma una cantidad a medio escribir
        }

        List<ProductosTableModel.Seleccion> seleccion = modeloTabla.getSeleccionados();
        if (seleccion.isEmpty()) {
            registrar("Marque al menos un producto de la tabla.");
            return;
        }

        try {
            List<Integer> ids = seleccion.stream().map(s -> s.producto().getId()).toList();
            Map<Integer, Double> precios = productoDAO.obtenerPrecios(ids);

            double subtotal = 0;
            StringBuilder detalle = new StringBuilder();
            for (ProductosTableModel.Seleccion s : seleccion) {
                Double precio = precios.get(s.producto().getId());
                if (precio == null) {
                    detalle.append(String.format("  (!) %s ya no existe en la base de datos; se omite.\n",
                            s.producto().getNombre()));
                    continue;
                }
                double lineaTotal = precio * s.cantidad();
                subtotal += lineaTotal;
                detalle.append(String.format("  %d x %s ($%.2f) = $%.2f\n",
                        s.cantidad(), s.producto().getNombre(), precio, lineaTotal));
            }

            double total = calculadora.calcularTotalFinal(subtotal);
            registrar(detalle + String.format("Subtotal: $%.2f -> Total final: $%.2f (ahorro: $%.2f)",
                    subtotal, total, subtotal - total));

            cargarProductos(); // deja la tabla con los precios actuales
        } catch (SQLException ex) {
            registrar("ERROR al consultar los precios: " + ex.getMessage());
        }
    }

    private void registrar(String mensaje) {
        txtResultado.append(mensaje + "\n");
        txtResultado.setCaretPosition(txtResultado.getDocument().getLength());
    }
}
