# Módulo de Usuarios

## 1. Descripción general

El módulo de Usuarios permite registrar, consultar, actualizar y gestionar el estado de las cuentas del sistema. También participa en el inicio de sesión e identifica al usuario autenticado para controlar el acceso a los módulos según su rol.

Está desarrollado en Java Swing y utiliza MySQL para almacenar la información en la tabla `Usuario` de la base de datos `bd_colorin`.

La implementación utiliza una arquitectura por capas que separa el modelo, el acceso a datos, el servicio, el controlador y la interfaz gráfica.

## 2. Modelo: `Usuario.java`

**Paquete:** `pe.ferreteria.modelo`

Representa la información de cada usuario del sistema.

Sus principales atributos son:

- `idUsuario`: identificador del usuario.
- `username`: nombre de usuario.
- `nombre`: nombres del usuario.
- `apellidos`: apellidos del usuario.
- `correo`: correo electrónico.
- `password`: contraseña.
- `rol`: rol asignado.
- `activo`: indica si la cuenta se encuentra activa o inactiva.

Incluye constructores, getters y setters para gestionar sus atributos.

## 3. Acceso a datos: `UsuarioDAO.java`

**Paquete:** `pe.ferreteria.dao`

Gestiona las operaciones de persistencia de la tabla `Usuario` mediante JDBC y consultas parametrizadas con `PreparedStatement`.

Sus principales métodos son:

- `insertar()`: registra un nuevo usuario y su estado inicial.
- `listar()`: obtiene únicamente los usuarios activos, excluyendo las cuentas con rol WEB.
- `listarTodos()`: obtiene los usuarios activos e inactivos, excluyendo las cuentas con rol WEB.
- `listarKardex()`: obtiene todos los usuarios activos, incluidas las cuentas WEB, para identificar a los responsables de los movimientos de Kardex.
- `actualizar()`: modifica el nombre de usuario, nombres, apellidos, correo y rol.
- `cambiarEstado()`: actualiza el campo `activo` para activar o desactivar una cuenta.
- `existeUsername()`: comprueba si un nombre de usuario ya está registrado.
- `cambiarPassword()`: actualiza la contraseña.
- `buscarActivoPorUsername()`: busca una cuenta activa para el proceso de autenticación.
- `buscarPorId()`: busca un usuario mediante su identificador.
- `obtenerPassword()`: obtiene la contraseña almacenada para verificar la identidad del usuario.
- `actualizarPerfil()`: actualiza los datos personales de la cuenta y, opcionalmente, la contraseña.

Las operaciones utilizan consultas SQL parametrizadas y manejo de excepciones.

## 4. Servicio: `UsuarioService.java`

**Paquete:** `pe.ferreteria.servicio`

Actúa como intermediario entre los controladores y el DAO, además de aplicar las reglas de negocio relacionadas con las cuentas.

Sus principales responsabilidades son:

- Registrar usuarios y almacenar sus contraseñas mediante hash PBKDF2.
- Consultar usuarios activos o todos los usuarios de gestión, según la operación.
- Actualizar la información de las cuentas.
- Activar y desactivar usuarios.
- Evitar que un usuario desactive su propia cuenta.
- Comprobar la existencia de nombres de usuario.
- Gestionar el cambio de contraseña.
- Autenticar usuarios y verificar sus credenciales.
- Actualizar los datos personales de la cuenta del usuario autenticado.

El método `listarKardex()` permite consultar los usuarios activos, incluidas las cuentas WEB, para identificar a los responsables de los movimientos de inventario.

## 5. Controladores

**Clases:** `UsuarioController.java` y `LoginController.java`  
**Paquete:** `pe.ferreteria.controlador`

### UsuarioController

Conecta la interfaz de gestión con el servicio y expone las operaciones de registro, consulta, actualización, cambio de estado, comprobación del nombre de usuario y cambio de contraseña.

También permite actualizar los datos de la cuenta propia mediante `actualizarMiCuenta()`.

### LoginController

Gestiona el inicio de sesión. Utiliza `UsuarioService` para verificar las credenciales y comprobar que la cuenta se encuentre activa.

Las cuentas con rol WEB no pueden iniciar sesión mediante la interfaz de escritorio.

## 6. Interfaz gráfica

**Clases:** `LoginForm.java`, `UsuarioPanel.java`, `MainForm.java` y `KardexPanel.java`  
**Paquete:** `pe.ferreteria.vista`

