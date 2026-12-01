# Arquitectura del Sistema de Gestión de Inventario y Ventas para Ferretería Colorín

## 1. Descripción general

El sistema de Ferretería Colorín (SGIVFC) está compuesto por dos proyectos independientes que comparten la base de datos MySQL `bd_colorin`:

1. **FERRETERIA-COLORIN:** aplicación de escritorio desarrollada en Java Swing, orientada a la gestión interna de la ferretería (productos, compras, recepción, inventario, ventas, caja, kardex y reportes).
2. **ECOMMERCE-COLORIN:** sistema web con frontend en HTML, CSS y JavaScript y backend en Spring Boot, que ofrece la tienda en línea (catálogo, cuentas de clientes, direcciones, pedidos y checkout con pago simulado).

Ambos proyectos utilizan una base de datos común para centralizar la información compartida. El esquema incluye tablas para productos, categorías, marcas, clientes, usuarios, ventas e inventario, además de tablas específicas para gestionar las cuentas, direcciones y pedidos de la tienda web.

La arquitectura separa las aplicaciones por sus responsabilidades, mientras que MySQL sirve como punto común para almacenar los datos.

## 2. Tecnologías utilizadas

### 2.1. Aplicación de escritorio

- **Lenguaje:** Java 24 (JDK 24).
- **Interfaz gráfica:** Java Swing.
- **Gestión del proyecto:** Apache Maven.
- **Base de datos:** MySQL 8.4.
- **Conector de base de datos:** MySQL Connector/J 9.5.0.
- **Generación de documentos PDF:** OpenPDF 3.0.5.
- **Gráficos estadísticos:** JFreeChart 1.5.6.
- **Pruebas:** JUnit 5 con Mockito; cobertura con JaCoCo y documentación del código con Javadoc, ambos ejecutados con Maven.
- **Registro de eventos:** `java.util.logging` mediante la clase `Registro` (líneas JSON con nivel en `logs/`), sin dependencias externas.

El proyecto Maven utiliza el grupo `pe.ferreteria`, la versión `1.0-SNAPSHOT`, el empaquetado `jar` y la clase principal `pe.ferreteria.principal.Principal`.

### 2.2. Sistema web

- **Backend:** Spring Boot 4.1.1 con Java 21, Spring WebMVC (API REST), Spring JDBC, Hibernate Validator y Jackson.
- **Monitoreo:** Spring Boot Actuator (`/actuator/health` y `/actuator/metrics`).
- **Frontend:** HTML, CSS y JavaScript.
- **Base de datos:** MySQL, la misma `bd_colorin`.
- **Pruebas:** JUnit 5 (43 pruebas, sin Mockito).
- **Contenedor:** `Dockerfile` en dos etapas (compilación con Maven y ejecución con JRE 21).

Funciones principales del backend: catálogo de productos, registro e inicio de sesión de clientes, recuperación de contraseña (con código simulado en el log), perfil y direcciones, creación y consulta de pedidos, comprobante PDF y simulación académica de aprobación, rechazo, despacho y entrega del pago.

### 2.3. Herramientas de calidad y automatización

- **GitHub Actions:** flujos de integración continua (`ci.yml`, que ejecuta las pruebas con Maven, la cobertura y el Javadoc) y análisis de seguridad CodeQL semanal.
- **Dependabot:** revisión semanal de dependencias Maven y de Actions.
- **OWASP ZAP 2.17.0:** análisis dinámico de seguridad del sistema web.
- **PowerShell:** scripts de despliegue local, monitoreo y mantenimiento en la carpeta `deploy/`.

## 3. Arquitectura general

Los proyectos mantienen sus propios códigos fuente y responsabilidades, pero comparten la base de datos `bd_colorin`.

```text
FERRETERIA-COLORIN
Java Swing · Maven
Gestión interna
        │
        │
        ▼
   MySQL: bd_colorin
        ▲
        │
        │
ECOMMERCE-COLORIN
Spring Boot + HTML/CSS/JS
Tienda web
```

La aplicación de escritorio organiza sus operaciones mediante capas. El backend web organiza las suyas en controladores REST, servicios de negocio y acceso a datos con Spring JDBC.

