## Laboratorio #4 – REST API Blueprints (Java 21 / Spring Boot 3.3.x)
# Escuela Colombiana de Ingeniería – Arquitecturas de Software  

**Autor:** Cristian Adrian Ducuara Quiñonez

---

## 📋 Requisitos
- Java 21
- Maven 3.9+

## ▶️ Ejecución del proyecto
```bash
mvn clean install
mvn spring-boot:run
```
Probar con `curl`:
```bash
curl -s http://localhost:8080/blueprints | jq
curl -s http://localhost:8080/blueprints/john | jq
curl -s http://localhost:8080/blueprints/john/house | jq
curl -i -X POST http://localhost:8080/blueprints -H 'Content-Type: application/json' -d '{ "author":"john","name":"kitchen","points":[{"x":1,"y":1},{"x":2,"y":2}] }'
curl -i -X PUT  http://localhost:8080/blueprints/john/kitchen/points -H 'Content-Type: application/json' -d '{ "x":3,"y":3 }'
```

> Si deseas activar filtros de puntos (reducción de redundancia, *undersampling*, etc.), implementa nuevas clases que implementen `BlueprintsFilter` y cámbialas por `IdentityFilter` con `@Primary` o usando configuración de Spring.
---

Abrir en navegador:  
- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)  
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)  

---

## 🗂️ Estructura de carpetas (arquitectura)

```
src/main/java/edu/eci/arsw/blueprints
  ├── model/         # Entidades de dominio: Blueprint, Point
  ├── persistence/   # Interfaz + repositorios (InMemory, Postgres)
  │    └── impl/     # Implementaciones concretas
  ├── services/      # Lógica de negocio y orquestación
  ├── filters/       # Filtros de procesamiento (Identity, Redundancy, Undersampling)
  ├── controllers/   # REST Controllers (BlueprintsAPIController)
  └── config/        # Configuración (Swagger/OpenAPI, etc.)
```

> Esta separación sigue el patrón **capas lógicas** (modelo, persistencia, servicios, controladores), facilitando la extensión hacia nuevas tecnologías o fuentes de datos.

---

## 📖 Actividades del laboratorio

### 1. Familiarización con el código base
- Revisa el paquete `model` con las clases `Blueprint` y `Point`.  
- Entiende la capa `persistence` con `InMemoryBlueprintPersistence`.  
- Analiza la capa `services` (`BlueprintsServices`) y el controlador `BlueprintsAPIController`.

### 2. Migración a persistencia en PostgreSQL
- Configura una base de datos PostgreSQL (puedes usar Docker).  
- Implementa un nuevo repositorio `PostgresBlueprintPersistence` que reemplace la versión en memoria.  
- Mantén el contrato de la interfaz `BlueprintPersistence`.  

### 3. Buenas prácticas de API REST
- Cambia el path base de los controladores a `/api/v1/blueprints`.  
- Usa **códigos HTTP** correctos:  
  - `200 OK` (consultas exitosas).  
  - `201 Created` (creación).  
  - `202 Accepted` (actualizaciones).  
  - `400 Bad Request` (datos inválidos).  
  - `404 Not Found` (recurso inexistente).  
- Implementa una clase genérica de respuesta uniforme:
  ```java
  public record ApiResponse<T>(int code, String message, T data) {}
  ```
  Ejemplo JSON:
  ```json
  {
    "code": 200,
    "message": "execute ok",
    "data": { "author": "john", "name": "house", "points": [...] }
  }
  ```

### 4. OpenAPI / Swagger
- Configura `springdoc-openapi` en el proyecto.  
- Expón documentación automática en `/swagger-ui.html`.  
- Anota endpoints con `@Operation` y `@ApiResponse`.

### 5. Filtros de *Blueprints*
- Implementa filtros:
  - **RedundancyFilter**: elimina puntos duplicados consecutivos.  
  - **UndersamplingFilter**: conserva 1 de cada 2 puntos.  
- Activa los filtros mediante perfiles de Spring (`redundancy`, `undersampling`).  

---

## ✅ Entregables

1. Repositorio en GitHub con:  
   - Código fuente actualizado.  
   - Configuración PostgreSQL (`application.yml` o script SQL).  
   - Swagger/OpenAPI habilitado.  
   - Clase `ApiResponse<T>` implementada.  

2. Documentación:  
   - Informe de laboratorio con instrucciones claras.  
   - Evidencia de consultas en Swagger UI y evidencia de mensajes en la base de datos.  
   - Breve explicación de buenas prácticas aplicadas.  

---

## 📊 Criterios de evaluación

| Criterio | Peso |
|----------|------|
| Diseño de API (versionamiento, DTOs, ApiResponse) | 25% |
| Migración a PostgreSQL (repositorio y persistencia correcta) | 25% |
| Uso correcto de códigos HTTP y control de errores | 20% |
| Documentación con OpenAPI/Swagger + README | 15% |
| Pruebas básicas (unitarias o de integración) | 15% |

