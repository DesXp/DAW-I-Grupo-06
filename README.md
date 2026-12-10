# SEFER+ — Sistema web de gestión de almacén, pedidos y despachos

Proyecto académico para Golosinas SEFER (Breña, Lima). Esta versión integra clientes, catálogo, inventario, pedidos, asignación de móviles y seguimiento manual de despachos.

## 1. Tecnologías
- Java JDK 27 (configurado en `backend/pom.xml`).
- Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA y Spring Security.
- JWT para autenticación y BCrypt para almacenar contraseñas.
- Angular 17, TypeScript y HttpClient.
- Microsoft SQL Server.

## 2. Funcionalidades
- Inicio de sesión de administrador con JWT.
- Productos: alta, consulta, edición y eliminación; categoría, precios, stock y stock mínimo.
- Clientes: alta, consulta, edición y eliminación con documento, teléfono y dirección principal de entrega.
- Almacén: entradas, salidas y ajustes de stock; historial de movimientos y alertas de stock mínimo.
- Pedidos: selección de cliente y varios productos, validación de stock, cálculo de total, conservación del precio unitario y descuento transaccional del inventario.
- Móviles: mantenimiento de placa, descripción, conductor y disponibilidad.
- Despachos: asignación de pedidos a móviles disponibles, estados pendiente/en ruta/entregado/cancelado y registro de horas de salida y entrega.
- Comprobante interno imprimible desde el navegador con productos, cantidades, precios unitarios, subtotales, destino, vehículo y tiempos.
- Resumen con indicadores de productos, clientes, pedidos, despachos, móviles y alertas.

## 3. Alcance simplificado
- No se implementa GPS real, rastreo en segundo plano ni geolocalización del conductor.
- El seguimiento se realiza actualizando manualmente el estado del despacho.
- No se calcula una ruta óptima ni distancias automáticas; el administrador decide el orden de reparto.
- El comprobante es interno y de demostración. No es factura, boleta ni comprobante electrónico tributario.
- Cada cliente tiene una dirección principal en esta versión. La gestión de múltiples direcciones puede añadirse en otra iteración.
- No se incluye pasarela de pagos, facturación electrónica ni integración contable.

## 4. Requisitos previos
- JDK 27 instalado y seleccionado en IntelliJ IDEA (Project SDK, Maven Importer y Maven Runner).
- IntelliJ IDEA con soporte Maven.
- SQL Server iniciado y autenticación SQL habilitada para el usuario configurado.
- Node.js y npm compatibles con Angular 17 (Node 20 LTS recomendado; Node 22 suele funcionar).
- Acceso a Internet durante la primera instalación de dependencias npm/Maven.

## 5. Crear la base de datos
1. Abrir SQL Server Management Studio.
2. Conectarse al servidor local con un usuario que tenga permisos para crear bases de datos.
3. Abrir y ejecutar `database/SEFER_SQLServer.sql` completo.
4. Verificar que exista `SEFER_DB` y sus tablas: Categoria, Producto, Cliente, Usuario, Movil, Pedido, DetallePedido, Despacho, UbicacionMovil, MovimientoStock y ComprobanteDespacho.
5. El script inserta categorías, productos, clientes y móviles ficticios para pruebas.

> Si ya ejecutaste una versión anterior del script, revisa que todas las tablas existan. El script no modifica tablas antiguas para agregar columnas nuevas.

## 6. Configurar y ejecutar backend
1. Abrir `backend` en IntelliJ IDEA como proyecto Maven.
2. Confirmar Project SDK = 27 y Maven Importer/Runner = JDK 27.
3. Abrir `backend/src/main/resources/application.properties`.
4. Configurar usuario y contraseña de SQL Server. El marcador predeterminado `CAMBIA_ESTA_CLAVE` debe reemplazarse por la clave local real. No compartir ni subir esa clave a Git.
5. Si tu servidor no escucha en `localhost:1433`, cambiar `spring.datasource.url`.
6. Recargar Maven y ejecutar `pe.sefer.SeferApplication`.
7. La consola debe mostrar `Tomcat started on port 8080` y `Started SeferApplication`.

Variables de entorno opcionales: `SEFER_DB_URL`, `SEFER_DB_USER`, `SEFER_DB_PASSWORD`, `SEFER_JWT_SECRET`.

El usuario de demostración se crea automáticamente si no existe:
- Usuario: `admin`
- Contraseña: `Sefer2026*`

La contraseña se guarda con BCrypt. Cambiar las credenciales antes de cualquier uso real o exposición en red.

## 7. Instalar y ejecutar frontend
Desde CMD o PowerShell:

```powershell
cd "ruta\SEFER_Proyectorontend"
npm install
npm start
```

Abrir `http://localhost:4200`. Mantener abierta la terminal mientras se utiliza Angular. El backend debe permanecer ejecutándose en `http://localhost:8080`.

## 8. Flujo de demostración
1. Iniciar sesión con el usuario administrador.
2. Revisar productos y stock inicial.
3. Registrar un cliente con su dirección de entrega.
4. Crear un pedido y agregar uno o más productos. El sistema valida y descuenta stock.
5. Registrar un móvil y su conductor, o utilizar uno de los móviles demo.
6. Asignar el pedido a un móvil disponible desde Despachos.
7. Cambiar el estado a EN_RUTA y luego ENTREGADO. Se registran las horas.
8. Imprimir el comprobante interno.
9. Registrar una entrada o salida manual desde Almacén y revisar el historial y alertas.

## 9. Endpoints REST principales
- `POST /api/auth/login`
- `GET|POST|PUT|DELETE /api/productos`
- `GET /api/productos/alertas`
- `GET|POST|PUT|DELETE /api/clientes`
- `GET /api/categorias`
- `GET|POST|PUT|DELETE /api/moviles`
- `GET|POST /api/pedidos`
- `GET|POST /api/despachos`
- `PUT /api/despachos/{id}/estado`
- `GET /api/stock/movimientos`
- `POST /api/stock/movimientos`
- `GET /api/dashboard`

Todas las rutas excepto `/api/auth/login` requieren `Authorization: Bearer <token>`.

## 10. Reglas de negocio
- No se permite crear pedidos sin líneas de detalle.
- La cantidad de cada producto debe ser mayor que cero.
- No se permite confirmar un pedido con stock insuficiente.
- El precio de venta se copia al detalle del pedido para conservar el precio histórico.
- La salida de inventario por pedido se registra en MovimientoStock dentro de la misma transacción.
- El móvil debe estar DISPONIBLE para recibir una asignación.
- El cambio a EN_RUTA registra hora de salida; ENTREGADO registra hora de entrega y libera el móvil.
- Un producto genera alerta cuando stock actual es menor o igual que stock mínimo.

## 11. Pruebas y limitaciones
Ver `docs/PRUEBAS_MANUALES.md`. La compilación y las pruebas integrales deben verificarse en el equipo del estudiante con su JDK 27, SQL Server y dependencias instaladas. Este paquete es una versión académica de demostración y no está certificado para producción.

## 12. Seguridad y datos
Los registros precargados son ficticios. Configurar una clave fuerte de SQL Server y un secreto JWT privado. No publicar el sistema en Internet sin HTTPS, gestión de roles revisada, validaciones adicionales, copias de seguridad y revisión de protección de datos personales.
"# DAW-I---Grupo-06" 