Cada aplicación se comunica con MySQL mediante sus propios componentes de acceso a datos. Los diagramas de arquitectura (capas MVC, patrón DAO, secuencias de venta y de inicio de sesión, y despliegue) están en `docs/diagramas/`.

## 4. Estructura del proyecto de escritorio

El proyecto mantiene una estructura Maven organizada por paquetes:

```text
FERRETERIA-COLORIN/
├── .github/
│   ├── workflows/ (ci.yml, codeql.yml)
│   └── dependabot.yml
├── database/
│   ├── 01_creacion_bd.sql
│   ├── 02_tablas.sql
│   ├── 03_datos_iniciales.sql
│   └── 04_usuario_aplicacion.sql
├── deploy/
│   ├── mantenimiento/ (respaldo, restauración, limpieza de logs, tareas programadas)
│   ├── revisar-salud.ps1
│   ├── levantar-sistema.ps1
│   ├── docker-compose.yml
│   └── iniciar-escritorio.bat / .sh
├── docs/
│   ├── modulos/
│   ├── pruebas/
│   ├── seguridad/
│   ├── despliegue/
│   ├── monitoreo/
│   ├── mantenimiento/
│   ├── diagramas/
│   ├── README.md
│   ├── arquitectura.md
│   └── manual_usuario.md
├── src/
│   ├── main/java/pe/ferreteria/
│   │   ├── modelo/
│   │   ├── dao/
│   │   ├── servicio/
│   │   ├── controlador/
│   │   ├── vista/
│   │   ├── infraestructura/
│   │   ├── reporte/
│   │   ├── util/
│   │   └── principal/
│   └── test/java/pe/ferreteria/
├── pom.xml
└── README.md
```

### 4.1. Responsabilidad de los paquetes

| Paquete | Responsabilidad |
|---|---|
| `modelo` | Representar las entidades del negocio. |
| `dao` | Ejecutar consultas y operaciones de persistencia en MySQL. |
| `servicio` | Aplicar reglas de negocio y coordinar operaciones. |
| `controlador` | Conectar las vistas con los servicios. |
| `vista` | Contener las ventanas, paneles y diálogos de Java Swing. |
| `infraestructura` | Gestionar conexión (`ConexionBD`), configuración (`Configuracion`), seguridad de contraseñas (`Seguridad`), sesión del usuario, registro de eventos (`Registro`) y chequeo de salud (`ChequeoSalud`). |
| `reporte` | Contener las estructuras de datos de los reportes gerenciales. |
| `util` | Proporcionar validadores y generadores de PDF, Excel, comprobantes y etiquetas. |
| `principal` | Contener el punto de entrada de la aplicación. |

## 5. Diseño de la base de datos

La base de datos común se denomina `bd_colorin`. Su esquema contempla las operaciones internas de la ferretería y las necesidades de la tienda web. El diseño lógico y físico se presenta en el Capítulo III del informe.

### 5.1. Tablas compartidas

| Área funcional | Tablas |
|---|---|
| Clasificación de productos | `Categoria`, `Marca`, `Producto` |
| Información técnica y visual | `Detalle_Tecnico_Producto`, `Imagen_Producto_Web` |
| Personas y usuarios | `Proveedor`, `Usuario`, `Cliente` |
| Compras y recepción | `Compra`, `Detalle_Compra`, `Recepcion`, `Detalle_Recepcion` |
| Inventario y trazabilidad | `Inventario`, `Kardex` |
| Ventas | `Venta`, `Detalle_Venta` |
| Caja | `Caja`, `Movimiento_Caja` |

### 5.2. Tablas específicas de la tienda web

| Tabla | Propósito |
|---|---|
| `Cliente_Web` | Gestionar la cuenta y el perfil del comprador. |
| `Direccion_Cliente_Web` | Almacenar las direcciones guardadas por el cliente. |
| `Pedido_Web` | Registrar pedidos, estados de pago y entrega, y su vínculo con la venta confirmada. |
| `Detalle_Pedido_Web` | Almacenar los productos, cantidades y precios de cada pedido. |

### 5.3. Catálogo de productos

