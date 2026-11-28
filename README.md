# Tienda Virtual - Backend

API REST para la gestión de una tienda virtual. Permite administrar productos, inventario, clientes, pedidos y ventas, además de ofrecer autenticación y un portal para clientes.

## Funcionalidades

- Gestión de productos.
- Consulta y actualización del inventario.
- Gestión de clientes.
- Registro y consulta de pedidos.
- Registro de ventas con descuento automático del inventario.
- Autenticación y gestión de sesiones.
- Portal de clientes con acceso al catálogo y sus pedidos.
- Documentación de la API mediante OpenAPI y Swagger.

## Arquitectura

El proyecto utiliza una arquitectura por capas, separando la API, los servicios, el acceso a datos y los modelos.

Se implementa un enfoque híbrido de persistencia:

- **JDBC:** acceso a datos de productos e inventario.
- **JPA/Hibernate:** persistencia de clientes, pedidos y detalles de pedidos.
- **SQL Server:** motor de base de datos.

## Tecnologías

- Java 17
- Maven
- SQL Server
- JDBC
- JPA / Hibernate
- API REST
- OpenAPI / Swagger
- JUnit 5

## Requisitos

- JDK 17.
- SQL Server.
- Base de datos `tienda_virtual` creada y configurada.
- Credenciales de acceso a la base de datos.

## Configuración

El backend utiliza variables de entorno para la conexión a SQL Server:

| Variable | Descripción |
|---|---|
| `TIENDA_DB_URL` | URL JDBC de SQL Server |
| `TIENDA_DB_USER` | Usuario de la base de datos |
| `TIENDA_DB_PASSWORD` | Contraseña de la base de datos |

Ejemplo para PowerShell:

```powershell
$env:TIENDA_DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=tienda_virtual;encrypt=true;trustServerCertificate=true;"
$env:TIENDA_DB_USER = "tienda_app"
$env:TIENDA_DB_PASSWORD = "TU_CONTRASEÑA"
```

Configura las variables con los datos de tu propio entorno. No publiques contraseñas ni credenciales en el repositorio.

La configuración de JPA utiliza validación del esquema existente, por lo que la base de datos debe contar con las tablas y columnas requeridas por las entidades.

## Ejecución

Desde la carpeta raíz del proyecto:

```powershell
.\mvnw.cmd exec:java "-Dexec.mainClass=vista.VistaMain"
```

El servidor REST se inicia en el puerto `8080`.

URL base:

```text
http://localhost:8080/api
```

## Documentación de la API

Con el servidor en ejecución:

- Swagger: `http://localhost:8080/swagger`
- OpenAPI: `http://localhost:8080/api-docs/openapi.yaml`

## Pruebas

Para ejecutar las pruebas automatizadas:

```powershell
.\mvnw.cmd verify
```

La última verificación del proyecto completó **146 pruebas**, sin fallos ni errores.

## Frontend

El frontend de la aplicación se encuentra en un repositorio independiente:

[ T i e n d a   V i r t u a l - Frontend ](https://github.com/Diego-Alejo/Tienda_Virtual_Frontend)

## Repositorio

[GitHub - Tienda Virtual Backend](https://github.com/ALEXGB09/Tienda_Virtual)