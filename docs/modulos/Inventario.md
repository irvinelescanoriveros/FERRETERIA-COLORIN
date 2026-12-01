# Módulo de Inventario — Ferretería Colorín

## 1. Descripción general

El módulo de Inventario permite administrar las existencias de Ferretería Colorín mediante el control de productos por lote. Gestiona cantidades disponibles, unidades defectuosas, precios, descuentos, fechas de vencimiento y ubicación física en el almacén.

También permite identificar productos con stock bajo, lotes próximos a vencer y artículos con poca rotación, facilitando el seguimiento de la mercadería.

## 2. Arquitectura del módulo

El módulo utiliza una arquitectura por capas:

| Capa | Clase | Responsabilidad |
|---|---|---|
| Modelo | `Inventario.java` | Representa los registros de inventario. |
| DAO | `InventarioDAO.java` | Ejecuta consultas y operaciones sobre la tabla `Inventario`. |
| Servicio | `InventarioService.java` | Aplica las reglas de negocio y coordina las operaciones. |
| Controlador | `InventarioController.java` | Comunica la vista con el servicio. |
| Vista | `InventarioPanel.java` | Presenta la información y permite gestionar las existencias. |

## 3. Modelo: `Inventario.java`

**Paquete:** `pe.ferreteria.modelo`

La clase `Inventario` representa las existencias de un producto asociado a un proveedor y a un lote específico.

Sus principales atributos son:

- Identificadores del inventario, producto y proveedor.
- Código de lote.
- Cantidad de stock normal y defectuoso.
- Precio de compra y precio de venta.
- Estado y porcentaje del descuento.
- Fecha de ingreso y fecha de vencimiento.
- Ubicación física mediante estante y nivel.
- Estado de actividad del registro.

Utiliza `BigDecimal` para los valores monetarios y porcentajes, y tipos de fecha de Java para representar el ingreso y vencimiento de los productos.

## 4. Acceso a datos: `InventarioDAO.java`

**Paquete:** `pe.ferreteria.dao`

`InventarioDAO` centraliza las operaciones de acceso a la tabla `Inventario` mediante JDBC y consultas parametrizadas.

Entre sus principales operaciones se encuentran:

- Consultar los registros de inventario.
- Insertar nuevos lotes y recuperar el identificador generado.
- Insertar registros utilizando una conexión existente.
- Actualizar la ubicación de los productos.
- Actualizar, aumentar o reducir el stock.
- Actualizar las cantidades de productos defectuosos.
- Administrar los descuentos.
- Buscar registros por identificador.
- Obtener información para el Dashboard y los reportes de rotación.
- Consultar el total de unidades defectuosas activas.

Los métodos que reciben una conexión existente permiten que las operaciones formen parte de transacciones coordinadas por otros servicios.

## 5. Servicio: `InventarioService.java`

**Paquete:** `pe.ferreteria.servicio`

`InventarioService` concentra las reglas de negocio relacionadas con las existencias.

Sus principales responsabilidades son:

- Registrar lotes a partir de la información de compras y recepción.
- Calcular el precio de venta a partir del precio de compra según la regla establecida por el sistema.
- Validar y actualizar la ubicación de los productos.
- Validar y ejecutar ajustes de stock.
- Administrar descuentos por lote.
- Controlar los retiros de unidades defectuosas.
- Consultar información para el panel y los reportes.

Las operaciones que modifican existencias consideran las validaciones correspondientes y la sesión del usuario cuando la operación lo requiere.

## 6. Controlador: `InventarioController.java`

**Paquete:** `pe.ferreteria.controlador`

`InventarioController` conecta la interfaz con `InventarioService`.

Expone las operaciones para consultar y registrar existencias, modificar ubicaciones y cantidades, administrar descuentos, retirar unidades defectuosas y obtener información para los reportes.

No ejecuta directamente consultas SQL, ya que esa responsabilidad corresponde al DAO.

## 7. Interfaz gráfica: `InventarioPanel.java`

**Paquete:** `pe.ferreteria.vista`

`InventarioPanel` utiliza componentes Swing para presentar las existencias y ejecutar las acciones del módulo.

### 7.1. Tabla de inventario

Muestra información relacionada con:

- Lote y producto.
- Categoría y marca.
- Proveedor.
- Stock del lote y stock total del producto.
- Precios de compra y venta.
- Fecha de vencimiento.
- Ubicación física.
- Unidades defectuosas.
- Estado y porcentaje de descuento.

