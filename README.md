# Backend - Prueba Codesa

Backend REST desarrollado con Spring Boot para autenticacion de usuarios mediante JWT. El servicio expone endpoints de login y perfil, persiste usuarios en PostgreSQL y genera datos iniciales al arrancar la aplicacion.

## Tecnologias principales

- Java 21
- Spring Boot 3.5.16
- Spring Web
- Spring Security
- Spring Data JPA
- PostgreSQL
- JWT con `jjwt`
- BCrypt para hash de contrasenas
- Lombok
- SpringDoc OpenAPI / Swagger UI
- Maven
- Docker y Docker Compose

## Arquitectura usada

El proyecto usa una arquitectura por capas tipica de Spring Boot:

- `controller`: expone los endpoints HTTP de la API.
- `service`: contiene la logica de negocio de autenticacion y consulta de perfil.
- `repository`: acceso a datos con Spring Data JPA.
- `entity`: modelo persistente de base de datos.
- `dto`: contratos de entrada y salida de la API.
- `security`: generacion, validacion y lectura de tokens JWT.
- `config`: configuracion de seguridad, OpenAPI y datos iniciales.
- `exception`: manejo centralizado de errores.

Flujo principal de autenticacion:

1. El cliente envia email y contrasena a `POST /auth/login`.
2. `AuthService` busca el usuario por email en PostgreSQL.
3. La contrasena se valida con BCrypt.
4. Si las credenciales son correctas, `JwtService` genera un token JWT.
5. Para endpoints protegidos, el cliente envia `Authorization: Bearer <token>`.
6. `JwtAuthenticationFilter` valida el token y carga la autenticacion en Spring Security.

La API es stateless: no usa sesiones de servidor. La autenticacion depende del JWT enviado en cada solicitud protegida.

## Estructura del proyecto

```text
src/main/java/com/pruebacodesa/backend
├── BackendApplication.java
├── config
│   ├── DataSeeder.java
│   ├── OpenApiConfig.java
│   └── SecurityConfig.java
├── controller
│   └── AuthController.java
├── dto
│   ├── AuthResponse.java
│   ├── ErrorResponse.java
│   ├── LoginRequest.java
│   └── ProfileResponse.java
├── entity
│   └── AppUser.java
├── enums
│   └── Role.java
├── exception
│   ├── GlobalExceptionHandler.java
│   └── UnauthorizedException.java
├── repository
│   └── AppUserRepository.java
└── security
    ├── JwtAuthenticationFilter.java
    └── JwtService.java
```

## Requisitos

Para ejecucion local:

- Java 21
- Maven o el wrapper incluido `mvnw.cmd`
- PostgreSQL 16 o compatible

Para ejecucion con contenedores:

- Docker
- Docker Compose

## Variables de configuracion

La aplicacion lee estas variables de entorno, con valores por defecto definidos en `src/main/resources/application.properties`:

| Variable | Valor por defecto | Descripcion |
| --- | --- | --- |
| `SERVER_PORT` | `8081` | Puerto HTTP del backend |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/codesa_mvp` | URL JDBC de PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Usuario de base de datos |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | Contrasena de base de datos |
| `APP_JWT_SECRET` | `codesa-super-secret-key-para-jwt-2026-minimo-32-caracteres` | Clave para firmar JWT |
| `APP_JWT_EXPIRATION_MS` | `3600000` | Duracion del token en milisegundos |

Importante: en produccion se debe cambiar `APP_JWT_SECRET` por una clave segura y privada.

## Como ejecutar con Docker Compose

Desde la raiz del proyecto:

```bash
docker compose up --build
```

Esto levanta:

- `postgres`: base de datos PostgreSQL en el puerto `5432`.
- `backend`: API Spring Boot en el puerto `8081`.

La aplicacion quedara disponible en:

```text
http://localhost:8081
```

Para detener los servicios:

```bash
docker compose down
```

Para eliminar tambien el volumen de PostgreSQL:

```bash
docker compose down -v
```

## Como ejecutar localmente

Primero debe existir una base de datos PostgreSQL accesible con estos datos, o configurar las variables de entorno correspondientes:

```text
Base de datos: codesa_mvp
Usuario: postgres
Contrasena: postgres
Puerto: 5432
```

En Windows, usando el wrapper de Maven:

```bash
.\mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
./mvnw spring-boot:run
```

Tambien se puede compilar y ejecutar el JAR:

```bash
.\mvnw.cmd clean package
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

