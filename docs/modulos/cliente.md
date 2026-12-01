# Módulo de Clientes

## 1. Descripción general

El módulo de Clientes permite registrar, consultar, actualizar y administrar el estado de los clientes de la Ferretería Colorín.

Admite dos tipos de cliente:

- **Persona Natural:** identificada mediante DNI.
- **Persona Jurídica:** identificada mediante RUC.

Está organizado en las capas Modelo, DAO, Servicio, Controlador e Interfaz gráfica. El acceso a los datos se realiza mediante JDBC y la conexión compartida del proyecto.

Sus principales funciones son:

- Registrar personas naturales y jurídicas.
- Consultar clientes activos e inactivos.
- Buscar clientes por identificación y datos personales o comerciales.
- Editar la información de un cliente.
- Activar y desactivar clientes.
- Filtrar los registros por estado.
- Comprobar si el DNI o RUC ya está registrado.

## 2. Modelo: `Cliente.java`

**Paquete:** `pe.ferreteria.modelo`

La clase `Cliente` representa la información de cada cliente mediante los siguientes atributos:

| Atributo | Descripción |
|---|---|
| `idCliente` | Identificador del cliente. |
| `tipoCliente` | Tipo de cliente: Natural o Jurídica. |
| `dni` | Documento de identidad de una persona natural. |
| `ruc` | Registro Único de Contribuyentes de una persona jurídica. |
| `nombre` | Nombre de la persona natural. |
| `apellidos` | Apellidos de la persona natural. |
| `razonSocial` | Razón social de la persona jurídica. |
| `contacto` | Persona de contacto de una empresa. |
| `telefono` | Número telefónico. |
| `direccion` | Dirección del cliente. |
| `activo` | Indica si el cliente está activo o inactivo. |

La clase dispone de constructores, getters y setters.

El método `toString()` devuelve el nombre completo cuando el tipo de cliente es Natural; para los demás tipos devuelve la razón social.

## 3. Acceso a datos: `ClienteDAO.java`

**Paquete:** `pe.ferreteria.dao`

La clase `ClienteDAO` implementa las operaciones de acceso a la tabla `Cliente` mediante JDBC.

### Métodos principales

- `insertar(Cliente cliente)`: registra un cliente con sus datos personales o comerciales y su estado.
- `listar()`: consulta únicamente los clientes activos y los ordena por identificador.
- `listarTodos()`: recupera los clientes activos e inactivos.
- `actualizar(Cliente cliente)`: modifica los datos personales o comerciales del cliente seleccionado.
- `cambiarEstado(int idCliente, boolean activo)`: actualiza el estado del cliente sin eliminar físicamente el registro.
- `existeDni(String dni, int idCliente)`: comprueba si otro cliente utiliza el mismo DNI, excluyendo el identificador indicado.
- `existeRuc(String ruc, int idCliente)`: comprueba si otro cliente utiliza el mismo RUC, excluyendo el identificador indicado.
- `buscarPorId(int idCliente)`: busca un cliente mediante su identificador.

El DAO utiliza `PreparedStatement` para ejecutar consultas parametrizadas y `ResultSet` para recuperar los datos. Los recursos JDBC se administran mediante bloques `try-with-resources`.

### Manejo de errores

Las operaciones de inserción, actualización y cambio de estado devuelven `false` cuando ocurre un error SQL.

Los métodos de listado devuelven la lista recopilada, que puede estar vacía si ocurre un error.

Los métodos `existeDni()` y `existeRuc()` devuelven `true` ante un error SQL, aplicando una validación de fallo seguro para impedir que se continúe con un registro cuando no se pudo comprobar la existencia de duplicados.

## 4. Servicio: `ClienteService.java`

**Paquete:** `pe.ferreteria.servicio`

La clase `ClienteService` actúa como intermediaria entre el controlador y el DAO.

Sus responsabilidades son:

- Registrar clientes.
- Consultar clientes activos.
- Consultar todos los clientes.
- Actualizar información.
- Cambiar el estado de los clientes.
- Comprobar la existencia de DNI y RUC.
- Buscar clientes por identificador.

### Regla especial: Consumidor Final

El servicio define el identificador `ID_CONSUMIDOR_FINAL = 1`.

No permite desactivar el cliente cuyo identificador es 1. También rechaza identificadores menores o iguales a cero al realizar un cambio de estado.

Esta regla protege el registro de Consumidor Final, utilizado por las operaciones de venta.

## 5. Controlador: `ClienteController.java`

**Paquete:** `pe.ferreteria.controlador`

La clase `ClienteController` conecta la interfaz gráfica con la capa de servicio.

Expone las operaciones necesarias para:

- Registrar y listar clientes.
- Consultar todos los clientes.
- Actualizar información.
- Cambiar el estado.
- Verificar la existencia de DNI y RUC.
- Buscar clientes por identificador.

El controlador delega las operaciones al servicio y no ejecuta directamente sentencias SQL.

## 6. Interfaz gráfica: `ClientePanel.java`

**Paquete:** `pe.ferreteria.vista`

La interfaz está desarrollada con Swing y permite administrar los clientes mediante formularios, botones, una tabla y cuadros de diálogo `JOptionPane`.

