# Sistema de inventario por sucursal

# Sistema de Inventario por Sucursal

Aplicación de escritorio desarrollada en Java Swing para administrar inventarios y registrar ventas de manera independiente en dos bases de datos MySQL distintas: `u3_base_autlan` (Sucursal Autlán) y `u3_base_grullo` (Sucursal El Grullo). El sistema permite gestionar altas, consultas, búsquedas filtradas, actualizaciones de productos y control de existencias mediante ventas por sucursal.

## Objetivo del proyecto

Desarrollar una solución de escritorio robusta y funcional que permita gestionar el control de inventario y ventas de múltiples sucursales de forma aislada, garantizando la integridad de los datos mediante conexiones independientes a bases de datos relacionales en MySQL y ofreciendo una interfaz gráfica intuitiva para el usuario final.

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

La ventana permite seleccionar sucursal, buscar productos, crear o actualizar sus datos y registrar una venta. La venta se rechaza cuando la cantidad solicitada supera la existencia disponible.
