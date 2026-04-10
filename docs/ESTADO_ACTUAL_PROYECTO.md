# Estado actual del proyecto (Sprint 0, Sprint 1, Sprint 2A, Sprint 2B y Sprint 2C)

Fecha de actualizacion: 2026-04-10

## Actualizacion 2026-04-10 (Sprint 2A backend)
- Se implemento el inicio del nucleo de reservas en backend con migracion `V2`.
- Nuevas tablas base: `locations`, `services`, `staff`.
- Se implementaron CRUDs iniciales con estructura por feature:
  - `location` (locales)
  - `catalog` (servicios)
  - `staff` (personal)
- Se aplico RBAC por endpoint con reglas activas:
  - Crear/editar: `SUPER_ADMIN`, `ADMIN_NEGOCIO`
  - Eliminar: `SUPER_ADMIN`
- Se corrigio manejo de autorizacion para devolver `403` en acceso denegado (`AccessDeniedException`) sin ocultar errores reales `500`.
- Se agregaron scripts de prueba para IntelliJ HTTP Client y seed SQL/JShell de usuarios/roles de prueba.

## Actualizacion 2026-04-10 (Sprint 2B backend)
- Se implemento dominio de disponibilidad con migracion `V3`.
- Nuevas tablas: `availability_rules`, `breaks`, `time_off`, `holidays`.
- Se implementaron CRUDs iniciales y RBAC para:
  - `/api/v1/availability-rules`
  - `/api/v1/breaks`
  - `/api/v1/time-off`
  - `/api/v1/holidays`
- Se mantuvo estructura hexagonal por feature (`api`, `application`, `domain`, `infrastructure`).
- Se validaron cambios con `./mvnw test` en backend: OK.

## Actualizacion 2026-04-10 (Sprint 2C backend)
- Se implemento dominio de reservas con migracion `V4`.
- Nuevas tablas: `bookings`, `booking_status_history`.
- Endpoints nuevos:
  - `POST /api/v1/bookings`
  - `GET /api/v1/bookings`
  - `GET /api/v1/bookings/{id}`
  - `PATCH /api/v1/bookings/{id}/cancel`
  - `PATCH /api/v1/bookings/{id}/reschedule`
  - `GET /api/v1/bookings/{id}/history`
- Se agrego validacion de solapamiento por staff para evitar doble reserva en la misma franja horaria.
- Se agrego trazabilidad de cambios en `booking_status_history`.
- Se valido con `./mvnw test` en backend: OK.

## Actualizacion 2026-04-10 (inicio Sprint 3 backend)
- Se implemento endpoint de slots calculados:
  - `GET /api/v1/availability/slots`
- El calculo de slots considera:
  - reglas base de disponibilidad
  - breaks
  - time off
  - holidays
  - reservas confirmadas
- Se reforzo concurrencia en reservas bloqueando fila de staff al crear/reprogramar (`PESSIMISTIC_WRITE`) para reducir carrera de doble reserva.
- Se agrego idempotencia en creacion de reservas con `idempotencyKey` para mitigar doble envio por reintentos/red.
- Se agrego politica de ventana de reserva:
  - minimo 15 minutos de anticipacion
  - maximo 90 dias de anticipacion
- Conflicto de solapamiento ahora responde como conflicto de negocio (`BOOKING_CONFLICT` / HTTP 409).
- Se agrego script de prueba: `apps/backend/http/sprint3_slots.http`.

## 1) Resumen rapido
- Se inicializo monorepo con frontend React y backend Spring Boot.
- Se definio base tecnica y documentacion maestra del proyecto.
- Se implemento autenticacion base (register, login, JWT, /users/me).
- Se migro backend de base temporal H2 a PostgreSQL local persistente.
- Se integro Flyway con migracion inicial de esquema de identidad.
- Se valido flujo end-to-end (API + frontend + IntelliJ HTTP client).

## 2) Estructura del monorepo creada
- `apps/frontend`
- `apps/backend`
- `docs/DOCUMENTACION_GENERAL_MAESTRA.md`
- `docs/PULL_REQUEST_TEMPLATE.md`
- `docs/CHECKLIST_PR_BACKEND.md`
- `docs/CHECKLIST_PR_FRONTEND.md`
- `docs/CHECKLIST_PR_IA.md`
- `docs/SETUP_INICIAL.md`
- `docs/ESTADO_ACTUAL_PROYECTO.md` (este archivo)

## 3) Backend implementado (Spring Boot)

### 3.1 Auth y roles (funcional)
Endpoints implementados:
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/users/me` (protegido)

Incluye:
- Entidades de identidad (`users`, `roles`, `user_roles`).
- JWT para acceso (generacion y validacion).
- Filtro de autenticacion por token Bearer.
- Seguridad stateless con Spring Security.
- Inicializacion automatica de roles:
  - `SUPER_ADMIN`
  - `ADMIN_NEGOCIO`
  - `STAFF`
  - `CLIENTE`
- Manejo global de errores base.

### 3.2 Base de datos
- Entorno local ahora usa PostgreSQL real (persistente), no H2.
- Base usada en local: `reservas_system`.
- Flyway configurado con migracion inicial:
  - `V1__init_identity_schema.sql`
- Tablas creadas/esperadas:
  - `flyway_schema_history`
  - `roles`
  - `users`
  - `user_roles`

### 3.3 Estado de pruebas
- `./mvnw test` en backend: OK.
- Aplicacion levantando en `http://localhost:9090`: OK.

