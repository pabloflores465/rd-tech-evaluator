# R&D Tech Evaluator

This Spring Boot API keeps the R&D team's technology evaluations in one place. It models internal and external technologies, stores them in memory, filters them with interchangeable strategies, and builds reports with Java Streams.

The project intentionally has no database and no Spring Data JPA. The repository is a small in-memory implementation because the exercise is about object-oriented design, SOLID, Builder, Repository, Strategy, Streams, validation, and REST.

## Tool versions

- Java: `17.0.6-zulu`
- Maven: `3.9.6`
- Spring Boot: `3.2.5`

The required SDKMAN versions are pinned in `.sdkmanrc`. From the project directory:

```bash
sdk env install
sdk env
java -version
./mvnw -version
```

The Maven Wrapper also downloads Maven 3.9.6 automatically, so contributors do not need a matching global Maven installation.

## Run it

```bash
./mvnw test
./mvnw spring-boot:run
```

The `dev` profile starts the API at `http://localhost:8080` and loads six sample technologies.

Try the API:

```bash
curl http://localhost:8080/api/info
curl http://localhost:8080/api/technologies
curl http://localhost:8080/api/technologies/4
curl http://localhost:8080/api/technologies/summary
curl http://localhost:8080/api/technologies/report
curl "http://localhost:8080/api/technologies/filter?strategy=status&value=ADOPTED"
curl "http://localhost:8080/api/technologies/filter?strategy=cost&value=40"
curl "http://localhost:8080/api/technologies/filter?strategy=type&value=LIBRARY"
```

