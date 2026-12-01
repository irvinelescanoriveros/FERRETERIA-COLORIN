# Módulo de Proveedores

## 1. Descripción general

El módulo de Proveedores permite registrar, consultar, actualizar, buscar y gestionar el estado de las empresas proveedoras de la ferretería.

Está desarrollado en Java Swing y utiliza MySQL para almacenar la información en la tabla `Proveedor` de la base de datos `bd_colorin`.

La implementación utiliza una arquitectura por capas que separa el modelo, el acceso a datos, el servicio, el controlador y la interfaz gráfica.

## 2. Modelo: `Proveedor.java`

**Paquete:** `pe.ferreteria.modelo`

Representa la información de cada proveedor.

Sus principales atributos son:

- `idProveedor`: identificador del proveedor.
- `empresa`: nombre de la empresa.
- `ruc`: número de RUC.
- `contacto`: persona de contacto.
- `telefono`: teléfono de contacto.
- `correo`: correo electrónico.
- `direccion`: dirección del proveedor.
- `activo`: indica si el proveedor se encuentra activo o inactivo.

Incluye constructores, getters y setters para gestionar sus atributos.

## 3. Acceso a datos: `ProveedorDAO.java`

**Paquete:** `pe.ferreteria.dao`

Gestiona las operaciones de persistencia sobre la tabla `Proveedor` mediante JDBC, utilizando `PreparedStatement` y `ResultSet`.

Sus principales métodos son:

- `insertar()`: registra un nuevo proveedor.
- `listar()`: obtiene únicamente los proveedores activos.
- `listarTodos()`: obtiene los proveedores activos e inactivos.
- `actualizar()`: modifica la información de un proveedor.
- `cambiarEstado()`: actualiza el campo `activo` para activar o desactivar un proveedor.
- `existeRuc()`: verifica si un RUC ya está registrado, considerando el identificador indicado.

Las consultas utilizan parámetros para evitar concatenar directamente los valores recibidos en las sentencias SQL.

## 4. Servicio: `ProveedorService.java`

**Paquete:** `pe.ferreteria.servicio`

Actúa como intermediario entre el controlador y el DAO.

Sus responsabilidades incluyen:

- Registrar proveedores.
- Consultar proveedores activos.
- Consultar todos los proveedores, incluidos los inactivos.
- Actualizar información.
- Cambiar el estado de un proveedor.
- Verificar la existencia de un RUC.

También valida que el identificador sea válido antes de solicitar un cambio de estado.

## 5. Controlador: `ProveedorController.java`

**Paquete:** `pe.ferreteria.controlador`

Conecta la interfaz gráfica con la capa de servicio.

Expone los métodos utilizados por la vista:

- `registrar()`
- `listar()`
- `listarTodos()`
- `actualizar()`
- `cambiarEstado()`
- `existeRuc()`

El controlador delega las operaciones al servicio y no ejecuta directamente consultas SQL.

## 6. Interfaz gráfica: `ProveedorPanel.java`

**Paquete:** `pe.ferreteria.vista`

Implementa la pantalla de gestión de proveedores mediante componentes Swing.

### Funcionalidades

- **Registro:** permite ingresar los datos de una nueva empresa proveedora.
- **Listado:** muestra los proveedores en una tabla con sus datos y una columna adicional de Estado.
- **Edición:** permite actualizar la información del proveedor seleccionado. Los campos Empresa y RUC quedan bloqueados durante la edición.
- **Búsqueda:** permite buscar por empresa, RUC, contacto, teléfono, correo o dirección.
- **Filtro por estado:** permite seleccionar entre Todos, Activos e Inactivos.
- **Cambio de estado:** permite desactivar proveedores activos y reactivar proveedores inactivos.
- **Limpieza:** permite limpiar los campos y recuperar el listado.

### Gestión del estado

La eliminación física fue reemplazada por la gestión del estado del proveedor.

El botón cambia su texto según el estado del registro seleccionado:

- **Desactivar:** cambia el estado de Activo a Inactivo.
- **Activar:** cambia el estado de Inactivo a Activo.
- **Cambiar estado:** aparece cuando no hay un proveedor seleccionado.

Antes de realizar el cambio, la interfaz solicita confirmación. Si la operación se completa correctamente, actualiza la tabla y limpia la selección.

### Validaciones del formulario

- La empresa es obligatoria.
- El RUC debe contener exactamente 11 dígitos numéricos.
- El contacto es obligatorio.
- El teléfono es obligatorio y solo puede contener números.
- La dirección es obligatoria.
- El correo electrónico es opcional.
- Antes del registro, se comprueba que no exista otro proveedor con el mismo RUC.

## 7. Estructura de la base de datos

La tabla `Proveedor` pertenece a la base de datos `bd_colorin`.

| Campo | Función |
|---|---|
| `id_proveedor` | Identificador principal del proveedor. |
| `empresa` | Nombre de la empresa proveedora. |
| `ruc` | Número de RUC. |
| `contacto` | Persona de contacto. |
| `telefono` | Teléfono de contacto. |
| `correo` | Correo electrónico. |
| `direccion` | Dirección del proveedor. |
| `activo` | Estado del registro: activo o inactivo. |

El campo `activo` permite conservar los registros y controlar su disponibilidad sin eliminarlos físicamente de la base de datos.

## 8. Resultado del módulo

El módulo permite administrar la información de los proveedores y controlar su estado mediante una gestión de activación y desactivación.

La tabla muestra el estado de cada proveedor y permite filtrar los registros por Todos, Activos e Inactivos. De esta manera, se conserva el historial de proveedores registrados y se facilita su consulta y reactivación cuando sea necesario.

La arquitectura por capas mantiene separadas las responsabilidades de presentación, control, lógica de servicio y persistencia.
