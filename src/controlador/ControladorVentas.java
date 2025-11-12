package controlador;

import TDAs.Pila;
import Modelo.Venta;
import Modelo.Ropa;
import Vista.VentanaVentas;
import util.DialogHelper; // Importar la clase utilitaria

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;

public class ControladorVentas {
    private VentanaVentas vista;
    private Pila pilaVentas;
    private ControladorInventario controladorInventario;

    public ControladorVentas(VentanaVentas vista) {
        this.vista = vista;
        this.pilaVentas = new Pila();

        // Conectar eventos
        vista.btnRegistrarVenta.addActionListener(e -> registrarVenta());
        vista.btnAnularVenta.addActionListener(e -> anularVenta());
        
        // Actualizar tabla inicial y cargar productos del inventario
        actualizarComboProductos();
        actualizarTablaVentas();
    }

    // Método para establecer la referencia al controlador de inventario
    public void setControladorInventario(ControladorInventario controladorInventario) {
        this.controladorInventario = controladorInventario;
        actualizarComboProductos();
    }

    private void actualizarComboProductos() {
        vista.comboProductos.removeAllItems();
        
        if (controladorInventario != null && !controladorInventario.getListaRopa().esVacia()) {
            java.util.List<Object> elementos = controladorInventario.getListaRopa().getElementos();
            for (Object elemento : elementos) {
                Ropa ropa = (Ropa) elemento;
                if (ropa.getCantidad() > 0) { // Solo mostrar productos con stock
                    vista.comboProductos.addItem(ropa.getCodigo() + " - " + ropa.getTipo() + 
                        " " + ropa.getColor() + " Talla " + ropa.getTalla() + 
                        " - $" + ropa.getPrecio() + " - Stock: " + ropa.getCantidad());
                }
            }
        }
        
        if (vista.comboProductos.getItemCount() == 0) {
            vista.comboProductos.addItem("No hay productos disponibles");
        }
    }

    private void registrarVenta() {
        try {
            String productoSeleccionado = (String) vista.comboProductos.getSelectedItem();
            int cantidad = (int) vista.spinnerCantidad.getValue();

            if (productoSeleccionado == null || productoSeleccionado.isEmpty() || 
                productoSeleccionado.equals("No hay productos disponibles")) {
                DialogHelper.mostrarMensaje(vista, "Seleccione un producto válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (cantidad <= 0) {
                DialogHelper.mostrarMensaje(vista, "La cantidad debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Extraer código del producto del string seleccionado
            String codigoProducto = productoSeleccionado.split(" - ")[0];
            
            // Verificar stock disponible
            Ropa ropa = controladorInventario.obtenerRopaPorCodigo(codigoProducto);
            if (ropa == null) {
                DialogHelper.mostrarMensaje(vista, "Producto no encontrado en el inventario.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (ropa.getCantidad() < cantidad) {
                DialogHelper.mostrarMensaje(vista, 
                    "Stock insuficiente. Stock disponible: " + ropa.getCantidad(), 
                    "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Actualizar cantidad en inventario
            ropa.setCantidad(ropa.getCantidad() - cantidad);

            String idVenta = "V" + System.currentTimeMillis();
            Venta nueva = new Venta(idVenta, productoSeleccionado, cantidad, LocalDate.now(), ropa.getPrecio());
            pilaVentas.Push(nueva);

            actualizarTablaVentas();
            actualizarComboProductos(); // Actualizar combo con nuevos stocks
            
            DialogHelper.mostrarMensaje(vista, 
                "Venta registrada correctamente.\nID: " + idVenta + 
                "\nProducto: " + ropa.getTipo() + 
                "\nCantidad: " + cantidad + 
                "\nTotal: $" + (ropa.getPrecio() * cantidad), 
                "Venta Exitosa", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            DialogHelper.mostrarMensaje(vista, "Error al registrar venta: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void anularVenta() {
        try {
            if (pilaVentas.pilaVacia()) {
                DialogHelper.mostrarMensaje(vista, "No hay ventas para anular.", "Información", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int confirm = DialogHelper.mostrarConfirmacion(vista, 
                "¿Anular la última venta registrada?", "Confirmar Anulación");
                
            if (confirm == JOptionPane.YES_OPTION) {
                Venta ventaAnulada = (Venta) pilaVentas.Pop();
                
                // Restaurar stock en inventario
                String codigoProducto = ventaAnulada.getProducto().split(" - ")[0];
                Ropa ropa = controladorInventario.obtenerRopaPorCodigo(codigoProducto);
                if (ropa != null) {
                    ropa.setCantidad(ropa.getCantidad() + ventaAnulada.getCantidad());
                }
                
                actualizarTablaVentas();
                actualizarComboProductos();
                DialogHelper.mostrarMensaje(vista, "Venta anulada:\n" + ventaAnulada.toString(), 
                    "Venta Anulada", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception e) {
            DialogHelper.mostrarMensaje(vista, "Error al anular venta: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarTablaVentas() {
        DefaultTableModel modelo = (DefaultTableModel) vista.tablaVentas.getModel();
        modelo.setRowCount(0); // Limpiar tabla

        if (!pilaVentas.pilaVacia()) {
            java.util.List<Object> elementos = pilaVentas.getElementosEnOrden();
            for (Object elemento : elementos) {
                Venta venta = (Venta) elemento;
                String[] partesProducto = venta.getProducto().split(" - ");
                String codigoProducto = partesProducto[0];
                String nombreProducto = partesProducto.length > 1 ? partesProducto[1] : venta.getProducto();
                
                modelo.addRow(new Object[]{
                    venta.getCodigoVenta(),
                    codigoProducto,
                    nombreProducto,
                    venta.getCantidad(),
                    String.format("%.2f", venta.getPrecioUnitario()),
                    String.format("%.2f", venta.getTotal()),
                    venta.getFecha().toString()
                });
            }
        }
    }
}