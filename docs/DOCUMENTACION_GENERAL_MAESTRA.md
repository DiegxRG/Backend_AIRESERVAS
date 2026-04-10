# Documentacion General Maestra - Sistema Pro de Reservas Inteligentes

## 1) Proyecto
- Nombre tentativo: Sistema Pro de Reservas Inteligentes.
- Finalidad: digitalizar y optimizar reservas, agenda operativa, comunicacion con clientes y analitica del negocio.
- Resultado esperado: plataforma web profesional, segura y extensible, con base lista para escalar a app movil e IA.

## 2) Vision y objetivos
### Vision
Convertir el proceso de reservas en un flujo automatizado, confiable y medible.

### Objetivo general
Construir un sistema de reservas multirol con reglas de negocio robustas, integraciones clave (Google/WhatsApp/Email/Gmail) y capacidades de IA.

### Objetivos especificos
- Reducir conflictos y no-shows con validaciones, recordatorios y politicas.
- Centralizar agenda, disponibilidad, servicios, staff y trazabilidad.
- Implementar arquitectura limpia (Hexagonal + DDD ligero) para crecimiento sostenido.
- Dejar base lista para escalar a movil (React Native) sin rehacer backend.

## 3) Alcance
### MVP profesional (fase web)
- Autenticacion y autorizacion por roles.
- Gestion de servicios, staff, disponibilidad y reservas.
- Diseno base premium unificado para todos los rubros.
- Personalizacion visual por negocio (logo, colores, tipografia, textos) sin alterar la logica core.
- Calendario interno y sincronizacion inicial con Google Calendar.
- Notificaciones por email y WhatsApp.
- Dashboard operativo basico.
- Seguridad, logs, auditoria, observabilidad y despliegue productivo.

### Fase avanzada
- IA conversacional + RAG.
- Prediccion de no-show, recomendaciones y automatizaciones avanzadas.
- Voz (asistente de reservas por audio).
- Multi-tenant y pagos.

## 4) Roles y permisos (RBAC)
- super_admin: configura plataforma global, roles, politicas, integraciones globales, auditoria total.
- admin_negocio: gestiona sucursal/negocio, staff, servicios, horarios y reportes.
- staff: ve su agenda, confirma/reprograma/cierra citas segun permisos.
- cliente: registro/login, crear/consultar/cancelar/reprogramar sus reservas segun politica.

Regla clave: permisos cerrados en backend; frontend solo refleja autorizaciones.

## 5) Stack tecnologico
### Frontend
- React + Vite + TypeScript
- Tailwind CSS
- React Router
- TanStack Query
- Axios

### Backend
- Java 21 + Spring Boot
- Maven
- Spring Security + JWT
- Spring Validation
- JPA/Hibernate

### Datos e infraestructura
- PostgreSQL + pgvector (IA/RAG)
- Redis (recomendado para cache, rate limit, jobs, idempotencia temporal)
- Storage S3-compatible (Cloudflare R2/S3/GCS)
- Observabilidad: Sentry + logs estructurados + metricas
- Despliegue: frontend en Vercel/Netlify, backend en Railway/Render/Fly o VPS, DB gestionada

### IA
- Groq API (inicio)
- Ollama local (opcional)
- LangChain o LlamaIndex (elegir uno al inicio)

## 6) Arquitectura recomendada
Patron principal: Hexagonal (Ports and Adapters).

Enfoque: DDD ligero + casos de uso explicitos.

Capas:
- api: controllers, DTOs, validacion de entrada.
- application: casos de uso (crear/cancelar/reprogramar/confirmar reserva).
- domain: entidades, reglas, politicas, servicios de dominio.
- infrastructure: JPA repos, email, WhatsApp, Google APIs, proveedor IA.

Beneficios:
- Menor acoplamiento.
- Mayor mantenibilidad.
- Testeo mas simple.
- Facilidad para cambiar integraciones.

