# IsaFlor Backend

API REST para la tienda IsaFlor. El backend administra usuarios, catálogo, pedidos, pagos y contenido del sitio, y está construido con Java y Spring Boot.

## Contenido

- [Tecnologías](#tecnologías)
- [Funcionalidades](#funcionalidades)
- [Requisitos](#requisitos)
- [Configuración](#configuración)
- [Ejecución local](#ejecución-local)
- [Ejecución con Docker Compose](#ejecución-con-docker-compose)
- [Documentación de la API](#documentación-de-la-api)
- [Autenticación y permisos](#autenticación-y-permisos)
- [Endpoints](#endpoints)
- [Pruebas](#pruebas)
- [Estructura del proyecto](#estructura-del-proyecto)

## Tecnologías

- Java 21
- Spring Boot 4
- Spring Web MVC y Spring Security
- Spring Data JPA y Hibernate
- PostgreSQL (compatible con proveedores como Neon)
- JWT para autenticación stateless
- ImgBB para alojar imágenes
- OpenAPI/Swagger UI
- Maven Wrapper
- Docker

## Funcionalidades

- Registro de clientes e inicio de sesión.
- Gestión de productos, categorías y ofertas.
- Gestión de pedidos, detalles y pagos, con control de acceso por propietario y rol.
- Administración de regiones, comunas, tipos de documento y métodos de envío y pago.
- Publicaciones de blog, videos e imágenes asociadas.
- Carga de imágenes de productos y publicaciones a ImgBB.
- Validación de datos de entrada y documentación interactiva de la API.
- Endpoint de salud para monitoreo.

## Requisitos

Para ejecutar el proyecto directamente:

- JDK 21.
- Acceso a una base de datos PostgreSQL con el esquema requerido por la aplicación.
- Credenciales de ImgBB para cargar imágenes.

Para ejecutarlo en contenedores, también se necesita Docker Engine y Docker Compose.

## Configuración

La aplicación obtiene su configuración de variables de entorno. No guardes credenciales en el repositorio.

| Variable | Obligatoria | Descripción |
| --- | --- | --- |
| `JWT_SECRET` | Sí | Clave de firma JWT codificada en Base64, con al menos 32 bytes antes de codificar. |
| `JWT_EXPIRATION_MS` | No | Duración del token en milisegundos. Por defecto: `3600000` (1 hora). |
| `DB_URL` | Sí | URL JDBC de PostgreSQL, por ejemplo `jdbc:postgresql://host:5432/base`. |
| `DB_USERNAME` | Sí | Usuario de la base de datos. |
| `DB_PASSWORD` | Sí | Contraseña de la base de datos. |
| `IMGBB_API_URL` | Sí | URL del endpoint de carga de ImgBB; normalmente `https://api.imgbb.com/1/upload`. |
| `IMGBB_API_KEY` | Sí | Clave de API de ImgBB. |
| `PORT` | No | Puerto HTTP. Por defecto: `8080`; Docker Compose lo configura como `10000`. |

`JWT_SECRET` debe ser Base64 válido y representar al menos 32 bytes. Puedes generar una clave con una herramienta criptográficamente segura, por ejemplo:

```bash
openssl rand -base64 32
```

La aplicación configura Hibernate con `ddl-auto=none`: no crea ni actualiza tablas automáticamente. La base de datos debe estar creada y tener el esquema esperado antes de iniciar el backend. Este repositorio no incluye scripts de migración.

La configuración CORS acepta solicitudes desde `http://localhost:5173`, `http://localhost:8080` y `https://isa-flor.vercel.app`. Si el frontend usa otro origen, habrá que agregarlo a la configuración de seguridad del backend.

## Ejecución local

1. Clona el repositorio y entra al directorio:

   ```bash
   git clone https://github.com/24103075/Isaflor_backend.git
   cd Isaflor_backend
   ```

2. Define las variables de entorno en la terminal. Ejemplo para PowerShell:

   ```powershell
   $env:JWT_SECRET = "<clave-base64-de-al-menos-32-bytes>"
   $env:JWT_EXPIRATION_MS = "3600000"
   $env:DB_URL = "jdbc:postgresql://<host>:5432/<base>"
   $env:DB_USERNAME = "<usuario>"
   $env:DB_PASSWORD = "<contraseña>"
   $env:IMGBB_API_URL = "https://api.imgbb.com/1/upload"
   $env:IMGBB_API_KEY = "<clave-imgbb>"
   $env:PORT = "8080"
   ```

   En macOS o Linux, exporta las mismas variables con `export VARIABLE=valor`.

3. Inicia la aplicación con Maven Wrapper:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   En macOS o Linux:

   ```bash
   ./mvnw spring-boot:run
   ```

La API estará disponible en `http://localhost:8080`, salvo que se configure otro valor en `PORT`.

Para generar el JAR ejecutable:

```powershell
.\mvnw.cmd clean package
java -jar target/isaflor-0.0.1-SNAPSHOT.jar
```

## Ejecución con Docker Compose

1. Crea un archivo `.env` en la raíz del proyecto. Docker Compose lo carga automáticamente:

   ```dotenv
   JWT_SECRET=<clave-base64-de-al-menos-32-bytes>
   JWT_EXPIRATION_MS=3600000
   DB_URL=jdbc:postgresql://<host>:5432/<base>
   DB_USERNAME=<usuario>
   DB_PASSWORD=<contraseña>
   IMGBB_API_URL=https://api.imgbb.com/1/upload
   IMGBB_API_KEY=<clave-imgbb>
   ```

2. Construye e inicia el servicio:

   ```bash
   docker compose up --build -d
   ```

La API queda disponible en `http://localhost:10000`. El contenedor publica el puerto `10000` y se reinicia salvo que se detenga explícitamente.

Comandos útiles:

```bash
docker compose logs -f isaflor-backend
docker compose down
```

El archivo `.env` está excluido de Git y del contexto de Docker. No lo compartas ni lo subas al repositorio.

## Documentación de la API

Con la aplicación en ejecución, Swagger UI y el documento OpenAPI están disponibles en:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html` (o el puerto configurado).
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`.
- Salud: `http://localhost:8080/actuator/health`.

Con Docker Compose, reemplaza el puerto `8080` por `10000`. Swagger UI, OpenAPI y el endpoint de salud están habilitados para consulta sin autenticación.

## Autenticación y permisos

La API usa JWT sin sesiones de servidor. Inicia sesión en `POST /api/v1/auth/login`; la respuesta incluye `accessToken`, `tokenType`, `expiresIn` y los datos del usuario. Envía el token en las rutas protegidas:

```http
Authorization: Bearer <accessToken>
```

El registro público crea clientes. Los roles de la aplicación son `CLIENTE` y `ADMINISTRADOR`. En términos generales:

- Las lecturas del catálogo y del contenido publicado son públicas.
- Las operaciones administrativas de catálogo y contenido requieren el rol `ADMINISTRADOR`.
- Clientes autenticados pueden crear y consultar sus pedidos, detalles y pagos; el administrador puede acceder a la gestión global.
- La API valida la propiedad de los recursos del cliente además de su autenticación.
- El estado de pedidos y pagos solo puede cambiarlo un administrador.
- Los pagos no se pueden eliminar; la ruta de eliminación responde `409 Conflict` para preservar la trazabilidad.

Los permisos específicos y los esquemas de request/response también están descritos en Swagger UI.

Ejemplo de inicio de sesión:

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "correo": "cliente@ejemplo.com",
  "password": "<contraseña>"
}
```

La respuesta contiene un `accessToken` para usar en el encabezado `Authorization`. El registro de cliente usa `POST /api/v1/auth/registro` y requiere `run`, `nombre`, `apellidoPaterno`, `apellidoMaterno`, `correo`, `password`, `fechaNacimiento`, `direccion` e `idComuna`. La contraseña debe tener al menos 8 caracteres y la fecha debe ser anterior a hoy.

## Endpoints

Todas las rutas de negocio usan el prefijo `/api/v1`.

| Recurso | Rutas y operaciones |
| --- | --- |
| Autenticación | `POST /auth/registro`, `POST /auth/login` |
| Productos | `GET /productos`, `GET /productos/{id}`, `POST /productos`, `PUT /productos/{id}`, `PATCH /productos/{id}/oferta`, `DELETE /productos/{id}` |
| Categorías | `GET /categorias`, `GET /categorias/{id}`, `POST /categorias`, `PUT /categorias/{id}`, `DELETE /categorias/{id}` |
| Usuarios | `GET /usuarios`, `GET /usuarios/{id}`, `POST /usuarios`, `PUT /usuarios/{id}`, `DELETE /usuarios/{id}` |
| Pedidos | `GET /pedidos`, `GET /pedidos/{id}`, `POST /pedidos`, `PATCH /pedidos/{id}/estado`, `DELETE /pedidos/{id}` |
| Detalles de pedido | `GET /detalles-pedido`, `GET /detalles-pedido/{id}`, `POST /detalles-pedido`, `PUT /detalles-pedido/{id}`, `DELETE /detalles-pedido/{id}` |
| Pagos | `GET /pagos`, `GET /pagos/{id}`, `GET /pagos/{id}/historial`, `POST /pagos`, `PATCH /pagos/{id}/estado`; `DELETE /pagos` no elimina y responde `409` |
| Regiones y comunas | Regiones: `GET /regiones`, `GET /regiones/{id}`, `POST /regiones`, `PUT /regiones/{id}`, `DELETE /regiones/{id}`. Comunas: `GET /comunas`, `GET /comunas/{id}` |
| Tipos de documento | `GET /tipos-documento`, `GET /tipos-documento/{id}`, `POST /tipos-documento`, `PUT /tipos-documento/{id}`, `DELETE /tipos-documento/{id}` |
| Métodos de envío y pago | CRUD en `/metodos-envio` y `/metodos-pago` |
| Imágenes de productos | `GET /imagenes`, `GET /imagenes/{id}`, `POST /imagenes/subir/{idProducto}`, `DELETE /imagenes/{id}` |
| Blogs | `GET /blogs`, `GET /blogs/{id}`, `POST /blogs`, `PUT /blogs/{id}`, `PATCH /blogs/{id}/estado`, `DELETE /blogs/{id}` |
| Imágenes de blog | `GET /imagenes-blog`, `GET /imagenes-blog/{id}`, `POST /imagenes-blog/subir/{idBlog}`, `DELETE /imagenes-blog/{id}` |
| Videos | `GET /videos`, `GET /videos/{id}`, `POST /videos`, `PUT /videos/{id}`, `DELETE /videos/{id}` |

Las rutas para subir imágenes aceptan `multipart/form-data`, con el campo de archivo `archivo` y el campo opcional `descripcion`. Consulta Swagger para ver los cuerpos JSON, restricciones de validación y respuestas de cada operación.

Las listas que no contienen resultados pueden responder `204 No Content`. Aunque el controlador de comunas define operaciones de escritura, actualmente no están habilitadas por la configuración de seguridad; las rutas no autorizadas explícitamente se rechazan.

## Pruebas

Ejecuta la suite completa con el wrapper:

```powershell
.\mvnw.cmd test
```

En macOS o Linux:

```bash
./mvnw test
```

Los resultados de Maven Surefire se generan en `target/surefire-reports`.

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/cl/isaflor/isaflor/
│   │   ├── config/       # Seguridad, JWT, OpenAPI y clientes HTTP
│   │   ├── controller/  # Endpoints REST
│   │   ├── dto/         # Requests y respuestas de la API
│   │   ├── model/       # Entidades JPA
│   │   ├── repository/  # Acceso a datos
│   │   └── service/     # Lógica de negocio y validaciones
│   └── resources/       # Configuración de Spring
└── test/
    ├── java/            # Pruebas unitarias y de integración
    └── resources/       # Configuración para pruebas
```
