# Guía de pruebas en Postman

## Iniciar el proyecto

Primero inicia **MySQL en XAMPP**. Cada terminal parte desde la carpeta principal.

| Terminal | Carpeta | Puerto | Comando |
|---|---|---|---|
| 1 | `backend\planes-service` | 8091 | `.\mvnw.cmd spring-boot:run` |
| 2 | `backend\usuarios-service` | 8092 | `.\mvnw.cmd spring-boot:run` |
| 3 | `backend\reservas-service` | 8093 | `.\mvnw.cmd spring-boot:run` |
| 4 | `backend\api-gateway` | 8080 | `.\mvnw.cmd spring-boot:run` |
| 5 | `frontend` | 5173 | `npm run dev` |

Para entrar en cada carpeta se usa `cd`, por ejemplo: `cd backend\planes-service`.

Postman solo necesita XAMPP y los cuatro backends. El frontend se usa para probar la página.

**Todas las pruebas pasan por el API Gateway (`http://localhost:8080`)**, igual que el frontend. La única excepción son las rutas de **cupos**: el gateway las bloquea porque solo las usa `reservas-service` internamente, así que se prueban directo en `planes-service` (puerto 8091).

## Antes de probar

- Para los `POST` y `PUT`, usar **Body → raw → JSON**.
- Los datos de ejemplo pueden cambiar si ya usaste la base de datos.
- `{id}` y `{run}` se reemplazan por valores reales, **sin las llaves**.
- Editar y eliminar **solo registros de prueba**.

## Cuentas de demostración

Las crea Liquibase en una base nueva. Antes estaban en `usuariosData.js`.

| RUN | Nombre | Correo | Contraseña | Tipo |
|---|---|---|---|---|
| `111111111` | Administrador NutriVida | `admin@gmail.com` | `Admin123` | Administrador |
| `112223334` | Pepito fit | `paciente@duoc.cl` | `paciente123` | Paciente |

Son solo para pruebas. Cambiar las contraseñas antes de publicar.

---

## 1. Planes (por el gateway, 8080)

| Prueba | Método y URL | Esperado |
|---|---|---|
| Listar y ver cupos | `GET http://localhost:8080/api/v1/planes` | 200 |
| Consultar uno | `GET http://localhost:8080/api/v1/planes/1` | 200 |
| Plan inexistente | `GET http://localhost:8080/api/v1/planes/999999` | 404 |

### Crear un plan de prueba
`POST http://localhost:8080/api/v1/planes` → **201**

```json
{
  "etiqueta": "Prueba",
  "nombre": "Plan de prueba Postman",
  "descripcion": "Plan creado para probar la API",
  "descripcionLarga": "Plan creado para probar la API",
  "incluye": ["Una consulta", "Un informe"],
  "precio": 10000,
  "stock": 5,
  "imagen": "/assets/img/plan-consulta.jpg"
}
```

Anotar el `id` de la respuesta para las dos pruebas siguientes.

### Actualizar el plan de prueba
`PUT http://localhost:8080/api/v1/planes/{id}` → **200**

```json
{
  "etiqueta": "Prueba",
  "nombre": "Plan de prueba actualizado",
  "descripcion": "Plan actualizado desde Postman",
  "descripcionLarga": "Plan actualizado desde Postman",
  "incluye": ["Una consulta"],
  "precio": 12000,
  "stock": 4
}
```

### Eliminar el plan de prueba
`DELETE http://localhost:8080/api/v1/planes/{id}` → **204**, sin contenido.

---

## 2. Cupos (directo a `planes-service`, 8091)

Consultar primero `GET http://localhost:8080/api/v1/planes` y anotar los cupos de los planes 1 y 2.

Dirección base: `http://localhost:8091/api/v1/planes/cupos`

### A. Descontar
`POST http://localhost:8091/api/v1/planes/cupos/descontar` → **200**; el plan 1 queda con 2 cupos menos (necesita tener al menos 2).

```json
{ "planes": [ { "planId": 1, "cantidad": 2 } ] }
```

### B. Devolver
`POST http://localhost:8091/api/v1/planes/cupos/devolver` → **204**; el plan 1 recupera los cupos.

```json
{ "planes": [ { "planId": 1, "cantidad": 2 } ] }
```

Ejecutarlo **una sola vez**, después de la prueba A: cada ejecución suma cupos.