## 7) Requisitos no negociables
- Zona horaria: guardar en UTC, mostrar en zona local.
- Concurrencia: evitar doble reserva con transacciones y constraints/locks.
- Idempotencia: Idempotency-Key para creacion de reservas y acciones criticas.
- Soft delete + historico para trazabilidad.
- RBAC estricto por endpoint.
- Auditoria completa de cambios.
- API versionada: /api/v1.

## 8) Modelo de datos (nucleo)
- users, roles, user_roles, profiles
- services (duracion, precio, activo)
- staff
- availability_rules
- breaks
- time_off
- holidays
- bookings
- booking_status_history
- notifications
- integration_accounts
- audit_logs
- IA: documents, chunks, embeddings (pgvector), ai_interactions

## 9) Modulos funcionales
- Auth y perfiles (registro/login/email-password/google)
- Roles y permisos
- Servicios y staff
- Disponibilidad (horarios, breaks, vacaciones, feriados)
- Motor de slots y validacion de conflictos
- Reservas (crear/confirmar/cancelar/reprogramar/no-show/completada)
- Calendario interno (semanal/mensual, filtros)
- Integraciones (Google Calendar, WhatsApp, Gmail, email)
- Dashboard y reportes
- Auditoria y observabilidad
- IA asistente (chat + RAG + sugerencias)

## 10) Integraciones externas
### Google Calendar
- OAuth
- Crear/actualizar/eliminar eventos segun estado de reserva

### WhatsApp (Meta Cloud API)
- Confirmaciones y recordatorios
- Reprogramacion guiada
- Webhooks para eventos

### Gmail API
- Lectura controlada con consentimiento
- Clasificacion de intenciones para acelerar respuestas

### Email
- Plantillas de confirmacion, recordatorio y cancelacion

Reglas:
- Tokens cifrados
- Permisos minimos
- Consentimiento explicito
- Revocacion de acceso disponible

## 11) IA aplicada (plan por fases)
### Fase 1
- Chat asistente y redaccion automatica (Groq)

### Fase 2
- RAG con politicas/servicios/FAQ usando pgvector

### Fase 3
- Clasificacion de mensajes (nueva reserva/cancelacion/reprogramacion)

### Fase 4
- Recomendaciones de horarios y prediccion de no-show

### Fase 5 (pro)
- Voz: STT + LLM + TTS para reservas conversacionales

Guardrails:
- Limites por rol
- Filtros de seguridad
- Trazabilidad de prompts
- Sin ejecucion ciega de acciones criticas

## 12) Metodologia de desarrollo
- Scrum/Kanban hibrido (sprints de 1 a 2 semanas)
- Definition of Done por fase: codigo + tests + documentacion + observabilidad minima
- Git flow simplificado: main + ramas por feature + PR con checklist
- Calidad: lint, unit, integracion, e2e para flujos criticos
- CI/CD temprano: build + test + analisis estatico + deploy preview

## 12.1) Protocolo de continuidad con IA
- Documento rector: `docs/PROTOCOLO_IA_SESIONES.md`.
- Regla: toda sesion nueva debe iniciar leyendo estado + API + roadmap.
- Regla: al cerrar fase/subfase, actualizar `ESTADO_ACTUAL_PROYECTO.md` y `API_BACKEND_ACTUAL.md`.
- Objetivo: evitar perdida de contexto y mantener trazabilidad tecnica real.

## 13) Estructura de repositorio (monorepo)
```txt
/apps
  /frontend
  /backend
/docs
  /DOCUMENTACION_GENERAL_MAESTRA.md
  /ESTADO_ACTUAL_PROYECTO.md
  /SETUP_INICIAL.md
  /PULL_REQUEST_TEMPLATE.md
  /CHECKLIST_PR_BACKEND.md
  /CHECKLIST_PR_FRONTEND.md
  /CHECKLIST_PR_IA.md
/packages
  /shared-types (opcional)
  /ui (opcional futuro)
```

## 14) Estructura backend (Spring)
```txt
src/main/java/com/tuempresa/reservas
  /api
  /application
  /domain
  /infrastructure
  /config
```