## 4) Frontend implementado (React)
- Pantalla de auth integrada con backend:
  - Registro
  - Login
  - Consulta de sesion (`/users/me`)
  - Logout
- JWT guardado en `localStorage`.
- Integracion via servicio API (`authApi`) y storage separado.
- Build frontend verificado: OK.

## 5) Configuracion local actual

Backend local:
- Puerto: `9090`
- Profile: `local`
- DB URL default: `jdbc:postgresql://localhost:5432/reservas_system`

Frontend:
- `VITE_API_URL=http://localhost:9090/api/v1`

## 6) Validaciones ya realizadas
- IntelliJ configurado con JDK 21: OK.
- Pruebas HTTP desde IntelliJ (`.http`) funcionando:
  - health: 200
  - register: 201
  - login: 200
  - me: 200
- Backend usando PostgreSQL + Flyway: OK.

## 7) Advertencias conocidas (no bloqueantes)
- Flyway muestra warning por PostgreSQL 18 (soporte probado hasta 17), pero migra correctamente.
- Warning de Spring Security sobre AuthenticationProvider: no bloquea ejecucion.

## 8) Archivos clave creados/modificados en esta etapa

Backend (principal):
- `apps/backend/pom.xml`
- `apps/backend/src/main/resources/application.properties`
- `apps/backend/src/main/resources/application-local.properties`
- `apps/backend/src/main/resources/application-prod.properties`
- `apps/backend/src/main/resources/db/migration/V1__init_identity_schema.sql`
- `apps/backend/src/main/java/com/tdxsecure/reservas/config/SecurityConfig.java`
- `apps/backend/src/main/java/com/tdxsecure/reservas/config/RoleDataInitializer.java`
- `apps/backend/src/main/java/com/tdxsecure/reservas/security/JwtService.java`
- `apps/backend/src/main/java/com/tdxsecure/reservas/security/JwtAuthenticationFilter.java`
- `apps/backend/src/main/java/com/tdxsecure/reservas/security/CustomUserDetailsService.java`
- `apps/backend/src/main/java/com/tdxsecure/reservas/identity/api/AuthController.java`
- `apps/backend/src/main/java/com/tdxsecure/reservas/identity/api/UserController.java`
- `apps/backend/src/main/java/com/tdxsecure/reservas/identity/application/AuthService.java`
- `apps/backend/src/main/java/com/tdxsecure/reservas/shared/api/GlobalExceptionHandler.java`

Frontend (principal):
- `apps/frontend/src/App.tsx`
- `apps/frontend/src/services/authApi.ts`
- `apps/frontend/src/services/authStorage.ts`
- `apps/frontend/.env.example`

Documentacion/gestion:
- `docs/DOCUMENTACION_GENERAL_MAESTRA.md`
- `docs/PULL_REQUEST_TEMPLATE.md`
- `docs/CHECKLIST_PR_BACKEND.md`
- `docs/CHECKLIST_PR_FRONTEND.md`
- `docs/CHECKLIST_PR_IA.md`
- `docs/SETUP_INICIAL.md`

## 9) En que fase del roadmap estamos
- Sprint 0: Base tecnica -> completado.
- Sprint 1: Auth + RBAC base -> base funcional completada.
- Sprint 2A: Locales + servicios + staff (backend) -> completado.
- Sprint 2B: Disponibilidad (backend) -> completado.
- Sprint 2C: Reservas + historial de estado (backend) -> completado.
- Sprint 3: Motor de slots + concurrencia -> en progreso (base implementada).

## 10) Que sigue inmediatamente (recomendado)
1. Completar Sprint 3: politicas de slots (ventanas, limites, filtros por rol/local/servicio) y ajustes de performance.
2. Endurecer pruebas de concurrencia (escenarios simultaneos).
3. Refactor frontend por features/rutas y guards para preparar modulo de agenda/reservas.
4. Conectar frontend al endpoint de slots y flujo de creacion de reservas.

### Estado frontend para continuidad
- Documento de estado frontend: `docs/FRONTEND_ACTUAL.md`.
- Protocolo de sesion frontend: `docs/PROTOCOLO_IA_FRONTEND_SESIONES.md`.

## 11) Instruccion para retomar en otra sesion
Cuando retomes, usar este prompt:

"Lee `docs/PROTOCOLO_IA_SESIONES.md`, `docs/ESTADO_ACTUAL_PROYECTO.md`, `docs/API_BACKEND_ACTUAL.md`, `docs/DOCUMENTACION_GENERAL_MAESTRA.md` y `docs/SETUP_INICIAL.md`. Resume fase actual y continua solo con la siguiente tarea de Sprint 3 (slots + concurrencia), manteniendo arquitectura hexagonal. Al terminar, actualiza documentacion de estado y API."
