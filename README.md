# SGIVFC — Sistema de Gestión de Inventario y Ventas para Ferretería Colorín

Sistema de gestión desarrollado para Ferretería Colorín, compuesto por una aplicación de escritorio en Java Swing y una tienda web complementaria. Ambos proyectos utilizan una base de datos MySQL compartida para centralizar la información del negocio.

**Repositorio de escritorio:** [FERRETERIA-COLORIN](https://github.com/irvinelescanoriveros/FERRETERIA-COLORIN)

**Repositorio web:** [ECOMMERCE-COLORIN](https://github.com/irvinelescanoriveros/ECOMMERCE-COLORIN)

---

## 1. Descripción del proyecto

El Sistema de Gestión de Inventario y Ventas para Ferretería Colorín (SGIVFC) tiene como finalidad organizar y facilitar las operaciones de la ferretería mediante herramientas para administrar productos, controlar existencias, registrar compras, gestionar ventas y consultar información del negocio.

El proyecto está dividido en dos aplicaciones independientes:

- **Aplicación de escritorio:** orientada a la gestión interna y administrativa de la ferretería.
- **Aplicación web:** permite a los clientes consultar el catálogo, administrar sus cuentas y direcciones, realizar pedidos y consultar sus compras.

Ambas aplicaciones comparten la base de datos MySQL `bd_colorin`, pero mantienen sus propios proyectos, tecnologías y responsabilidades.

## 2. Funcionalidades principales

La aplicación de escritorio cuenta con los siguientes módulos:

| Módulo | Funcionalidad |
|---|---|
| Productos | Administración de productos, categorías y marcas. |
| Clientes | Registro y gestión de clientes. |
| Proveedores | Administración de proveedores. |
| Usuarios | Gestión de usuarios y accesos según roles. |
| Compras | Registro de compras y sus detalles. |
| Recepción | Registro y verificación de mercadería recibida. |
| Inventario | Control de existencias, lotes y ubicaciones. |
| Kardex | Seguimiento de entradas, salidas y ajustes de inventario. |
| Caja | Apertura, movimientos y cierre de caja. |
| Ventas | Registro de ventas, pagos y generación de comprobantes PDF. |
| Dashboard | Consulta de indicadores y reportes del negocio. |

La aplicación web complementa estas operaciones mediante un catálogo de productos, registro e inicio de sesión de clientes, recuperación de contraseña, gestión de direcciones, pedidos y comprobantes de compra.

## 3. Tecnologías utilizadas

### Aplicación de escritorio

- **Lenguaje:** Java 24.
- **Interfaz gráfica:** Java Swing.
- **Gestión de dependencias y construcción:** Apache Maven.
- **Base de datos:** MySQL 8.4.
- **Conectividad:** MySQL Connector/J.
- **Documentos PDF:** OpenPDF.
- **Gráficos:** JFreeChart.
- **Pruebas:** JUnit 5 y Mockito.
- **Cobertura de código:** JaCoCo.

### Aplicación web

- **Backend:** Java 21 y Spring Boot.
- **Frontend:** HTML, CSS y JavaScript.
- **Acceso a datos:** Spring JDBC.
- **Base de datos:** MySQL.
- **Monitoreo:** Spring Boot Actuator.

### Herramientas complementarias

- Apache NetBeans.
- Git y GitHub.
- GitHub Actions.
- CodeQL y Dependabot.
- OWASP ZAP.
- PowerShell para despliegue, monitoreo y mantenimiento.

## 4. Arquitectura del sistema

La aplicación de escritorio utiliza una arquitectura por capas que separa las responsabilidades y facilita el mantenimiento del código.

| Capa | Responsabilidad |
|---|---|
| Vista | Interfaz gráfica desarrollada con Java Swing. |
| Controlador | Coordina las acciones de la interfaz con los servicios. |
| Servicio | Contiene las reglas de negocio y coordina las operaciones. |
| DAO | Gestiona las consultas y operaciones sobre MySQL. |
| Modelo | Representa las entidades y datos del negocio. |
| Infraestructura | Gestiona conexiones, configuración, seguridad y registro de eventos. |

La aplicación web mantiene una arquitectura independiente basada en controladores REST, servicios y acceso a datos mediante Spring JDBC.

### Base de datos compartida

Ambos proyectos utilizan la base de datos `bd_colorin`.

```text
        FERRETERIA-COLORIN
        Java Swing + Maven
                 |
                 |
                 v
          MySQL 8.4
          bd_colorin
                 ^
                 |
                 |
        ECOMMERCE-COLORIN
       Spring Boot + HTML
          CSS + JavaScript
```

Cada aplicación utiliza sus propios componentes de acceso a datos y configuración de conexión.

Para conocer la organización técnica y los componentes del sistema, consultar [docs/arquitectura.md](docs/arquitectura.md).

## 5. Usuarios y roles

El sistema de escritorio contempla tres roles principales:

- **Administrador:** acceso a todos los módulos, incluidos usuarios y dashboard.
- **Vendedor:** ventas, clientes, caja y consulta de inventario y Kardex.
- **Almacén:** productos, proveedores, compras, recepción, inventario y Kardex.

La base de datos también contempla el rol `WEB`, destinado a las cuentas de clientes de la tienda en línea. Este rol no permite iniciar sesión en la aplicación de escritorio.

Los permisos y accesos se encuentran documentados en [docs/seguridad/matriz_roles.md](docs/seguridad/matriz_roles.md).

## 6. Requisitos para ejecutar el proyecto

- JDK 24 o superior.
- Apache Maven.
- MySQL 8.4.
- Base de datos `bd_colorin`.
- Apache NetBeans (recomendado para trabajar con el proyecto).
- Git para clonar y actualizar el repositorio.

Para ejecutar ambos sistemas mediante el procedimiento integrado, también se necesita el proyecto web y sus requisitos de ejecución, documentados en su propio repositorio.

## 7. Instalación y configuración

### 7.1. Obtener el proyecto

Clonar el repositorio:

```powershell
git clone https://github.com/irvinelescanoriveros/FERRETERIA-COLORIN.git
```

Ingresar a la carpeta:

```powershell
cd FERRETERIA-COLORIN
```

### 7.2. Preparar la base de datos

Iniciar el servicio de MySQL y ejecutar los scripts SQL ubicados en `database/`, respetando el siguiente orden:

| Archivo | Descripción |
|---|---|
| `01_creacion_bd.sql` | Crea la base de datos `bd_colorin`. |
| `02_tablas.sql` | Crea las tablas y relaciones del sistema. |
| `03_datos_iniciales.sql` | Inserta los datos iniciales. |
| `04_usuario_aplicacion.sql` | Crea el usuario de aplicación `colorin_app` con permisos limitados. |

Antes de ejecutar el último script, configurar una contraseña segura para el usuario de aplicación.

Si la base de datos ya existe y contiene información, no volver a ejecutar los scripts de inicialización sin revisar previamente sus efectos.

### 7.3. Configurar la conexión

La aplicación de escritorio obtiene los parámetros de conexión mediante la clase `Configuracion`, siguiendo este orden de prioridad:

1. Propiedades de la JVM.
2. Variables de entorno.
3. Archivo externo `ferreteria.properties`.
4. Valores predeterminados.

Ejemplo de configuración:

```properties
db.url=jdbc:mysql://localhost:3306/bd_colorin
db.username=colorin_app
db.password=TU_CONTRASEÑA
```

El archivo `ferreteria.properties` debe mantenerse fuera del repositorio, ya que contiene credenciales de acceso.

También se pueden utilizar las variables de entorno `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.

No publicar contraseñas reales ni utilizar el usuario `root` para la conexión habitual de la aplicación.

### 7.4. Ejecutar desde NetBeans

1. Abrir Apache NetBeans.
2. Seleccionar **Open Project**.
3. Elegir la carpeta del proyecto.
4. Esperar a que Maven resuelva las dependencias.
5. Ejecutar **Clean and Build**.
6. Ejecutar la clase principal:

```text
pe.ferreteria.principal.Principal
```

Al iniciar la aplicación se muestra la ventana de inicio de sesión.

### 7.5. Ejecutar el sistema integrado

El repositorio incluye el script `deploy/levantar-sistema.ps1`, que permite iniciar el backend web y la aplicación de escritorio desde un entorno que contenga ambos proyectos.

El procedimiento completo, los requisitos y los parámetros disponibles se encuentran en [docs/despliegue/plan_despliegue.md](docs/despliegue/plan_despliegue.md).

## 8. Pruebas de software

La aplicación de escritorio cuenta con pruebas automatizadas desarrolladas con JUnit 5 y Mockito. JaCoCo permite generar informes de cobertura de código.

### Resultados de las pruebas del escritorio

| Resultado | Cantidad |
|---|---:|
| Pruebas ejecutadas | 173 |
| Pruebas fallidas | 0 |
| Errores | 0 |
| Pruebas omitidas | 0 |
| Estado | BUILD SUCCESS |

Las pruebas se concentran principalmente en las reglas de negocio de los servicios, validaciones, operaciones de inventario, caja, ventas y componentes de seguridad.

### Ejecutar las pruebas

Desde la raíz del proyecto:

```powershell
mvn test
```

El informe de cobertura de JaCoCo se genera en:

```text
target/site/jacoco/index.html
```

Los resultados detallados y el alcance de las pruebas se encuentran en [docs/pruebas/informe_pruebas.md](docs/pruebas/informe_pruebas.md).

## 9. Seguridad

Durante el desarrollo se incorporaron medidas para proteger las credenciales, controlar el acceso y mejorar la seguridad de las aplicaciones.

Entre las principales medidas implementadas se encuentran:

- Almacenamiento de contraseñas mediante PBKDF2-HMAC-SHA256 con sal aleatoria.
- Migración automática de contraseñas antiguas en texto plano después de una autenticación correcta.
- Uso de un usuario MySQL independiente con permisos limitados.
- Separación de las credenciales respecto al código fuente.
- Configuración de CORS en el backend web.
- Protección de cookies de sesión mediante HttpOnly y SameSite.
- Manejo controlado de errores en las respuestas web.
- Análisis de seguridad mediante CodeQL y Dependabot, y pruebas dinámicas con OWASP ZAP sobre el sistema web.

Algunos controles y mejoras permanecen documentados como limitaciones o trabajo futuro. Los hallazgos y sus estados se pueden consultar en [docs/seguridad/informe_seguridad.md](docs/seguridad/informe_seguridad.md).

## 10. Documentación del proyecto

La carpeta `docs/` contiene la documentación técnica, funcional y operativa del sistema.

| Documento | Contenido |
|---|---|
| [Índice de documentación](docs/README.md) | Acceso organizado a todos los documentos del proyecto. |
| [Arquitectura](docs/arquitectura.md) | Organización técnica y estructura del sistema. |
| [Manual de usuario](docs/manual_usuario.md) | Instrucciones para utilizar la aplicación. |
| [Módulos](docs/modulos/) | Documentación de los módulos funcionales. |
| [Diagramas](docs/diagramas/) | Diagramas de arquitectura, diseño y procesos. |
| [Plan de despliegue](docs/despliegue/plan_despliegue.md) | Instalación y puesta en funcionamiento. |
| [Plan de mantenimiento](docs/mantenimiento/plan_mantenimiento.md) | Respaldos, restauración y mantenimiento. |
| [Scripts de mantenimiento](deploy/mantenimiento/) | Respaldo, restauración, limpieza de registros y tareas programadas. |
| [Plan de monitoreo](docs/monitoreo/plan_monitoreo.md) | Supervisión y seguimiento del sistema. |
| [Pruebas](docs/pruebas/informe_pruebas.md) | Estrategia y resultados de las pruebas. |
| [Seguridad](docs/seguridad/informe_seguridad.md) | Hallazgos y controles de seguridad. |

También se incluyen documentos de evaluación de usuario, defectos conocidos y matriz de roles.

## 11. Estado del proyecto

El proyecto cuenta con los módulos funcionales de escritorio y una aplicación web complementaria, además de documentación técnica, pruebas automatizadas, controles de seguridad y procedimientos de despliegue y mantenimiento.

La aplicación de escritorio y la tienda web mantienen repositorios independientes y comparten la base de datos `bd_colorin`.

El trabajo de desarrollo se encuentra en su etapa final de documentación y preparación de entrega académica.

---

## 12. Información académica

- **Proyecto:** Sistema de Gestión de Inventario y Ventas para Ferretería Colorín.
- **Siglas:** SGIVFC.
- **Estudiante responsable:** Irvin Elescano Riveros.
- **Institución:** Universidad Tecnológica del Perú (UTP).
- **Curso:** Integrador I.
- **Organización beneficiaria:** Ferretería Colorín.
- **Periodo:** 2026.