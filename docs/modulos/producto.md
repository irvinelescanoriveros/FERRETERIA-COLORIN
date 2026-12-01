# Módulo de Productos

## 1. Descripción general

El módulo de Productos permite administrar el catálogo de productos de la Ferretería Colorín. Incluye el registro, consulta, edición, búsqueda y gestión del estado de los productos. También permite asociar cada producto con una categoría y una marca.

Está desarrollado en Java con Swing y utiliza MySQL para almacenar los datos en la tabla `Producto` de la base de datos `bd_colorin`.

La implementación utiliza una arquitectura por capas que separa el modelo, el acceso a la base de datos, la lógica de servicio, el controlador y la interfaz gráfica.

## 2. Modelo: `Producto.java`

**Paquete:** `pe.ferreteria.modelo`

La clase `Producto` representa la información de cada producto del sistema.

Sus principales atributos son:

- `idProducto`: identificador del producto.
- `codigo`: código único del producto.
- `nombre`: nombre del producto.
- `idCategoria`: identificador de la categoría asociada.
- `idMarca`: identificador de la marca asociada.
- `unidad`: unidad de medida.
- `estante`: ubicación del producto en el almacén.
- `nivel`: nivel o posición dentro del estante.
- `descripcion`: descripción adicional.
- `activo`: indica si el producto se encuentra activo o inactivo.

Incluye constructores, getters y setters para gestionar sus atributos.

## 3. Acceso a datos: `ProductoDAO.java`

**Paquete:** `pe.ferreteria.dao`

La clase `ProductoDAO` implementa las operaciones de persistencia sobre la tabla `Producto` mediante JDBC.

Sus principales métodos son:

- `insertar()`: registra un nuevo producto.
- `listar()`: recupera únicamente los productos activos.
- `listarTodos()`: recupera los productos activos e inactivos.
- `actualizar()`: modifica los datos del producto seleccionado.
- `cambiarEstado()`: actualiza el campo `activo` para activar o desactivar un producto.
- `existeCodigo()`: comprueba si un código ya se encuentra registrado, excluyendo el identificador indicado.
- `buscarPorCodigo()`: busca un producto mediante su código, considerando únicamente los productos activos.
- `buscarParaDashboard()`: obtiene información de un producto activo mediante su identificador.

Las consultas parametrizadas utilizan `PreparedStatement` y los recursos se gestionan mediante `try-with-resources`.

## 4. Servicio: `ProductoService.java`

**Paquete:** `pe.ferreteria.servicio`

La clase `ProductoService` actúa como intermediario entre el controlador y el DAO.

Sus responsabilidades son:

- Registrar productos.
- Consultar productos activos.
- Consultar todos los productos, incluidos los inactivos.
- Actualizar la información de los productos.
- Cambiar el estado de un producto.
- Comprobar la existencia de códigos.
- Buscar productos por código.
- Obtener información de productos para el dashboard.

## 5. Controlador: `ProductoController.java`

**Paquete:** `pe.ferreteria.controlador`

La clase `ProductoController` conecta la interfaz gráfica con la capa de servicio.

Expone los métodos necesarios para registrar, listar, actualizar y cambiar el estado de los productos, así como comprobar códigos y realizar búsquedas.

El controlador delega las operaciones al servicio y no ejecuta directamente sentencias SQL.

## 6. Interfaz gráfica: `ProductoPanel.java`

**Paquete:** `pe.ferreteria.vista`

La clase `ProductoPanel` implementa la interfaz del módulo mediante componentes Swing. Utiliza `ProductoController` para ejecutar las operaciones y presenta los registros en una tabla.

### Funcionalidades