The cost filter includes technologies whose evaluation cost is equal to or greater than the supplied minimum.

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/info` | Returns the application name and version from YAML |
| `GET` | `/api/technologies` | Lists all technologies as response DTOs |
| `GET` | `/api/technologies/{id}` | Finds one technology or returns 404 |
| `POST` | `/api/technologies/internal` | Creates an internally owned technology |
| `POST` | `/api/technologies/external` | Creates a third-party technology |
| `GET` | `/api/technologies/summary` | Returns polymorphic one-line summaries |
| `GET` | `/api/technologies/report` | Returns the overall evaluation report |
| `GET` | `/api/technologies/filter` | Filters by `status`, `cost`, or `type` |

An internal technology request looks like this:

```json
{
  "id": 7,
  "name": "Feature Flags",
  "description": "Small internal feature rollout service",
  "type": "TOOL",
  "status": "EVALUATING",
  "evaluationCost": 12.5,
  "teamOwner": "Platform"
}
```

An external technology request uses `vendor` and `licenseType` instead of `teamOwner`:

```json
{
  "id": 8,
  "name": "JUnit",
  "description": "Testing framework",
  "type": "FRAMEWORK",
  "status": "ADOPTED",
  "evaluationCost": 10,
  "vendor": "JUnit Team",
  "licenseType": "EPL 2.0"
}
```

Validation and business errors have the same JSON shape:

```json
{
  "error": "Bad Request",
  "message": "name: name is required"
}
```

## Project layout

```text
src/main/java/com/bytesw/tyu/techevaluator/
├── config/       Sample startup data
├── controller/   REST endpoints and DTO mapping
├── domain/       Evaluable, Technology, concrete types, and enums
├── dto/          Request and response contracts
├── exception/    Business exceptions and global JSON error handling
├── repository/   Generic contract and in-memory implementation
├── service/      Stream-based evaluation operations
└── strategy/     Status, cost, and type filters
```

## Design notes

- Builder keeps construction readable and runs the same domain validation every time `build()` is called.
- Repository is the only place that owns storage. Replacing the in-memory map does not change the service.
- Strategy isolates each filtering rule. The controller selects a strategy, while the service only knows the `FilterStrategy` contract.
- DTOs keep HTTP payloads separate from domain classes.
- Constructor injection makes the service depend on abstractions and keeps it easy to test.
- `TechnologyService` contains no `for`, `while`, or `do-while` loops. Its transformations use Streams and collectors.

## Decisiones técnicas

### 1. ¿Por qué clase abstracta y no solo interfaz para Technology?

Situación: Every technology has the same identity, description, type, status, evaluation cost, validation rules, and production-readiness rule. Only its ownership details and summary format change.

Decisión: `Technology` is an abstract class and `Evaluable` remains the behavior contract.

Razón: The abstract class keeps shared state and invariants in one constructor. The interface still lets callers work against the evaluation behavior without knowing the concrete subtype. An interface alone would force both subclasses to repeat fields, validation, and `isProductionReady()`.

### 2. ¿Por qué Strategy y no un if/else en el servicio para los filtros?

Situación: The API currently filters by status, minimum cost, and type. R&D will probably add rules such as vendor, license, or risk later.

Decisión: Each rule implements `FilterStrategy`, and `FilterStrategyFactory` handles the query-parameter choice at the API boundary.

Razón: `TechnologyService` only delegates to a filter. Adding a new rule does not turn the service into a growing conditional block, and each strategy can be tested on its own.

### 3. Una cosa que harías diferente con más tiempo

I would replace raw `double` costs with a small value object such as `EvaluationHours`. It would make units explicit and give one place to define rounding and maximum values. I kept `double` here because the required model fixes that field type.

### 4. ¿Qué patrón te resultó más difícil de implementar y por qué?

Strategy was the trickiest part because the service must receive a strategy through constructor injection while the REST endpoint chooses a different strategy for each request. The solution keeps a harmless pass-through strategy as the injected default and accepts an explicit strategy for the dynamic endpoint. The service still delegates the filtering rule and never switches on strategy names.

### 5. ¿Qué agregarías si tuvieras 1 dia más?

I would add update and delete endpoints with optimistic concurrency, reject duplicate IDs instead of replacing an entry, and publish an OpenAPI contract. I would also move the startup records into a fixture loader so different profiles could load different evaluation sets.

## Official documentation evidence

Only official sources were used for the implementation decisions below.

- Oracle Java 17 documents collectors as composable reductions. `getTotalCostByType()` uses `groupingBy` with `summingDouble`, and `countByStatus()` uses `groupingBy` with `counting`: [Java 17 Collector API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Collector.html) and [Java 17 Collectors API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Collectors.html).
- Oracle Java 17 defines `Stream.max(Comparator)` as a reduction returning an `Optional`. `getMostExpensive()` follows that contract: [Java 17 Stream API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html#max(java.util.Comparator)).
- Spring Boot documents `spring.profiles.active` in a non-profile-specific YAML document and `spring.config.activate.on-profile` in a later document. `application.yml` uses exactly that layout: [Spring Boot profiles](https://docs.spring.io/spring-boot/reference/features/profiles.html).
- Spring Framework documents Bean Validation integration and `@Valid` request validation. Both POST endpoints validate `TechnologyRequestDTO` before building domain objects: [Spring Bean Validation](https://docs.spring.io/spring-framework/reference/core/validation/beanvalidation.html) and [Spring MVC validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html).
- Spring MVC documents controller advice as shared controller logic. `GlobalExceptionHandler` uses `@RestControllerAdvice` so 400 and 404 responses keep the same `{error, message}` shape: [Spring MVC controller advice](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-advice.html).
- Apache Maven explains that the Wrapper pins and downloads the project Maven version. This repository pins 3.9.6 in `.mvn/wrapper/maven-wrapper.properties`: [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/index.html) and [Maven 3.9.6 release notes](https://maven.apache.org/docs/3.9.6/release-notes.html).

## Tests

The suite has 23 tests covering:

- domain construction and custom validation;
- all three filter strategies;
- all required Stream operations and the extra report;
- application info, DTO responses, filtering, creation, 404 handling, and request validation.

Run it with:

```bash
./mvnw test
```

## License

MIT. See [LICENSE](LICENSE).
