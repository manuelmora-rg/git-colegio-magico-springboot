# Plantilla de Entrega: El Pensadero — Manuel Mora

Responde a las siguientes preguntas como parte de tu evaluación final.

1. **¿Usaste Inteligencia Artificial para resolver los retos (del 1 al 4)?**
   *Respuesta:* Sí. La asistencia de IA se utilizó para:
   - Localizar y verificar el repositorio original y el Fork, y comprobar que existían las clases y pruebas de los cuatro retos.
   - Leer e interpretar el `README.md`, los tests originales y el código de ejemplo `Mago` para deducir las anotaciones y mensajes de error exactos esperados.
   - Redactar las implementaciones de `HechizoEntity`, `HechizoDaoImpl`, `HechizoManagerImpl` y `HechizoService` siguiendo el estilo y los comentarios didácticos del profesor.
   - Ejecutar `mvn test` por reto y la suite completa, interpretar los fallos de la línea base y documentar los resultados y el estado real de cada operación.
   
   No se modificó ningún archivo de `src/test/`, no se hicieron push ni Pull Request sin autorización y no se inventaron resultados de pruebas ni estados de GitHub Actions.

2. **¿Para qué específicamente te fue útil la IA? (Ej. para entender la lógica de las anotaciones, para explicar los errores de Java, para que hiciera el código desde cero)**
   *Respuesta:* La IA resultó especialmente útil para:
   - Interpretar los tests originales (`Reto1EntityTest`, `Reto2DaoTest`, `Reto3ManagerTest`, `Reto4ServiceIntegrationTest`) y deducir las anotaciones `@Entity`, `@Repository`, `@Service`, `@Transactional`, `@Path`, `@POST`, `@GET`, `@QueryParam` y `@Tag` esperadas.
   - Comprender el orden de validaciones en `HechizoManagerImpl`: la validación de `tipoMagia` igual a `"Oscura"` debe ir antes que la del nombre, porque la prueba `prohibidoGuardarMagiaOscura` deja `nombre = null` y exige el mensaje exacto `"Magia prohibida en el colegio"`.
   - Ejecutar `mvn test` por reto y la suite completa, interpretar los 8 fallos de la línea base y documentar los 9/9 en verde tras la implementación.
   - Redactar la documentación de entrega (`DOCUMENTO_ENTREGA.md`, `RESULTADOS_PRUEBAS.md`, `REGISTRO_MODIFICACIONES.md`, `USO_IA.md`) y el README de ejecución, marcando las reflexiones como borrador para revisión del estudiante.

3. **¿Qué fue lo que más te dificultó al trabajar con la Arquitectura por Capas en Spring Boot?**
   *Respuesta:* Los aspectos más difíciles fueron:
   - Separar correctamente las responsabilidades entre las cuatro capas (`models`, `dao`, `manager`, `services`) y sus respectivas interfaces (`HechizoDao`, `HechizoManager`), asegurando que cada clase tuviera una sola responsabilidad.
   - Entender la diferencia entre anotaciones de persistencia JPA (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`) y anotaciones REST de Jakarta (`@Path`, `@POST`, `@GET`, `@QueryParam`, `@Produces`, `@Consumes`, `@Component`, `@Tag`).
   - Recordar usar parámetros nombrados (`:tipo`, `:nombre`) con `setParameter()` en lugar de concatenar cadenas en las consultas JPQL, para evitar concatenar directamente valores en las consultas y mantener consultas parametrizadas.
   - Verificar el orden de validaciones en `HechizoManagerImpl`: la regla `"Oscura"` debe comprobarse antes que el nombre nulo/vacío, porque una prueba entrega solo `tipoMagia` con `nombre = null` y exige el mensaje exacto `"Magia prohibida en el colegio"`.

4. **¿Qué aprendiste sobre la creación de APIs REST y el uso de Jakarta en esta academia?**
   *Respuesta:* Sobre la creación de APIs REST y Jakarta:
   - `@Path("/hechizos")` define la ruta base; como Jersey tiene el prefijo `/api` en `application.properties`, la URL completa es `/api/hechizos`.
   - `@POST` crea un nuevo hechizo; si el Manager lanza una excepción de validación, se captura y se responde con HTTP 400; si todo va bien, se responde con HTTP 201 y la entidad creada (incluido su `id` generado).
   - `@GET` con `@QueryParam("tipo")` lee el parámetro `?tipo=Fuego` de la URL, consulta al Manager y responde `Response.ok(lista)` (HTTP 200) con la lista en JSON.
   - `@Component` y `@Tag(name = "Hechizos", ...)` permiten que Spring gestione el bean (para `@Autowired`) y agrupen los endpoints en Swagger UI, igual que `MagoService`.
   - Se configuró `server.port=8080` en `application.properties` para acceder a la aplicación mediante `http://localhost:8080/swagger-ui.html`.
   - La arquitectura por capas obliga a que cada capa tenga una sola responsabilidad y comunica las piezas mediante interfaces (`HechizoDao`, `HechizoManager`) y `@Autowired`; los cambios en la base de datos no afectan a la API.
   - No se deben modificar los archivos de `src/test/` paraforzar un resultado positivo; las pruebas originales forman parte de la evaluación y deben permanecer intactas.