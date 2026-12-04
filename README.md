# NutriVida

Aplicación web para una clínica de asesoría nutricional. Permite explorar planes, leer artículos, registrarse, reservar citas y administrar planes y usuarios.

El frontend está desarrollado con React y se comunica mediante REST con tres microservicios Spring Boot, a través de un API Gateway.

## Tecnologías

| Parte | Tecnologías |
|---|---|
| Frontend | React, Vite, React Router, React Bootstrap |
| Backend | Java 17, Spring Boot, Spring Web, Spring Data JPA, Validation, Lombok |
| Base de datos | MariaDB y Liquibase |
| Pruebas | Vitest, React Testing Library, JUnit y Mockito |
| Despliegue | AWS EC2, Nginx y systemd |

## Arquitectura

| Servicio | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|
| `api-gateway` | 8080 | — | Punto de entrada único; deriva cada ruta al microservicio correspondiente |
| `planes-service` | 8091 | `nutrivida_planes` | Planes y cupos |
| `usuarios-service` | 8092 | `nutrivida_usuarios` | Usuarios e inicio de sesión |
| `reservas-service` | 8093 | `nutrivida_reservas` | Reservas de citas |

El frontend y Postman solo hablan con el gateway (`http://localhost:8080/api/v1`):

| Ruta | Servicio de destino |
|---|---|
| `/api/v1/planes/**` | `planes-service` (8091) |
| `/api/v1/usuarios/**` y `/api/v1/auth/**` | `usuarios-service` (8092) |
| `/api/v1/reservas/**` | `reservas-service` (8093) |

Las rutas `/api/v1/planes/cupos/**` son internas: el gateway las bloquea (404) y solo las usa `reservas-service`, que llama directo a `planes-service`.

Al reservar, `reservas-service` pide a `planes-service` que descuente los cupos, usa los precios que recibe para calcular el total y guarda la reserva. Si el guardado falla, intenta devolver los cupos.

## Estructura

```text
nutrivida-react/
├── backend/
│   ├── api-gateway/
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

### 3. Iniciar los microservicios y el gateway

Hay que iniciar los cuatro. Abrir una terminal para cada uno, desde la carpeta principal. Comandos para Windows PowerShell:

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

```powershell
cd backend\api-gateway
.\mvnw.cmd spring-boot:run
```

### 4. Iniciar el frontend

En una quinta terminal:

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
| `CORS_ORIGINS` | Orígenes del frontend permitidos (en el gateway; los servicios también lo usan si se les llama directo) |
| `PLANES_URL` | Solo en reservas: dirección de la API de planes |
| `PLANES_SERVICE_URL`, `USUARIOS_SERVICE_URL`, `RESERVAS_SERVICE_URL` | Solo en el gateway: dirección de cada microservicio |

`PORT` y `DB_URL` son diferentes para cada servicio.

### Frontend (`frontend/.env.local`)

```dotenv
VITE_PLANES_API_URL=http://localhost:8080/api/v1
VITE_USUARIOS_API_URL=http://localhost:8080/api/v1
VITE_RESERVAS_API_URL=http://localhost:8080/api/v1
```

Después de cambiarlas, reiniciar Vite. No guardar secretos en variables `VITE_`, porque quedan visibles en el navegador.

## Endpoints

Las rutas se consultan por el gateway (`http://localhost:8080`). Los puertos indicados son los de cada servicio.

### Planes (puerto 8091)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/v1/planes` | Listar |
| GET | `/api/v1/planes/{id}` | Consultar |
| POST | `/api/v1/planes` | Crear |
| PUT | `/api/v1/planes/{id}` | Actualizar |
| DELETE | `/api/v1/planes/{id}` | Eliminar |
| POST | `/api/v1/planes/cupos/descontar` | Descontar cupos |
| POST | `/api/v1/planes/cupos/devolver` | Devolver cupos |

### Usuarios (puerto 8092)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/v1/usuarios` | Listar |
| GET | `/api/v1/usuarios/{run}` | Consultar |
| POST | `/api/v1/usuarios` | Crear |
| PUT | `/api/v1/usuarios/{run}` | Actualizar |
| DELETE | `/api/v1/usuarios/{run}` | Eliminar |
| POST | `/api/v1/auth/login` | Comprobar las credenciales |