## 15) Vistas del sistema web
- Landing/login/registro/recuperacion
- Onboarding de negocio
- Dashboard principal
- Agenda/calendario (dia/semana/mes)
- Gestion de servicios
- Gestion de staff
- Configuracion de disponibilidad
- Gestion de reservas
- Centro de notificaciones y plantillas
- Integraciones (Google/WhatsApp/Gmail)
- Administracion de usuarios/roles
- Auditoria y logs (super_admin/admin)
- Perfil y configuracion personal

## 16) APIs principales (v1)
- POST /auth/register
- POST /auth/login
- POST /auth/refresh
- POST /auth/logout
- GET /users/me
- PATCH /profiles/me
- CRUD /services
- CRUD /staff
- GET /availability/slots
- POST /bookings
- PATCH /bookings/{id}/cancel
- PATCH /bookings/{id}/reschedule
- GET /calendar/events
- POST /integrations/google/connect
- POST /integrations/whatsapp/webhook
- POST /notifications/send
- POST /ai/chat
- POST /ai/classify
- POST /ai/suggest

## 17) Roadmap por fases (orden recomendado)
- F0 Fundaciones: monorepo, React/Vite/Tailwind, Spring/Maven, PostgreSQL, Docker local, CI base
- F1 Auth y roles: JWT, login social, perfiles, RBAC backend, rutas protegidas frontend
- F2 Nucleo reservas: servicios, staff, disponibilidad, motor de slots, conflictos, estados, auditoria
- F3 Calendario y comunicaciones: calendario interno, email y WhatsApp transaccional
- F4 Integraciones externas: Google Calendar, Gmail (lectura controlada), webhooks robustos
- F5 Dashboard y reportes: KPIs, filtros, exportables basicos
- F6 IA inicial: Groq chat + RAG pgvector + clasificacion de intenciones
- F7 Hardening: seguridad avanzada, observabilidad completa, performance tuning
- F8 Produccion: despliegue, dominios, backups, runbooks, checklist go-live
- F9 Evolucion: movil (React Native), voz, pagos, multi-tenant

### Estado de avance (actualizado 2026-04-10)
- F0: completado.
- F1: completado en base funcional (auth + JWT + RBAC inicial).
- F2: en progreso.
  - Completado: Sprint 2A backend (`locations`, `services`, `staff` + CRUD + RBAC).
  - Completado: Sprint 2B backend (`availability_rules`, `breaks`, `time_off`, `holidays` + CRUD + RBAC).
  - Completado: Sprint 2C backend (`bookings`, `booking_status_history` + validacion de solapamiento + historial).
- F3: en progreso (inicio tecnico).
  - Completado parcial: endpoint de slots calculados + refuerzo base de concurrencia + idempotencia en booking.
  - Siguiente: completar politicas de slots, performance y pruebas de simultaneidad.

## 18) Dependencias iniciales sugeridas
### Frontend
- react-router-dom
- @tanstack/react-query
- axios
- zod
- react-hook-form
- tailwindcss
- clsx

### Backend
- spring-boot-starter-web
- spring-boot-starter-security
- spring-boot-starter-validation
- spring-boot-starter-data-jpa
- spring-boot-starter-actuator
- postgresql
- spring-boot-oauth2-resource-server (o JWT segun estrategia)
- flyway
- springdoc-openapi
- lombok (opcional)
- mapstruct (opcional)

### Testing
- Backend: JUnit 5, Mockito, Testcontainers
- Frontend: Vitest, React Testing Library
- E2E: Playwright o Cypress

## 19) Seguridad y cumplimiento
- TLS en transito
- Cifrado de secretos/tokens en reposo
- Gestion de secretos por entorno
- Rate limiting y anti-bruteforce
- Validacion estricta de entrada
- Politicas de retencion de datos y logs
- Consentimiento explicito para Gmail/WhatsApp e integraciones con opcion de revocacion

