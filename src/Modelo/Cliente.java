package Modelo;

public class Cliente {
    private String nombre;

    // Constructor solo con nombre (para compatibilidad)
    public Cliente(String nombre) {
        this.nombre = nombre;
    }
    
    public Cliente(String nombre, String cedula) {
        this.nombre = nombre;
    }

    public String getNombre() { return nombre; }

    @Override
    public String toString() {
        return nombre;
    }
}
