# Resumen de los cuatro retos — Colegio Mágico

| Reto | Capa | Archivo | Trabajo realizado | Prueba verificadora | Resultado real |
|---|---|---|---|---|---|
| Reto 1 | `models` | `HechizoEntity.java` | `@Entity`, `@Table(name = "hechizos")`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column(name = "nombre", nullable = false)` | `Reto1EntityTest` | 1/1 OK |
| Reto 2 | `dao` | `HechizoDaoImpl.java` | `@Repository`, `entityManager.persist(hechizo)`, consultas JPQL parametrizadas con `:tipo` / `:nombre` y `setParameter()` | `Reto2DaoTest` | 2/2 OK |
| Reto 3 | `manager` | `HechizoManagerImpl.java` | `@Service`, `@Transactional`, validación de `"Oscura"` y de nombre nulo/vacío con los mensajes exactos | `Reto3ManagerTest` | 3/3 OK |
| Reto 4 | `services` | `HechizoService.java` | `@Path("/hechizos")`, `@POST` con try/catch (201 / 400), `@GET` con `@QueryParam("tipo")`, `@Component` y `@Tag` de Swagger | `Reto4ServiceIntegrationTest` | 3/3 OK |

**Reto 0 (clase con el profesor):** se tomó `MagoEntity`, `MagoDaoImpl`, `MagoManagerImpl` y `MagoService` como referencia didáctica; no se modificaron.

**Configuración auxiliar:** `src/main/resources/application.properties` → `server.port=8080` descomentado para arrancar la API y Swagger UI.

**Regla cumplida:** ningún archivo de `src/test/` fue modificado; no se usaron tiempos artificiales ni se eludieron validaciones.