## 20) KPIs de exito
- Porcentaje de reservas sin conflicto
- Reduccion de no-show
- Tiempo promedio de confirmacion
- Conversion de consultas a reserva
- Latencia p95 en endpoints criticos
- Disponibilidad del sistema y tasa de error

## 21) Riesgos y mitigacion
- Integraciones complejas: feature flags + sandbox + reintentos idempotentes
- Costos IA: limites por usuario, cache y fallback local
- Errores de zona horaria: estandar UTC + pruebas multi TZ
- Doble reserva por concurrencia: constraints + transacciones + tests de carga

## 22) Plan de inicio inmediato (semana 1)
1. Inicializar monorepo y proyectos base (React/Vite/Tailwind + Spring Boot/Maven).
2. Configurar PostgreSQL + Flyway + esquema inicial.
3. Implementar Auth/JWT + roles basicos.
4. Configurar CI/CD base (build + test + lint).
5. Publicar OpenAPI inicial y checklist de Definition of Done.

---

### Nota de direccion del proyecto
No saltar dependencias criticas. El trabajo en paralelo si se permite cuando no rompe precondiciones tecnicas ni de negocio.

## 23) Estrategia de diseno multi-rubro
### Principio
Una sola logica de negocio para todos los rubros (barberia, spa, cosmetologia, etc.).

### Decision de producto
- Evitar redisenos completos por rubro en etapas iniciales.
- Implementar un diseno base profesional y escalable.
- Ajustar por cliente solo branding y configuraciones funcionales.

### Personalizacion permitida por negocio
- Logo, paleta de colores, tipografia y textos.
- Portada/hero e imagenes de marca.
- Nombre comercial y mensaje de bienvenida.
- Plantillas de comunicacion (email/WhatsApp).

### Configuracion operativa por rubro (sin cambiar codigo core)
- Catalogo de servicios y categorias.
- Duracion, precio y buffers entre citas.
- Politicas de cancelacion/reprogramacion.
- Campos extra de formulario por negocio (ejemplo: alergias, preferencia de estilo).

### Implementacion tecnica recomendada
- Tabla de configuracion por negocio (theme/settings).
- Variables CSS para tema visual (theming por tenant).
- Presets iniciales por rubro (Barberia, Spa, Cosmetologia) como base rapida.

### Beneficio esperado
Escalar la comercializacion a multiples rubros con minima personalizacion, manteniendo consistencia visual, velocidad de entrega y bajo costo de mantenimiento.

## 24) Fundamentos de escalabilidad y operacion (prioridad alta)
### Objetivo
Definir capacidades operativas y tecnicas criticas desde el inicio para evitar retrabajo y asegurar estabilidad en crecimiento.

### Checklist recomendado
- Multi-tenant desde diseno: aislamiento por tenant_id en modelo de datos, consultas y permisos.
- Ambientes separados: dev, staging y prod con secretos y configuraciones independientes.
- Backups y recuperacion: backups automaticos, pruebas de restauracion y objetivos RPO/RTO definidos.
- Runbooks operativos: procedimientos ante caidas de API, errores OAuth, fallos de webhooks y saturacion de DB.
- Testing de negocio critico: e2e para crear, reprogramar y cancelar reserva; pruebas anti doble booking.
- Politicas legales y privacidad: consentimiento para integraciones, retencion y eliminacion de datos.
- Onboarding de negocio: flujo guiado para configurar servicios, staff, horarios y branding.
- Metricas de producto y operacion: activacion, reservas por tenant, no-show rate, errores, latencia p95.
- Soporte interno y trazabilidad: panel de auditoria y seguimiento de incidencias por tenant.
- Feature flags por tenant: habilitar funciones gradualmente sin afectar a todos los clientes.
- Preparacion mobile-first: endpoints y contratos listos para app movil sin duplicar logica.

### Nota sobre pagos
El modulo de pagos se mantiene para fase final/avanzada por costo e inversion en proveedores. No es bloqueo para construir y validar el sistema en su etapa inicial.

