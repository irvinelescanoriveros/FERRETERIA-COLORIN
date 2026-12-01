# Módulo de Recepción — Ferretería Colorín

## 1. Descripción general

El módulo de Recepción permite registrar y controlar la llegada física de los productos adquiridos mediante una compra. Facilita la revisión de los artículos recibidos, el registro de observaciones, la corrección de incidencias y la confirmación del ingreso de los productos.

Cuando se completa correctamente la recepción de un producto, el sistema registra su lote en Inventario y genera el movimiento de entrada correspondiente en Kardex.

Además, incorpora un lector de códigos de barras para facilitar la identificación de los productos durante el proceso de recepción.

## 2. Arquitectura del módulo

El módulo utiliza una arquitectura por capas:

- **Modelo:** representa los datos de la recepción y sus detalles.
- **DAO:** ejecuta las operaciones de consulta, inserción y actualización en la base de datos.
- **Servicio:** coordina las reglas de negocio y las operaciones relacionadas con Inventario y Kardex.
- **Controlador:** conecta la vista con los servicios.
- **Vista:** permite al usuario interactuar con el módulo.

## 3. Modelos

### 3.1. `Recepcion.java`

Representa la recepción general asociada a una compra.

Sus principales atributos son:

- `idRecepcion`: identificador de la recepción.
- `idCompra`: compra relacionada.
- `idUsuario`: usuario responsable.
- `fechaRecepcion`: fecha y hora de registro.
- `estado`: estado general de la recepción.
- `observacion`: observación general.

### 3.2. `DetalleRecepcion.java`

Representa la recepción individual de cada detalle de compra.

Sus principales atributos son:

- `idDetalleRecepcion`: identificador del detalle de recepción.
- `idRecepcion`: recepción a la que pertenece.
- `idDetalleCompra`: detalle de compra relacionado.
- `estado`: estado del producto recibido.
- `fechaConfirmacion`: fecha y hora de confirmación.
- `cantidadRecibida`: cantidad que realmente llegó.
- `observacion`: motivo o descripción de una incidencia.

Este modelo permite registrar el resultado de la revisión de cada producto.

## 4. Acceso a datos (DAO)

### 4.1. `RecepcionDAO.java`

Gestiona las operaciones de base de datos correspondientes a la recepción general.

Entre sus principales operaciones se encuentran:

- Consultar las compras que tienen productos pendientes de recepción.
- Registrar una nueva recepción y recuperar el identificador generado.
- Buscar la última recepción asociada a una compra.
- Actualizar el estado general de la recepción según el estado de sus detalles.
- Ejecutar actualizaciones utilizando una conexión existente para participar en una transacción.

### 4.2. `DetalleRecepcionDAO.java`

Gestiona los detalles individuales de una recepción.

Sus principales operaciones permiten:

- Consultar los detalles de una recepción.
- Registrar nuevos detalles.
- Buscar un detalle por recepción y detalle de compra.
- Actualizar el estado, la fecha de confirmación, la cantidad recibida y la observación.
- Ejecutar inserciones y actualizaciones utilizando una conexión existente.

Las operaciones que reciben una conexión permiten que varios cambios formen parte de una misma transacción.

## 5. Servicio: `RecepcionService.java`

Coordina las operaciones del módulo y aplica las reglas de negocio.

Sus principales responsabilidades son:

- Consultar las compras pendientes de recepción.
- Registrar recepciones y sus detalles.
- Consultar los detalles de una compra.
- Buscar la última recepción y sus detalles.
- Actualizar los estados de los detalles y de la recepción general.
- Completar la recepción registrando el inventario y el movimiento de Kardex correspondiente.

### 5.1. Registro de Inventario y Kardex

El método `completarRecepcionConInventarioYKardex(...)` coordina el proceso principal de confirmación del ingreso.

El procedimiento realiza las siguientes operaciones:

1. Valida los identificadores y los datos necesarios para completar la recepción.
2. Comprueba que la cantidad recibida sea válida.
3. Inicia una transacción en la base de datos.
4. Crea el registro de inventario con el producto, proveedor, lote, cantidad recibida, precios y demás datos correspondientes.
5. Inserta o actualiza el detalle de recepción como completado.
6. Registra en Kardex un movimiento de tipo `Entrada`, con motivo `Compra`, la cantidad ingresada y la referencia a la operación.
7. Actualiza el estado general de la recepción.
8. Confirma los cambios mediante `commit()` cuando todas las operaciones terminan correctamente.

Si ocurre un error, se ejecuta `rollback()` para revertir los cambios incluidos en la transacción.

Este procedimiento mantiene relacionados el detalle recibido, el lote de inventario y el movimiento de entrada del Kardex.

## 6. Controlador: `RecepcionController.java`