**Bonus**:  

- Imagen de contenedor (`spring-boot:build-image`).  
- Métricas con Actuator.  

---

## Requirements

- Java 21
- Maven 3.9+
- Docker (only needed for PostgreSQL mode)

---

## How to Run

### Default mode (data stored in memory)

```bash
mvn clean install
mvn spring-boot:run
```

Data is lost when the server stops. Good for quick testing.

### PostgreSQL mode (data stored in database)

**Step 1 – Start the database with Docker:**
```bash
docker-compose up -d
```

**Step 2 – Run the app with the postgres profile:**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Filter modes (change how points are returned)

```bash
# Remove consecutive duplicate points
mvn spring-boot:run -Dspring-boot.run.profiles=redundancy

# Keep only 1 of every 2 points
mvn spring-boot:run -Dspring-boot.run.profiles=undersampling
```

---

## API Endpoints

Base URL: `http://localhost:8080/api/v1/blueprints`

| Method | Path | Description | Success Code |
|--------|------|-------------|--------------|
| GET | `/api/v1/blueprints` | Get all blueprints | 200 |
| GET | `/api/v1/blueprints/{author}` | Get all blueprints by author | 200 |
| GET | `/api/v1/blueprints/{author}/{name}` | Get one blueprint | 200 |
| POST | `/api/v1/blueprints` | Create a new blueprint | 201 |
| PUT | `/api/v1/blueprints/{author}/{name}/points` | Add a point | 202 |

### Response format

All responses use the same structure:

```json
{
  "code": 200,
  "message": "execute ok",
  "data": { "author": "john", "name": "house", "points": [...] }
}
```

Error example:
```json
{
  "code": 404,
  "message": "Blueprint not found: john/kitchen",
  "data": null
}
```

### Test with curl

```bash
# Get all blueprints
curl -s http://localhost:8080/api/v1/blueprints | jq

# Get blueprints by author
curl -s http://localhost:8080/api/v1/blueprints/john | jq

# Get one blueprint
curl -s http://localhost:8080/api/v1/blueprints/john/house | jq

# Create a new blueprint
curl -i -X POST http://localhost:8080/api/v1/blueprints \
  -H 'Content-Type: application/json' \
  -d '{"author":"john","name":"kitchen","points":[{"x":1,"y":1},{"x":2,"y":2}]}'

# Add a point to an existing blueprint
curl -i -X PUT http://localhost:8080/api/v1/blueprints/john/kitchen/points \
  -H 'Content-Type: application/json' \
  -d '{"x":3,"y":3}'
```

### API Documentation (Swagger)

Open in browser:
- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## Project Structure

```
src/main/java/edu/eci/arsw/blueprints
  ├── model/              # Domain classes: Blueprint, Point, ApiResponse
  ├── persistence/        # BlueprintPersistence interface + InMemory implementation
  │    └── impl/jpa/      # JPA entities + PostgresBlueprintPersistence
  ├── services/           # Business logic (BlueprintsServices)
  ├── filters/            # Point filters (Identity, Redundancy, Undersampling)
  ├── controllers/        # REST controller (BlueprintsAPIController)
  └── config/             # Swagger / OpenAPI configuration
```

The project uses a **layered architecture**:
```
HTTP Request
    ↓
Controller   ← reads JSON, calls services
    ↓
Services     ← applies business logic and filters
    ↓
Filter       ← transforms blueprint points (optional)
    ↓
Persistence  ← saves and reads data
    ↓
Model        ← Blueprint and Point objects
```

---

## What Was Built

### Activity 1 – Code Understanding

The base project was studied. Key classes:
- `Blueprint` – has author, name, and a list of points
- `Point` – a Java record with `x` and `y`
- `BlueprintPersistence` – interface with 5 methods: save, get, getByAuthor, getAll, addPoint
- `InMemoryBlueprintPersistence` – stores data in a `ConcurrentHashMap` (RAM only)
- `BlueprintsServices` – calls persistence and applies the active filter
- `BlueprintsAPIController` – exposes REST endpoints

---

### Activity 2 – PostgreSQL Persistence

New files were created inside `persistence/impl/jpa/`:

**`PointEmbeddable`**
A JPA `@Embeddable` class that represents a point in the database. It is separate from the domain `Point` record so the model layer does not depend on JPA.

**`BlueprintJpaEntity`**
A JPA `@Entity` mapped to the `blueprints` table. Uses:
- A surrogate `Long id` with `@GeneratedValue` as the primary key
- `@UniqueConstraint` on `(author, name)` to prevent duplicates
- `@ElementCollection` to store points in a separate `blueprint_points` table
- `@OrderColumn` to keep the order of points
- `toDomain()` / `fromDomain()` methods to convert between JPA entity and domain object