## 25) Plan de ejecucion por sprints (recomendado)
### Formato de trabajo
- Duracion sugerida: 2 semanas por sprint.
- Criterio de cierre: feature funcional + pruebas minimas + documentacion corta + demo interna.
- Regla: no iniciar nueva funcionalidad critica sin cerrar dependencias tecnicas del sprint actual.

### Sprint 0 - Base tecnica del proyecto
Objetivo: dejar el proyecto ejecutable y ordenado.
- Monorepo con /apps/frontend y /apps/backend.
- Frontend base: React + Vite + TypeScript + Tailwind.
- Backend base: Spring Boot + Maven + estructura hexagonal inicial.
- PostgreSQL + Flyway configurado.
- Variables de entorno y plantillas .env.example.
- CI basico: build + test + lint.

Entregable:
- Proyecto corre en local y pipeline basico en verde.

### Sprint 1 - Auth, perfiles y RBAC
Objetivo: acceso seguro y control de roles.
- Registro/login con JWT.
- Endpoint /users/me y perfil basico.
- Roles iniciales: super_admin, admin_negocio, staff, cliente.
- Guards y permisos por endpoint.
- Rutas protegidas frontend.

Entregable:
- Login funcional con redireccion por rol y permisos cerrados en backend.

### Sprint 2 - Dominio base de reservas
Objetivo: base de negocio lista.
- Entidades core: services, staff, availability_rules, breaks, time_off, holidays, bookings.
- CRUD de servicios y staff.
- Configuracion de horarios laborales y bloqueos.
- Estados de cita y historico de estados.

Entregable:
- Negocio puede configurar su operacion real (servicios, staff y disponibilidad).

### Sprint 3 - Motor de disponibilidad y conflictos
Objetivo: asegurar reservas correctas.
- Endpoint de slots disponibles.
- Validacion de conflictos por staff/recurso/horario.
- Concurrencia con transacciones y constraints.
- Idempotency-Key en creacion de reservas.
- Manejo UTC interno y conversion local en frontend.

Entregable:
- Reserva robusta sin doble booking en escenarios concurrentes.

### Sprint 4 - Flujo completo de reservas
Objetivo: ciclo de vida completo de cita.
- Crear, confirmar, cancelar y reprogramar reserva.
- Politicas de cancelacion/reprogramacion por negocio.
- Auditoria de cambios (quien, cuando, que).
- Vistas de agenda diaria/semanal/mensual.

Entregable:
- Sistema usable de punta a punta para operacion diaria.

### Sprint 5 - Comunicaciones transaccionales
Objetivo: reducir no-show y mejorar experiencia.
- Plantillas email: confirmacion, recordatorio, cancelacion.
- Integracion WhatsApp Cloud API basica.
- Jobs de recordatorio y registro de estado de envio.
- Preferencias de canal por cliente.

Entregable:
- Confirmaciones y recordatorios automaticos funcionando.

### Sprint 6 - Integraciones Google y Gmail
Objetivo: sincronizacion y contexto de comunicacion.
- Google Calendar OAuth + crear/actualizar/eliminar eventos.
- Gmail API lectura controlada con consentimiento.
- Webhooks y manejo de errores/reintentos.
- Cifrado y rotacion basica de tokens.

Entregable:
- Agenda sincronizada y base para automatizaciones de mensajes.

### Sprint 7 - Dashboard, observabilidad y soporte
Objetivo: medir y operar con control.
- Dashboard con KPIs principales.
- Logs estructurados y Sentry.
- Auditoria consultable para soporte.
- Runbooks iniciales de incidentes.

Entregable:
- Operacion monitoreada con trazabilidad y metricas clave.

### Sprint 8 - IA inicial (gratis + pragmatica)
Objetivo: habilitar asistente util sin romper el core.
- Endpoint /ai/chat con Groq.
- RAG inicial con pgvector (FAQ/politicas/servicios).
- Clasificacion de intenciones (reserva/cancelacion/reprogramacion).
- Guardrails: limites por rol, logs, filtros y fallback.