El catálogo inicial incluye 47 productos, cada uno asociado con su información comercial, imagen y ficha técnica. `Detalle_Tecnico_Producto` contiene características, ventajas, lugares de uso, recomendaciones, advertencias, observaciones, garantía y datos técnicos en formato JSON. `Imagen_Producto_Web` almacena la ruta de la imagen de cada producto.

### 5.4. Integridad de los datos

El esquema utiliza claves foráneas, restricciones de unicidad y comprobaciones de integridad. Entre las restricciones se encuentran las de códigos de producto, documentos de clientes, RUC de proveedores y números de comprobante. Las verificaciones de duplicados consideran también los registros inactivos, porque la restricción `UNIQUE` los incluye.

Las operaciones que modifican varias tablas deben respetar las relaciones y reglas de negocio para evitar inconsistencias entre las aplicaciones.

### 5.5. Seguridad de la base de datos

- Las contraseñas se almacenan con hash PBKDF2-HMAC-SHA256 (210 000 iteraciones y sal aleatoria), en formato `pbkdf2$iteraciones$sal$hash`.
- La aplicación de escritorio se conecta con el usuario `colorin_app`, con permisos limitados a SELECT, INSERT, UPDATE y DELETE (`database/04_usuario_aplicacion.sql`), y no con `root`.
- Los respaldos se realizan con un usuario de solo lectura (`colorin_respaldo`).
- Las credenciales no están en el código: se leen de una propiedad de la JVM, de una variable de entorno o del archivo `ferreteria.properties`.

## 6. Integración entre escritorio y tienda web

La aplicación de escritorio y el sistema web son proyectos independientes que utilizan la misma base de datos. Esto permite compartir información sin unir ambos códigos fuente en un solo proyecto. El escritorio se orienta a las operaciones internas, mientras que el sistema web gestiona los procesos de la tienda en línea.

### 6.1. Flujo de pedidos web

1. El cliente inicia sesión, arma su carrito y completa el checkout. El servidor recalcula precios y stock; no confía en los valores del navegador.
2. Se registra el pedido con estado de pago Pendiente. Cada cliente puede tener hasta 5 pedidos pendientes a la vez.
3. En la simulación académica, la aprobación del pago confirma el pedido, crea la venta correspondiente, descuenta el stock y registra el movimiento en Kardex.
4. El despacho y la entrega se simulan con endpoints propios de demostración; no corresponden a una pasarela real.
5. El cliente descarga su comprobante en PDF.

### 6.2. Usuario técnico de operaciones web

La tabla `Usuario` incluye una cuenta técnica denominada `OperacionWEB`, con el rol `WEB`, que identifica las operaciones originadas en la tienda web, como los registros de ventas y los movimientos de Kardex. Las cuentas con rol `WEB` no pueden iniciar sesión en la aplicación de escritorio.

## 7. Capas de la aplicación de escritorio

El proyecto de escritorio utiliza una arquitectura por capas:

**Vista → Controlador → Servicio → DAO → MySQL**

- **Vista:** presenta formularios, tablas, diálogos e indicadores.
- **Controlador:** recibe las acciones del usuario y las dirige al servicio correspondiente.
- **Servicio:** valida y coordina las reglas de negocio.
- **DAO:** ejecuta las operaciones sobre la base de datos.
- **MySQL:** conserva los registros y las relaciones entre entidades.

La clase `ConexionBD.java` se encuentra en `infraestructura` y proporciona el acceso compartido a la base de datos desde el proyecto de escritorio.

## 8. Descripción de los módulos de escritorio

### 8.1. Categorías y Marcas

Permite crear, editar y desactivar las categorías y marcas que clasifican los productos. Sus operaciones se realizan desde `ProductoPanel.java`, mediante `CategoriaController.java` y `MarcaController.java`, sus servicios y DAO correspondientes.

Los identificadores de categoría y marca se relacionan con los productos. Las bajas son lógicas y los registros inactivos continúan sujetos a las restricciones de unicidad.

### 8.2. Productos

Administra el catálogo mediante `ProductoPanel.java`. Permite registrar, consultar, editar y buscar productos, gestionar su clasificación y ubicación, y desactivarlos o reactivarlos con los botones Activar y Desactivar, con una columna de Estado.