La información se presenta en tablas de consulta, evitando la modificación directa de los datos desde las celdas.

### 7.2. Búsqueda y filtros

Permite localizar productos y filtrar la información por criterios como nombre, categoría y marca.

### 7.3. Control de stock bajo

Identifica productos cuyo stock total se encuentra en el límite establecido por el sistema. El cálculo considera las cantidades disponibles en los diferentes lotes de un mismo producto.

### 7.4. Control de vencimientos

Permite identificar lotes vencidos y aquellos que se encuentran próximos a vencer dentro del periodo de seguimiento establecido. Presenta información del estado del vencimiento y excluye los registros que no cuentan con fecha de vencimiento.

### 7.5. Ubicación de productos

Permite modificar el estante y nivel del lote seleccionado, aplicando las validaciones correspondientes.

### 7.6. Ajustes de stock

Permite realizar retiros de unidades del stock normal, solicitando el motivo y la observación correspondiente. La operación se relaciona con Kardex para conservar el registro del movimiento.

### 7.7. Gestión de descuentos

Permite activar o desactivar descuentos por lote y establecer el porcentaje correspondiente, aplicando las validaciones y confirmaciones necesarias.

### 7.8. Gestión de productos defectuosos

Permite consultar los movimientos relacionados con productos defectuosos, retirar unidades y registrar reingresos al stock normal cuando corresponde.

El proceso considera las cantidades previamente retiradas y reingresadas para mantener el control de las unidades involucradas.

### 7.9. Actualización de información

Después de completar una operación, el panel actualiza los datos y refresca las tablas para mostrar las existencias resultantes.

## 8. Integración con otros módulos

- **Compras:** proporciona la información de los productos adquiridos.
- **Recepción:** registra el ingreso físico de los productos recibidos y genera los lotes correspondientes.
- **Kardex:** registra los movimientos de entrada, salida, ajustes y operaciones relacionadas con productos defectuosos.
- **Productos, Categorías y Marcas:** proporcionan los datos descriptivos del catálogo.
- **Proveedores:** identifica el origen de los productos adquiridos.
- **Ventas:** utiliza las existencias disponibles por lote y actualiza el stock cuando se realiza una venta.
- **Dashboard:** proporciona información para los indicadores y reportes de gestión.

## 9. Reporte de rotación

El módulo proporciona información para analizar la rotación de los productos, incluyendo datos de identificación, marca, antigüedad, stock y cantidades vendidas.

Permite aplicar filtros por periodo y usuario. También considera productos que no registran ventas durante el periodo consultado.

Los resultados permiten identificar:

- **Sin movimiento:** productos que no registran unidades vendidas.
- **Bajo movimiento:** productos con una cantidad reducida de unidades vendidas.

Esta información ayuda a reconocer mercadería con poca salida y facilita la toma de decisiones sobre las existencias.

## 10. Flujo general del módulo

1. El usuario ingresa al módulo Inventario.
2. El sistema consulta los lotes y las existencias registradas.
3. El usuario realiza una búsqueda o selecciona una operación.
4. La vista envía la solicitud a `InventarioController`.
5. El controlador delega la operación a `InventarioService`.
6. El servicio valida la información y utiliza `InventarioDAO` para acceder a la base de datos.
7. Cuando la operación genera un movimiento de inventario, se registra también la información correspondiente en Kardex.
8. La interfaz actualiza las tablas para mostrar los resultados.

## 11. Consideraciones técnicas

- El inventario se administra por lotes.
- El stock total de un producto considera las cantidades de sus diferentes lotes.
- Las unidades defectuosas se controlan separadamente del stock normal.
- La fecha de vencimiento puede no aplicar a determinados productos.
- Los importes y porcentajes utilizan `BigDecimal`.
- Las operaciones relacionadas con movimientos pueden utilizar conexiones existentes para mantener la consistencia transaccional.
- Kardex conserva la trazabilidad de los movimientos que afectan las existencias.

## 12. Resultado del módulo

El módulo de Inventario permite controlar las existencias de Ferretería Colorín por lote, administrar ubicaciones, precios y descuentos, identificar productos próximos a vencer y gestionar unidades defectuosas.

Su integración con Recepción, Kardex y Ventas permite mantener la relación entre los productos adquiridos, las entradas, las salidas y las existencias disponibles.