Actúa como intermediario entre la interfaz gráfica y `RecepcionService`.

Expone las operaciones necesarias para:

- Listar compras pendientes.
- Registrar una recepción.
- Consultar los detalles de una recepción o compra.
- Buscar la última recepción de una compra.
- Insertar y actualizar detalles.
- Recalcular el estado general.
- Completar una recepción y registrar el inventario y el Kardex.

El controlador delega estas operaciones al servicio, manteniendo separada la lógica de la interfaz.

## 7. Interfaz gráfica: `RecepcionPanel.java`

Es la interfaz utilizada para gestionar las recepciones mediante componentes Swing.

Sus principales funciones son:

- Mostrar las compras pendientes en una lista de selección.
- Presentar la fecha de compra y el proveedor.
- Mostrar los productos asociados a la compra.
- Presentar información del lote, producto, categoría, marca, cantidad, vencimiento, ubicación y estado.
- Filtrar los productos por texto y estado.
- Seleccionar productos para revisar sus datos.
- Registrar observaciones cuando existen incidencias.
- Corregir productos observados.
- Completar la recepción de los productos.
- Actualizar la información de la interfaz después de las operaciones.

### 7.1. Lectura de códigos de barras

El módulo incorpora un lector de códigos de barras para facilitar la identificación de los productos durante la recepción.

El código leído permite localizar el producto correspondiente y agilizar su selección y verificación frente a los artículos incluidos en la compra.

Esta funcionalidad complementa la selección desde la interfaz y facilita el trabajo durante la revisión física de la mercadería.

### 7.2. Observación de productos

Cuando se detecta una incidencia, el usuario puede seleccionar el producto, registrar la cantidad recibida y describir la observación correspondiente.

El sistema registra el detalle con estado `Observada` y actualiza el estado general de la recepción.

Una observación no confirma el ingreso del producto al inventario.

### 7.3. Corrección de productos observados

La interfaz permite corregir los detalles que fueron registrados con observaciones, de acuerdo con los permisos establecidos para el usuario.

La corrección devuelve el detalle al estado `Pendiente`, elimina la observación y permite continuar con la revisión y confirmación del producto.

### 7.4. Completar la recepción

Cuando el producto está listo para confirmarse, el usuario completa la operación.

El sistema registra el inventario y el movimiento de entrada en Kardex mediante el servicio correspondiente. Si la operación termina correctamente, actualiza la tabla y la lista de compras pendientes.

## 8. Estados de recepción

Los estados utilizados por el módulo son:

- **Pendiente:** existen detalles que todavía no se han completado.
- **Observada:** al menos un detalle presenta una incidencia registrada.
- **Completada:** todos los detalles de la recepción se encuentran completados.

El estado general se actualiza según la situación de los detalles asociados.

## 9. Flujo general del proceso

1. El usuario ingresa al módulo Recepción.
2. Selecciona una compra pendiente.
3. El sistema muestra los productos incluidos en esa compra.
4. El usuario identifica y verifica los productos, utilizando el lector de códigos de barras cuando corresponde.
5. Si detecta una incidencia, registra una observación.
6. Si es necesario, corrige el detalle observado.
7. Cuando el producto está listo, confirma su recepción.
8. El servicio registra el lote en Inventario y el movimiento de entrada en Kardex.
9. El sistema actualiza el estado de la recepción y refresca la interfaz.

## 10. Integración con otros módulos

- **Compras:** proporciona la información de la adquisición y los detalles que deben recibirse.
- **Productos:** permite identificar los artículos incluidos en la compra.
- **Proveedores:** proporciona la información del proveedor asociado.
- **Inventario:** recibe los lotes y las cantidades confirmadas.
- **Kardex:** registra los movimientos de entrada generados por la recepción.
- **Usuarios y sesión:** identifican al usuario responsable de la operación.

## 11. Consideraciones técnicas

- La recepción se relaciona con la compra mediante `idCompra`.
- Cada detalle de recepción se relaciona con un detalle de compra.
- La cantidad recibida se registra de forma independiente de la cantidad adquirida.
- Los productos observados no generan el ingreso de inventario hasta que se completa correctamente su recepción.
- El registro de inventario, la actualización del detalle y el movimiento de Kardex se coordinan mediante una transacción.
- El lector de códigos de barras facilita la identificación, mientras que la información de la compra permite verificar los productos que deben recibirse.

## 12. Resultado del módulo

El módulo de Recepción controla el ingreso físico de los productos adquiridos por la ferretería. Permite identificar artículos mediante códigos de barras, registrar incidencias, corregir observaciones y confirmar las cantidades recibidas.

Su integración con Inventario y Kardex mantiene la trazabilidad entre la compra, la recepción física, el lote generado y el movimiento de entrada registrado.
