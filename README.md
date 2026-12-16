# Veterinary Management System

A REST API for running a veterinary clinic: customers and their animals, doctors and their working days, vaccinations and appointments. It started as a project for the Patika+ Full Stack Web Development Bootcamp and is being improved step by step through [issues](https://github.com/ikaraozdemir/veterinary-app/issues).

> [!WARNING]
> The API has no authentication yet ([#12](https://github.com/ikaraozdemir/veterinary-app/issues/12)). Run it only on your own machine, and only with made-up data.

## Features

- Create, read, update and delete customers, animals, doctors, vaccines and appointments
- Appointments are accepted only on the hour, within working hours, on a day the doctor works, and when both the doctor and the animal are free
- A vaccine cannot be repeated for an animal while the previous dose still protects it
- Lists vaccines whose protection ends between two dates
- Errors use the standard `application/problem+json` format ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457))
- Flyway creates the database schema and loads sample data for development
- Interactive API documentation with Swagger UI

## Tech stack

| Area | Technology |
|:--|:--|
| Language | Java 25 |
| Framework | Spring Boot 4.2 (Web MVC, Data JPA, Validation) |
| Database | PostgreSQL, Flyway |
| Mapping and boilerplate | MapStruct, Lombok |
| API documentation | springdoc-openapi (Swagger UI) |
| Tests | JUnit, Mockito, MockMvc |
| Build | Maven (wrapper included) |

## Getting started

### Prerequisites

- JDK 25 or later (`java -version`)
- A running PostgreSQL server

Maven does not need to be installed. On Windows, use `mvnw.cmd` instead of `./mvnw`.

### Run the application

1. Clone the repository:

   ```bash
   git clone https://github.com/ikaraozdemir/veterinary-app.git
   cd veterinary-app
   ```

2. Create an empty database:

   ```bash
   createdb -U postgres veterinary
   ```

3. Copy `.env.example` to `.env` and fill in your [database settings](#configuration). Git ignores `.env`; never commit it.

4. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

5. Open Swagger UI at <http://localhost:8080/swagger-ui/index.html>.

On the first run Flyway creates the tables and, in the default `dev` profile, adds made-up sample records.

### Try it

```bash
curl -X POST http://localhost:8080/v1/customers \
  -H "Content-Type: application/json" \
  -d '{"name": "Test Customer", "mpNo": "5550000999", "mail": "test@example.com"}'
```

```json
{
  "status": true,
  "message": "Record added",
  "code": "201",
  "data": {
    "id": 4,
    "name": "Test Customer",
    "mpNo": "5550000999",
    "mail": "test@example.com"
  }
}
```

## Configuration

Settings are read from environment variables or from a `.env` file in the directory the application is started from.

| Variable | Default | Description |
|:--|:--|:--|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `veterinary` | Database name |
| `DB_USERNAME` | `postgres` | Database user |
| `DB_PASSWORD` | none, required | Database password |
| `SPRING_PROFILES_ACTIVE` | `dev` | Active Spring profile |

The `dev` profile loads the sample data and logs every SQL statement **with its parameter values**, which include names, phone numbers and emails. Do not use it with real data.

## API overview

| Resource | Base path |
|:--|:--|
| Customers | `/v1/customers` |
| Animals | `/v1/animals` |
| Doctors | `/v1/doctors` |
| Doctors' working days | `/v1/available-dates` |
| Vaccines | `/v1/vaccines` |
| Appointments | `/v1/appointments` |

The [API reference](docs/api.md) lists every endpoint, request field, business rule and error response.

## Tests

```bash
./mvnw test
```

The tests do not need a database.

## Documentation

- [API reference](docs/api.md): endpoints, request fields, rules and errors
- [Architecture](docs/architecture.md): layers, data model, error handling and migrations
- [Decision records](docs/adr/README.md): why important technical decisions were made
- [Contributing](CONTRIBUTING.md): workflow, commit messages and schema changes

## Known limitations

| Limitation | Issue |
|:--|:--|
| No authentication or authorization | [#12](https://github.com/ikaraozdemir/veterinary-app/issues/12) |
| The `dev` profile is the default and there is no `prod` profile | [#13](https://github.com/ikaraozdemir/veterinary-app/issues/13) |
| Working hours are fixed in the code | [#16](https://github.com/ikaraozdemir/veterinary-app/issues/16) |
| Two simultaneous requests can book the same slot | [#17](https://github.com/ikaraozdemir/veterinary-app/issues/17) |
| List endpoints return every row | [#19](https://github.com/ikaraozdemir/veterinary-app/issues/19) |

The API reference also lists [known gaps in input validation](docs/api.md#known-gaps).

## License

[MIT](https://choosealicense.com/licenses/mit/)
