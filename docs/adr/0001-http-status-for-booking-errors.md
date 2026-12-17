# 1. HTTP status codes for rejected bookings

- **Status:** Accepted
- **Date:** 2026-12-10
- **Issue:** [#10](https://github.com/ikaraozdemir/veterinary-app/issues/10)

## Context

An appointment can be rejected for different reasons:

- The time itself is not allowed: it is not on the hour, or it is outside working hours.
- The time is fine, but the doctor does not work on that day.
- The time is fine, but the doctor or the animal already has an appointment then.

Each business exception carries its own HTTP status, so each reason needs a status. The client should be able to tell "correct the time" from "choose another day or doctor".

## Decision

We choose the status by what has to be known to reject the request:

| Reason | Exception | Status |
|:--|:--|:-:|
| The time alone is enough to reject it | `DateValidationException` | 400 Bad Request |
| The request is well-formed, but the doctor does not work on that day | `DoctorNotAvailableException` | 422 Unprocessable Content |
| It conflicts with an existing appointment | `AlreadyExistsException` | 409 Conflict |

## Alternatives considered

- **400 for everything:** simpler, but the client would have to read the message text to know what to change.
- **422 for the time rules as well:** defensible, because they are also business rules. But other invalid dates, such as one in the past, already return 400 through `@Valid`, and the client corrects both in the same way.
- **409 when the doctor does not work on that day:** also depends on stored data, but no existing record conflicts with the request. Keeping 409 for taken slots lets the client suggest another time on the same day.

## Consequences

- A client can react to the status without parsing the message.
- The status does not say which rule was broken: "not on the hour" and "outside working hours" are both 400. [#27](https://github.com/ikaraozdemir/veterinary-app/issues/27) proposes an error code for this.
- The line between 400 and 422 is a convention, so whoever adds a rule has to apply the table above.
- One existing case does not follow it: a repeated vaccine dose is rejected with `DateValidationException` (400), although that depends on an earlier dose in the database.
