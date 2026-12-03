# Sistema de Inventario por Sucursal

Aplicación de escritorio desarrollada en Java Swing para administrar inventarios y registrar ventas de manera independiente en dos bases de datos MySQL distintas: `u3_base_autlan` (Sucursal Autlán) y `u3_base_grullo` (Sucursal El Grullo). El sistema permite gestionar altas, consultas, búsquedas filtradas, actualizaciones de productos y control de existencias mediante ventas por sucursal.

## Objetivo del proyecto

Desarrollar una solución de escritorio robusta y funcional que permita gestionar el control de inventario y ventas de múltiples sucursales de forma aislada, garantizando la integridad de los datos mediante conexiones independientes a bases de datos relacionales en MySQL y ofreciendo una interfaz gráfica intuitiva para el usuario final.

## Características principales

- **Gestión multisucursal:** cambio dinámico entre las bases de datos de las sucursales Autlán y El Grullo.
- **Operaciones CRUD de productos:** registro de nuevos artículos, visualización detallada, edición de información (nombre, descripción, precio, existencia) y limpieza de formulario.
- **Búsqueda filtrada:** consulta rápida de productos por coincidencia de nombre dentro de la sucursal activa.
- **Control de ventas:** módulo integrado para registrar ventas y descontar existencias automáticamente.
- **Autoconfiguración de base de datos:** verificación y creación automática de las bases de datos y tablas (`productos` y `ventas`) al iniciar la aplicación si aún no existen.

## Requisitos

- **Java:** JDK 17 o posterior.
- **Base de datos:** MySQL 8 con el servicio activo.
- **Gestor de dependencias:** Apache Maven para compilar el proyecto.

## Preparar MySQL

Ejecuta cada script en MySQL Workbench o desde la consola de MySQL:

```text
SOURCE C:/ruta/al/proyecto/u3_base_autlan.sql;
SOURCE C:/ruta/al/proyecto/u3_base_grullo.sql;
```

Los scripts crean cada base de datos con sus tablas de productos y ventas. Las bases son independientes: los productos y ventas no se comparten entre sucursales. Al iniciar, la aplicación también crea una base faltante con esta misma estructura; el usuario de MySQL necesita permisos para crear bases de datos.

## Credenciales

Por defecto se usa el usuario `root` sin contraseña. Para utilizar otras credenciales, define las siguientes variables de entorno en tu sistema antes de abrir la aplicación:

- `INVENTARIO_DB_USER`
- `INVENTARIO_DB_PASSWORD`

## Compilar y ejecutar

Desde la carpeta raíz del proyecto, abre una terminal (CMD o PowerShell en Windows) y ejecuta los siguientes comandos:

```text
mvn compile
java -cp "target/classes;%USERPROFILE%/.m2/repository/com/mysql/mysql-connector-j/9.4.0/mysql-connector-j-9.4.0.jar" mx.edu.tecmm.elgrullo.sistemainventario.SistemaInventario
```

## Evidencias de funcionamiento

> **Nota:** Para que las imágenes se visualicen correctamente en tu repositorio (GitHub/GitLab), guarda las capturas dentro de una carpeta llamada `docs/` en la raíz del proyecto con los nombres indicados abajo.

### Visualización general de inventario (Sucursal Autlán)

Pantalla principal mostrando el listado completo de productos registrados en la base de datos `u3_base_autlan`, junto con los controles de acción y el contador total de artículos en la barra inferior de estado.

![Visualización general de inventario - Autlán](docs/inventario-autlan.png)

### Búsqueda y filtrado de productos

Funcionamiento del filtro de búsqueda en tiempo real por nombre dentro de la sucursal seleccionada (ejemplo filtrando por la palabra "plato" en Autlán, mostrando únicamente los 2 registros coincidentes).

![Búsqueda y filtrado de productos](docs/busqueda-productos.png)

### Cambio de sucursal y registro/edición de productos (Sucursal El Grullo)

Conexión independiente a la base de datos `u3_base_grullo`, selección de un artículo de la lista, edición de sus atributos en el panel de Datos del producto y mensaje de confirmación de guardado en la barra de estado.

![Cambio de sucursal y edición de productos - El Grullo](docs/edicion-grullo.png)

## Conclusión

La implementación de este sistema demuestra la eficacia de integrar Java Swing con MySQL mediante JDBC para resolver necesidades reales de gestión multisucursal. La separación de esquemas (`u3_base_autlan` y `u3_base_grullo`) asegura que las operaciones de inventario y ventas de cada ubicación permanezcan aisladas y organizadas, mientras que la verificación automática de estructuras al inicio facilita el despliegue y mantenimiento del software.
