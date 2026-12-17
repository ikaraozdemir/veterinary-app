# Architecture

A single Spring Boot application in front of a PostgreSQL database, organized in layers.

## Layers

```mermaid
flowchart LR
    Client -->|JSON| Controller
    Controller -->|entity| Service
    Service --> Validator[AppointmentValidator]
    Service --> Repository
    Validator --> Repository
    Repository --> DB[(PostgreSQL)]
    Controller -.->|request and response DTOs| Mapper
```

All packages are under `com.patika.cohort3.veterinaryapp`:

| Package | Responsibility |
|:--|:--|
| `controller` | HTTP endpoints. Validates request DTOs with `@Valid`, calls a service and wraps the result. Contains no business rules. |
| `dto` | Request and response bodies, so that entities are never exposed directly. |
| `mapper` | MapStruct interfaces that convert between DTOs and entities. The implementations are generated at build time. |
| `service.abstracts`, `service.concretes` | Service interfaces and their implementations: business rules and normalization. |
| `service.validation` | `AppointmentValidator`, the booking rules shared by creating and updating an appointment. |
| `repository` | Spring Data JPA repositories. |
| `entity` | JPA entities. |
| `exception` | Business exceptions and the global exception handler. |
| `result` | The body of success responses. |
| `utilities` | Response helpers, text normalization and CORS configuration. |

## Data model

```mermaid
erDiagram
    CUSTOMER ||--o{ ANIMAL : owns
    ANIMAL ||--o{ VACCINE : receives
    ANIMAL ||--o{ APPOINTMENT : has
    DOCTOR ||--o{ APPOINTMENT : takes
    DOCTOR ||--o{ AVAILABLE_DATE : "works on"

    CUSTOMER {
        bigint id PK
        varchar name
        varchar mp_no UK
        varchar mail UK
        varchar address
        varchar city
    }
    ANIMAL {
        bigint id PK
        varchar name
        varchar species
        varchar gender
        varchar color
        varchar breed
        date date_of_birth
        bigint customer_id FK
    }
    DOCTOR {
        bigint id PK
        varchar name
        varchar mp_no
        varchar mail UK
        varchar address
        varchar city
    }
    AVAILABLE_DATE {
        bigint id PK
        date date
        bigint doctor_id FK
    }
    VACCINE {
        bigint id PK
        varchar name
        varchar code UK
        date protection_start_date
        date protection_finish_date
        bigint animal_id FK
    }
    APPOINTMENT {
        bigint id PK
        timestamp appointment_date
        bigint animal_id FK
        bigint doctor_id FK
    }
```

Some rules are checked only in the services, not by a database constraint: a doctor's phone number, an animal's name for each customer, a doctor's available dates, and appointment conflicts. Two simultaneous requests can therefore both pass the check ([#17](https://github.com/ikaraozdemir/veterinary-app/issues/17)).

Cascading deletes are done by JPA, not by the foreign keys. Deleting a row with SQL fails while other rows refer to it.

## Error handling

Services throw an exception; `GlobalExceptionHandler` turns it into a `ProblemDetail` response. Controllers do not catch anything.

Business exceptions extend `BusinessException`, which carries the HTTP status, so a new exception type needs no new handler:

| Exception | Status |
|:--|:-:|
| `NotFoundException` | 404 |
| `AlreadyExistsException` | 409 |
| `AppointmentExistsException` | 409 |
| `DateValidationException` | 400 |
| `DoctorNotAvailableException` | 422 |

[ADR 1](adr/0001-http-status-for-booking-errors.md) explains why a rejected booking can return 400, 409 or 422.

Other errors:

| Source | Status | Response |
|:--|:-:|:--|
| `@Valid` fails | 400 | `errors` with a message for each field |
| A JSON value has the wrong type or format | 400 | `errors` with the field and, for dates, the expected format |
| The JSON is malformed | 400 | General message |
| `DataIntegrityViolationException` | 409 | General message; the cause is logged as a warning |
| Any other exception | 500 | General message; the stack trace is logged |

The last two return a general message because the original can contain SQL, table names or personal data. `spring.web.error.*` in `application.yml` applies the same policy to errors that never reach the handler.

## Database migrations

Flyway owns the schema. Hibernate runs with `ddl-auto: validate`: it checks at startup that the entities match the tables and never changes them.

| Location | Contents | Loaded |
|:--|:--|:--|
| `db/migration` | Versioned schema changes (`V1__init.sql`) | Always |
| `db/seed` | Made-up sample data (`R__sample_data.sql`) | `dev` profile, only if there are no customers yet |

In the `dev` profile, `baseline-on-migrate` lets Flyway adopt a database that was created before Flyway was introduced. It marks such a database as version 1 without running `V1__init.sql`, so constraints in that file may be missing there. If that matters, start again with an empty database.

[CONTRIBUTING.md](../CONTRIBUTING.md#changing-the-database-schema) explains how to change the schema.

## Other decisions

- **`open-in-view` is on.** Controllers map lazy associations after the service returns, which needs an open session. [#18](https://github.com/ikaraozdemir/veterinary-app/issues/18) tracks turning it off.
- **`@Getter` and `@Setter` instead of `@Data` on entities.** On entities that refer to each other, the `toString` and `hashCode` generated by `@Data` can call each other endlessly.
- **CORS** allows only `http://localhost:5173`, for a local frontend. It restricts browsers, not other clients, so it does not replace authentication.

## Tests

| Test class | Covers | Type |
|:--|:--|:--|
| `AnimalServiceTest` | Animal rules and partial updates | Unit (Mockito) |
| `AppointmentServiceTest` | Creating and updating appointments | Unit (Mockito) |
| `AppointmentValidatorTest` | Working hours, availability and conflicts | Unit (Mockito) |
| `VaccineDateRangeValidatorTest` | Order of the protection dates | Unit |
| `GlobalExceptionHandlerTest` | Error responses for 404, 409 and 400 | Web layer (`@WebMvcTest`) |

No test starts the whole application yet ([#14](https://github.com/ikaraozdemir/veterinary-app/issues/14)).
