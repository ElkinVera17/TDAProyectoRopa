package Vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaVentas extends JPanel {
	public JComboBox<String> comboProductos;
	public JSpinner spinnerCantidad;
	public JButton btnRegistrarVenta, btnAnularVenta;
	public JTable tablaVentas;
    private DefaultTableModel modeloTablaVentas;
    
    public VentanaVentas() {
        configurarColoresOscuros();
        inicializarComponentes();
    }
    
    private void configurarColoresOscuros() {
        setBackground(new Color(45, 45, 45));
        setForeground(Color.WHITE);
    }
    
    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Título
        JLabel lblTitulo = new JLabel("Registro de Ventas", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        add(lblTitulo, BorderLayout.NORTH);
        
        // Panel superior para registro de ventas
        JPanel panelRegistro = crearPanelRegistro();
        
        // Panel inferior para historial de ventas
        JPanel panelHistorial = crearPanelHistorial();
        
        // Dividir la ventana
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(150);
        splitPane.setBackground(new Color(45, 45, 45));
        
        splitPane.setTopComponent(panelRegistro);
        splitPane.setBottomComponent(panelHistorial);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel crearPanelRegistro() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)), 
            "Registrar Venta",
            0, 0, new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));
        panel.setBackground(new Color(60, 63, 65));
        
        // Producto
        JPanel panelProducto = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelProducto.setBackground(new Color(60, 63, 65));
        JLabel lblProducto = new JLabel("Producto:");
        lblProducto.setForeground(Color.WHITE);
        panelProducto.add(lblProducto);
        
        comboProductos = new JComboBox<>();
        comboProductos.setPreferredSize(new Dimension(200, 25));
        comboProductos.setBackground(new Color(60, 63, 65));
        comboProductos.setForeground(Color.WHITE);
        // Agregar algunos productos de ejemplo
        comboProductos.addItem("ROP001 - Camiseta Azul M");
        comboProductos.addItem("ROP002 - Pantalón Negro 32");
        comboProductos.addItem("ROP003 - Vestido Rojo S");
        panelProducto.add(comboProductos);
        
        // Cantidad
        JPanel panelCantidad = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCantidad.setBackground(new Color(60, 63, 65));
        JLabel lblCantidad = new JLabel("Cantidad:");
        lblCantidad.setForeground(Color.WHITE);
        panelCantidad.add(lblCantidad);
        
        spinnerCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        spinnerCantidad.setPreferredSize(new Dimension(60, 25));
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinnerCantidad.getEditor();
        editor.getTextField().setBackground(new Color(60, 63, 65));
        editor.getTextField().setForeground(Color.WHITE);
        editor.getTextField().setCaretColor(Color.WHITE);
        editor.getTextField().setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        panelCantidad.add(spinnerCantidad);
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.setBackground(new Color(60, 63, 65));
        btnRegistrarVenta = new JButton("Registrar Venta");
        btnAnularVenta = new JButton("Anular Última Venta");
        
        configurarBotonOscuro(btnRegistrarVenta);
        configurarBotonOscuro(btnAnularVenta);
        
        panelBotones.add(btnRegistrarVenta);
        panelBotones.add(btnAnularVenta);
        
        // Agregar al panel principal
        panel.add(panelProducto);
        panel.add(panelCantidad);
        panel.add(panelBotones);
        
        return panel;
    }
    
    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)), 
            "Historial de Ventas",
            0, 0, new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));
        panel.setBackground(new Color(45, 45, 45));
        
        String[] columnas = {"ID Venta", "Código Producto", "Producto", "Cantidad", "Precio Unitario", "Total", "Fecha"};
        modeloTablaVentas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaVentas = new JTable(modeloTablaVentas);
        tablaVentas.setBackground(new Color(60, 63, 65));
        tablaVentas.setForeground(Color.WHITE);
        tablaVentas.setGridColor(new Color(80, 80, 80));
        tablaVentas.setSelectionBackground(new Color(0, 122, 204));
        tablaVentas.setSelectionForeground(Color.WHITE);
        tablaVentas.getTableHeader().setBackground(new Color(77, 77, 77));
        tablaVentas.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollTabla = new JScrollPane(tablaVentas);
        scrollTabla.getViewport().setBackground(new Color(60, 63, 65));
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        
        // Agregar algunos datos de ejemplo
        agregarVentasEjemplo();
        
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void agregarVentasEjemplo() {
        modeloTablaVentas.addRow(new Object[]{"V001", "ROP001", "Camiseta Azul M", "2", "25.00", "50.00", "2024-01-15"});
        modeloTablaVentas.addRow(new Object[]{"V002", "ROP002", "Pantalón Negro 32", "1", "45.00", "45.00", "2024-01-15"});
    }
    
    private void configurarBotonOscuro(JButton boton) {
        boton.setBackground(new Color(77, 77, 77));
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        boton.setFocusPainted(false);
    }
}