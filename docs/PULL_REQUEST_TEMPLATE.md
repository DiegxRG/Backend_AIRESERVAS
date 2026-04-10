# Pull Request Template

## Objetivo
- Describe en 2-4 lineas el problema y el resultado esperado.

## Tipo de cambio
- [ ] Feature
- [ ] Bugfix
- [ ] Refactor
- [ ] Docs
- [ ] Seguridad
- [ ] Performance

## Modulos impactados
- [ ] Backend
- [ ] Frontend
- [ ] IA
- [ ] Integraciones
- [ ] Infra/CI

## Checklist general obligatorio
- [ ] Cumple arquitectura definida (Hexagonal + DDD ligero; sin logica en controllers).
- [ ] No rompe contratos API existentes o incluye versionado/documentacion del cambio.
- [ ] Incluye validaciones de seguridad (auth, autorizacion, validacion de entrada).
- [ ] Incluye manejo de errores consistente y trazable.
- [ ] Incluye o actualiza pruebas segun impacto.
- [ ] No incluye secretos ni credenciales.
- [ ] Actualiza documentacion relevante.

## Checklist por area
- [ ] Revisado `docs/CHECKLIST_PR_BACKEND.md` (si aplica).
- [ ] Revisado `docs/CHECKLIST_PR_FRONTEND.md` (si aplica).
- [ ] Revisado `docs/CHECKLIST_PR_IA.md` (si aplica).

## Pruebas ejecutadas
- Comandos ejecutados:
  - `...`
- Resultado:
  - [ ] Exitoso
  - [ ] Con observaciones (detallar)

## Riesgos y rollback
- Riesgo principal:
- Plan de rollback:

## Evidencia
- Capturas/logs/enlaces de entorno de prueba:
