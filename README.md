# TaskFlow API

API RESTful para la gestión de tareas y categorías con autenticación y control de acceso basado en roles mediante JWT, desarrollada con Java 17 y Spring Boot 3, conectada a MySQL en Aiven Cloud y desplegada en Render PaaS con Docker.

## Enlaces en Producción

- **URL Base:** https://taskflow-api-springboot.onrender.com
- **Swagger UI (Documentación Interactiva):** https://taskflow-api-springboot.onrender.com/swagger-ui.html

> **Nota sobre el servidor gratuito (Render):** Las instancias gratuitas entran en reposo tras 15 minutos sin tráfico. Si el servidor está inactivo, la primera petición tardará entre 30 y 60 segundos en despertar.

## Credenciales de Acceso para Pruebas

El sistema cuenta con usuarios precargados para validar los permisos por rol desde Swagger UI:

| Rol | Usuario (`username`) | Contraseña (`password`) |
| :--- | :--- | :--- |
| `DEV` | `dilan` | `dilan123` |
| `USER` | `Ruben` | `ruben123` |

### JSON listos para `POST /api/v1/auth/login`

**Rol DEV:**
```json
{
  "username": "dilan",
  "password": "dilan123"
}
```

**Rol USER:**
```json
{
  "username": "Ruben",
  "password": "ruben123"
}
```

## Cómo Probar la API en Swagger UI

1. Abre https://taskflow-api-springboot.onrender.com/swagger-ui.html.
2. Despliega el endpoint **`POST /api/v1/auth/login`**, haz clic en **Try it out**, pega uno de los JSON anteriores y presiona **Execute**.
3. Copia el token JWT generado en el cuerpo de la respuesta (sin comillas).
4. Haz clic en el botón **Authorize** en la parte superior derecha, pega el token en el campo `Value` y confirma con **Authorize** y **Close**.
5. Ejecuta los endpoints protegidos de **Tareas** (`/api/v1/tasks`) y **Categorías** (`/api/v1/categories`).

## Stack Tecnológico

- **Backend:** Java 17, Spring Boot 3, Spring Security, JWT, Spring Data JPA, SpringDoc OpenAPI
- **Base de Datos:** MySQL (Aiven Cloud con conexión SSL)
- **Contenedorización y Despliegue:** Docker (multi-stage build) en Render PaaS

## Variables de Entorno (Producción)

Para ejecutar el perfil `prod`, la aplicación requiere las siguientes variables de entorno:

- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DB_URL`
- `SPRING_DB_USER`
- `SPRING_DB_PASSWORD`
- `JWT_SECRET`
