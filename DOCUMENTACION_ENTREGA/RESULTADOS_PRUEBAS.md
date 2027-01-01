# Resultados reales de las pruebas

Fecha: 2027-01-01 · Equipo: Windows 11 · JDK: Temurin 21.0.13+9 LTS · Maven: 3.10.0 (caché local `.m2/wrapper`) · Proyecto: Java 17 / Spring Boot 3.2.4

## 1. Línea base (antes de cualquier modificación)

Comando: `mvn test` en la carpeta raíz del proyecto

```text
Tests run: 9, Failures: 8, Errors: 0, Skipped: 0
BUILD FAILURE
```

Fallos reales registrados:
- `Reto1EntityTest.hechizoDebeSerUnaEntidadCompleta`: falta `@Entity`.
- `Reto2DaoTest.daoDebeSerRepository`: falta `@Repository`.
- `Reto2DaoTest.daoDebeUsarSetParameterYPersist`: falta `entityManager.persist(`.
- `Reto3ManagerTest.managerDebeSerUnServicio`: faltan `@Service` y `@Transactional`.
- `Reto3ManagerTest.prohibidoGuardarNombreVacio`: `NullPointerException` porque `hechizoDao` es `null` al no haber validación previa.
- `Reto3ManagerTest.prohibidoGuardarMagiaOscura`: mismo problema; mensaje esperado `"Magia prohibida en el colegio"`.
- `Reto4ServiceIntegrationTest.controllerDebeTenerPathPrincipal`: falta `@Path`.
- `Reto4ServiceIntegrationTest.metodosDebenTenerVerbosHTTP`: falta `@POST` en `crearHechizo`.

## 2. Verificación individual por reto (sin tiempos artificiales)

| Comando | Salida real |
|---|---|
| `mvn test -Dtest=Reto1EntityTest` | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS (9,463 s) |
| `mvn test -Dtest=Reto2DaoTest` | `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS (9,213 s) |
| `mvn test -Dtest=Reto3ManagerTest` | `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS (11,623 s) |

## 3. Suite completa final

Comando: `mvn test`

```text
Running com.quipux.colegio.dao.Reto2DaoTest
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
Running com.quipux.colegio.manager.Reto3ManagerTest
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
Running com.quipux.colegio.models.Reto1EntityTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
Running com.quipux.colegio.services.Reto4ServiceIntegrationTest
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0

Results:
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 9.988 s
Finished at: 2027-01-01T14:29:36-05:00
```

Copias de los cuatro informes `.txt` de Surefire de esta ejecución: `surefire-reports/` en esta misma carpeta.

## 4. Prueba funcional HTTP (servidor real)

Arranque: `mvn spring-boot:run`, espera real hasta que `http://localhost:8080/api/magos` respondió 200.

| Petición | Resultado real |
|---|---|
| `GET /swagger-ui.html` | `HTTP 200` (HTML de Swagger UI) |
| `POST /api/hechizos` `{"nombre":"Lumos Maxima","tipoMagia":"Fuego","nivelPoder":7}` | `HTTP 201` → `{"id":1,"nombre":"Lumos Maxima","tipoMagia":"Fuego","nivelPoder":7}` |
| `GET /api/hechizos?tipo=Fuego` | `HTTP 200` → `[{"id":1,"nombre":"Lumos Maxima","tipoMagia":"Fuego","nivelPoder":7}]` |
| `POST /api/hechizos` `{"nombre":"Hechizo Prohibido","tipoMagia":"Oscura","nivelPoder":99}` | `HTTP 400` (Magia prohibida en el colegio) |
| `POST /api/hechizos` `{"nombre":"","tipoMagia":"Agua","nivelPoder":1}` | `HTTP 400` (Nombre invalido) |

Servidor detenido al finalizar la prueba (`SERVER_STOPPED: OK`).

## 5. Estado de GitHub Actions

Push realizado a `origin/main` (Fork `manuelmora-rg/git-colegio-magico-springboot`), commit publicado `f651ea3` verificado en GitHub API.

A la fecha de la comprobación, el workflow «El Tribunal Mágico (Validación de Hechizos Backend)» (`.github/workflows/maven.yml`) está `active`, los permisos de Actions están `enabled: true` (`allowed_actions: all`), pero `GET /repos/manuelmora-rg/git-colegio-magico-springboot/actions/runs` devuelve `total_count: 0` y la pestaña Actions muestra «There are no workflow runs yet.»

**Estado real: SIN EJECUCIÓN REGISTRADA / PENDIENTE.** No se afirma que el workflow haya pasado ni que haya fallado: simplemente GitHub no ha generado ninguna ejecución hasta el momento de esta comprobación.
