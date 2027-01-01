# Documento de entrega y reflexiones — Colegio Mágico (Programación 2)

> **Estado:** implementación y pruebas completadas y verificadas; cambios publicados en `origin/main` (Fork); **Pull Request y correo pendientes de autorización explícita**.
> Fecha: 2027-01-01. Repositorio original: `https://github.com/Jhonsebastianas/git-colegio-magico-springboot`
> Fork: `https://github.com/manuelmora-rg/git-colegio-magico-springboot`

---

## 1. Descripción del proyecto

«Colegio Mágico — Magia Avanzada (Backend)» es una API REST de ejemplo para el registro de magos y hechizos de un colegio mágico. El profesor entrega una plantilla con la clase `MagoEntity` ya resuelta como ejemplo en clase (Reto 0) y cuatro clases de `Hechizo` incompletas. El objetivo es completar la gestión de hechizos respetando la **Arquitectura por Capas** y sin modificar las pruebas originales (`src/test/`).

El proyecto usa una base de datos en memoria **H2**, por lo que no requiere instalar un servidor de base de datos externo para ejecutarse o probarse.

## 2. Tecnologías utilizadas

| Tecnología | Uso en el proyecto |
|---|---|
| Java 17 (compilado con JDK 21 Temurin 21.0.13) | Lenguaje de programación |
| Spring Boot 3.2.4 | Inyección de dependencias, JPA, Jersey, arranque de la aplicación |
| Spring Data JPA / Hibernate | Mapeo objeto-relacional y `EntityManager` |
| Jersey (`spring-boot-starter-jersey`) | Exposición de servicios REST con anotaciones Jakarta (`@Path`, `@GET`, `@POST`, `@QueryParam`) |
| Jakarta Persistence (`jakarta.persistence.*`) | Anotaciones `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column` |
| H2 | Base de datos relacional en memoria |
| Swagger / OpenAPI | Documentación interactiva en `/swagger-ui.html` |
| Maven 3.10.0 (desde la caché local de wrapper) | Compilación y ejecución de pruebas (`mvn test`) |
| JUnit 5 / Surefire | Las 9 pruebas originales de los cuatro retos |
| Git y GitHub Actions | Control de versiones y «El Tribunal Mágico» (workflow `.github/workflows/maven.yml`) |

## 3. Arquitectura por capas

Imagina un restaurante: el cliente no habla directamente con la cocina; pide al mesero, el mesero lleva el pedido al chef y el chef lo registra en el inventario. Así funciona el proyecto:

```text
Cliente HTTP / Swagger
        │
        ▼
services (HechizoService)     ← "Mesero": recibe peticiones HTTP y devuelve respuestas JSON
        │
        ▼
manager (HechizoManagerImpl)  ← "Chef": aplica reglas de negocio y validaciones
        │
        ▼
dao (HechizoDaoImpl)          ← "Encargado del inventario": habla con la BD mediante EntityManager
        │
        ▼
models (HechizoEntity)        ← "Ficha del producto": representa la tabla "hechizos"
        │
        ▼
Base de datos H2 (tabla hechizos)
```

Cada capa tiene una interfaz (`HechizoDao`, `HechizoManager`) y una implementación (`HechizoDaoImpl`, `HechizoManagerImpl`). Esto permite cambiar una capa sin romper las demás. Springfield conecta las piezas automáticamente con `@Repository`, `@Service` y `@Autowired` (inyección de dependencias).

## 4. Explicación de `HechizoEntity` (Reto 1)

Ruta: `src/main/java/com/quipux/colegio/models/HechizoEntity.java`

Es una clase POJO con cuatro atributos (`id`, `nombre`, `tipoMagia`, `nivelPoder`) y sus getters/setters. Para que JPA la convierta en una tabla se añadieron:

- `@Entity` sobre la clase: le dice a Hibernate que este objeto se persiste en la base de datos.
- `@Table(name = "hechizos")`: fija el nombre de la tabla (si no, usaría `hechizo_entity`).
- `@Id` sobre `id`: declara la llave primaria (identificador único de cada fila).
- `@GeneratedValue(strategy = GenerationType.IDENTITY)`: la base de datos asigna el `id` automáticamente (1, 2, 3...).
- `@Column(name = "nombre", nullable = false)`: el campo `nombre` se guarda en la columna `nombre` y no puede ser nulo.

