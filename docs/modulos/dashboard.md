# Módulo Dashboard — Ferretería Colorín

## 1. Descripción general

El módulo Dashboard permite visualizar y analizar la información comercial y operativa de Ferretería Colorín. Reúne datos de ventas, vendedores, productos e inventario para facilitar el seguimiento de los resultados del negocio y apoyar la toma de decisiones.

Utiliza la información almacenada en la base de datos del sistema y no necesita una tabla propia para guardar sus indicadores.

## 2. Arquitectura del módulo

El módulo sigue una arquitectura por capas:

| Capa | Clase | Responsabilidad |
|---|---|---|
| Modelo | `Dashboard.java` | Representa la información utilizada en los indicadores. |
| DAO | `DashboardDAO.java` | Consulta la base de datos y obtiene los datos comerciales. |
| Servicio | `DashboardService.java` | Procesa la información y prepara los gráficos estadísticos. |
| Controlador | `DashboardController.java` | Conecta la vista con los servicios del Dashboard. |
| Vista | `DashboardPanel.java` | Presenta indicadores, tablas, gráficos, filtros y reportes. |

### Servicio de reportes gerenciales

El módulo también utiliza `ReporteGerencialService.java`, que reúne información de los servicios de Ventas, Inventario y Kardex para preparar los reportes gerenciales.

La clase `DatosReporteGerencial.java` contiene los indicadores y las listas de información utilizadas por los generadores PDF.

## 3. Funcionalidades principales

### 3.1. Resumen general

Presenta indicadores comerciales para conocer el comportamiento de las ventas:

- Total vendido.
- Cantidad de ventas realizadas.
- Ganancia bruta.
- Ticket promedio.
- IGV generado.

### 3.2. Historial de ventas

Presenta las ventas agrupadas por comprobante y muestra información como:

- Fecha de la operación.
- Vendedor responsable.
- Costo.
- Importe vendido.
- Ganancia.

Permite filtrar el historial por día, mes, año y usuario, además de consultar el detalle de una venta seleccionada.

### 3.3. Rendimiento de vendedores

Muestra información agrupada por vendedor, incluyendo la cantidad de ventas contabilizadas, el importe vendido y la ganancia correspondiente.

Esta información facilita la comparación del desempeño comercial de los usuarios.

### 3.4. Productos más vendidos

Identifica los productos con mayor cantidad de unidades vendidas y presenta los importes correspondientes.

La información se organiza principalmente según la cantidad de unidades comercializadas.

### 3.5. Gráficos estadísticos

El módulo presenta gráficos generados con JFreeChart:

- **Ventas semanales:** muestra el comportamiento de las ventas de lunes a sábado para la semana seleccionada.
- **Ventas mensuales:** agrupa las ventas del mes por semanas.

Los gráficos permiten observar de forma visual la evolución de las operaciones comerciales.

### 3.6. Detalle de venta

Permite consultar información ampliada de una venta:

- Fecha y hora.
- Comprobante y vendedor.
- Cliente y documento.
- Productos, lotes y cantidades.
- Precios, descuentos e importes.
- Subtotal, IGV y total.
- Método de pago, monto recibido y vuelto.

También permite abrir el comprobante PDF existente de la operación cuando corresponde.

## 4. Reportes gerenciales en PDF

El Dashboard permite generar reportes gerenciales diarios, mensuales y anuales, utilizando los filtros disponibles.

El servicio de reportes reúne información de distintas áreas del sistema:

### Ventas

- Indicadores comerciales.
- Detalle de ventas.
- Productos más vendidos.
- Rendimiento de vendedores.
- Métodos de pago.

### Inventario

- Stock defectuoso actual.
- Rotación de productos.
- Artículos con baja o nula rotación.

### Kardex

- Información de mermas registradas.
- Productos y marcas involucrados.
- Motivos, cantidades y costos relacionados.

Los reportes presentan la información correspondiente al periodo consultado y se generan en formato PDF.

Los archivos se organizan en carpetas por año dentro del directorio `reportes`.

## 5. Tecnologías utilizadas

- **Java:** lenguaje de programación del módulo.
- **Swing:** interfaz gráfica de la aplicación de escritorio.
- **MySQL:** almacenamiento y consulta de la información.
- **JFreeChart:** generación de gráficos estadísticos.
- **OpenPDF:** generación de reportes gerenciales en PDF.

## 6. Integración con otros módulos

- **Ventas:** proporciona las operaciones comerciales, los comprobantes y los datos utilizados en los indicadores.
- **Inventario:** proporciona información de existencias, productos defectuosos y rotación.
- **Kardex:** proporciona los movimientos y datos relacionados con las mermas.
- **Usuarios:** permite agrupar y consultar el rendimiento de los vendedores.
- **Productos:** proporciona los datos descriptivos de los artículos comercializados.

## 7. Flujo general del módulo

1. El usuario ingresa al Dashboard.
2. El controlador solicita la información correspondiente al servicio.
3. El servicio consulta y procesa los datos mediante los DAO y los servicios relacionados.
4. La vista presenta los indicadores, tablas y gráficos.
5. El usuario aplica los filtros disponibles para consultar periodos o usuarios específicos.
6. Cuando corresponde, el servicio de reportes reúne la información y genera el documento PDF.

## 8. Consideraciones técnicas

- El Dashboard utiliza información registrada por los demás módulos.
- No administra directamente las ventas ni las existencias.
- Los indicadores se obtienen mediante consultas a la base de datos.
- Los filtros permiten consultar información según el periodo y el usuario.
- Los gráficos se generan mediante JFreeChart.
- Los reportes gerenciales utilizan la información de Ventas, Inventario y Kardex.
- La generación de PDF se realiza mediante OpenPDF.

## 9. Resultado del módulo

El módulo Dashboard centraliza información comercial y operativa para facilitar el seguimiento de las ventas, el análisis del rendimiento de los vendedores, la identificación de productos más vendidos y la revisión de las existencias.

Su integración con Ventas, Inventario y Kardex permite presentar una visión general de la actividad de Ferretería Colorín mediante indicadores, gráficos y reportes gerenciales.
