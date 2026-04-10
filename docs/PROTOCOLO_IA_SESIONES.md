# Protocolo IA de Sesiones (persistente)

Objetivo: mantener continuidad real del proyecto entre sesiones, respetar roadmap, y dejar trazabilidad tecnica/documental en cada fase.

## 1) Contexto obligatorio al iniciar cada sesion
Antes de proponer cambios o escribir codigo, la IA debe leer en este orden:
1. `docs/PROTOCOLO_IA_SESIONES.md`
2. `docs/ESTADO_ACTUAL_PROYECTO.md`
3. `docs/API_BACKEND_ACTUAL.md`
4. `docs/FRONTEND_ACTUAL.md` (si la sesion toca frontend)
5. `docs/DOCUMENTACION_GENERAL_MAESTRA.md`
6. `docs/SETUP_INICIAL.md`
7. Checklists en `docs/` (backend/frontend/ia) si aplican.

## 2) Reglas de trabajo
- Respetar arquitectura acordada: Hexagonal + DDD ligero.
- Respetar roadmap por fases: no saltar fase sin acuerdo explicito.
- Priorizar backend primero cuando la fase lo indique.
- No modificar funcionalidad fuera de alcance de la fase activa.
- Mantener consistencia de nombres, DTOs, endpoints, y RBAC.

## 3) Regla de cierre por fase (obligatorio)
Cuando una fase o subfase termina, la IA debe actualizar SIEMPRE:
1. `docs/ESTADO_ACTUAL_PROYECTO.md` (avance, estado y siguiente paso)
2. `docs/API_BACKEND_ACTUAL.md` (endpoints, contratos, roles, ejemplos)
3. `docs/DOCUMENTACION_GENERAL_MAESTRA.md` solo si cambia roadmap, arquitectura o alcance.

## 4) Definicion de Done minima por fase
- Codigo implementado y compilando.
- Pruebas minimas ejecutadas (build/test o pruebas HTTP documentadas).
- RBAC validado para endpoints nuevos.
- Documentacion actualizada (estado + API).
- Siguiente paso propuesto y justificado.

## 5) Plantilla de inicio de sesion (copiar/pegar)
"Lee `docs/PROTOCOLO_IA_SESIONES.md`, `docs/ESTADO_ACTUAL_PROYECTO.md`, `docs/API_BACKEND_ACTUAL.md`, `docs/DOCUMENTACION_GENERAL_MAESTRA.md` y `docs/SETUP_INICIAL.md`. Resume donde estamos, que esta completado, cual es la fase activa, y ejecuta solo el siguiente paso del roadmap con arquitectura hexagonal. Al terminar, actualiza documentacion obligatoria de estado y API."

Plantilla para sesiones de frontend:
"Lee `docs/PROTOCOLO_IA_FRONTEND_SESIONES.md`, `docs/PROTOCOLO_IA_SESIONES.md`, `docs/ESTADO_ACTUAL_PROYECTO.md`, `docs/FRONTEND_ACTUAL.md` y `docs/API_BACKEND_ACTUAL.md`. Continua solo con el siguiente paso de frontend alineado al backend, y al cerrar actualiza documentacion de frontend + estado."

## 6) Fase actual definida
- Fase activa: Sprint 3 (motor de slots + concurrencia).
- Objetivo inmediato: disponibilidades calculadas y reglas anti-colision reforzadas.
- Siguiente despues de Sprint 3: integraciones/calendario y avance frontend de agenda.