Se imitó el estilo didáctico de `MagoEntity.java`, entregado por el profesor.

## 5. Explicación de `HechizoDaoImpl` (Reto 2)

Ruta: `src/main/java/com/quipux/colegio/dao/HechizoDaoImpl.java`

Es la única capa que toca la base de datos. Cambios realizados:

- `@Repository` sobre la clase: Spring la detecta como bean de acceso a datos y la inyecta en el Manager.
- `guardarHechizo(hechizo)`: usa `entityManager.persist(hechizo)` para insertar el registro y devuelve el objeto.
- `buscarPorTipo(tipoMagia)`: crea la consulta JPQL `SELECT h FROM HechizoEntity h WHERE h.tipoMagia = :tipo`, asigna el valor con `query.setParameter("tipo", tipoMagia)` y devuelve `query.getResultList()`.
- `buscarPorNombre(nombre)`: completó la consulta existente añadiendo `query.setParameter("nombre", nombre)` antes de `getResultList()`; si no hay resultados devuelve `null`.

**¿Por qué `:tipo` y `setParameter()`?** Si se concatenara el texto del usuario directamente (`"... = '" + tipoMagia + "'"`), un dato malicioso podría alterar la consulta: eso es **inyección SQL**. Los parámetros nombrados separan el código del dato y mantienen la consulta segura.

## 6. Explicación de `HechizoManagerImpl` (Reto 3)

Ruta: `src/main/java/com/quipux/colegio/manager/HechizoManagerImpl.java`

Es el «guardia de seguridad» de las reglas del colegio. Cambios realizados:

- `@Service`: Spring la registra como servicio de lógica de negocio.
- `@Transactional`: si algo falla en medio de una operación, se deshacen los cambios en la base de datos (*rollback*).
- En `registrarHechizo(hechizo)`:
  1. Si `tipoMagia` es `"Oscura"`, lanza `new Exception("Magia prohibida en el colegio")`.
  2. Si `nombre` es `null`, vacío o solo espacios (`trim().isEmpty()`), lanza `new Exception("Nombre invalido")`.
  3. Si pasa ambas validaciones, delega el guardado a `hechizoDao.guardarHechizo(hechizo)`.
- `buscarMagia(tipoMagia)` delega directamente al DAO, porque consultar no requiere reglas especiales (igual que en `MagoManagerImpl`).

**Detalle importante:** la validación de `"Oscura"` va **antes** que la del nombre. La prueba `prohibidoGuardarMagiaOscura` crea un hechizo con `tipoMagia = "Oscura"` y `nombre = null` y exige el mensaje exacto `"Magia prohibida en el colegio"`; si se validara primero el nombre, esa prueba fallaría.

## 7. Explicación de `HechizoService` (Reto 4)

Ruta: `src/main/java/com/quipux/colegio/services/HechizoService.java`

Es la «puerta» HTTP del recurso, registrada en `JerseyConfig.java`. Cambios realizados:

- `@Path("/hechizos")`: ruta base. Como Jersey tiene el prefijo `/api` en `application.properties`, la URL completa es `/api/hechizos`.
- `@Component` y `@Tag(name = "Hechizos", ...)`: permite que Spring gestione el bean (para `@Autowired`) y agrupa los endpoints en Swagger UI, igual que `MagoService`.
- `@POST crearHechizo(HechizoEntity)`: llama al Manager dentro de `try/catch`. Si el Manager lanza una excepción de validación, devuelve `Response.Status.BAD_REQUEST` (HTTP 400) con el mensaje de error; si todo sale bien devuelve `Response.Status.CREATED` (HTTP 201) con la entidad creada (incluido su `id` generado).
- `@GET buscarPorTipo(@QueryParam("tipo") String tipo)`: lee el parámetro `?tipo=Fuego` de la URL, consulta al Manager y responde `Response.ok(lista)` (HTTP 200) con la lista en JSON.

También se activó `server.port=8080` en `src/main/resources/application.properties` (estaba comentado) para poder arrancar el servidor y abrir `http://localhost:8080/swagger-ui.html`, tal como pide el `README.md` del profesor.

## 8. Validaciones implementadas

