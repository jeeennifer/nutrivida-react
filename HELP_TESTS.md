# Guía de Comandos del Proyecto

## Iniciar el Proyecto
Para comenzar a trabajar en el proyecto localmente, primero inicia **MySQL en XAMPP**. Luego usa **cuatro terminales** (Windows PowerShell), cada una partiendo desde la carpeta principal.

### Backend
Terminal 1:
```powershell
cd backend\planes-service
.\mvnw.cmd spring-boot:run
```

Terminal 2:
```powershell
cd backend\usuarios-service
.\mvnw.cmd spring-boot:run
```

Terminal 3:
```powershell
cd backend\reservas-service
.\mvnw.cmd spring-boot:run
```

### Frontend
Terminal 4:
```bash
cd frontend
npm install
npm run dev
```

> La primera vez, crea `frontend/.env.local` copiando el contenido de `frontend/.env.example`.

---

## Ejecución de Tests

## Tests del Frontend
Estos comandos se ejecutan desde la carpeta `frontend`.

### Correr todos los tests
```bash
npm run test:run
```

### Correr un solo test
Puedes ejecutar un archivo de prueba específico usando su ruta completa o simplemente una palabra clave de su nombre:

```bash
# Opción 1: Ruta completa
npm run test:run -- src/components/atoms/BotonNutrivida.test.jsx

# Opción 2: Filtrar por nombre
npm run test:run -- BotonNutrivida

# Opción 3: Usar el alias corto de npm
npm t -- BotonNutrivida
```

---

## Tests del Backend
Usan JUnit y Mockito. No necesitan la base de datos ni los servicios encendidos. La primera vez, Maven puede necesitar internet para descargar dependencias.

Cada comando se ejecuta desde la carpeta de su microservicio.

### Planes (`backend\planes-service`)
Comprueba el descuento de cupos y el error cuando no alcanzan.
```powershell
.\mvnw.cmd test "-Dtest=CupoServiceTest"
```

### Usuarios (`backend\usuarios-service`)
Comprueba la contraseña cifrada y el inicio de sesión correcto e incorrecto.
```powershell
.\mvnw.cmd test "-Dtest=UsuarioServiceTest"
```

### Reservas (`backend\reservas-service`)
Comprueba el total, la fecha pasada, la falta de cupos y la devolución si falla el guardado.
```powershell
.\mvnw.cmd test "-Dtest=ReservaServiceTest"
```

### Correr un solo método de prueba
Se agrega `#` y el nombre del método. Por ejemplo, en `backend\reservas-service`:
```powershell
.\mvnw.cmd test "-Dtest=ReservaServiceTest#rechazaUnaFechaPasada"
```

---

## Actualizaciones de Node (Entorno Duoc)
Si necesitas actualizar o cambiar la versión de Node.js utilizando **NVM**, usa los siguientes comandos:

```bash
# Instalar y usar una versión específica (ej. 22.12.0)
nvm install 22.12.0
nvm use 22.12.0

# Instalar y usar la última versión LTS (Soporte a Largo Plazo)
nvm install lts
nvm use lts
```