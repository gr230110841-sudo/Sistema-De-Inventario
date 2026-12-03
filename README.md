# Sistema de inventario por sucursal

Aplicación de escritorio Java Swing para administrar inventarios en dos bases MySQL independientes: `u3_base_autlan` y `u3_base_grullo`.

## Requisitos

- Java 17 o posterior.
- MySQL 8 con el servicio activo.
- Maven para compilar el proyecto.

## Preparar MySQL

Ejecuta cada script en MySQL Workbench o desde la consola de MySQL:

```text
SOURCE C:/ruta/al/proyecto/u3_base_autlan.sql;
SOURCE C:/ruta/al/proyecto/u3_base_grullo.sql;
```

Los scripts crean cada base de datos con sus tablas `productos` y `ventas`. Las bases son independientes: los productos y ventas no se comparten entre sucursales. Al iniciar, la aplicación también crea una base faltante con esta misma estructura; el usuario de MySQL necesita permisos para crear bases de datos.

## Credenciales

Por defecto se usa el usuario `root` sin contraseña. Para otras credenciales, define estas variables de entorno antes de abrir la aplicación:

- `INVENTARIO_DB_USER`
- `INVENTARIO_DB_PASSWORD`

## Compilar y ejecutar

Desde la carpeta del proyecto, compila y ejecuta en Windows:

```text
mvn compile
java -cp "target/classes;%USERPROFILE%/.m2/repository/com/mysql/mysql-connector-j/9.4.0/mysql-connector-j-9.4.0.jar" mx.edu.tecmm.elgrullo.sistemainventario.SistemaInventario
```

La ventana permite seleccionar sucursal, buscar productos, crear o actualizar sus datos y registrar una venta. La venta se rechaza cuando la cantidad solicitada supera la existencia disponible.
