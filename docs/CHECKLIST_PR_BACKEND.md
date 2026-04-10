# Checklist PR Backend (Spring)

## Arquitectura y diseno
- [ ] El modulo respeta `api/application/domain/infrastructure`.
- [ ] No hay logica de negocio en controllers.
- [ ] Dependencias apuntan hacia adentro (api/infra -> application/domain).
- [ ] Cambios alineados a package-by-feature.

## Seguridad
- [ ] Endpoint protegido con autenticacion/autorizacion segun rol.
- [ ] Validacion de entrada aplicada (DTO + constraints).
- [ ] Datos sensibles no expuestos en respuesta ni logs.
- [ ] Si aplica multi-tenant, filtra por `tenant_id`.

## Integridad de negocio
- [ ] Maneja UTC correctamente en persistencia.
- [ ] Evalua concurrencia (doble reserva) en operaciones criticas.
- [ ] Usa idempotencia en acciones criticas (crear reserva, webhooks, reintentos).
- [ ] Conserva historico/auditoria (sin borrar trazabilidad util).

## Persistencia y rendimiento
- [ ] Migracion Flyway incluida si hay cambios de esquema.
- [ ] Indices revisados en consultas criticas.
- [ ] Evita N+1 y consultas innecesarias.

## Observabilidad y errores
- [ ] Manejo de errores estandarizado.
- [ ] Logs estructurados con contexto (request id/correlation id).
- [ ] Mensajes de error claros y sin filtrar secretos.

## Calidad
- [ ] Pruebas unitarias para reglas de dominio nuevas/cambiadas.
- [ ] Pruebas de integracion para casos de uso criticos.
- [ ] OpenAPI actualizado cuando cambia contrato.
- [ ] Documentacion tecnica breve actualizada (si aplica).
