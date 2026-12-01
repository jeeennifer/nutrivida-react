# NutriVida

Aplicación web para una clínica de asesoría nutricional. Permite explorar planes, leer artículos, registrarse, reservar citas y administrar planes y usuarios.

El frontend está desarrollado con React y se comunica mediante REST con tres microservicios Spring Boot.

## Tecnologías

| Parte | Tecnologías |
|---|---|
| Frontend | React, Vite, React Router, React Bootstrap |
| Backend | Java 17, Spring Boot, Spring Web, Spring Data JPA, Validation, Lombok |
| Base de datos | MariaDB y Liquibase |
| Pruebas | Vitest, React Testing Library, JUnit y Mockito |

## Arquitectura

| Servicio | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|
| `planes-service` | 8081 | `nutrivida_planes` | Planes y cupos |
| `usuarios-service` | 8082 | `nutrivida_usuarios` | Usuarios e inicio de sesión |
| `reservas-service` | 8083 | `nutrivida_reservas` | Reservas de citas |

Al reservar, `reservas-service` pide a `planes-service` que descuente los cupos, usa los precios que recibe para calcular el total y guarda la reserva. Si el guardado falla, intenta devolver los cupos.

## Estructura

```text
nutrivida-react/
├── backend/
│   ├── planes-service/
│   ├── usuarios-service/
│   └── reservas-service/
├── frontend/
│   ├── public/
│   └── src/
├── doc/
├── HELP_TESTS.md
└── README.md
```

Cada microservicio se organiza en capas: `controller`, `service`, `repository`, `model`, `dto`, `exception` y `config`. `reservas-service` incluye además `client`, para comunicarse con `planes-service`.

El frontend usa **Atomic Design** (`atoms`, `molecules`, `organisms`, `templates` y `pages`) y separa la lógica (`containers`) de la presentación. Las llamadas a las API están en `src/services/`.

## Ejecución local

### Requisitos

- Java 17.
- Node.js 22.12 o superior, o Node.js 24 LTS.
- MariaDB 10.6 o superior (por ejemplo, la incluida en XAMPP).

### 1. Obtener el proyecto

```bash
git clone -b backend-springboot https://github.com/jeeennifer/nutrivida-react.git
cd nutrivida-react
```

### 2. Iniciar la base de datos

En XAMPP, iniciar **MySQL**. Por defecto, los servicios usan el usuario `root` sin contraseña, solo para desarrollo local.

Cada servicio crea su base de datos si no existe, y Liquibase aplica las tablas y datos iniciales pendientes al arrancar.

### 3. Iniciar los microservicios

Abrir una terminal para cada servicio, desde la carpeta principal. Comandos para Windows PowerShell:

```powershell
cd backend\planes-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd backend\usuarios-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd backend\reservas-service
.\mvnw.cmd spring-boot:run
```

### 4. Iniciar el frontend

En una cuarta terminal:

```powershell
cd frontend
npm ci
```

Solo si todavía no existe `.env.local`, crearlo a partir del ejemplo:

```powershell
Copy-Item .env.example .env.local
```

Luego:

```powershell
npm run dev
```

Abrir `http://localhost:5173`.

## Variables de entorno

### Backend

Tienen valores por defecto para desarrollo local.

| Variable | Uso |
|---|---|
| `PORT` | Puerto del servicio |
| `DB_URL` | Dirección de su base de datos |
| `DB_USER` | Usuario de la base de datos |
| `DB_PASSWORD` | Contraseña de la base de datos |
| `DDL_AUTO` | Modo de Hibernate; por defecto `validate` |
| `CORS_ORIGINS` | Orígenes del frontend permitidos |
| `PLANES_URL` | Solo en reservas: dirección de la API de planes |

`PORT` y `DB_URL` son diferentes para cada servicio.

### Frontend (`frontend/.env.local`)

```dotenv
VITE_PLANES_API_URL=http://localhost:8081/api/v1
VITE_USUARIOS_API_URL=http://localhost:8082/api/v1
VITE_RESERVAS_API_URL=http://localhost:8083/api/v1
```

Después de cambiarlas, reiniciar Vite. No guardar secretos en variables `VITE_`, porque quedan visibles en el navegador.

## Endpoints

### Planes (puerto 8081)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/v1/planes` | Listar |
| GET | `/api/v1/planes/{id}` | Consultar |
| POST | `/api/v1/planes` | Crear |
| PUT | `/api/v1/planes/{id}` | Actualizar |
| DELETE | `/api/v1/planes/{id}` | Eliminar |
| POST | `/api/v1/planes/cupos/descontar` | Descontar cupos |
| POST | `/api/v1/planes/cupos/devolver` | Devolver cupos |

### Usuarios (puerto 8082)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/v1/usuarios` | Listar |
| GET | `/api/v1/usuarios/{run}` | Consultar |
| POST | `/api/v1/usuarios` | Crear |
| PUT | `/api/v1/usuarios/{run}` | Actualizar |
| DELETE | `/api/v1/usuarios/{run}` | Eliminar |
| POST | `/api/v1/auth/login` | Comprobar las credenciales |

### Reservas (puerto 8083)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/v1/reservas` | Listar (admite `?correo=`) |
| GET | `/api/v1/reservas/{id}` | Consultar |
| POST | `/api/v1/reservas` | Crear |

Los errores se devuelven en JSON. Los errores de validación de los datos recibidos incluyen además `campos`, con los mensajes separados por campo.

## Funcionalidades

- **Sitio público:** inicio, información de la clínica, catálogo y detalle de planes, blog y formulario de contacto.
- **Pacientes:** registro, inicio de sesión, selección de planes, agendamiento y confirmación de la cita.
- **Administración:** crear, consultar, editar y eliminar planes y usuarios.

## Cuentas de demostración

| Correo | Contraseña | Rol |
|---|---|---|
| `admin@gmail.com` | `Admin123` | Administrador |
| `paciente@duoc.cl` | `paciente123` | Paciente |

Son las cuentas iniciales y pueden haber cambiado en una base de datos ya utilizada.