Utiliza `Producto.java`, `ProductoDAO.java`, `ProductoService.java` y `ProductoController.java`. Los códigos de los registros inactivos no pueden reutilizarse mientras permanezca la restricción de unicidad.

### 8.3. Proveedores

Gestiona la información de las empresas proveedoras desde `ProveedorPanel.java`, incluyendo sus datos de contacto e identificación, con el mismo manejo de estado activo e inactivo.

Utiliza `Proveedor.java`, `ProveedorDAO.java`, `ProveedorService.java` y `ProveedorController.java`. Se integra con Compras e Inventario para identificar el origen de la mercadería.

### 8.4. Clientes

Administra clientes de tipo Persona Natural y Persona Jurídica mediante `ClientePanel.java`, con validaciones de identificación y contacto y manejo de estado activo e inactivo. El cliente con id 1, «Consumidor», se usa por defecto en las ventas.

Utiliza `Cliente.java`, `ClienteDAO.java`, `ClienteService.java` y `ClienteController.java`.

### 8.5. Usuarios

Gestiona cuentas, autenticación y acceso por roles. Participan `UsuarioPanel.java`, `LoginForm.java`, `MainForm.java`, `MiCuentaDialog.java`, `Usuario.java`, `UsuarioDAO.java`, `UsuarioService.java`, `UsuarioController.java` y `LoginController.java`.

Los roles Administrador, Vendedor y Almacen controlan la navegación (matriz en `docs/seguridad/matriz_roles.md`). Las cuentas con rol `WEB` se excluyen del inicio de sesión de escritorio. La opción «Mi cuenta» permite a cada usuario editar sus datos y cambiar su contraseña con confirmación. Las contraseñas se guardan con PBKDF2 y las antiguas se migran a hash en el primer inicio de sesión.

Los intentos de inicio de sesión fallidos se registran en el log. Quedan pendientes la validación de roles en la capa de servicio, el bloqueo temporal por intentos fallidos y la comprobación del resultado de `cambiarPassword` en `UsuarioPanel`.

### 8.6. Compras

Registra las adquisiciones a proveedores y sus detalles, incluyendo productos, cantidades, precios, lotes y vencimientos cuando corresponda. Un diálogo de búsqueda (`ElegirProductoDialog.java`) permite elegir el producto.

Utiliza `CompraPanel.java`, los modelos `Compra.java` y `DetalleCompra.java`, los DAO correspondientes, `CompraService.java` y `CompraController.java`.

La cabecera y sus detalles se registran mediante una transacción. Los importes utilizan `BigDecimal`. La compra no incrementa directamente el inventario: primero debe completarse la recepción física.

### 8.7. Recepción

Controla la llegada de la mercadería y permite registrar cantidades recibidas, observaciones e incidencias. Admite la lectura de códigos con escáner y una guía paso a paso con ayudas en pantalla.

Utiliza `RecepcionPanel.java`, `Recepcion.java`, `DetalleRecepcion.java`, sus DAO, `RecepcionService.java` y `RecepcionController.java`.

Maneja los estados Pendiente, Observada y Completada. Al confirmar el ingreso, registra el lote en Inventario y la entrada correspondiente en Kardex. Las operaciones relacionadas se coordinan mediante transacciones.

### 8.8. Inventario

Administra existencias por lote, stock normal y defectuoso, precios, descuentos, vencimientos y ubicación física.

Utiliza `InventarioPanel.java`, `Inventario.java`, `InventarioDAO.java`, `InventarioService.java` e `InventarioController.java`.

El stock total de un producto se obtiene sumando sus lotes. Los productos defectuosos se controlan por separado y los descuentos se aplican individualmente por lote.

### 8.9. Ventas

Registra ventas, calcula los importes, desglosa el IGV incluido en el precio de venta, controla existencias por lote, gestiona pagos y genera comprobantes PDF.

Utiliza `VentaPanel.java`, `Venta.java`, `DetalleVenta.java`, `VentaDAO.java`, `DetalleVentaDAO.java`, `VentaService.java`, `VentaController.java`, `GeneradorComprobante.java` y `GeneradorPDF.java`.