## Usuarios iniciales

Al iniciar, `DataSeeder` crea usuarios demo si no existen:

| Nombre | Email | Contrasena | Rol |
| --- | --- | --- | --- |
| Administrador | `admin@codesa.com` | `Admin123*` | `ADMIN` |
| Usuario Demo | `user@codesa.com` | `User123*` | `USER` |
| Otro Usuario | `other@codesa.com` | `Other123*` | `USER` |

Las contrasenas se guardan hasheadas con BCrypt.

## Endpoints principales

### Login

```http
POST /auth/login
Content-Type: application/json
```

Body:

```json
{
  "email": "admin@codesa.com",
  "password": "Admin123*"
}
```

Respuesta exitosa:

```json
{
  "token": "<jwt>",
  "tokenType": "Bearer",
  "name": "Administrador",
  "email": "admin@codesa.com",
  "role": "ADMIN"
}
```

### Perfil autenticado

```http
GET /auth/profile
Authorization: Bearer <jwt>
```

Respuesta exitosa:

```json
{
  "id": 1,
  "name": "Administrador",
  "email": "admin@codesa.com",
  "role": "ADMIN"
}
```

## Documentacion Swagger

Con la aplicacion ejecutandose, Swagger UI esta disponible en:

```text
http://localhost:8081/swagger-ui.html
```

La especificacion OpenAPI esta disponible en:

```text
http://localhost:8081/api-docs
```

## Seguridad

- `POST /auth/login`, Swagger UI y OpenAPI son publicos.
- El resto de endpoints requieren JWT valido.
- CSRF esta deshabilitado porque la API es stateless.
- La sesion HTTP esta configurada como `STATELESS`.
- El token incluye `id`, `name`, `role`, fecha de emision y expiracion.
- Los roles disponibles son `ADMIN` y `USER`.

## Base de datos

La entidad principal es `AppUser`, persistida en la tabla `app_users`.

Campos principales:

- `id`: identificador autogenerado.
- `name`: nombre del usuario.
- `email`: email unico.
- `password`: hash BCrypt de la contrasena.
- `role`: rol del usuario (`ADMIN` o `USER`).
- `createdAt`: fecha de creacion asignada antes de persistir.

Hibernate esta configurado con:

```properties
spring.jpa.hibernate.ddl-auto=update
```

Esto actualiza el esquema automaticamente durante el arranque. Para produccion conviene usar migraciones versionadas, por ejemplo Flyway o Liquibase.

## Pruebas

Para ejecutar las pruebas:

```bash
.\mvnw.cmd test
```

En Linux/macOS:

```bash
./mvnw test
```

Actualmente existe una prueba base de carga de contexto Spring Boot.

Nota: esta prueba levanta el contexto completo de Spring y requiere que PostgreSQL este disponible con la configuracion activa. Si no hay base de datos levantada, la prueba falla al crear el `entityManagerFactory`.

## Comandos utiles

Compilar sin ejecutar pruebas:

```bash
.\mvnw.cmd clean package -DskipTests
```

Construir imagen Docker:

```bash
docker build -t codesa-backend .
```

Ver logs con Docker Compose:

```bash
docker compose logs -f backend
```

## Lo mas importante

- El backend corre por defecto en `http://localhost:8081`.
- La base de datos esperada es PostgreSQL `codesa_mvp`.
- La autenticacion se realiza con JWT Bearer Token.
- Para iniciar sesion usar `POST /auth/login`.
- Para consultar el usuario autenticado usar `GET /auth/profile` con el token.
- Docker Compose es la forma mas simple de levantar todo el stack.
- Cambiar `APP_JWT_SECRET` antes de usar el proyecto fuera de desarrollo.
- Los usuarios demo se crean automaticamente solo si no existen.
