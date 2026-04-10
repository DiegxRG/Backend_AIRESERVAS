# API Backend Actual - Estado hasta inicio Sprint 3

Fecha de actualizacion: 2026-04-10

## 1) Alcance actual implementado
- Sprint 0: base tecnica completa.
- Sprint 1: auth + JWT + roles base completa.
- Sprint 2A: `locations`, `services`, `staff` (CRUD + RBAC) completo.
- Sprint 2B: `availability_rules`, `breaks`, `time_off`, `holidays` (CRUD + RBAC) completo.
- Sprint 2C: `bookings`, `booking_status_history` (create/list/get/cancel/reschedule/history + validacion de solapamiento) completo.
- Sprint 3 (inicio): `GET /availability/slots` implementado + refuerzo de concurrencia en booking.
- Sprint 3 (refuerzo): idempotencia en creacion de booking (`idempotencyKey`) + politicas de ventana de reserva (min 15 min / max 90 dias).

## 2) Base URL y autenticacion
- Base local: `http://localhost:9090`
- Version API: `/api/v1`
- Autenticacion: `Authorization: Bearer <token>`

## 3) Roles (RBAC)
- `SUPER_ADMIN`: control total.
- `ADMIN_NEGOCIO`: puede crear/editar catalogo operativo.
- `STAFF`: rol operativo (por ahora sin permisos de administracion).
- `CLIENTE`: rol cliente (sin permisos de administracion).

Reglas activas en Sprint 2A:
- `POST/PUT` en `locations`, `services`, `staff`: `SUPER_ADMIN` o `ADMIN_NEGOCIO`.
- `DELETE` en `locations`, `services`, `staff`: solo `SUPER_ADMIN`.
- `GET`: autenticado.

Reglas activas en Sprint 2B:
- `POST/PUT` en `availability-rules`, `breaks`, `time-off`, `holidays`: `SUPER_ADMIN` o `ADMIN_NEGOCIO`.
- `DELETE` en esos modulos: solo `SUPER_ADMIN`.
- `GET`: autenticado.

Reglas activas en Sprint 2C:
- `POST /bookings` y `PATCH /bookings/{id}/cancel|reschedule`: `CLIENTE`, `STAFF`, `ADMIN_NEGOCIO`, `SUPER_ADMIN`.
- `GET /bookings`, `GET /bookings/{id}`, `GET /bookings/{id}/history`: autenticado.

Reglas activas en inicio Sprint 3:
- `GET /availability/slots`: autenticado.

## 4) Formato de error estandar
Respuesta de error:

```json
{
  "code": "AUTH_FORBIDDEN",
  "message": "No tienes permisos para esta accion",
  "timestamp": "2026-04-10T20:40:00.000Z"
}
```

Codigos mas comunes:
- `401`: credenciales/token invalidos.
- `403`: acceso denegado por rol.
- `400`: validacion o request invalido.
- `409`: conflicto de integridad de datos.
- `500`: error interno real de servidor.

## 5) Endpoints implementados

### 5.1 Health
#### GET `/actuator/health`
- Que hace: valida si la app esta viva.
- Auth: no requiere.

Ejemplo:

```http
GET http://localhost:9090/actuator/health
```

Respuesta esperada:

```json
{
  "status": "UP"
}
```

---

### 5.2 Auth
#### POST `/api/v1/auth/register`
- Que hace: crea usuario nuevo con rol base `CLIENTE`.
- Auth: no requiere.

Request:

```json
{
  "email": "cliente@demo.com",
  "password": "Password123",
  "fullName": "Cliente Demo"
}
```

