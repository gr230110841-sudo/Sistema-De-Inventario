package mx.edu.tecmm.elgrullo.sistemainventario.infraestructura;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/** Conexiones independientes para las bases de datos de cada sucursal. */
public final class Conexion {
    private static final String URL_AUTLAN = "jdbc:mysql://localhost:3306/u3_base_autlan?serverTimezone=America/Mexico_City&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String URL_GRULLO = "jdbc:mysql://localhost:3306/u3_base_grullo?serverTimezone=America/Mexico_City&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String URL_SERVIDOR = "jdbc:mysql://localhost:3306/?serverTimezone=America/Mexico_City&useSSL=false&allowPublicKeyRetrieval=true";
    private static String usuario = System.getenv().getOrDefault("INVENTARIO_DB_USER", "root");
    private static String clave = System.getenv().getOrDefault("INVENTARIO_DB_PASSWORD", "pulpito19");

    private Conexion() { }

    public static void configurarCredenciales(String nuevoUsuario, char[] nuevaClave) {
        usuario = nuevoUsuario;
        clave = new String(nuevaClave);
    }

    /** Crea solo las bases que falten, junto con su estructura inicial. */
    public static void crearBasesFaltantes() throws SQLException {
        try (Connection conexion = DriverManager.getConnection(URL_SERVIDOR, usuario, clave)) {
            crearBaseSiFalta(conexion, "u3_base_autlan");
            crearBaseSiFalta(conexion, "u3_base_grullo");
        }
    }

    private static void crearBaseSiFalta(Connection conexion, String base) throws SQLException {
        boolean existe;
        try (PreparedStatement consulta = conexion.prepareStatement(
                "SELECT 1 FROM information_schema.schemata WHERE schema_name = ?")) {
            consulta.setString(1, base);
            try (ResultSet resultado = consulta.executeQuery()) { existe = resultado.next(); }
        }
        if (existe) return;

        // El nombre proviene únicamente de las dos sucursales internas definidas en este archivo.
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("CREATE DATABASE `" + base + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            sentencia.execute("CREATE TABLE `" + base + "`.productos (" +
                    "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY," +
                    "nombre VARCHAR(150) NOT NULL," +
                    "descripcion VARCHAR(500) NOT NULL DEFAULT ''," +
                    "precio DECIMAL(10,2) NOT NULL," +
                    "existencia INT NOT NULL DEFAULT 0," +
                    "creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                    "actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                    "CONSTRAINT chk_productos_precio CHECK (precio >= 0)," +
                    "CONSTRAINT chk_productos_existencia CHECK (existencia >= 0)," +
                    "INDEX idx_productos_nombre (nombre)) ENGINE=InnoDB");
            sentencia.execute("CREATE TABLE `" + base + "`.ventas (" +
                    "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY," +
                    "producto_id INT NOT NULL," +
                    "cantidad INT NOT NULL," +
                    "fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                    "CONSTRAINT chk_ventas_cantidad CHECK (cantidad > 0)," +
                    "CONSTRAINT fk_ventas_producto FOREIGN KEY (producto_id) REFERENCES `" + base + "`.productos(id)," +
                    "INDEX idx_ventas_fecha (fecha)) ENGINE=InnoDB");
        }
    }

    public static Connection getConexionSucursal(int sucursal) throws SQLException {
        String url = switch (sucursal) {
            case 1 -> URL_AUTLAN;
            case 2 -> URL_GRULLO;
            default -> throw new IllegalArgumentException("Sucursal no válida: " + sucursal);
        };
        return DriverManager.getConnection(url, usuario, clave);
    }
}
