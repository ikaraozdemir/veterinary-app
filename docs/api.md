# API reference

The base URL is `http://localhost:8080`. While the application is running, you can also try the endpoints in [Swagger UI](http://localhost:8080/swagger-ui/index.html) or read the OpenAPI document at `/v3/api-docs`.

- [Conventions](#conventions)
- [Customers](#customers)
- [Animals](#animals)
- [Doctors](#doctors)
- [Available dates](#available-dates)
- [Vaccines](#vaccines)
- [Appointments](#appointments)
- [Errors](#errors)
- [Known gaps](#known-gaps)

## Conventions

**Formats**

| Value | Format | Example |
|:--|:--|:--|
| Date | `yyyy-MM-dd` | `2030-01-15` |
| Appointment date and time | `yyyy-MM-dd HH:mm` | `2030-01-15 10:00` |
| Phone number (`mpNo`) | 10 to 15 digits, optional leading `+` | `5550000001` |

In a URL, write the space in a date and time as `%20`: `startDate=2030-01-15%2009:00`.

**Success responses** wrap the result in `data`. Creating a record returns `201`; everything else returns `200`. Delete responses have no `data`.

```json
{
  "status": true,
  "message": "Operation successful",
  "code": "200",
  "data": {}
}
```

**Updates** use `PUT` on the collection path, with the `id` in the body. Send every field: an omitted field is cleared. The exception is [animals](#animals), where omitted fields keep their value.

**Normalization.** Customer, doctor, animal and vaccine names are trimmed, extra spaces are removed, and each word is capitalized using Turkish rules (`i` becomes `İ`). Customer and doctor emails are stored in lower case.

**References** to another record are objects with an `id`, for example `"customer": {"id": 1}`. An unknown id returns `404`.

## Customers

| Method | Path | Description |
|:--|:--|:--|
| `GET` | `/v1/customers` | List all customers |
| `GET` | `/v1/customers/{id}` | Get a customer |
| `GET` | `/v1/customers/search?name={name}` | Find a customer by full name |
| `GET` | `/v1/customers/{id}/animals` | Get a customer with their animals |
| `POST` | `/v1/customers` | Create a customer |
| `PUT` | `/v1/customers` | Update a customer |
| `DELETE` | `/v1/customers/{id}` | Delete a customer |

| Field | Required | Rules |
|:--|:-:|:--|
| `id` | update only | |
| `name` | yes | Not blank |
| `mpNo` | no | Phone format, unique |
| `mail` | yes | Valid email, unique |
| `address`, `city` | no | Stored, but not included in responses |

> [!CAUTION]
> Deleting a customer also deletes their animals, and those animals' vaccines and appointments.

## Animals

| Method | Path | Description |
|:--|:--|:--|
| `GET` | `/v1/animals` | List all animals |
| `GET` | `/v1/animals?customerId={customerId}` | List a customer's animals; empty if the customer does not exist |
| `GET` | `/v1/animals/{id}` | Get an animal |
| `GET` | `/v1/animals/search?name={name}` | Find an animal by name |
| `GET` | `/v1/animals/{id}/vaccines` | Get an animal's name and vaccines |
| `POST` | `/v1/animals` | Create an animal |
| `PUT` | `/v1/animals` | Update an animal |
| `DELETE` | `/v1/animals/{id}` | Delete an animal, with its vaccines and appointments |

| Field | Required | Rules |
|:--|:-:|:--|
| `id` | update only | |
| `name` | create only | At most 100 characters, unique for each customer |
| `species` | yes | At most 100 characters |
| `gender`, `color`, `breed` | no | |
| `dateOfBirth` | no | Not in the future |
| `customer.id` | yes | An existing customer |

## Doctors

| Method | Path | Description |
|:--|:--|:--|
| `GET` | `/v1/doctors` | List all doctors |
| `GET` | `/v1/doctors/{id}` | Get a doctor |
| `POST` | `/v1/doctors` | Create a doctor |
| `PUT` | `/v1/doctors` | Update a doctor |
| `DELETE` | `/v1/doctors/{id}` | Delete a doctor |

The fields and rules are the same as for [customers](#customers).

A doctor who has any appointment, past or future, cannot be deleted (`409`). Deleting a doctor also deletes their available dates.

## Available dates

An available date is a day on which a doctor works. Appointments can be booked only on these days. There is no update: delete the date and add a new one.

| Method | Path | Description |
|:--|:--|:--|
| `GET` | `/v1/available-dates` | List all available dates |
| `GET` | `/v1/available-dates/{id}` | Get an available date |
| `POST` | `/v1/available-dates` | Add an available date |
| `DELETE` | `/v1/available-dates/{id}` | Delete an available date |

| Field | Required | Rules |
|:--|:-:|:--|
| `date` | yes | Only once for each doctor |
| `doctor.id` | yes | An existing doctor |

A date on which the doctor has appointments cannot be deleted (`409`).

## Vaccines

Each record is one dose given to one animal.

| Method | Path | Description |
|:--|:--|:--|
| `GET` | `/v1/vaccines` | List all vaccines |
| `GET` | `/v1/vaccines/{id}` | Get a vaccine |
| `GET` | `/v1/vaccines/expiring-soon?startDate={date}&endDate={date}` | List vaccines whose protection ends between two dates, both included |
| `POST` | `/v1/vaccines` | Add a vaccine |
| `PUT` | `/v1/vaccines` | Update a vaccine |
| `DELETE` | `/v1/vaccines/{id}` | Delete a vaccine |

| Field | Required | Rules |
|:--|:-:|:--|
| `id` | update only | |
| `name` | yes | |
| `code` | yes | Unique across all animals, stored in upper case |
| `protectionStartDate` | yes | |
| `protectionFinishDate` | yes | After the start date |
| `animal.id` | yes | An existing animal |

- A new dose is rejected (`400`) while a dose with the same name still protects the animal.
- The code of an existing record cannot be changed while its name and animal stay the same (`409`).

## Appointments

| Method | Path | Description |
|:--|:--|:--|
| `GET` | `/v1/appointments` | List all appointments |
| `GET` | `/v1/appointments/{id}` | Get an appointment |
| `GET` | `/v1/appointments/doctors/{doctorId}/appointments-in-date-range?startDate={dateTime}&endDate={dateTime}` | List a doctor's appointments between two times |
| `GET` | `/v1/appointments/animals/{animalId}/appointments-in-date-range?startDate={dateTime}&endDate={dateTime}` | List an animal's appointments between two times |
| `POST` | `/v1/appointments` | Book an appointment |
| `PUT` | `/v1/appointments` | Change an appointment |
| `DELETE` | `/v1/appointments/{id}` | Cancel an appointment |

| Field | Required | Rules |
|:--|:-:|:--|
| `id` | update only | |
| `appointmentDate` | yes | In the future, and see the rules below |
| `doctor.id` | yes | An existing doctor |
| `animal.id` | yes | An existing animal |

The rules are checked in this order, when booking and when changing an appointment:

| Rule | Status if broken |
|:--|:-:|
| Starts on the hour (`10:00`, not `10:30`) | `400` |
| Starts between `09:00` and `18:00` | `400` |
| The doctor has an [available date](#available-dates) on that day | `422` |
| The doctor has no other appointment at that time | `409` |
| The animal has no other appointment at that time | `409` |

```bash
curl -X POST http://localhost:8080/v1/appointments \
  -H "Content-Type: application/json" \
  -d '{"appointmentDate": "2030-01-15 10:00", "doctor": {"id": 1}, "animal": {"id": 1}}'
```

With the sample data this returns `422`, until you add `2030-01-15` as an available date for doctor 1.

## Errors

Every error is returned as `application/problem+json` ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)):

```json
{
  "title": "Not Found",
  "status": 404,
  "detail": "No customer found with ID 999999"
}
```

When specific fields are wrong, `errors` maps each field to its message. Several messages for one field are joined with `; `.

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "errors": {
    "name": "Customer name cannot be blank",
    "mpNo": "Invalid phone number format"
  }
}
```

| Status | When |
|:-:|:--|
| `400` | A field or parameter is missing, invalid or in the wrong format; the JSON is malformed; a date rule is broken |
| `404` | The record or the path does not exist |
| `405` | The path does not support the HTTP method |
| `409` | The record already exists, the time slot is taken, or existing appointments prevent a delete |
| `422` | The doctor does not work on the requested day |
| `500` | Unexpected error |

Database messages and stack traces are written to the server log and never returned.

## Known gaps

These requests are not validated properly yet:

| Request | Current result |
|:--|:--|
| Customer or doctor without `mail` | `500` instead of `400` |
| Vaccine without `code` | `500` instead of `400` |
| Available date without `doctor` | `500` instead of `400` |
| Available date without `date` | Accepted and saved without a date |
| Search by a name that several customers or animals share | `500` |
| An animal's appointments in a date range without `startDate` | `200` with an empty list instead of `400` |
