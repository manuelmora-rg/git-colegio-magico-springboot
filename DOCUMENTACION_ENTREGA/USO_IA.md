# Documentación del uso de inteligencia artificial

**Borrador para revisión del estudiante.** Se documenta de forma transparente qué partes fueron realizadas con asistencia de IA y cuáles fueron verificadas de manera real.

## Alcance de la asistencia

| Tarea | Asistencia de IA | Verificación humana / real |
|---|---|---|
| Localización del escritorio, del repositorio original y del Fork | Sí (comandos y consultas a la API de GitHub) | Respuesta real de GitHub (`HTTP 200`, `fork=true`, `permissions.push=true`) |
| Lectura del `README.md`, `PLANTILLA_ENTREGA.md`, workflow y tests originales | Sí | Archivos leídos directamente del repositorio clonado |
| Implementación de `HechizoEntity`, `HechizoDaoImpl`, `HechizoManagerImpl` y `HechizoService` | Sí (redacción asistida a partir de las reglas del README y de las pruebas, imitando el estilo de `Mago*`) | Ejecución real de `mvn test` por reto y suite completa; 9/9 en verde |
| Activación de `server.port=8080` | Sí | Arranque real con `mvn spring-boot:run` y peticiones HTTP comprobadas |
| Diagnóstico de fallos y orden de validaciones | Sí | Comparación con los mensajes exactos de `Reto3ManagerTest` |
| Documentación de entrega, borrador de correo y propuesta de PR | Sí (borradores para revisión del estudiante) | Datos tomados únicamente de ejecuciones reales; reflexiones marcadas como borrador |
| Git: commits, push y creación del Pull Request | **No ejecutado** | Requiere autorización explícita del estudiante |

## Principios respetados

- **No se modificaron archivos de `src/test/`** ni se adaptaron evaluaciones para obtener resultados positivos.
- **No se inventaron resultados de pruebas ni estados de GitHub Actions**: GitHub Actions sigue PENDIENTE porque aún no hay push.
- **No se generó código desde cero para simular el repositorio**: se trabajó exclusivamente sobre el Fork real de `Jhonsebastianas/git-colegio-magico-springboot`.
- **No se usaron tiempos artificiales** para aparentar trabajo manual; cada `mvn test` se ejecutó y se esperó a su finalización real.
- **No se hicieron push, push forzado ni Pull Request** sin autorización.
- Las respuestas de reflexión y la plantilla `PLANTILLA_ENTREGA.md` quedan como **borrador** para que el estudiante las revise y escriba con su propia voz.

## Pendiente de completar por el estudiante

- Revisar y personalizar `PLANTILLA_ENTREGA.md` y la sección 13/14 de `DOCUMENTO_ENTREGA.md` con sus propias respuestas (por ejemplo, para qué usó IA en clase, qué le resultó más difícil y qué aprendió).
- Autorizar commits/push y la creación del Pull Request cuando lo considere oportuno.