### Reservas (puerto 8093)

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/v1/reservas` | Listar (admite `?correo=`) |
| GET | `/api/v1/reservas/{id}` | Consultar |
| POST | `/api/v1/reservas` | Crear |

Los errores se devuelven en JSON. Los errores de validación de los datos recibidos incluyen además `campos`, con los mensajes separados por campo.

## Despliegue en AWS EC2

Todo el sistema corre en **una sola instancia EC2** (AWS Academy Learner Lab, región `us-east-1`): Ubuntu Server 24.04 LTS, `t3.medium` y 20 GiB gp3.

```text
Navegador ──80──▶ Nginx ──▶ api-gateway (8080) ──▶ planes (8091) · usuarios (8092) · reservas (8093) ──▶ MariaDB (3306)
```

Nginx entrega el frontend compilado y reenvía `/api/` al gateway. El gateway, los servicios y la base de datos solo escuchan dentro de la instancia.

### Grupo de seguridad

| Puerto | Origen | Uso |
|---|---|---|
| 22 (SSH) | Mi IP | Administración |
| 80 (HTTP) | Cualquier lugar (`0.0.0.0/0`) | Sitio web |
| 8080 | Mi IP | Acceso directo al gateway, solo para pruebas con Postman |
| 8091, 8092, 8093 y 3306 | Cerrados | Servicios y base de datos internos |

La API no tiene autenticación y se usa HTTP sin cifrar: es un entorno de demostración. Usar solo datos de prueba y cambiar las contraseñas de demostración si se deja publicado.

### 1. Instalar el entorno

Por SSH, dentro de la instancia:

```bash
sudo apt update
sudo apt install -y openjdk-17-jre-headless mariadb-server nginx
sudo systemctl enable --now mariadb nginx
```

### 2. Crear las bases de datos y el usuario

La contraseña se genera al azar y queda solo en un archivo protegido, que no se sube al repositorio.

```bash
sudo bash <<'BASH'
set -e
umask 077
install -d -m 750 -o root -g ubuntu /etc/nutrivida
DB_PASSWORD=$(openssl rand -hex 24)
mariadb <<SQL
CREATE DATABASE IF NOT EXISTS nutrivida_planes CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS nutrivida_usuarios CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS nutrivida_reservas CHARACTER SET utf8mb4;
CREATE USER 'nutrivida'@'127.0.0.1' IDENTIFIED BY '${DB_PASSWORD}';
GRANT ALL PRIVILEGES ON nutrivida_planes.* TO 'nutrivida'@'127.0.0.1';
GRANT ALL PRIVILEGES ON nutrivida_usuarios.* TO 'nutrivida'@'127.0.0.1';
GRANT ALL PRIVILEGES ON nutrivida_reservas.* TO 'nutrivida'@'127.0.0.1';
FLUSH PRIVILEGES;
SQL
cat > /etc/nutrivida/common.env <<ENV
DB_USER=nutrivida
DB_PASSWORD=${DB_PASSWORD}
DDL_AUTO=validate
CORS_ORIGINS=http://localhost:5173
ENV
chown root:ubuntu /etc/nutrivida/common.env
chmod 640 /etc/nutrivida/common.env
BASH
```

Liquibase crea las tablas y los datos iniciales cuando arranca cada servicio.

### 3. Compilar y subir los JAR

En Windows PowerShell, desde la carpeta `backend`:

```powershell
foreach ($s in 'planes-service','usuarios-service','reservas-service','api-gateway') {
    Push-Location $s
    .\mvnw.cmd clean package -DskipTests
    if ($LASTEXITCODE -ne 0) { Pop-Location; throw "Fallo la compilacion de $s" }
    Pop-Location
}
```

En la instancia, crear las carpetas:

```bash
sudo install -d -o ubuntu -g ubuntu /opt/nutrivida
mkdir -p /opt/nutrivida/{planes,usuarios,reservas,gateway}
```

Y subir cada JAR desde Windows (reemplazar `IP_PUBLICA` y la ruta de la clave `.pem`, que nunca se guarda en el repositorio):

```powershell
$ip = 'IP_PUBLICA'
$clave = "$HOME\Downloads\nutrivida.pem"
$destino = @{ 'planes-service'='planes'; 'usuarios-service'='usuarios'; 'reservas-service'='reservas'; 'api-gateway'='gateway' }
foreach ($s in $destino.Keys) {
    scp -i "$clave" ".\$s\target\$s-0.0.1-SNAPSHOT.jar" "ubuntu@${ip}:/opt/nutrivida/$($destino[$s])/app.jar"
}
```

### 4. Configurar y encender los servicios

Una plantilla de `systemd` sirve para los cuatro; cada servicio tiene su propio archivo de variables.

```bash
sudo bash <<'BASH'
set -e
cd /etc/nutrivida
printf 'PORT=8091\nDB_URL=jdbc:mariadb://127.0.0.1:3306/nutrivida_planes\n' > planes.env
printf 'PORT=8092\nDB_URL=jdbc:mariadb://127.0.0.1:3306/nutrivida_usuarios\n' > usuarios.env
printf 'PORT=8093\nDB_URL=jdbc:mariadb://127.0.0.1:3306/nutrivida_reservas\nPLANES_URL=http://127.0.0.1:8091/api/v1\n' > reservas.env
printf 'PORT=8080\nPLANES_SERVICE_URL=http://127.0.0.1:8091\nUSUARIOS_SERVICE_URL=http://127.0.0.1:8092\nRESERVAS_SERVICE_URL=http://127.0.0.1:8093\n' > gateway.env
chown root:ubuntu *.env
chmod 640 *.env
cat > /etc/systemd/system/nutrivida@.service <<'UNIT'
[Unit]
Description=NutriVida - %i
After=network.target mariadb.service

