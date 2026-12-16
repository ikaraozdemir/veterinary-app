# Architecture Decision Records

An Architecture Decision Record (ADR) is a short note that explains one technical decision and the reasons for it. [Architecture](../architecture.md) describes how the application works today; ADRs explain why.

## When to write one

Write an ADR if someone could reasonably ask in six months, "Why was it done this way?" Most issues do not need one: the issue and its pull request are enough.

## How to write one

1. Copy [template.md](template.md) to `NNNN-short-title.md`, using the next free number, for example `0001-http-status-for-booking-errors.md`.
2. Fill it in. Half a page is usually enough.
3. Add it to the list below, in the same pull request as the change.

Do not rewrite an accepted ADR when the decision changes. Write a new one and mark the old one as superseded, so the history stays readable.

## Records

| ADR | Decision | Status |
|:--|:--|:--|
| [1](0001-http-status-for-booking-errors.md) | HTTP status codes for rejected bookings | Accepted |