**Tratamiento del IGV:** el precio de venta incluye el IGV del 18 %. El sistema desglosa el impuesto del importe total cobrado: `IGV = Total × 18 / 118`, y el subtotal sin IGV es `Total − IGV`.

El módulo utiliza `BigDecimal` para los importes y requiere una caja abierta: si no hay una, al cobrar se abre el diálogo de Caja. La operación se integra con Inventario, Kardex, Caja y Dashboard.

La generación de comprobantes PDF está implementada; los campos relacionados con SUNAT no demuestran que la emisión electrónica esté operativa.

### 8.10. Caja

Administra apertura, cierre, ingresos, salidas, monto esperado y diferencias de cierre.

Utiliza `CajaDialog.java`, `Caja.java`, `MovimientoCaja.java`, `CajaDAO.java`, `MovimientoCajaDAO.java` y `CajaService.java`.

El monto esperado se calcula sumando la apertura y los ingresos, y restando las salidas. La diferencia corresponde al monto contado menos el esperado. La integración actual se centra en las ventas; los pagos a proveedores y otros gastos están pendientes.

### 8.11. Kardex

Registra y consulta entradas, salidas, ajustes, reversiones y movimientos relacionados con productos defectuosos. Mantiene la trazabilidad del stock anterior y posterior a cada movimiento.

Utiliza `KardexPanel.java`, `Kardex.java`, `KardexDAO.java`, `KardexService.java` y `KardexController.java`.

Se integra con Recepción, Inventario, Ventas, Caja, Productos y Usuarios. Quedan pendientes la revisión de los cálculos de reembolso con descuentos y el refuerzo de las validaciones de stock y concurrencia por lote.

### 8.12. Dashboard y reportes

Centraliza indicadores comerciales y de inventario, incluyendo ventas, ganancias, rendimiento de vendedores, productos vendidos y rotación.

Utiliza `DashboardPanel.java`, `Dashboard.java`, `DashboardDAO.java`, `DashboardService.java` y `DashboardController.java`. Los reportes gerenciales se apoyan en `ReporteGerencialService.java` y en las estructuras del paquete `reporte`.

Emplea JFreeChart para los gráficos, OpenPDF para los informes en PDF y `GeneradorExcel.java` para la exportación. Los defectos de la copia de `idVenta` al agrupar ventas y de la distribución de componentes ya fueron corregidos.

## 9. Flujos operativos principales

### 9.1. Compra y recepción

1. Se registra la compra y sus detalles.
2. Se revisa la mercadería recibida, con escáner si está disponible.
3. Se documentan cantidades e incidencias.
4. Se confirma la recepción.
5. Se crea o actualiza el lote correspondiente en Inventario.
6. Se registra la entrada en Kardex.

### 9.2. Venta de escritorio

1. Se seleccionan el cliente (por defecto, Consumidor) y los productos.
2. Se calculan los importes, descuentos e IGV.
3. Se valida el pago y la apertura de Caja.
4. Se registra la venta y se actualizan las existencias.
5. Se registra la salida en Kardex y el ingreso en Caja.
6. Se genera el comprobante PDF.

### 9.3. Pedido web

El sistema web gestiona los pedidos mediante las tablas específicas de la tienda y se relaciona con las tablas compartidas al confirmar la operación comercial, según el flujo descrito en la sección 6.1.

## 10. Seguridad, validaciones y transacciones

El sistema incorpora roles de usuario, validaciones de datos, claves foráneas, restricciones de unicidad y eliminación lógica en diversas entidades. En las operaciones que afectan a varias tablas se emplean transacciones con `commit` y `rollback` para reducir el riesgo de registros parciales. Los importes monetarios se gestionan con `BigDecimal`.

**Escritorio:** contraseñas con PBKDF2, credenciales fuera del código, usuario de base de datos con privilegios mínimos, verificación de contraseña en tiempo constante y registro de inicios de sesión fallidos. El informe completo, con el estado de cada hallazgo (SEG-01 a SEG-12), está en `docs/seguridad/informe_seguridad.md`.

