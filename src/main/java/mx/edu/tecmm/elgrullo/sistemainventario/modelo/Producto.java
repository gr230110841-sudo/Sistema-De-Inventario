package mx.edu.tecmm.elgrullo.sistemainventario.modelo;

import java.math.BigDecimal;
import java.util.List;

public record Producto(int id, String nombre, String descripcion, BigDecimal precio,
                       int existencia, int sucursal, List<Producto> detalleSucursales) {
    public Producto(int id, String nombre, String descripcion, BigDecimal precio, int existencia) {
        this(id, nombre, descripcion, precio, existencia, 0, List.of());
    }

    public Producto(int id, String nombre, String descripcion, BigDecimal precio, int existencia, int sucursal) {
        this(id, nombre, descripcion, precio, existencia, sucursal, List.of());
    }

    public Producto {
        detalleSucursales = detalleSucursales == null ? List.of() : List.copyOf(detalleSucursales);
    }

    @Override
    public String toString() {
        if (sucursal == 3) {
            return String.format("%s — Total: %d", nombre, existencia);
        }
        String origen = sucursal == 1 ? "Autlán" : sucursal == 2 ? "El Grullo" : "";
        return String.format("%s%s — $%s (existencia: %d)",
                origen.isEmpty() ? "" : "[" + origen + "] ", nombre, precio.toPlainString(), existencia);
    }
}
