# Módulo Kardex — Ferretería Colorín

## 1. Descripción general

El módulo Kardex registra y consulta los movimientos de inventario de Ferretería Colorín. Permite mantener la trazabilidad de las entradas, salidas, ajustes y reversiones, incluyendo las cantidades y los niveles de stock antes y después de cada movimiento.

También permite gestionar productos defectuosos, registrar reposiciones, consultar devoluciones pendientes y obtener información para los reportes de mermas.

## 2. Modelo: `Kardex.java`

La clase `Kardex` representa cada movimiento registrado en el sistema.

Contiene información relacionada con:

- Identificador del movimiento.
- Producto, lote de inventario y usuario responsable.
- Fecha y tipo de movimiento.
- Motivo y cantidad.
- Stock normal y defectuoso antes y después del movimiento.
- Precio unitario y monto total.
- Tipo e identificador de referencia.
- Comprobante y observación.

El modelo permite relacionar cada movimiento con el producto, el lote y la operación que lo originó.

## 3. Acceso a datos: `KardexDAO.java`

`KardexDAO` administra las operaciones de consulta y registro de movimientos en la base de datos.

Sus principales responsabilidades son:

- Registrar movimientos utilizando una conexión propia o una conexión transaccional.
- Consultar el historial de movimientos.
- Buscar movimientos por identificador, producto o lote.
- Recuperar información de stock, usuario, comprobante y referencias.
- Consultar cantidades relacionadas con productos defectuosos, retiros, reingresos y reposiciones.
- Comprobar si una venta ya cuenta con una reversión registrada para un lote.
- Obtener información para los reportes de mermas.
- Consultar información gerencial relacionada con productos, marcas, motivos, cantidades y costos de las mermas.

## 4. Servicio: `KardexService.java`

`KardexService` concentra las reglas de negocio y coordina las operaciones del módulo.

### 4.1. Registro y consulta de movimientos

Permite registrar movimientos y consultar el historial por producto y lote.

También coordina los ajustes manuales del stock normal, registrando la diferencia y su motivo correspondiente.

### 4.2. Reversión de ventas

Permite revertir las salidas de inventario asociadas a una venta.

El proceso restaura el stock de los lotes involucrados y registra el movimiento de reversión en Kardex. También comprueba si ya existe una reversión para evitar que la misma operación se procese nuevamente.

### 4.3. Gestión de productos defectuosos

Permite registrar unidades defectuosas, retirar unidades, reingresarlas al stock normal y gestionar las reposiciones correspondientes.

Las operaciones mantienen el registro de las cantidades y los movimientos generados, facilitando el seguimiento de los productos que presentan incidencias.

### 4.4. Reposición y devolución de dinero

El módulo permite gestionar la resolución de incidencias mediante reposición de productos o devolución monetaria, según corresponda.

La reposición afecta las existencias y genera los movimientos de inventario correspondientes. La devolución monetaria se relaciona con Caja para registrar el movimiento de dinero y actualizar los totales.

### 4.5. Reportes

Proporciona información para las consultas y reportes de mermas, incluyendo datos de productos, marcas, motivos, cantidades y costos.

## 5. Controlador: `KardexController.java`

Actúa como intermediario entre la vista y `KardexService`.

Expone las operaciones necesarias para:

- Registrar movimientos y consultar el historial.
- Revertir ventas.
- Realizar ajustes de stock.
- Gestionar productos defectuosos.
- Registrar reposiciones.
- Procesar devoluciones de dinero.
- Consultar cantidades pendientes de resolución.
- Obtener información para los reportes de mermas.

El controlador delega las reglas de negocio al servicio y no ejecuta directamente las consultas SQL.

## 6. Interfaz gráfica: `KardexPanel.java`

Proporciona la interfaz para consultar y gestionar los movimientos de inventario.

### 6.1. Historial de movimientos

Presenta información como:

- Fecha.
- Producto y lote.
- Tipo de movimiento y motivo.
- Cantidad.
- Stock anterior y posterior.
- Stock defectuoso posterior.
- Origen de la operación.
- Comprobante.
- Usuario responsable.

Incluye búsqueda por producto, lote o comprobante, además de filtros por tipo de movimiento, motivo y usuario.

### 6.2. Detalle del movimiento

Permite consultar información ampliada del movimiento, incluyendo precio, monto, descuento y observaciones.

También permite abrir los documentos PDF asociados cuando corresponde.

### 6.3. Reversión de ventas

Permite seleccionar una venta y solicitar su reversión. Antes de procesar la operación, solicita confirmación y la observación que justifica el procedimiento.

El servicio coordina la restauración del stock de los lotes y el registro del movimiento de reversión.

### 6.4. Productos defectuosos

Permite registrar y consultar unidades defectuosas, gestionar retiros y reingresos, y realizar las operaciones de resolución disponibles.

El módulo también permite generar etiquetas PDF para identificar productos defectuosos.

### 6.5. Reposición y devolución monetaria

Permite gestionar las incidencias mediante reposición o devolución de dinero, según corresponda.

Para las devoluciones monetarias se dispone de la selección del método de pago, que incluye las opciones habilitadas en el sistema, como efectivo, tarjeta, transferencia y Yape.

### 6.6. Resaltado de movimientos recientes

La interfaz facilita la identificación de los movimientos más recientes relacionados con las operaciones de inventario, permitiendo revisar con mayor facilidad los cambios efectuados.

## 7. Integración con otros módulos

### 7.1. Recepción e Inventario

Cuando se completa una recepción, `RecepcionService.completarRecepcionConInventarioYKardex()` coordina el ingreso del producto al inventario y el registro del movimiento de entrada en Kardex.

El proceso relaciona la cantidad recibida, el producto, el lote, el proveedor y la compra de origen.

### 7.2. Ventas

Cuando se registra una venta, el sistema descuenta las cantidades de los lotes correspondientes y registra los movimientos de salida en Kardex.

Cuando se realiza una reversión, se registra el movimiento inverso y se restaura el stock correspondiente.

### 7.3. Inventario

Las operaciones de ajuste, retiro de defectuosos y reingreso generan los movimientos que permiten mantener el historial de las existencias.

### 7.4. Caja

Las devoluciones monetarias se relacionan con Caja para registrar el movimiento de dinero y actualizar los totales correspondientes.

### 7.5. Productos y Usuarios

Los movimientos mantienen referencias a los productos, lotes y usuarios responsables de las operaciones.

## 8. Flujo general

1. Una operación de recepción, venta, ajuste o gestión de defectuosos solicita un movimiento cuando corresponde.
2. El servicio aplica las validaciones y coordina las operaciones necesarias.
3. El DAO registra o consulta la información en la base de datos.
4. La interfaz permite consultar el historial, revisar detalles y aplicar filtros.
5. Los reportes proporcionan información sobre las mermas y otros movimientos de inventario.

## 9. Consideraciones técnicas

- Los movimientos permiten identificar el stock anterior y posterior a la operación.
- Las referencias permiten relacionar los movimientos con las operaciones que los originaron.
- Las operaciones que afectan simultáneamente varias tablas utilizan conexiones transaccionales cuando corresponde.
- Las reversiones permiten conservar la trazabilidad de las correcciones realizadas.
- La gestión de productos defectuosos mantiene separados el stock normal y las cantidades defectuosas.
- Las devoluciones monetarias se relacionan con Caja y no deben confundirse con una entrada física de inventario.

## 10. Resultado del módulo

El módulo Kardex centraliza la trazabilidad de los movimientos de inventario de Ferretería Colorín. Permite consultar entradas, salidas, ajustes y reversiones, además de gestionar productos defectuosos y las resoluciones relacionadas.

Su integración con Recepción, Inventario, Ventas y Caja permite relacionar los movimientos físicos y monetarios con las operaciones que los originan.