- `LoginForm`: permite ingresar el nombre de usuario y la contraseña para acceder al sistema.
- `UsuarioPanel`: permite registrar, consultar, editar y gestionar el estado de las cuentas.
- `MainForm`: muestra el nombre y rol del usuario autenticado, además de controlar la visibilidad de los módulos según sus permisos.
- `KardexPanel`: utiliza `UsuarioService.listarKardex()` para identificar a los usuarios asociados a los movimientos de inventario.

### Funcionalidades de UsuarioPanel

- **Registro:** permite crear nuevas cuentas con nombre de usuario, contraseña, nombres, apellidos, correo y rol.
- **Listado:** muestra los usuarios en una tabla con una columna adicional de Estado.
- **Edición:** permite actualizar los datos del usuario seleccionado y cambiar su contraseña de manera opcional.
- **Búsqueda y consulta:** permite trabajar con los registros disponibles en la tabla.
- **Filtro por estado:** permite seleccionar entre Activos, Inactivos y Todos.
- **Cambio de estado:** permite desactivar cuentas activas y reactivar cuentas inactivas.
- **Limpieza:** permite vaciar los campos y recuperar la selección inicial.

### Gestión del estado

La eliminación física fue reemplazada por la gestión del estado de las cuentas.

El botón cambia su texto según el estado del usuario seleccionado:

- **Desactivar:** cambia el estado de Activo a Inactivo.
- **Activar:** cambia el estado de Inactivo a Activo.
- **Cambiar estado:** aparece cuando no hay un usuario seleccionado.

Antes de realizar el cambio, la interfaz solicita confirmación. No se permite desactivar la propia cuenta que tiene la sesión iniciada.

Cuando el cambio se realiza correctamente, se actualiza la tabla y se limpian los campos.

### Roles del sistema

Los roles operativos de escritorio son:

- **Administrador:** dispone de acceso general a los módulos.
- **Vendedor:** cuenta con acceso a las funciones correspondientes a ventas.
- **Almacen:** dispone de acceso a las funciones correspondientes a almacén e inventario.
- **WEB:** cuenta técnica utilizada para identificar operaciones realizadas desde el ecommerce.

El rol WEB está reservado para operaciones internas y no aparece en el listado habitual ni entre las opciones de asignación de roles de la interfaz de escritorio.

## 7. Estructura de la base de datos

La tabla `Usuario` pertenece a la base de datos `bd_colorin`.

| Campo | Función |
|---|---|
| `id_usuario` | Identificador principal y autoincremental. |
| `username` | Nombre de usuario, obligatorio y único. |
| `nombre` | Nombres del usuario. |
| `apellidos` | Apellidos del usuario. |
| `correo` | Correo electrónico, obligatorio y único. |
| `password` | Contraseña almacenada mediante hash. |
| `rol` | Rol asignado a la cuenta. |
| `activo` | Estado de la cuenta: activa o inactiva. |

El campo `activo` permite conservar los registros y controlar su disponibilidad sin eliminarlos físicamente de la base de datos.

## 8. Seguridad y observaciones técnicas

- Las contraseñas nuevas se almacenan mediante hash PBKDF2 utilizando la clase `Seguridad`.
- Durante la autenticación se verifica la contraseña y se comprueba que la cuenta esté activa.
- Las contraseñas antiguas en texto plano pueden migrarse a hash durante el inicio de sesión.
- Las cuentas inactivas no pueden autenticarse.
- Los nombres de usuario se consideran únicos incluso cuando pertenecen a cuentas inactivas.
- El servicio impide que el usuario con sesión iniciada desactive su propia cuenta.
- La cuenta WEB se excluye de la gestión habitual de usuarios de escritorio, pero puede aparecer en las consultas utilizadas para identificar operaciones de Kardex.
- La opción Mi Cuenta permite modificar los nombres, apellidos y correo del usuario autenticado. También permite cambiar la contraseña, previa verificación de la contraseña actual. No permite modificar el rol ni el estado de la cuenta.

## 9. Resultado del módulo

El módulo permite administrar las cuentas del sistema, controlar su estado y gestionar la autenticación de los usuarios.

La columna Estado y el filtro por Activos, Inactivos y Todos facilitan la consulta y administración de las cuentas. La activ
