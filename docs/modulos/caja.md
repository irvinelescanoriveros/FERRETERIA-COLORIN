# Módulo de Caja — Ferretería Colorín

## 1. Descripción general

El módulo de Caja administra las sesiones de apertura y cierre, registra los movimientos monetarios y permite consultar los ingresos y salidas asociados a las operaciones de Ferretería Colorín.

Controla el monto inicial, los ingresos, las salidas registradas, el monto esperado y la diferencia entre el dinero esperado y el monto contado al cierre.

Su integración con Ventas permite relacionar las operaciones comerciales con los movimientos de dinero correspondientes.

## 2. Arquitectura del módulo

El módulo utiliza una arquitectura por capas que separa los modelos, el acceso a datos, las reglas de negocio y la interfaz gráfica.

| Componente | Clase | Responsabilidad |
|---|---|---|
| Modelo | `Caja.java` | Representa la sesión de caja y sus totales. |
| Modelo | `MovimientoCaja.java` | Representa los movimientos monetarios. |
| DAO | `CajaDAO.java` | Gestiona las operaciones de la tabla `Caja`. |
| DAO | `MovimientoCajaDAO.java` | Registra y consulta los movimientos monetarios. |
| Servicio | `CajaService.java` | Valida las operaciones y coordina las transacciones. |
| Vista | `MainForm.java` | Permite acceder a la gestión de caja. |
| Vista | `CajaDialog.java` | Muestra los datos, movimientos y opciones de cierre. |

La gestión se realiza desde `MainForm` y `CajaDialog`.

## 3. Modelos

### 3.1. `Caja.java`

**Paquete:** `pe.ferreteria.modelo`

Representa una sesión de caja e incluye:

- Identificador de caja.
- Usuarios responsables de la apertura y el cierre.
- Fechas de apertura y cierre.
- Monto de apertura.
- Total de ingresos y salidas.
- Monto esperado.
- Monto contado.
- Diferencia de cierre.
- Estado de la caja.
- Observación del cierre.

Los importes utilizan `BigDecimal` y las fechas se representan mediante `LocalDateTime`.

### 3.2. `MovimientoCaja.java`

Representa cada movimiento monetario asociado a una caja.

Sus principales atributos incluyen:

- Identificador del movimiento.
- Identificador de caja y usuario.
- Fecha del movimiento.
- Tipo de movimiento: `Ingreso` o `Salida`.
- Concepto.
- Importe.
- Método de pago.
- Referencias opcionales a otras operaciones.
- Número de comprobante.
- Descripción.
- Estado activo.

Este modelo permite identificar el origen de los movimientos y relacionarlos con las operaciones del sistema.

## 4. Acceso a datos (DAO)

### 4.1. `CajaDAO.java`

Gestiona las operaciones de persistencia de la tabla `Caja`.

Entre sus principales responsabilidades se encuentran:

- Registrar una apertura utilizando una conexión existente.
- Buscar una caja por identificador.
- Consultar la caja abierta.
- Consultar la caja abierta de un usuario.
- Listar las cajas registradas.
- Actualizar los totales de una caja.
- Registrar el cierre y cambiar su estado.

### 4.2. `MovimientoCajaDAO.java`

Administra los movimientos monetarios de la caja.

Sus operaciones permiten:

- Insertar movimientos.
- Consultar los movimientos activos de una caja.
- Calcular los totales de ingresos y salidas.
- Consultar información relacionada con devoluciones registradas desde otros módulos.

Los cálculos de ingresos y salidas consideran los movimientos activos. Los DAO disponen de operaciones que reciben una conexión existente para participar en transacciones.

## 5. Servicio: `CajaService.java`

`CajaService` centraliza las operaciones de apertura, consulta, registro de movimientos y cierre.

Sus principales responsabilidades son:

- Validar los datos de apertura.
- Registrar una nueva sesión de caja.
- Consultar las cajas abiertas y las cajas registradas.
- Registrar movimientos monetarios.
- Consultar los movimientos de una caja.
- Calcular y registrar los datos del cierre.
- Coordinar las operaciones transaccionales correspondientes.

Durante la apertura se valida el usuario y se comprueba que el monto inicial sea válido y no negativo. Los totales comienzan en cero y el monto esperado parte del monto de apertura.

El registro de movimientos exige que los datos de la operación sean válidos y que el importe sea positivo.

## 6. Interfaz gráfica

### 6.1. `MainForm.java`

Es el punto de acceso a la gestión de caja.

El método `abrirGestionCaja()` comprueba si existe una caja abierta. Si no existe, solicita el monto inicial, valida el importe y registra la apertura mediante `CajaService`.

La aplicación también controla el acceso a determinadas opciones según el rol del usuario y las condiciones de la sesión de caja.

