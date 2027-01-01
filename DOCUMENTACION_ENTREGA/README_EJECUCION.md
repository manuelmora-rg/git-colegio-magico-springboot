# Instrucciones de ejecución — Colegio Mágico (Backend)

## Requisitos

- Java 17 o superior (verificado con JDK 21 Temurin 21.0.13 LTS).
- Maven 3.9+ (si `mvn` no está en el PATH, se puede usar la distribución de Maven 3.10.0 ya presente en la caché local de Maven Wrapper: `~/.m2/wrapper/dists/apache-maven-3.10.0/.../bin/mvn.cmd`).
- No se requiere base de datos externa: el proyecto usa **H2 en memoria** (`jdbc:h2:mem:magiadata`).

## Desde la carpeta raíz del proyecto

Si `mvn` está en el PATH:

```powershell
mvn test
mvn spring-boot:run
```

Si `mvn` no está en el PATH, sustituir `mvn` por la ruta de Maven en la caché local:

```powershell
$mvn = "$HOME\.m2\wrapper\dists\apache-maven-3.10.0\<hash>\bin\mvn.cmd"
& $mvn test
& $mvn spring-boot:run
```

## Comprobar la API

Servidor: `http://localhost:8080` (puerto configurado en `src/main/resources/application.properties`).
Documentación Swagger: `http://localhost:8080/swagger-ui.html`

```powershell
# Crear un hechizo (espera HTTP 201)
Invoke-RestMethod -Uri 'http://localhost:8080/api/hechizos' -Method Post `
  -ContentType 'application/json' `
  -Body '{"nombre":"Lumos Maxima","tipoMagia":"Fuego","nivelPoder":7}'

# Buscar por tipo (espera HTTP 200 con la lista)
Invoke-RestMethod -Uri 'http://localhost:8080/api/hechizos?tipo=Fuego'

# Validación: magia oscura (espera HTTP 400)
Invoke-RestMethod -Uri 'http://localhost:8080/api/hechizos' -Method Post `
  -ContentType 'application/json' `
  -Body '{"nombre":"Hechizo Prohibido","tipoMagia":"Oscura","nivelPoder":99}'
```

## Resultado esperado de las pruebas

```text
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

No modificar los archivos de `src/test/`: forman parte de la evaluación del profesor.