### Formulario de Persona Natural

Incluye los campos:

- DNI.
- Nombre.
- Apellidos.
- Teléfono.
- Dirección.

El DNI, el nombre y los apellidos son obligatorios.

El DNI debe contener exactamente ocho dígitos. El teléfono es opcional, pero si se proporciona debe contener únicamente números.

### Formulario de Persona Jurídica

Incluye los campos:

- RUC.
- Razón social.
- Contacto.
- Teléfono.
- Dirección.

El RUC y la razón social son obligatorios.

El RUC debe contener exactamente once dígitos. El teléfono es opcional, pero si se proporciona debe contener únicamente números.

Los botones de opción permiten seleccionar el tipo de cliente. La interfaz habilita los campos correspondientes a la selección.

Durante la edición, el DNI o el RUC se bloquea para impedir su modificación desde el formulario.

### Gestión del estado

La eliminación física fue reemplazada por la gestión del estado del cliente.

La tabla incluye una columna adicional denominada Estado, que muestra si el cliente está Activo o Inactivo.

El botón de cambio de estado modifica su texto según el registro seleccionado:

- **Desactivar:** para clientes activos.
- **Activar:** para clientes inactivos.
- **Cambiar estado:** cuando no hay un cliente seleccionado.

Antes de realizar la operación, la interfaz solicita confirmación.

Cuando el cambio se completa correctamente, se actualiza la tabla y se limpian los campos.

**Protección de Consumidor Final:** la interfaz impide desactivar el cliente con identificador 1 y muestra un mensaje indicando que no puede desactivarse. Esta restricción también está implementada en la capa de servicio.

### Filtro por estado

El selector permite consultar:

- **Activos:** muestra únicamente los clientes activos.
- **Inactivos:** muestra únicamente los clientes inactivos.
- **Todos:** muestra ambos estados.

El filtrado se aplica tanto al cargar la tabla como al realizar búsquedas.

### Búsqueda de clientes

El campo de búsqueda permite filtrar los registros por:

- DNI o RUC.
- Nombre o razón social.
- Apellidos o contacto.
- Teléfono.
- Dirección.

La búsqueda se realiza sobre la lista cargada en memoria y respeta el filtro de estado seleccionado.

### Botones y operaciones

- **Guardar:** valida los datos, comprueba la existencia del DNI o RUC y registra el cliente.
- **Editar:** utiliza el cliente seleccionado, valida los cambios y actualiza la información.
- **Cambiar estado:** activa o desactiva el cliente seleccionado, previa confirmación.
- **Limpiar:** vacía los campos, restablece el formulario al tipo Persona Natural y limpia la selección.

## 7. Estructura de la base de datos

La tabla `Cliente` pertenece a la base de datos `bd_colorin`.

| Campo | Función |
|---|---|
| `id_cliente` | Clave primaria autoincremental. |
| `tipo_cliente` | Define si el cliente es Natural o Jurídica. |
| `dni` | Documento de identidad de persona natural. |
| `ruc` | Registro tributario de persona jurídica. |
| `nombre` | Nombre de la persona natural. |
| `apellidos` | Apellidos de la persona natural. |
| `razon_social` | Nombre comercial o razón social. |
| `contacto` | Persona de contacto de la empresa. |
| `telefono` | Número telefónico. |
| `direccion` | Dirección del cliente. |
| `activo` | Estado del cliente: activo o inactivo. |

Los campos DNI y RUC cuentan con restricciones de unicidad en la base de datos.

El campo `activo` permite conservar los registros y controlar su disponibilidad sin eliminarlos físicamente.

## 8. Observaciones técnicas

1. **Conservación de registros:** los clientes desactivados permanecen almacenados en la base de datos y pueden consultarse mediante `listarTodos()`.

2. **DNI y RUC únicos:** las comprobaciones del DAO consideran los registros activos e inactivos. Además, las restricciones de unicidad de la base de datos impiden reutilizar documentos ya registrados.

3. **Fallo seguro:** si ocurre un error SQL al comprobar DNI o RUC, el DAO devuelve `true`, evitando que la operación continúe como si no existiera un duplicado.

4. **Consumidor Final:** el cliente con identificador 1 no puede desactivarse. La protección está implementada tanto en la interfaz como en el servicio.

5. **Actualización:** el método `actualizar()` modifica los datos del cliente, pero no modifica el campo `activo`.

6. **Búsqueda por identificador:** `buscarPorId()` no filtra por estado, por lo que puede recuperar tanto clientes activos como inactivos.

7. **Búsqueda en memoria:** el filtrado de la tabla utiliza la lista previamente cargada. Los cambios realizados directamente en la base de datos no aparecen hasta que se recarga la información.

## 9. Resultado del módulo

El módulo de Clientes permite administrar personas naturales y jurídicas desde la aplicación de escritorio.

La incorporación del estado y del filtro por Activos, Inactivos y Todos facilita la gestión de los registros y permite conservar la información histórica sin eliminar físicamente los clientes.

La protección especial del cliente Consumidor Final garantiza que este registro permanezca disponible para las operaciones que lo requieren.

La arquitectura por capas mantiene separadas las responsabilidades de presentación, control, servicio y persistencia.