**Web:** cabeceras de seguridad (CSP, X-Frame-Options, nosniff, Referrer-Policy y Permissions-Policy), SQL parametrizado, recálculo de precios y stock en el servidor, escape del contenido mostrado, validación de longitudes, bloqueo de 15 minutos tras 5 intentos fallidos de inicio de sesión por correo, límite de cuentas nuevas por hora por IP, códigos de recuperación de un solo uso y cookies HttpOnly con SameSite=Lax. Su ataque activo con OWASP ZAP se documenta en el repositorio web.

## 11. Pruebas automatizadas

El proyecto de escritorio cuenta con 173 pruebas JUnit distribuidas en más de 20 clases, entre ellas `VentaServiceTest`, `CompraServiceTest`, `InventarioServiceTest`, `KardexServiceTest`, `CajaServiceTest`, `ProductoServiceTest`, `UsuarioServiceTest`, `UsuarioServiceSeguridadTest`, `UsuarioServiceMiCuentaTest`, `UsuarioServiceEstadoTest`, `ClienteServiceEstadoTest`, `ProveedorServiceEstadoTest`, `CategoriaServiceActualizarTest`, `MarcaServiceActualizarTest`, `VerificacionDuplicadosDAOTest`, `SeguridadTest`, `ConfiguracionTest` y `RegistroTest`. El sistema web cuenta con 43 pruebas.

Las pruebas simulan la base de datos; no sustituyen las pruebas de integración con una instancia real de MySQL. La interfaz gráfica se valida manualmente. El detalle de casos, resultados y defectos está en `docs/pruebas/`.

## 12. Despliegue, monitoreo y mantenimiento

- **Despliegue:** empaquetado con Maven (JAR), `docker-compose.yml` y scripts `iniciar-escritorio`; el script `levantar-sistema.ps1` inicia el backend web con su ventana de registro en vivo para demostración. Plan en `docs/despliegue/plan_despliegue.md`.
- **Monitoreo:** registros JSON con nivel (`Registro`), chequeo de salud (`ChequeoSalud` y `revisar-salud.ps1`, que comprueba MySQL, el endpoint de salud, una consulta a la base y el espacio en disco) y, en el web, Actuator. Plan en `docs/monitoreo/plan_monitoreo.md`.
- **Mantenimiento:** respaldo diario, restauración probada sobre una base de prueba, limpieza de logs y tareas programadas en `deploy/mantenimiento/`. Plan en `docs/mantenimiento/plan_mantenimiento.md`.

## 13. Mejoras técnicas pendientes

- **Roles:** validar el rol también en la capa de servicio (SEG-08).
- **Inicio de sesión:** bloqueo temporal por intentos fallidos y política de contraseñas en el escritorio (SEG-09); unificar el criterio de espacios en las contraseñas (SEG-10).
- **Usuarios:** comprobar el resultado de `cambiarPassword` antes de mostrar el mensaje de éxito (DEF-07).
- **Kardex:** verificar los cálculos de reembolsos con descuentos y reforzar la concurrencia por lote (DEF-09).
- **Caja:** completar los pagos a proveedores y distinguir el método de pago en el cuadre (DEF-08 y DEF-12).
- **Venta y web:** costo de envío, facturación electrónica con SUNAT y pasarela de pago real (DEF-10 y DEF-13); HTTPS en el sistema web.
- **Pruebas:** pruebas de integración con MySQL y cobertura de la interfaz.

Estos puntos corresponden a mejoras identificadas y no deben interpretarse como funcionalidades terminadas.

## 14. Conclusión

La solución de Ferretería Colorín se organiza en dos proyectos independientes: una aplicación de escritorio Java Swing para las operaciones internas y un sistema web con backend Spring Boot para la tienda en línea. Ambos comparten la base de datos MySQL `bd_colorin`, que centraliza la información común y contiene tablas específicas para las cuentas y los pedidos de la tienda web.

La arquitectura del escritorio separa las responsabilidades mediante capas y módulos, y la integración con la tienda web relaciona las operaciones en línea con los datos compartidos. Las pruebas automatizadas, el análisis de seguridad, el monitoreo y el mantenimiento programado respaldan la calidad de ambos proyectos, y las mejoras pendientes están identificadas para futuras etapas.
