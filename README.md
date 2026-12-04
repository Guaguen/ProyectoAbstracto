# AguaAlerta API

API REST de **AguaAlerta**, un sistema para monitorear, administrar y dar seguimiento al abastecimiento de agua potable en colonias y comunidades. Guarda todo en **PostgreSQL (Neon)** y la consume el front de este proyecto.

Hecha con **Spring Boot + Gradle (Java 17)**.

## Integrantes

- Samuel Cuatzo Conde
- Hagen Gael Tellez Herrera

## Enlaces

| | |
|---|---|
| API publicada (Render) | https://aguaalerta-api.onrender.com |
| Front publicado (Vercel) | https://maquetado-parcial3.vercel.app/ |
| Repositorio del front | https://github.com/samuuConde/MaquetadoParcial3 |

El plan de Render es gratuito: si lleva un rato sin usarse, la primera petición puede tardar cerca de un minuto.

## Estructura del proyecto

```
src/main/java/com/example/proyectobd2
├── controllers   → reciben las peticiones y regresan las respuestas
├── services      → reglas del negocio y validaciones
├── repositories  → consultas SQL a Neon con JdbcTemplate
├── dto           → lo que entra al API (con validaciones) y las respuestas del login
├── security      → token en las rutas, roles y CORS
├── errors        → ManejadorErrores: todos los errores salen como { "message": "..." }
└── structures    → LinkedList y Queue propias
```

## Autenticación y roles

- `POST /api/auth/login` regresa un token JWT. Se manda en el header `Authorization: Bearer <token>`.
- Las contraseñas se guardan con BCrypt.
- Todas las rutas `/api/**` piden token, menos login, registro y health.
- Sin token o con token vencido responde **401**. Con un rol sin permiso responde **403**.
- Roles: `admin`, `tecnico` y `ciudadano`.

Usuarios de prueba (contraseña `123456`): `samuel.admin@aguaalerta.com` (admin), `samuel.tecnico@aguaalerta.com` (tecnico) y `ciudadano@aguaalerta.com` (ciudadano).

## Roles y qué puede hacer cada uno

| Rol | Qué puede hacer |
|---|---|
| **admin** | Todo. Es el único que puede ver y administrar usuarios, roles, ciudadanos, técnicos, asignaciones y mantenimientos, y el único que puede eliminar reportes y depósitos. No se crea por registro, solo desde la base de datos. |
| **tecnico** | Ver, crear y editar reportes y depósitos. Consultar colonias, viviendas, fuentes, categorías, redes, tuberías y notificaciones. No puede eliminar ni ver usuarios, técnicos, asignaciones ni mantenimientos. |
| **ciudadano** | Registrarse, iniciar sesión, ver y crear reportes, y consultar depósitos, colonias, viviendas, fuentes y categorías. No puede editar ni eliminar nada ni ver usuarios. Es el rol que se asigna al registrarse. |

Registro, login y health son públicos. Todo lo demás pide iniciar sesión.

## Endpoints

Los errores salen como `{ "message": "..." }`: 400 datos inválidos, 401 sin sesión, 403 sin permiso, 404 no existe, 409 duplicado.

### Auth y health

| Método | Ruta | Token |
|---|---|---|
| POST | `/api/auth/registro` | No |
| POST | `/api/auth/login` | No |
| GET | `/api/auth/yo` | Sí |
| GET | `/api/health`, `/api/health/db` | No |

### Reportes

| Método | Ruta | Roles |
|---|---|---|
| GET | `/api/reportes`, `/api/reportes/{id}` | Todos |
| POST | `/api/reportes` | Todos (el usuario sale del token) |
| PUT | `/api/reportes/{id}` | admin, tecnico |
| DELETE | `/api/reportes/{id}` | admin |

### Depósitos

| Método | Ruta | Roles |
|---|---|---|
| GET | `/api/depositos`, `/api/depositos/{id}` | Todos |
| POST | `/api/depositos` | admin, tecnico |
| PUT | `/api/depositos/{id}` | admin, tecnico |
| DELETE | `/api/depositos/{id}` | admin |

### Usuarios y roles (solo admin)

| Método | Ruta |
|---|---|
| GET, POST | `/api/usuarios` |
| GET, PUT, DELETE | `/api/usuarios/{id}` |
| GET | `/api/roles` |

### Catálogos y seguimiento (solo lectura)

| Ruta | Roles |
|---|---|
| `/api/colonias`, `/api/viviendas`, `/api/fuentes`, `/api/categorias` | Todos |
| `/api/redes`, `/api/tuberias`, `/api/notificaciones` | admin, tecnico |
| `/api/ciudadanos`, `/api/tecnicos`, `/api/asignaciones`, `/api/mantenimientos` | admin |

## Estructuras de datos

`LinkedList<T>` (lista ligada) y `Queue<T>` (cola FIFO) están en el paquete `structures`, hechas con nodos propios.

## Base de datos

El script `sql/aguaalerta_postgresql.sql` crea las 19 tablas con datos de ejemplo y se corre una sola vez en el SQL Editor de Neon.

## Variables de entorno

| Variable | Descripción |
|---|---|
| `DB_URL` | Cadena JDBC de Neon |
| `DB_USER` | Usuario de la base |
| `DB_PASSWORD` | Contraseña de la base |
| `JWT_SECRET` | Texto aleatorio de al menos 32 caracteres |
| `CORS_ORIGENES` | Dirección del front (en Render: la de Vercel) |

## Cómo correr el proyecto

1. Clonar el repositorio:

   ```
   git clone https://github.com/Guaguen/ProyectoAbstracto.git
   cd ProyectoAbstracto
   ```

2. Crear el archivo `.env` a partir de `.env.example` y llenar las variables.
3. Correr:

   ```
   ./gradlew bootRun
   ```

   En Windows (PowerShell): `.\gradlew.bat bootRun`

4. Abrir `http://localhost:8080/api/health` y `http://localhost:8080/api/health/db`.

## Colección de Postman

Está en la carpeta [`postman/`](postman/). Se importa en Postman, se manda **Login admin** y el token se guarda solo en la variable `token`.

## Despliegue

Render con el `Dockerfile` del repositorio. Se redespliega solo al subir cambios a `main`. Las variables de entorno se configuran en Render.