- **Listado:** muestra el identificador, código, nombre, categoría, marca, unidad, estante, nivel, descripción y estado del producto.
- **Registro:** permite ingresar nuevos productos y validar sus datos antes de guardarlos.
- **Edición:** permite modificar la información del producto seleccionado. El código del producto permanece bloqueado durante la edición.
- **Búsqueda:** permite localizar productos por código, nombre, categoría, unidad, estante, nivel y marca.
- **Filtro por estado:** permite seleccionar entre Activos, Inactivos y Todos.
- **Cambio de estado:** permite desactivar productos activos y reactivar productos inactivos.
- **Limpieza:** permite limpiar los campos y recuperar el estado inicial del formulario.

### Gestión del estado

La eliminación física fue reemplazada por la gestión del estado del producto.

La tabla incluye una columna adicional denominada Estado, que muestra si cada producto está Activo o Inactivo.

El botón cambia su texto según el registro seleccionado:

- **Desactivar:** cambia el estado de Activo a Inactivo.
- **Activar:** cambia el estado de Inactivo a Activo.
- **Cambiar estado:** aparece cuando no hay un producto seleccionado.

Antes de ejecutar el cambio, la interfaz solicita confirmación. Cuando la operación se completa correctamente, actualiza la tabla y limpia los campos.

El filtro permite consultar:

- **Activos:** muestra únicamente productos activos.
- **Inactivos:** muestra únicamente productos inactivos.
- **Todos:** muestra ambos estados.

La búsqueda de productos también respeta el filtro de estado seleccionado.

### Validaciones del formulario

- Se validan los campos obligatorios antes del registro y la actualización.
- El código debe contener dígitos.
- El estante debe contener letras.
- El nivel debe contener dígitos.
- La descripción es opcional.
- Se comprueba que el código no esté registrado en otro producto antes de guardar.

### Dependencias de Categoría y Marca

`ProductoPanel` utiliza `CategoriaController` y `MarcaController` para cargar las opciones disponibles en los campos de selección y obtener los identificadores correspondientes.

Estos identificadores se asignan a `idCategoria` e `idMarca` antes de registrar o actualizar un producto.

Los componentes propios de Categoría y Marca se documentan por separado en el archivo conjunto de esos módulos.

## 7. Estructura de la base de datos

La tabla `Producto` pertenece a la base de datos `bd_colorin`.

| Campo | Función |
|---|---|
| `id_producto` | Clave primaria autoincremental. |
| `codigo` | Código del producto. |
| `nombre` | Nombre del producto. |
| `id_categoria` | Clave foránea que referencia a `Categoria`. |
| `id_marca` | Clave foránea que referencia a `Marca`. |
| `unidad` | Unidad de medida. |
| `estante` | Ubicación del producto. |
| `nivel` | Nivel o posición dentro del estante. |
| `descripcion` | Descripción adicional. |
| `activo` | Estado del producto: activo o inactivo. |

Las claves foráneas permiten asociar cada producto con una categoría y una marca existentes.

El campo `activo` permite conservar los registros y controlar su disponibilidad sin eliminarlos físicamente de la base de datos.

## 8. Observaciones técnicas

1. **Conservación de registros:** los productos desactivados permanecen almacenados en la base de datos.
2. **Código único:** la validación de códigos y la restricción de unicidad de la base de datos evitan duplicados.
3. **Productos disponibles:** las consultas `listar()` y `buscarPorCodigo()` consideran únicamente productos activos.
4. **Consulta general:** `listarTodos()` permite recuperar productos de ambos estados para la gestión desde la interfaz.
5. **Integración:** otros módulos pueden consultar productos activos para sus respectivas operaciones.

## 9. Resultado del módulo

El módulo permite administrar el catálogo de productos y mantener organizada la información relacionada con categorías, marcas y ubicaciones de almacén.

La columna Estado y el filtro por Activos, Inactivos y Todos facilitan la consulta y administración de los registros. La activación y desactivación permiten conservar la información de los productos sin recurrir a su eliminación física.

La arquitectura por capas mantiene separadas las responsabilidades de presentación, control, lógica de servicio y persistencia.

