package Vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaInventario extends JPanel {
    private DefaultTableModel modeloTabla;
    public JTable tablaInventario;
    public JTextField txtCodigo, txtPrenda, txtTalla, txtColor, txtPrecio, txtCantidad, txtBusqueda;
    public JButton btnAgregar, btnEliminar, btnActualizar;
    
    public VentanaInventario() {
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
        JLabel lblTitulo = new JLabel("Gestión de Inventario", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        add(lblTitulo, BorderLayout.NORTH);
        
        // Panel principal dividido
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setBackground(new Color(45, 45, 45));
        
        // Panel izquierdo - Formulario
        JPanel panelFormulario = crearPanelFormulario();
        
        // Panel derecho - Tabla y búsqueda
        JPanel panelTabla = crearPanelTabla();
        
        splitPane.setLeftComponent(panelFormulario);
        splitPane.setRightComponent(panelTabla);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)), 
            "Formulario de Prenda",
            0, 0, new Font("Arial", Font.BOLD, 12), Color.WHITE
        ));
        panel.setBackground(new Color(60, 63, 65));
        
        // Panel para cada campo
        JPanel panelCodigo = crearPanelCampo("Código:", txtCodigo = new JTextField(15));
        JPanel panelPrenda = crearPanelCampo("Prenda:", txtPrenda = new JTextField(15));
        JPanel panelTalla = crearPanelCampo("Talla:", txtTalla = new JTextField(15));
        JPanel panelColor = crearPanelCampo("Color:", txtColor = new JTextField(15));
        JPanel panelPrecio = crearPanelCampo("Precio:", txtPrecio = new JTextField(15));
        JPanel panelCantidad = crearPanelCampo("Cantidad:", txtCantidad = new JTextField(15));
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.setBackground(new Color(60, 63, 65));
        btnAgregar = new JButton("Agregar");
        btnEliminar = new JButton("Eliminar");
        btnActualizar = new JButton("Actualizar");
        
        configurarBotonOscuro(btnAgregar);
        configurarBotonOscuro(btnEliminar);
        configurarBotonOscuro(btnActualizar);
        
        panelBotones.add(btnAgregar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnActualizar);
        
        // Agregar todos los paneles al panel principal
        panel.add(panelCodigo);
        panel.add(panelPrenda);
        panel.add(panelTalla);
        panel.add(panelColor);
        panel.add(panelPrecio);
        panel.add(panelCantidad);
        panel.add(Box.createVerticalStrut(20)); // Espacio
        panel.add(panelBotones);
        
        return panel;
    }
    
    private JPanel crearPanelCampo(String label, JTextField textField) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(new Color(60, 63, 65));
        
        JLabel lbl = new JLabel(label);
        lbl.setForeground(Color.WHITE);
        
        textField.setBackground(new Color(45, 45, 45));
        textField.setForeground(Color.WHITE);
        textField.setCaretColor(Color.WHITE);
        textField.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        
        panel.add(lbl);
        panel.add(textField);
        
        return panel;
    }
    
    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(45, 45, 45));
        
        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.setBackground(new Color(45, 45, 45));
        
        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setForeground(Color.WHITE);
        panelBusqueda.add(lblBuscar);
        
        txtBusqueda = new JTextField(20);
        txtBusqueda.setBackground(new Color(60, 63, 65));
        txtBusqueda.setForeground(Color.WHITE);
        txtBusqueda.setCaretColor(Color.WHITE);
        txtBusqueda.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        panelBusqueda.add(txtBusqueda);
        
        JButton btnBuscar = new JButton("Buscar");
        configurarBotonOscuro(btnBuscar);
        panelBusqueda.add(btnBuscar);
        
        // Tabla
        String[] columnas = {"Código", "Prenda", "Talla", "Color", "Precio", "Cantidad"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaInventario = new JTable(modeloTabla);
        tablaInventario.setBackground(new Color(60, 63, 65));
        tablaInventario.setForeground(Color.WHITE);
        tablaInventario.setGridColor(new Color(80, 80, 80));
        tablaInventario.setSelectionBackground(new Color(0, 122, 204));
        tablaInventario.setSelectionForeground(Color.WHITE);
        tablaInventario.getTableHeader().setBackground(new Color(77, 77, 77));
        tablaInventario.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollTabla = new JScrollPane(tablaInventario);
        scrollTabla.getViewport().setBackground(new Color(60, 63, 65));
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));
        
        // Agregar algunos datos de ejemplo para la vista
        agregarDatosEjemplo();
        
        panel.add(panelBusqueda, BorderLayout.NORTH);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void agregarDatosEjemplo() {
        modeloTabla.addRow(new Object[]{"ROP001", "Camiseta", "M", "Azul", "25.00", "50"});
        modeloTabla.addRow(new Object[]{"ROP002", "Pantalón", "32", "Negro", "45.00", "30"});
        modeloTabla.addRow(new Object[]{"ROP003", "Vestido", "S", "Rojo", "60.00", "20"});
    }
    
    private void configurarBotonOscuro(JButton boton) {
        boton.setBackground(new Color(77, 77, 77));
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        boton.setFocusPainted(false);
    }
}