Respuesta (201):

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {
    "id": "uuid",
    "email": "cliente@demo.com",
    "fullName": "Cliente Demo",
    "roles": ["CLIENTE"]
  }
}
```

#### POST `/api/v1/auth/login`
- Que hace: inicia sesion y devuelve JWT.
- Auth: no requiere.

Request:

```json
{
  "email": "cliente@demo.com",
  "password": "Password123"
}
```

Respuesta (200): mismo formato de `register`.

---

### 5.3 Usuario autenticado
#### GET `/api/v1/users/me`
- Que hace: devuelve el usuario autenticado desde token.
- Auth: si requiere.

Ejemplo:

```http
GET http://localhost:9090/api/v1/users/me
Authorization: Bearer <token>
```

Respuesta (200):

```json
{
  "id": "uuid",
  "email": "admin.sprint2a@demo.com",
  "fullName": "Admin Negocio Demo",
  "roles": ["ADMIN_NEGOCIO", "CLIENTE"]
}
```

---

### 5.4 Locations (locales)

#### POST `/api/v1/locations`
- Que hace: crea un local.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

Request:

```json
{
  "name": "Local Centro",
  "address": "Av. Principal 123",
  "phone": "+51 900 000 000",
  "timezone": "America/Lima",
  "active": true
}
```

Respuesta (201):

```json
{
  "id": "uuid",
  "name": "Local Centro",
  "address": "Av. Principal 123",
  "phone": "+51 900 000 000",
  "timezone": "America/Lima",
  "active": true
}
```

#### GET `/api/v1/locations`
- Que hace: lista locales.
- Rol: autenticado.

#### GET `/api/v1/locations/{id}`
- Que hace: obtiene local por id.
- Rol: autenticado.

#### PUT `/api/v1/locations/{id}`
- Que hace: actualiza datos del local.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.
- Request: mismo contrato de `POST`.

#### DELETE `/api/v1/locations/{id}`
- Que hace: elimina local.
- Rol: solo `SUPER_ADMIN`.
- Respuesta: `204 No Content`.

---

### 5.5 Services (catalogo)

#### POST `/api/v1/services`
- Que hace: crea servicio del negocio.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

Request:

```json
{
  "name": "Corte Clasico",
  "description": "Corte con acabado profesional",
  "durationMinutes": 45,
  "price": 35.00,
  "active": true
}
```

Respuesta (201):

```json
{
  "id": "uuid",
  "name": "Corte Clasico",
  "description": "Corte con acabado profesional",
  "durationMinutes": 45,
  "price": 35.00,
  "active": true
}
```

#### GET `/api/v1/services`
- Que hace: lista servicios.
- Rol: autenticado.

#### GET `/api/v1/services/{id}`
- Que hace: obtiene servicio por id.
- Rol: autenticado.

#### PUT `/api/v1/services/{id}`
- Que hace: actualiza servicio.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

#### DELETE `/api/v1/services/{id}`
- Que hace: elimina servicio.
- Rol: solo `SUPER_ADMIN`.
- Respuesta: `204 No Content`.

---

### 5.6 Staff (personal)

#### POST `/api/v1/staff`
- Que hace: crea miembro del staff asociado a `locationId`.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

Request:

```json
{
  "fullName": "Carlos Barbero",
  "email": "carlos.barbero@demo.com",
  "phone": "+51 900 333 444",
  "locationId": "uuid-del-local",
  "active": true
}
```

Respuesta (201):

```json
{
  "id": "uuid",
  "fullName": "Carlos Barbero",
  "email": "carlos.barbero@demo.com",
  "phone": "+51 900 333 444",
  "locationId": "uuid-del-local",
  "locationName": "Local Centro",
  "active": true
}
```

#### GET `/api/v1/staff`
- Que hace: lista staff.
- Rol: autenticado.

#### GET `/api/v1/staff/{id}`
- Que hace: obtiene staff por id.
- Rol: autenticado.

#### PUT `/api/v1/staff/{id}`
- Que hace: actualiza staff.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

#### DELETE `/api/v1/staff/{id}`
- Que hace: elimina staff.
- Rol: solo `SUPER_ADMIN`.
- Respuesta: `204 No Content`.

---

### 5.7 Availability Rules

#### POST `/api/v1/availability-rules`
- Que hace: crea regla base de disponibilidad por staff y dia de semana.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

Request:

```json
{
  "staffId": "uuid-staff",
  "dayOfWeek": 1,
  "startTime": "09:00:00",
  "endTime": "18:00:00",
  "slotIntervalMinutes": 30,
  "active": true
}
```

#### GET `/api/v1/availability-rules`
- Que hace: lista reglas de disponibilidad.
- Rol: autenticado.

#### GET `/api/v1/availability-rules/{id}`
- Que hace: obtiene regla por id.
- Rol: autenticado.

#### PUT `/api/v1/availability-rules/{id}`
- Que hace: actualiza regla.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

#### DELETE `/api/v1/availability-rules/{id}`
- Que hace: elimina regla.
- Rol: solo `SUPER_ADMIN`.

---

### 5.8 Breaks

#### POST `/api/v1/breaks`
- Que hace: registra pausa de staff por dia y rango horario.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

Request:

```json
{
  "staffId": "uuid-staff",
  "dayOfWeek": 1,
  "startTime": "13:00:00",
  "endTime": "14:00:00",
  "description": "Almuerzo",
  "active": true
}
```

#### GET `/api/v1/breaks`
- Que hace: lista breaks.
- Rol: autenticado.

#### GET `/api/v1/breaks/{id}`
- Que hace: obtiene break por id.
- Rol: autenticado.

#### PUT `/api/v1/breaks/{id}`
- Que hace: actualiza break.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

#### DELETE `/api/v1/breaks/{id}`
- Que hace: elimina break.
- Rol: solo `SUPER_ADMIN`.

---

### 5.9 Time Off

#### POST `/api/v1/time-off`
- Que hace: registra ausencias/vacaciones/bloques extraordinarios de staff.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

Request:

```json
{
  "staffId": "uuid-staff",
  "startAt": "2026-04-15T14:00:00Z",
  "endAt": "2026-04-16T02:00:00Z",
  "reason": "Capacitacion externa",
  "allDay": false,
  "active": true
}
```

#### GET `/api/v1/time-off`
- Que hace: lista bloqueos de time off.
- Rol: autenticado.

#### GET `/api/v1/time-off/{id}`
- Que hace: obtiene time off por id.
- Rol: autenticado.

#### PUT `/api/v1/time-off/{id}`
- Que hace: actualiza time off.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

#### DELETE `/api/v1/time-off/{id}`
- Que hace: elimina time off.
- Rol: solo `SUPER_ADMIN`.

---

### 5.10 Holidays

#### POST `/api/v1/holidays`
- Que hace: crea feriado global o por local (si incluye `locationId`).
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

Request:

```json
{
  "holidayDate": "2026-12-25",
  "name": "Navidad",
  "locationId": null,
  "recurring": true,
  "active": true
}
```

#### GET `/api/v1/holidays`
- Que hace: lista feriados.
- Rol: autenticado.

#### GET `/api/v1/holidays/{id}`
- Que hace: obtiene feriado por id.
- Rol: autenticado.

#### PUT `/api/v1/holidays/{id}`
- Que hace: actualiza feriado.
- Rol: `SUPER_ADMIN`, `ADMIN_NEGOCIO`.

#### DELETE `/api/v1/holidays/{id}`
- Que hace: elimina feriado.
- Rol: solo `SUPER_ADMIN`.

---

### 5.11 Bookings

#### POST `/api/v1/bookings`
- Que hace: crea una reserva y calcula `endAt` usando la duracion del servicio.
- Rol: `CLIENTE`, `STAFF`, `ADMIN_NEGOCIO`, `SUPER_ADMIN`.
- Regla clave: valida solapamiento para evitar doble reserva de un mismo staff en la misma franja.
- Regla anti-reintento: si se envia `idempotencyKey` repetida, devuelve la reserva ya creada.

Request:

```json
{
  "clientUserId": "uuid-cliente",
  "staffId": "uuid-staff",
  "serviceId": "uuid-servicio",
  "locationId": "uuid-local",
  "startAt": "2026-04-25T15:00:00Z",
  "idempotencyKey": "booking-20260425-1500-cliente-01",
  "notes": "Reserva de prueba"
}
```

Politicas actuales de ventana:
- Anticipacion minima: 15 minutos.
- Anticipacion maxima: 90 dias.

#### GET `/api/v1/bookings`
- Que hace: lista reservas.
- Rol: autenticado.

#### GET `/api/v1/bookings/{id}`
- Que hace: obtiene reserva por id.
- Rol: autenticado.

#### PATCH `/api/v1/bookings/{id}/cancel`
- Que hace: cancela reserva y registra movimiento en historial.
- Rol: `CLIENTE`, `STAFF`, `ADMIN_NEGOCIO`, `SUPER_ADMIN`.

Request:

```json
{
  "changedByUserId": "uuid-usuario",
  "reason": "Cliente cancelo"
}
```

#### PATCH `/api/v1/bookings/{id}/reschedule`
- Que hace: reprograma `startAt/endAt`, valida solapamiento y guarda historial.
- Rol: `CLIENTE`, `STAFF`, `ADMIN_NEGOCIO`, `SUPER_ADMIN`.

Request:

```json
{
  "newStartAt": "2026-04-25T18:00:00Z",
  "changedByUserId": "uuid-usuario",
  "reason": "Cambio solicitado"
}
```

#### GET `/api/v1/bookings/{id}/history`
- Que hace: devuelve historial de cambios de estado/movimientos de la reserva.
- Rol: autenticado.

---

### 5.12 Slots calculados

#### GET `/api/v1/availability/slots`
- Que hace: calcula slots disponibles reales para un `staff` y `service` en una fecha/local.
- Rol: autenticado.
- Considera: `availability_rules`, `breaks`, `time_off`, `holidays` y `bookings` confirmadas.

Query params requeridos:
- `staffId` (UUID)
- `serviceId` (UUID)
- `locationId` (UUID)
- `date` (`yyyy-MM-dd`)

Ejemplo:

```http
GET /api/v1/availability/slots?staffId=<uuid>&serviceId=<uuid>&locationId=<uuid>&date=2026-04-25
Authorization: Bearer <token>
```

Respuesta (200):

```json
[
  {
    "staffId": "uuid",
    "serviceId": "uuid",
    "locationId": "uuid",
    "startAt": "2026-04-25T15:00:00Z",
    "endAt": "2026-04-25T15:45:00Z",
    "timezone": "America/Lima",
    "localStart": "2026-04-25 10:00",
    "localEnd": "2026-04-25 10:45"
  }
]
```

## 6) Archivos de prueba ya listos
- `apps/backend/http/auth.http`
- `apps/backend/http/seed_test_users.http`
- `apps/backend/http/sprint2a_backend.http`
- `apps/backend/http/sprint2b_backend.http`
- `apps/backend/http/sprint2c_backend.http`
- `apps/backend/http/sprint3_slots.http`
- `apps/backend/http/sprint3_concurrency.http`
- `apps/backend/http/seed_test_roles.sql`

## 7) Que sigue (proxima fase)
Sprint 3 (backend - continuar):
- optimizar motor de slots (filtros/ventanas/rendimiento)
- endurecer concurrencia para escenarios simultaneos extremos
- exponer consultas de agenda orientadas a frontend
