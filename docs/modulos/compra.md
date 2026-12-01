# Módulo de Compras

## 1. Descripción general

El módulo de Compras permite registrar las adquisiciones de productos realizadas a los proveedores. Registra la información general de la compra y el detalle de los productos adquiridos.

La recepción física de los productos y su ingreso al inventario se gestionan posteriormente desde el módulo de Recepción. Por ello, registrar una compra no significa que los productos ya hayan ingresado al inventario.

## 2. Funcionalidades principales

- Seleccionar un proveedor para la compra.
- Registrar la fecha y el número de comprobante.
- Buscar y seleccionar productos mediante una ventana de búsqueda independiente.
- Registrar cantidades, precios de compra y fechas de vencimiento cuando corresponda.
- Calcular automáticamente los subtotales y el total de la compra.
- Agregar varios productos al detalle de una misma compra.
- Registrar la compra y sus detalles mediante una operación transaccional.
- Asociar la compra con el usuario que inició sesión y realizó el registro.

## 3. Selección de productos

Para facilitar la búsqueda y mejorar la precisión al seleccionar productos, se reemplazó el antiguo combo de selección por un botón que abre la ventana `ElegirProductoDialog`.

Esta ventana presenta una tabla independiente con información resumida de los productos registrados.

### Elementos de la ventana

**Buscador:** permite filtrar los productos por código, nombre, categoría y marca.

**Tabla de productos:** muestra los siguientes campos:

| Columna | Descripción |
|---|---|
| ID | Identificador del producto. |
| Código | Código del producto. |
| Nombre | Nombre del producto. |
| Categoría | Clasificación del producto. |
| Marca | Marca del producto. |
| Unidad | Unidad de medida o presentación. |
| Estante | Ubicación del producto en el almacén. |
| Nivel | Nivel o repisa del estante. |
| Descripción | Características del producto. |

Una vez seleccionado el producto, este se incorpora al detalle de la compra.

## 4. Registro de la compra

El proceso de registro comprende los siguientes pasos:

1. Seleccionar el proveedor.
2. Ingresar la fecha y el número de comprobante.
3. Abrir `ElegirProductoDialog` para buscar y seleccionar los productos.
4. Registrar la cantidad, el precio de compra y la fecha de vencimiento, si corresponde.
5. Agregar los productos al detalle de la compra.
6. Revisar los productos y el total calculado.
7. Confirmar el registro de la compra.

Cuando se agrega nuevamente un producto con el mismo precio de compra y la misma fecha de vencimiento, el sistema acumula la cantidad en la fila existente. Si cambia el precio o la fecha de vencimiento, se mantiene como una fila independiente.

## 5. Validaciones

Antes de registrar la compra, el sistema verifica:

- Que exista una sesión de usuario activa.
- Que se haya seleccionado un proveedor.
- Que se haya ingresado el número de comprobante.
- Que exista al menos un producto en el detalle.
- Que los datos requeridos para los productos sean válidos.
- Que el número de comprobante no esté registrado en otra compra activa.

## 6. Estructura de datos

### Tabla `Compra`

Almacena la información general de cada compra.

| Campo | Descripción |
|---|---|
| idCompra | Identificador de la compra. |
| idProveedor | Proveedor asociado a la compra. |
| idUsuario | Usuario responsable de registrar la compra. |
| fechaCompra | Fecha de realización de la compra. |
| nroComprobante | Número del comprobante. |
| total | Importe total de la compra. |
| activo | Estado de la compra. |

### Tabla `DetalleCompra`

Almacena los productos incluidos en cada compra.

| Campo | Descripción |
|---|---|
| idDetalle | Identificador del detalle. |
| idCompra | Compra a la que pertenece. |
| idProducto | Producto adquirido. |
| lote | Código del lote del producto. |
| cantidad | Cantidad adquirida. |
| precioCompra | Precio de compra por unidad. |
| fechaVencimiento | Fecha de vencimiento, cuando corresponda. |

## 7. Relación con otros módulos

- **Proveedores:** proporciona los proveedores disponibles para registrar las compras.
- **Productos:** proporciona los productos que pueden seleccionarse mediante `ElegirProductoDialog`.
- **Usuarios:** permite identificar al usuario autenticado que registra la compra mediante `SesionUsuario`.
- **Recepción:** utiliza el identificador de la compra para relacionar la recepción física de los productos con su adquisición.
- **Inventario:** recibe los productos mediante el proceso de recepción, no directamente al registrar la compra.

## 8. Arquitectura y clases principales

El módulo sigue la arquitectura por capas del sistema:

| Clase | Responsabilidad |
|---|---|
| `CompraPanel` | Interfaz para registrar las compras. |
| `ElegirProductoDialog` | Ventana de búsqueda y selección de productos. |
| `CompraController` | Coordina las operaciones del módulo. |
| `CompraService` | Gestiona el registro transaccional de la compra. |
| `CompraDAO` | Accede a la tabla `Compra`. |
| `DetalleCompraDAO` | Registra y consulta los detalles de la compra. |
| `Compra` | Modelo de la información general de la compra. |
| `DetalleCompra` | Modelo de los productos incluidos en la compra. |

## 9. Integridad de los datos

El registro de una compra y sus detalles se realiza dentro de una transacción de base de datos.

El proceso utiliza `commit` cuando todas las operaciones finalizan correctamente y `rollback` cuando ocurre un error, evitando que se registre una compra incompleta.

La clase `CompraDAO` también comprueba la existencia del número de comprobante entre las compras activas.

El lote puede generarse automáticamente cuando no se proporciona uno. La fecha de vencimiento puede quedar sin registrar cuando el producto no requiere ese dato.
