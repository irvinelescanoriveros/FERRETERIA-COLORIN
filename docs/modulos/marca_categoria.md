# Módulos de Categorías y Marcas

## 1. Descripción general

Los módulos de Categorías y Marcas permiten organizar y clasificar los productos de Ferretería Colorín. Ambos mantienen información complementaria del catálogo y facilitan la identificación de los artículos durante las operaciones de compra, recepción, inventario y venta.

Cada módulo cuenta con su propio modelo, DAO, servicio y controlador. Su administración se encuentra integrada en la interfaz del módulo de Productos.

## 2. Módulo de Categorías

### 2.1. Modelo: `Categoria.java`

**Paquete:** `pe.ferreteria.modelo`

La clase `Categoria` representa una clasificación utilizada para agrupar productos.

Sus atributos principales son:

- `idCategoria`: identificador de la categoría.
- `nombre`: nombre de la categoría.
- `descripcion`: descripción adicional.
- `activo`: estado del registro.

Incluye constructores y métodos de acceso para representar la información de las categorías.

### 2.2. Acceso a datos: `CategoriaDAO.java`

**Paquete:** `pe.ferreteria.dao`

Administra las operaciones de persistencia sobre la tabla `Categoria`.

Sus principales operaciones permiten:

- Registrar categorías.
- Consultar las categorías disponibles.
- Actualizar la información de una categoría.
- Realizar la baja lógica de una categoría.
- Comprobar la existencia de nombres duplicados.

Utiliza JDBC y consultas parametrizadas mediante `PreparedStatement`. Los recursos de conexión y consulta se administran mediante `try-with-resources`.

### 2.3. Servicio: `CategoriaService.java`

**Paquete:** `pe.ferreteria.servicio`

Actúa como intermediario entre el controlador y `CategoriaDAO`. Expone las operaciones necesarias para administrar las categorías y delega en el DAO las tareas de persistencia.

### 2.4. Controlador: `CategoriaController.java`

**Paquete:** `pe.ferreteria.controlador`

Conecta las solicitudes de la interfaz gráfica con `CategoriaService`. Permite ejecutar las operaciones de registro, consulta, actualización, eliminación lógica y comprobación de nombres.

## 3. Módulo de Marcas

### 3.1. Modelo: `Marca.java`

**Paquete:** `pe.ferreteria.modelo`

La clase `Marca` representa una marca comercial asociada a los productos.

Sus atributos principales son:

- `idMarca`: identificador de la marca.
- `nombre`: nombre de la marca.
- `descripcion`: descripción adicional.
- `activo`: estado del registro.

Incluye constructores, métodos de acceso y una representación textual del nombre para facilitar su presentación en los componentes de selección.

### 3.2. Acceso a datos: `MarcaDAO.java`

**Paquete:** `pe.ferreteria.dao`

Administra las operaciones de persistencia sobre la tabla `Marca`.

Sus principales operaciones permiten:

- Registrar marcas.
- Consultar las marcas disponibles.
- Actualizar la información de una marca.
- Realizar la baja lógica de una marca.
- Comprobar la existencia de nombres duplicados.

Utiliza JDBC, consultas parametrizadas y administración de recursos mediante `try-with-resources`.

### 3.3. Servicio: `MarcaService.java`

**Paquete:** `pe.ferreteria.servicio`

Actúa como intermediario entre el controlador y `MarcaDAO`. Expone las operaciones necesarias para administrar las marcas y delega en el DAO las tareas de persistencia.

### 3.4. Controlador: `MarcaController.java`

**Paquete:** `pe.ferreteria.controlador`

Conecta las solicitudes de la interfaz gráfica con `MarcaService`. Permite ejecutar las operaciones de registro, consulta, actualización, eliminación lógica y comprobación de nombres.

## 4. Interfaz e integración con Productos

La administración de Categorías y Marcas se encuentra integrada en `ProductoPanel`.

Desde esta interfaz se pueden gestionar los registros y seleccionar las opciones disponibles al registrar o editar un producto.

Cuando se guarda un producto, se utilizan los identificadores correspondientes para mantener las relaciones con las tablas `Categoria` y `Marca`.

## 5. Estructura de la base de datos

### Tabla `Categoria`

Almacena las categorías utilizadas para clasificar los productos.

| Campo | Función |
|---|---|
| `id_categoria` | Clave primaria autoincremental. |
| `nombre` | Nombre de la categoría. |
| `descripcion` | Descripción opcional. |
| `activo` | Estado de actividad del registro. |

### Tabla `Marca`

Almacena las marcas asociadas a los productos.

| Campo | Función |
|---|---|
| `id_marca` | Clave primaria autoincremental. |
| `nombre` | Nombre de la marca. |
| `descripcion` | Descripción opcional. |
| `activo` | Estado de actividad del registro. |

Ambas tablas mantienen la información necesaria para identificar y clasificar los productos.

## 6. Reglas de funcionamiento

- Las categorías y marcas se administran de manera independiente.
- Los nombres se validan para evitar registros duplicados.
- La edición permite mantener actualizada la información registrada.
- La baja lógica conserva los registros en la base de datos.
- Los registros se relacionan con los productos mediante sus identificadores.
- La disponibilidad de una categoría o marca se controla mediante su estado.

## 7. Relación con otros módulos

- **Productos:** utiliza las categorías y marcas para clasificar los artículos.
- **Compras:** permite identificar los productos adquiridos según su clasificación.
- **Inventario:** facilita la consulta y organización de las existencias.
- **Ventas:** permite filtrar y localizar productos por su clasificación.
- **Dashboard:** proporciona criterios de agrupación y consulta del catálogo.

## 8. Resultado de los módulos

Categorías y Marcas complementan la gestión del catálogo de Ferretería Colorín. Su administración permite mantener organizada la información de los productos y facilita su identificación durante los procesos operativos del sistema.
