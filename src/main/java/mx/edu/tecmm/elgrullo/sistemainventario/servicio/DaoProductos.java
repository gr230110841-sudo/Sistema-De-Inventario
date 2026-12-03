package mx.edu.tecmm.elgrullo.sistemainventario.servicio;

import mx.edu.tecmm.elgrullo.sistemainventario.infraestructura.Conexion;
import mx.edu.tecmm.elgrullo.sistemainventario.modelo.Producto;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DaoProductos {
    public List<Producto> listar(int sucursal, String filtro) throws SQLException {
        String sql = "SELECT id, nombre, descripcion, precio, existencia FROM productos " +
                "WHERE nombre LIKE ? OR descripcion LIKE ? ORDER BY nombre";
        try (Connection c = Conexion.getConexionSucursal(sucursal);
             PreparedStatement ps = c.prepareStatement(sql)) {
            String criterio = "%" + (filtro == null ? "" : filtro.trim()) + "%";
            ps.setString(1, criterio);
            ps.setString(2, criterio);
            try (ResultSet rs = ps.executeQuery()) {
                List<Producto> productos = new ArrayList<>();
                while (rs.next()) productos.add(leerProducto(rs, sucursal));
                return productos;
            }
        }
    }

    public void guardar(int sucursal, Producto producto) throws SQLException {
        String sql = producto.id() == 0
                ? "INSERT INTO productos (nombre, descripcion, precio, existencia) VALUES (?, ?, ?, ?)"
                : "UPDATE productos SET nombre=?, descripcion=?, precio=?, existencia=? WHERE id=?";
        try (Connection c = Conexion.getConexionSucursal(sucursal);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, producto.nombre().trim());
            ps.setString(2, producto.descripcion() == null ? "" : producto.descripcion().trim());
            ps.setBigDecimal(3, producto.precio());
            ps.setInt(4, producto.existencia());
            if (producto.id() != 0) ps.setInt(5, producto.id());
            if (ps.executeUpdate() != 1) throw new SQLException("No se encontró el producto para actualizar.");
        }
    }

    /** Descuenta existencias de forma atómica para impedir ventas por encima del inventario disponible. */
    public void vender(int sucursal, int productoId, int cantidad) throws SQLException {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        try (Connection c = Conexion.getConexionSucursal(sucursal)) {
            c.setAutoCommit(false);
            try {
                String sql = "UPDATE productos SET existencia = existencia - ? WHERE id = ? AND existencia >= ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, cantidad);
                    ps.setInt(2, productoId);
                    ps.setInt(3, cantidad);
                    if (ps.executeUpdate() != 1) throw new SQLException("Existencia insuficiente o producto inexistente.");
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO ventas (producto_id, cantidad) VALUES (?, ?)")) {
                    ps.setInt(1, productoId);
                    ps.setInt(2, cantidad);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    private Producto leerProducto(ResultSet rs, int sucursal) throws SQLException {
        return new Producto(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"),
                rs.getBigDecimal("precio"), rs.getInt("existencia"), sucursal);
    }
}