Entregable:
- Asistente IA operativo para soporte y productividad.

### Sprint 9 - Hardening y salida a produccion
Objetivo: estabilidad y lanzamiento controlado.
- Pruebas e2e de flujos criticos.
- Ajustes de performance (queries, indices, cache).
- Backups/restauracion validados.
- Deploy final (frontend + backend + DB) y checklist go-live.

Entregable:
- MVP profesional en produccion, estable y escalable.

### Backlog posterior (fase avanzada)
- App movil (React Native).
- Voz (STT + LLM + TTS).
- Pagos y suscripciones.
- Multi-tenant comercial completo.

## 26) Estandar de arquitectura backend enterprise (Spring)
### Decision arquitectonica recomendada
- Arquitectura: Hexagonal (Ports and Adapters) + DDD ligero.
- Estrategia de escalado: Modular Monolith al inicio (sin microservicios prematuros).
- Organizacion de paquetes: package by feature (por dominio de negocio), no solo por capas globales.

### Estructura sugerida para proyectos grandes
```txt
com.tuempresa.reservas
  /shared
  /identity
    /api
    /application
    /domain
    /infrastructure
  /catalog
    /api
    /application
    /domain
    /infrastructure
  /scheduling
    /api
    /application
    /domain
    /infrastructure
  /booking
    /api
    /application
    /domain
    /infrastructure
  /notifications
    /api
    /application
    /domain
    /infrastructure
  /integrations
    /api
    /application
    /domain
    /infrastructure
  /ai
    /api
    /application
    /domain
    /infrastructure
```

### Reglas de implementacion por modulo
- api: controllers, request/response DTOs, validacion de entrada, mapeo a casos de uso.
- application: casos de uso, puertos de entrada/salida, orquestacion transaccional.
- domain: entidades, value objects, reglas de negocio y servicios de dominio.
- infrastructure: persistencia JPA, clientes externos, adapters de email/WhatsApp/Google/IA.

### Principios tecnicos obligatorios
- Logica de negocio en domain/application, nunca en controllers.
- Dependencias siempre hacia adentro (api e infrastructure dependen de application/domain).
- Contratos claros por puerto para integraciones externas.
- Eventos de dominio para desacoplar notificaciones e integraciones.
- Migraciones versionadas con Flyway desde el primer sprint.

### Estandar de calidad por pull request
- Build y tests en verde (unit + integracion requeridos en cambios de negocio).
- Validaciones de seguridad activas (RBAC, control de acceso por tenant, validacion de entrada).
- Manejo de errores consistente (respuesta estandar y trazable).
- Logs estructurados con correlation-id.
- OpenAPI actualizado si cambia algun endpoint.
- Documentacion corta de la decision tecnica cuando aplique (ADR breve).
- Uso obligatorio de plantillas/checklists:
  - docs/PULL_REQUEST_TEMPLATE.md
  - docs/CHECKLIST_PR_BACKEND.md
  - docs/CHECKLIST_PR_FRONTEND.md
  - docs/CHECKLIST_PR_IA.md

### Mapeo de las 12 practicas al proyecto
- 1 Git: ramas por feature + PR + historial limpio.
- 2 Pruebas automatizadas: piramide de testing con foco en reservas.
- 3 Codigo limpio: convenciones, naming consistente y revisiones de pares.
- 4 Seguridad desde diseno: JWT, RBAC, validaciones, rate limit, auditoria.
- 5 CI: pipeline automatizado en cada PR.
- 6 CD: despliegue controlado por ambientes.
- 7 Arquitectura escalable: hexagonal modular + desacoplamiento.
- 8 Revision de codigo: checklist tecnico obligatorio por PR.
- 9 Documentacion clara: OpenAPI + roadmap + ADRs.
- 10 Gestion de errores: estandar de errores y trazabilidad operacional.
- 11 Rendimiento: indices, profiling, cache selectivo y pruebas de carga.
- 12 Enfoque en usuario: metricas de uso y feedback continuo del negocio.