**`BlueprintJpaRepository`**
A Spring Data JPA interface. Spring generates SQL automatically from method names:
- `findByAuthorAndName` → `SELECT * FROM blueprints WHERE author=? AND name=?`
- `findByAuthor` → `SELECT * FROM blueprints WHERE author=?`
- `existsByAuthorAndName` → `SELECT COUNT(*) > 0 ...`

**`PostgresBlueprintPersistence`**
Implements `BlueprintPersistence`. Active only with `@Profile("postgres")`. Uses `BlueprintJpaRepository` to talk to the database.

Profile switching makes the two implementations mutually exclusive:
```java
@Profile("!postgres")   // InMemoryBlueprintPersistence – active by default
@Profile("postgres")    // PostgresBlueprintPersistence – active only with postgres profile
```

`docker-compose.yml` was added to start a local PostgreSQL 16 container (database: `blueprints`, port: `5432`, user/pass: `postgres/postgres`).  
`application-postgres.properties` holds the PostgreSQL datasource config.  
`application.properties` uses H2 (embedded SQL) as default so the app starts without Docker.

---

### Activity 3 – REST Best Practices

**New base path:** `/api/v1/blueprints`
- `/api/` – separates API from other resources
- `/v1/` – versioning; a future `/v2/` can exist without breaking current clients

**`ApiResponse<T>`** record wraps every response:
```java
public record ApiResponse<T>(int code, String message, T data) {}
```

**HTTP status codes fixed:**

| Situation | Before | After | Reason |
|-----------|--------|-------|--------|
| Duplicate blueprint (POST) | `403 Forbidden` | `409 Conflict` | 403 = no permission. 409 = conflict with resource state |
| Point update (PUT) | `202` | `202` | Already correct |
| Resource not found | `404` | `404` | Already correct |
| Created | `201` | `201` | Already correct |

---

### Activity 4 – Swagger / OpenAPI

`springdoc-openapi` was already in `pom.xml`. Annotations were added to the controller:
- `@Tag` – groups all endpoints under "Blueprints" in Swagger UI
- `@Operation` – short description of each endpoint
- `@ApiResponses` / `@ApiResponse` – documents which HTTP codes each endpoint returns

---

### Activity 5 – Blueprint Filters

**Problem:** `IdentityFilter` had no `@Profile`, so it was always active. When the `redundancy` profile was turned on, Spring found two `BlueprintsFilter` beans and threw an ambiguity error.

**Fix:** `IdentityFilter` now uses:
```java
@Profile("!redundancy & !undersampling")
```

| Active profile | Filter used | What it does |
|----------------|-------------|--------------|
| (none) | `IdentityFilter` | Returns blueprint unchanged |
| `redundancy` | `RedundancyFilter` | Removes consecutive duplicate points |
| `undersampling` | `UndersamplingFilter` | Keeps 1 of every 2 points |

---

## Tests

`BlueprintsSmokeTest` was extended with 9 integration tests using `@SpringBootTest` + `@AutoConfigureMockMvc`.

| Test | What it checks |
|------|----------------|
| `contextLoads` | App starts without errors |
| `getAllBlueprintsReturns200` | GET all → 200, data is array |
| `getBlueprintsByKnownAuthorReturns200` | GET /john → 200 |
| `getBlueprintsByUnknownAuthorReturns404` | GET unknown → 404 |
| `getBlueprintByAuthorAndNameReturns200` | GET /john/house → 200, correct fields |
| `getMissingBlueprintReturns404` | GET non-existent → 404 |
| `createNewBlueprintReturns201` | POST new → 201 |
| `createDuplicateBlueprintReturns409` | POST duplicate → 409 |
| `addPointToBlueprintReturns202` | PUT point → 202 |
| `addPointToMissingBlueprintReturns404` | PUT on missing → 404 |

All 10 tests pass.

---

## Files Changed

| File | Change |
|------|--------|
| `pom.xml` | Added spring-data-jpa, postgresql driver, h2 |
| `application.properties` | Added H2 default datasource config |
| `application-postgres.properties` | New – PostgreSQL config |
| `docker-compose.yml` | New – PostgreSQL 16 container |
| `model/ApiResponse.java` | New – generic response wrapper |
| `persistence/impl/jpa/PointEmbeddable.java` | New – JPA embeddable point |
| `persistence/impl/jpa/BlueprintJpaEntity.java` | New – JPA entity for Blueprint |
| `persistence/impl/jpa/BlueprintJpaRepository.java` | New – Spring Data JPA repository |
| `persistence/impl/jpa/PostgresBlueprintPersistence.java` | New – PostgreSQL implementation |
| `persistence/InMemoryBlueprintPersistence.java` | Added `@Profile("!postgres")` |
| `filters/IdentityFilter.java` | Added `@Profile("!redundancy & !undersampling")` |
| `controllers/BlueprintsAPIController.java` | New path, ApiResponse, Swagger annotations, 409 fix |
| `test/BlueprintsSmokeTest.java` | Added 9 MockMvc integration tests |