[Service]
User=ubuntu
WorkingDirectory=/opt/nutrivida/%i
EnvironmentFile=/etc/nutrivida/common.env
EnvironmentFile=/etc/nutrivida/%i.env
ExecStart=/usr/bin/java -Xms64m -Xmx256m -jar /opt/nutrivida/%i/app.jar
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
UNIT
systemctl daemon-reload
BASH
```

Encender en orden: primero los tres servicios y al final el gateway.

```bash
for s in planes usuarios reservas gateway; do
  sudo systemctl enable --now nutrivida@$s.service
  sleep 30
done
systemctl list-units 'nutrivida@*' --no-pager
curl -i http://127.0.0.1:8080/api/v1/planes
```

Los servicios quedan habilitados, por lo que arrancan solos si la instancia se reinicia.

### 5. Publicar el frontend

Compilar con la ruta relativa `/api/v1`, así no se guarda ninguna IP en el código. Las variables se dan en la terminal porque `.env.local` tiene prioridad sobre otros archivos. En PowerShell, dentro de `frontend`:

```powershell
$env:VITE_PLANES_API_URL = '/api/v1'
$env:VITE_USUARIOS_API_URL = '/api/v1'
$env:VITE_RESERVAS_API_URL = '/api/v1'
npm run build
Remove-Item Env:VITE_PLANES_API_URL, Env:VITE_USUARIOS_API_URL, Env:VITE_RESERVAS_API_URL
scp -r -i "$clave" .\dist "ubuntu@${ip}:/opt/nutrivida/"
```

En la instancia, dar permiso de lectura a Nginx y configurarlo:

```bash
chmod -R a+rX /opt/nutrivida/dist
sudo tee /etc/nginx/sites-available/nutrivida > /dev/null <<'NGINX'
server {
    listen 80 default_server;
    server_name _;

    root /opt/nutrivida/dist;
    index index.html;

    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header Origin "";
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
NGINX
sudo ln -sfn /etc/nginx/sites-available/nutrivida /etc/nginx/sites-enabled/nutrivida
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx
```

La web queda en `http://IP_PUBLICA`.

### 6. Probar con Postman

1. Importar `postman/NutriVida.postman_collection.json` y `postman/NutriVida-AWS.postman_environment.json`.
2. En el environment, poner la IP pública vigente en `baseUrl`.
3. Abrir un túnel SSH para las rutas internas de cupos, que no se exponen:
   ```powershell
   ssh -i "$clave" -N -L 8091:127.0.0.1:8091 ubuntu@$ip
   ```
4. Ejecutar la colección con el environment **NutriVida AWS EC2**.

Para comprobar que los datos se guardaron: `sudo mariadb nutrivida_reservas -e "SELECT * FROM reservas;"`.

### Cuando cambia la IP pública

En AWS Academy la IP pública cambia cada vez que se reinicia la instancia. El servidor no guarda la IP en ninguna parte, así que no hay que cambiar nada dentro de él. Solo:

1. Abrir la web con la IP nueva.
2. Actualizar `baseUrl` en el environment de Postman.
3. Si cambió la red desde la que se trabaja, volver a elegir **Mi IP** en las reglas de SSH y 8080 del grupo de seguridad.

### Comandos útiles

| Necesidad | Comando |
|---|---|
| Estado de los servicios | `systemctl list-units 'nutrivida@*' --no-pager` |
| Ver los logs de un servicio | `sudo journalctl -u nutrivida@planes -f` |
| Reiniciar un servicio | `sudo systemctl restart nutrivida@reservas` |
| Memoria libre | `free -h` |
| Comprobar Nginx | `sudo nginx -t` |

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