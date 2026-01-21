# CsvToDatabaseParser

Spring Boot service that uploads a CSV of students and persists them into PostgreSQL.

## Highlights

- REST API with Spring Web (`FileUploadController`)
- Persistence with Spring Data JPA + Hibernate (`Students`, `StudentsRepository`)
- CSV parsing with OpenCSV (`StudentService`, `StudentCsvRepresentation`)
- API docs via Springdoc OpenAPI UI

## Spring Boot Components Used

- **Spring Web**: `@RestController` with `/api/v1/students/upload` endpoint that accepts a `multipart/form-data` file
  upload.
- **Spring Data JPA**: `StudentsRepository` extends `JpaRepository` and provides CRUD plus custom query methods.
- **Hibernate**: JPA provider mapped via `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, and `@Enumerated` in `Students`.
- **Lombok**: Reduces boilerplate in models and DTOs (`@Getter`, `@Setter`, `@Builder`, etc.).
- **OpenCSV**: Reads CSV rows into `StudentCsvRepresentation` and maps them into `Students`.
- **Springdoc OpenAPI**: Auto-generates Swagger UI for the REST endpoints.

## PostgreSQL Setup (Local)

The app expects a local PostgreSQL instance and a database called `studentDB`.

I created the database with `psql` using the default local superuser:

```sql
CREATE
DATABASE studentDB;
```

The connection details live in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/studentDB
    username: postgres
    password: postgres
```

If your local credentials differ, update the `application.yml` values accordingly.

## JPA + Hibernate Usage

- Entity mapping: `Students` maps to the `student` table with explicit column names and types.
- Primary key: `@GeneratedValue(strategy = GenerationType.IDENTITY)` uses the database auto-increment.
- Enum handling: `DegreeLevel` is stored as a string via `@Enumerated(EnumType.STRING)`.
- Schema creation: `spring.jpa.hibernate.ddl-auto=create` in `application.yml` recreates the schema at startup.

## CSV Import Flow

1. Upload a file to `POST /api/v1/students/upload` as `multipart/form-data` with a part named `file`.
2. `StudentService` parses the CSV using OpenCSV:
    - Supports multiple header variants (e.g., `first_name` or `firstname`).
    - Maps each row into `StudentCsvRepresentation`.
3. Each row is transformed into a `Students` entity.
4. `StudentsRepository.saveAll` persists the set into PostgreSQL.

A sample file is provided at `students.csv`.

## API

- `POST /api/v1/students/upload`
    - Content-Type: `multipart/form-data`
    - Part name: `file`
    - Response: number of records saved

## Run Locally

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8081` (see `application.yml`).

## Tests

- Unit tests: `mvn test`
- Unit + integration: `mvn verify`

Integration tests use H2 with the `it` profile (`src/it/resources/application-it.properties`).
