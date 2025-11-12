package controlador;

import TDAs.Lista;
import Modelo.Ropa;
import Vista.VentanaInventario;
import util.DialogHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.regex.Pattern;

public class ControladorInventario {
    private VentanaInventario vista;
    private Lista listaRopa;

    public ControladorInventario(VentanaInventario vista) {
        this.vista = vista;
        this.listaRopa = new Lista();

        // Conectar eventos
        vista.btnAgregar.addActionListener(e -> agregarRopa());
        vista.btnEliminar.addActionListener(e -> eliminarRopa());
        vista.btnActualizar.addActionListener(e -> actualizarRopa());
        
        // Buscar el botón de búsqueda de forma segura
        encontrarYBindearyBuscar();
        
        // Agregar búsqueda en tiempo real
        vista.txtBusqueda.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                buscarRopa();
            }
        });
        
        // Agregar datos de ejemplo
        agregarDatosEjemplo();
        actualizarTabla();
    }

    // Método simplificado usando DialogHelper
    private void mostrarMensaje(String mensaje, String titulo, int tipoMensaje) {
        DialogHelper.mostrarMensaje(vista, mensaje, titulo, tipoMensaje);
    }

    // Método simplificado usando DialogHelper
    private int mostrarConfirmacion(String mensaje, String titulo) {
        return DialogHelper.mostrarConfirmacion(vista, mensaje, titulo);
    }

    private void encontrarYBindearyBuscar() {
        // Buscar recursivamente el botón de búsqueda en el panel
        Component[] components = vista.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JButton buscarBtn = encontrarBotonBuscar((JPanel) comp);
                if (buscarBtn != null) {
                    buscarBtn.addActionListener(e -> buscarRopa());
                    break;
                }
            }
        }
    }

    private JButton encontrarBotonBuscar(JPanel panel) {
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                if ("Buscar".equals(btn.getText())) {
                    return btn;
                }
            } else if (comp instanceof JPanel) {
                JButton btn = encontrarBotonBuscar((JPanel) comp);
                if (btn != null) {
                    return btn;
                }
            }
        }
        return null;
    }

    private void agregarRopa() {
        try {
            String codigo = vista.txtCodigo.getText().trim();
            String prenda = vista.txtPrenda.getText().trim();
            String talla = vista.txtTalla.getText().trim();
            String color = vista.txtColor.getText().trim();
            String precioStr = vista.txtPrecio.getText().trim();
            String cantidadStr = vista.txtCantidad.getText().trim();

            // Validaciones
            if (codigo.isEmpty() || prenda.isEmpty() || talla.isEmpty() || color.isEmpty() || 
                precioStr.isEmpty() || cantidadStr.isEmpty()) {
                mostrarMensaje("Todos los campos deben estar llenos.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar que el código no se repita
            if (codigoExiste(codigo)) {
                mostrarMensaje("El código ya existe. Use un código diferente.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar prenda (solo letras y espacios)
            if (!Pattern.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", prenda)) {
                mostrarMensaje("La prenda solo puede contener letras y espacios.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar color (solo letras)
            if (!Pattern.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", color)) {
                mostrarMensaje("El color solo puede contener letras.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar talla (números del 0 al 100)
            try {
                int tallaNum = Integer.parseInt(talla);
                if (tallaNum < 0 || tallaNum > 100) {
                    mostrarMensaje("La talla debe ser un número entre 0 y 100.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarMensaje("La talla debe ser un número válido entre 0 y 100.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar precio (solo números)
            double precio;
            try {
                precio = Double.parseDouble(precioStr);
                if (precio <= 0) {
                    mostrarMensaje("El precio debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarMensaje("El precio debe ser un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar cantidad (solo números)
            int cantidad;
            try {
                cantidad = Integer.parseInt(cantidadStr);
                if (cantidad <= 0) {
                    mostrarMensaje("La cantidad debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarMensaje("La cantidad debe ser un número entero válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Ropa nueva = new Ropa(codigo, prenda, talla, color, precio, cantidad);
            listaRopa.insertarFinal(nueva);
            
            limpiarCampos();
            actualizarTabla();
            mostrarMensaje("Prenda agregada al inventario.", "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            mostrarMensaje("Error al agregar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean codigoExiste(String codigo) {
        if (!listaRopa.esVacia()) {
            java.util.List<Object> elementos = listaRopa.getElementos();
            for (Object elemento : elementos) {
                Ropa ropa = (Ropa) elemento;
                if (ropa.getCodigo().equalsIgnoreCase(codigo)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void eliminarRopa() {
        if (listaRopa.esVacia()) {
            mostrarMensaje("No hay prendas para eliminar.", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = mostrarConfirmacion("¿Eliminar la última prenda agregada?", "Confirmar Eliminación");
            
        if (confirm == JOptionPane.YES_OPTION) {
            listaRopa.eliminarAlFinal();
            actualizarTabla();
            mostrarMensaje("Prenda eliminada del inventario.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void actualizarRopa() {
        mostrarMensaje("Funcionalidad de actualización en desarrollo.", "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    private void buscarRopa() {
        String busqueda = vista.txtBusqueda.getText().trim().toLowerCase();
        
        if (busqueda.isEmpty()) {
            actualizarTabla(); // Mostrar todos si la búsqueda está vacía
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        modelo.setRowCount(0); // Limpiar tabla

        if (!listaRopa.esVacia()) {
            java.util.List<Object> elementos = listaRopa.getElementos();
            for (Object elemento : elementos) {
                Ropa ropa = (Ropa) elemento;
                
                // Buscar en código y nombre de prenda
                if (ropa.getCodigo().toLowerCase().contains(busqueda) || 
                    ropa.getTipo().toLowerCase().contains(busqueda)) {
                    
                    modelo.addRow(new Object[]{
                        ropa.getCodigo(),
                        ropa.getTipo(),
                        ropa.getTalla(),
                        ropa.getColor(),
                        ropa.getPrecio(),
                        ropa.getCantidad()
                    });
                }
            }
        }
        
        if (modelo.getRowCount() == 0) {
            mostrarMensaje("No se encontraron prendas con: " + busqueda, "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void actualizarTabla() {
        DefaultTableModel modelo = (DefaultTableModel) vista.tablaInventario.getModel();
        modelo.setRowCount(0); // Limpiar tabla

        if (!listaRopa.esVacia()) {
            java.util.List<Object> elementos = listaRopa.getElementos();
            for (Object elemento : elementos) {
                Ropa ropa = (Ropa) elemento;
                modelo.addRow(new Object[]{
                    ropa.getCodigo(),
                    ropa.getTipo(),
                    ropa.getTalla(),
                    ropa.getColor(),
                    ropa.getPrecio(),
                    ropa.getCantidad()
                });
            }
        }
    }

    private void limpiarCampos() {
        vista.txtCodigo.setText("");
        vista.txtPrenda.setText("");
        vista.txtTalla.setText("");
        vista.txtColor.setText("");
        vista.txtPrecio.setText("");
        vista.txtCantidad.setText("");
    }

    private void agregarDatosEjemplo() {
        listaRopa.insertarFinal(new Ropa("ROP001", "Camiseta", "38", "Azul", 25.00, 50));
        listaRopa.insertarFinal(new Ropa("ROP002", "Pantalón", "32", "Negro", 45.00, 30));
        listaRopa.insertarFinal(new Ropa("ROP003", "Vestido", "36", "Rojo", 60.00, 20));
    }

    public Lista getListaRopa() {
        return listaRopa;
    }

    // Método para obtener ropa por código
    public Ropa obtenerRopaPorCodigo(String codigo) {
        if (!listaRopa.esVacia()) {
            java.util.List<Object> elementos = listaRopa.getElementos();
            for (Object elemento : elementos) {
                Ropa ropa = (Ropa) elemento;
                if (ropa.getCodigo().equals(codigo)) {
                    return ropa;
                }
            }
        }
        return null;
    }

    // Método para actualizar la cantidad de una prenda
    public boolean actualizarCantidadRopa(String codigo, int cantidadVendida) {
        if (!listaRopa.esVacia()) {
            java.util.List<Object> elementos = listaRopa.getElementos();
            for (Object elemento : elementos) {
                Ropa ropa = (Ropa) elemento;
                if (ropa.getCodigo().equals(codigo)) {
                    int nuevaCantidad = ropa.getCantidad() - cantidadVendida;
                    if (nuevaCantidad >= 0) {
                        ropa.setCantidad(nuevaCantidad);
                        actualizarTabla(); // Actualizar la tabla para reflejar el cambio
                        return true;
                    } else {
                        mostrarMensaje("No hay suficiente stock para " + ropa.getTipo(), "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                        return false;
                    }
                }
            }
        }
        return false;
    }
}