### 6.2. `CajaDialog.java`

Muestra la información de la caja seleccionada, sus movimientos y las opciones disponibles para el cierre.

Presenta:

- Identificador de la caja.
- Usuario responsable.
- Fecha de apertura.
- Monto inicial.
- Total de ingresos.
- Total de salidas.
- Monto esperado.
- Movimientos registrados.

Sus principales acciones son:

- **Actualizar:** vuelve a consultar la información de la caja y sus movimientos.
- **Cerrar Caja:** solicita el monto contado y una observación opcional, calcula la diferencia y solicita el cierre al servicio.

## 7. Estructura de la base de datos

### 7.1. Tabla `Caja`

Almacena las sesiones de caja, los usuarios responsables de la apertura y el cierre, las fechas, los importes y el estado.

Su clave primaria es `id_caja`. Los usuarios se relacionan mediante sus identificadores y el usuario de cierre es opcional. Los importes se almacenan mediante tipos decimales para mantener la precisión monetaria.

### 7.2. Tabla `Movimiento_Caja`

Almacena los ingresos y las salidas de dinero.

Incluye referencias a la caja y al usuario, tipo de movimiento, concepto, importe, método de pago, referencias opcionales a otras operaciones, número de comprobante, descripción y estado activo.

Los movimientos pueden desactivarse mediante el campo `activo`, y los cálculos de ingresos y salidas consideran únicamente los movimientos activos.

## 8. Integración con Ventas

La integración se realiza en `VentaService.registrarVentaCompleta(Venta, List<DetalleVenta>)`.

Dentro de una misma transacción, el servicio:

1. Comprueba que exista una caja abierta.
2. Registra la venta y sus detalles.
3. Actualiza el inventario y registra las salidas correspondientes en Kardex.
4. Inserta un movimiento de tipo `Ingreso` y concepto `Venta`, asociado a la caja, el usuario y la venta.
5. Calcula los ingresos, las salidas y el monto esperado.
6. Actualiza los totales de caja.
7. Confirma los cambios mediante `commit()`.

Si ocurre un error, ejecuta `rollback()` para revertir los cambios incluidos en esa transacción.

Una venta cobrada requiere que exista una caja abierta.

## 9. Integración con Kardex

Las devoluciones monetarias relacionadas con la gestión de productos defectuosos se relacionan con Caja.

El proceso permite registrar el movimiento monetario correspondiente y actualizar los totales de la caja, manteniendo diferenciadas las operaciones de inventario de las operaciones de dinero.

## 10. Reglas y fórmulas de caja

Las reglas principales son:

- El monto de apertura no puede ser negativo.
- Los movimientos monetarios deben registrar importes positivos.
- Los ingresos y las salidas se calculan considerando los movimientos activos.
- El monto esperado se actualiza a partir de la apertura, los ingresos y las salidas.
- Al cerrar la caja se registra el monto contado, la diferencia, el usuario responsable y la fecha.
- El cierre cambia el estado de la caja a `Cerrada`.
- Los totales se actualizan mientras la caja permanece abierta.

**Monto esperado**

`Monto esperado = Monto de apertura + Total de ingresos - Total de salidas`

**Diferencia de cierre**

`Diferencia = Monto contado - Monto esperado`

Una diferencia positiva representa un excedente; una diferencia negativa representa un faltante; y una diferencia igual a cero indica que el monto contado coincide con el esperado.

## 11. Flujo general

1. El usuario accede a la gestión de Caja.
2. El sistema consulta si existe una caja abierta.
3. Si no existe, solicita el monto inicial y registra la apertura.
4. Durante la jornada se registran los movimientos monetarios asociados a las operaciones del sistema.
5. Las ventas completadas generan un ingreso y actualizan los totales.
6. El usuario consulta los movimientos desde `CajaDialog`.
7. Al finalizar, introduce el monto contado y una observación opcional.
8. El sistema calcula la diferencia y registra el cierre.

## 12. Consideraciones técnicas

- Los importes monetarios utilizan `BigDecimal`.
- Los movimientos mantienen referencias a la caja y al usuario responsable.
- Los movimientos inactivos no se consideran en los cálculos de ingresos y salidas.
- Las operaciones relacionadas con Ventas se coordinan mediante transacciones.
- La apertura y el cierre mantienen el estado de la sesión de caja.
- La existencia de una caja abierta es una condición necesaria para completar una venta cobrada.

## 13. Resultado del módulo

El módulo de Caja permite controlar las sesiones de apertura y cierre, consultar los movimientos monetarios y mantener los totales de la jornada.

Su integración con Ventas y las operaciones de devolución monetaria permite relacionar los movimientos de dinero con los procesos comerciales de Ferretería Colorín.
