# Checklist PR IA (LLM/RAG/Automatizaciones)

## Alcance y seguridad
- [ ] Caso de uso IA definido y medible (para que existe y como se evalua).
- [ ] No ejecuta acciones criticas sin validacion de backend.
- [ ] Prompt y contexto no exponen datos sensibles.
- [ ] Limites por rol/usuario aplicados (rate/uso).

## Datos y RAG
- [ ] Fuente de conocimiento definida y autorizada.
- [ ] Pipeline de ingestion/chunking documentado.
- [ ] Embeddings almacenados en pgvector con trazabilidad de origen.
- [ ] Estrategia de actualizacion/invalidacion de conocimiento definida.

## Calidad de respuesta
- [ ] Prompt base incluye guardrails y tono esperado.
- [ ] Se controla alucinacion con respuestas acotadas a contexto.
- [ ] Fallback definido cuando el modelo o proveedor falla.
- [ ] Manejo de latencia y timeouts implementado.

## Observabilidad y costo
- [ ] Logging de interacciones IA (sin datos sensibles).
- [ ] Metricas minimas: latencia, tasa de error, uso por feature.
- [ ] Control de costo/consumo configurado (limites, cache, cuotas).

## Integraciones y cumplimiento
- [ ] Consentimiento de usuario para fuentes externas (Gmail/WhatsApp) cuando aplique.
- [ ] Trazabilidad de decisiones automatizadas (auditoria).
- [ ] Tests de flujo basico IA actualizados.
- [ ] Documentacion de feature IA actualizada.