| Validación | Dónde | Mensaje / resultado |
|---|---|---|
| `tipoMagia` igual a `"Oscura"` | `HechizoManagerImpl.registrarHechizo` | `Exception("Magia prohibida en el colegio")` → HTTP 400 |
| `nombre` nulo, vacío o solo espacios | `HechizoManagerImpl.registrarHechizo` | `Exception("Nombre invalido")` → HTTP 400 |
| `nombre` obligatorio a nivel de base de datos | `HechizoEntity` (`nullable = false`) | Restricción `NOT NULL` en la columna `nombre` |
| Consultas parametrizadas | `HechizoDaoImpl` (`:tipo`, `:nombre`, `setParameter`) | Prevención de inyección SQL |
| Transaccionalidad | `@Transactional` en `HechizoManagerImpl` | Rollback automático ante errores |

## 9. Endpoints disponibles

Base URL local: `http://localhost:8080` (prefijo Jersey `/api`).

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| `POST` | `/api/hechizos` | Crear un hechizo (JSON con `nombre`, `tipoMagia`, `nivelPoder`) | `201 Created` con el objeto y su `id`, o `400 Bad Request` si falla una validación |
| `GET` | `/api/hechizos?tipo=Fuego` | Listar hechizos filtrados por `tipoMagia` | `200 OK` con arreglo JSON |
| `GET` | `/api/magos` | (Ejemplo del profesor, Reto 0) Listar magos | `200 OK` |
| `GET` | `/api/magos/{id}` | (Ejemplo del profesor) Buscar mago por ID | `200 OK` o `404` |
| `POST` | `/api/magos` | (Ejemplo del profesor) Crear mago | `201` o `400` |
| `PUT` | `/api/magos/{id}` | (Ejemplo del profesor) Actualizar mago | `200` o `400` |
| `DELETE` | `/api/magos/{id}` | (Ejemplo del profesor) Eliminar mago | `204` o `404` |
| `GET` | `/swagger-ui.html` | Documentación interactiva de la API | `200 OK` |

## 10. Pruebas realizadas

1. **Línea base antes de programar:** `mvn test` → `Tests run: 9, Failures: 8, Errors: 0` (BUILD FAILURE). Faltaban las anotaciones y validaciones de los cuatro retos.
2. **Verificación por reto** (comando real `mvn test -Dtest=<Clase>`):
   - `Reto1EntityTest`: `Tests run: 1, Failures: 0` → BUILD SUCCESS
   - `Reto2DaoTest`: `Tests run: 2, Failures: 0` → BUILD SUCCESS
   - `Reto3ManagerTest`: `Tests run: 3, Failures: 0` → BUILD SUCCESS
3. **Suite completa final:** `mvn test` → `Tests run: 9, Failures: 0, Errors: 0, Skipped: 0` → **BUILD SUCCESS** (tiempo total 9,988 s).
4. **Prueba funcional HTTP real** (arrancando `mvn spring-boot:run` en `localhost:8080`):
   - `GET /swagger-ui.html` → HTTP 200
   - `POST /api/hechizos` con `{"nombre":"Lumos Maxima","tipoMagia":"Fuego","nivelPoder":7}` → HTTP 201, `{"id":1,"nombre":"Lumos Maxima","tipoMagia":"Fuego","nivelPoder":7}`
   - `GET /api/hechizos?tipo=Fuego` → HTTP 200, lista con el hechizo creado
   - `POST /api/hechizos` con `tipoMagia: "Oscura"` → HTTP 400
   - `POST /api/hechizos` con `nombre: ""` → HTTP 400

Los archivos `.txt` originales de Surefire de la ejecución final se conservan en `DOCUMENTACION_ENTREGA/surefire-reports/`.

## 11. Resultados obtenidos

- **9/9 pruebas JUnit originales en verde**, sin modificar ningún archivo de `src/test/`.
- Aplicación arrancada correctamente; endpoints `POST` y `GET` de `/api/hechizos` y validaciones 400 comprobados con peticiones HTTP reales.
- Diff limitado a 5 archivos de `src/main/` (4 clases de los retos + `application.properties`). Artefactos generados en `target/` restaurados para no incluirlos en el commit.
- **GitHub Actions: SIN EJECUCIÓN REGISTRADA / PENDIENTE** — el push a `origin/main` terminó correctamente (`f651ea3` confirmado en GitHub), pero a la fecha de comprobación `/actions/runs` devuelve `total_count: 0`: el workflow «El Tribunal Mágico» todavía no ha generado ejecuciones. No se afirma que haya pasado.

## 12. Problemas encontrados y soluciones

| Problema real | Solución |
|---|---|
| `mvn` no está instalado globalmente en Windows 11 | Se localizó Maven 3.10.0 en la caché local de Maven Wrapper (`~/.m2/wrapper/dists/apache-maven-3.10.0/.../bin/mvn.cmd`), sin instalar nada nuevo ni modificar el PATH. |
| Línea base: 8 de 9 pruebas fallaban | Se completaron los cuatro retos capa por capa, verificando cada reto con su prueba específica antes de continuar. |
| Orden de validaciones en `HechizoManagerImpl` | La prueba de magia oscura deja `nombre = null`; validar primero `"Oscura"` garantiza el mensaje exacto `"Magia prohibida en el colegio"`. |
| `target/` está versionado en el repositorio del profesor y `mvn test` modificaba 31 archivos generados (incluyendo rutas locales en XML de Surefire) | Se restauró `target/` con `git restore -- target` y se limpiaron `.class` no rastreados con `git clean -fd -- target`; los reportes reales se guardaron como documentación de entrega. |
| Consola de PowerShell muestra acentos como caracteres extraños | El código fuente está guardado en UTF-8 correcto; es solo la codificación de salida de la consola (`Cp1252`). |

## 13. Uso de inteligencia artificial

**Borrador para revisión del estudiante (no inventar experiencias personales):**

La asistencia de IA se utilizó para:
- Localizar y verificar el repositorio original y el Fork, y comprobar que existían las clases y pruebas de los cuatro retos.
- Leer e interpretar el `README.md`, los tests originales y el código de ejemplo `Mago` para deducir las anotaciones y mensajes de error exactos esperados.
- Redactar las implementaciones de `HechizoEntity`, `HechizoDaoImpl`, `HechizoManagerImpl` y `HechizoService` siguiendo el estilo y los comentarios didácticos del profesor.
- Ejecutar `mvn test` por reto y la suite completa, interpretar los fallos de la línea base y documentar los resultados y el estado real de cada operación.

**No se modificó ningún archivo de `src/test/`, no se hicieron push ni Pull Request sin autorización y no se inventaron resultados de pruebas ni estados de GitHub Actions.** Consulte `USO_IA.md` para el detalle por tarea.

## 14. Reflexión de aprendizaje

> **BORRADOR PARA REVISIÓN DEL ESTUDIANTE** — las siguientes líneas son puntos de reflexión
> planteados como borrador; el estudiante debe contrastarlos con su propia experiencia y
> completar `PLANTILLA_ENTREGA.md` con sus respuestas personales antes de entregar.

- **Sobre la arquitectura por capas:** separar `models`, `dao`, `manager` y `services` obliga a que cada clase tenga una sola responsabilidad. Al principio puede parecer mucho código para un simple «guardar», pero hace que las reglas de negocio sean visibles y que los cambios en la base de datos no afecten a la API.
- **Sobre las anotaciones de Spring y JPA:** `@Entity`, `@Repository`, `@Service`, `@Transactional` y `@Autowired` son la forma en que Spring «conecta» las piezas sin instanciar objetos a mano. Entender la diferencia entre JPA (persistencia) y Jakarta RS (HTTP) fue clave para ubicar cada anotación en su capa.
- **Sobre seguridad:** usar `:tipo` con `setParameter()` en lugar de concatenar cadenas es un hábito importante desde los primeros ejercicios; evita inyección SQL sin complicar el código.
- **Sobre pruebas y verificación:** ejecutar primero la línea base y después cada prueba por reto permite localizar el fallo exacto sin «arreglar a ciegas». También es relevante comprobar que las pruebas originales permanezcan intactas: modificarlas para forzar un resultado positivo rompería la evaluación y la integridad del trabajo.
- **Sobre Git y GitHub:** el Fork permite trabajar en una copia propia y proponer cambios al repositorio del profesor mediante un Pull Request; verificar `origin`, `upstream` y el resultado real de GitHub Actions evita dar por terminada una entrega que aún no ha sido validada.