### C. Cupos insuficientes
`POST .../descontar` → **409**. Los cupos del plan 1 tampoco deben cambiar. El plan 2 debe tener menos de 999.

```json
{ "planes": [ { "planId": 1, "cantidad": 1 }, { "planId": 2, "cantidad": 999 } ] }
```

### D. Plan inexistente
`POST .../descontar` → **404**

```json
{ "planes": [ { "planId": 999999, "cantidad": 1 } ] }
```

### E. Cantidad inválida
`POST .../descontar` → **400**

```json
{ "planes": [ { "planId": 1, "cantidad": 0 } ] }
```

### F. Bloqueo en el gateway
`POST http://localhost:8080/api/v1/planes/cupos/descontar` → **404**. Las rutas de cupos no se exponen por el gateway.

---

## 3. Usuarios (por el gateway, 8080)

| Prueba | Método y URL | Esperado |
|---|---|---|
| Listar | `GET http://localhost:8080/api/v1/usuarios` | 200 |
| Consultar uno | `GET http://localhost:8080/api/v1/usuarios/111111111` | 200 |
| Usuario inexistente | `GET http://localhost:8080/api/v1/usuarios/999999999` | 404 |

### Crear un usuario de prueba
`POST http://localhost:8080/api/v1/usuarios` → **201**

```json
{
  "run": "123456785",
  "nombre": "Usuario",
  "apellidos": "Prueba Postman",
  "correo": "prueba.postman@gmail.com",
  "password": "prueba123",
  "tipo": "Paciente"
}
```

La respuesta no muestra la contraseña. Repetir el mismo `POST` debe responder **409**. Si responde 409 la primera vez, usar un RUN y correo que no existan.

### Actualizar el usuario de prueba
`PUT http://localhost:8080/api/v1/usuarios/123456785` → **200**

```json
{
  "run": "123456785",
  "nombre": "Usuario editado",
  "apellidos": "Prueba Postman",
  "correo": "prueba.postman@gmail.com",
  "tipo": "Paciente"
}
```

Si no se envía `password`, se mantiene la anterior.

### Iniciar sesión
`POST http://localhost:8080/api/v1/auth/login` → **200**

```json
{
  "correo": "prueba.postman@gmail.com",
  "password": "prueba123"
}
```

Con una contraseña incorrecta debe responder **401**. No se genera un token.

### Eliminar el usuario de prueba
`DELETE http://localhost:8080/api/v1/usuarios/123456785` → **204**

---

## 4. Reservas (por el gateway, 8080)

Necesita `planes-service`, `reservas-service` y el gateway. Cada reserva creada **descuenta cupos** y la API no permite cancelarla.

### A. Crear una reserva
`POST http://localhost:8080/api/v1/reservas` → **201**; el plan 1 queda con 1 cupo menos.

Usar una fecha de hoy o posterior.

```json
{
  "correoPaciente": "paciente@duoc.cl",
  "fecha": "2026-12-15",
  "hora": "10:00",
  "detalle": [ { "planId": 1, "cantidad": 1 } ]
}
```

Horarios válidos: `09:00`, `10:00`, `11:00`, `12:00`, `15:00`, `16:00` y `17:00`.

### Otras pruebas

| Prueba | Qué hacer | Esperado |
|---|---|---|
| B | `GET http://localhost:8080/api/v1/reservas` | 200, aparece la reserva |
| C | `GET http://localhost:8080/api/v1/reservas?correo=paciente@duoc.cl` | 200, solo las de ese correo |
| D | `GET http://localhost:8080/api/v1/reservas/999999` | 404 |
| E | Repetir el POST A con `cantidad` 999, si el plan tiene menos cupos | 409 |
| F | Repetir el POST A con fecha `2020-01-01` | 400 |
| G | Detener `planes-service` y repetir el POST A | 503, sin crear otra reserva |

Después de la prueba G, iniciar otra vez `planes-service`.

---

## 5. Errores de validación

Enviar el siguiente cuerpo vacío con `POST`:

```json
{}
```

| URL | Esperado |
|---|---|
| `http://localhost:8080/api/v1/planes` | 400 con `campos` |
| `http://localhost:8080/api/v1/usuarios` | 400 con `campos` |
| `http://localhost:8080/api/v1/reservas` | 400 con `campos` |