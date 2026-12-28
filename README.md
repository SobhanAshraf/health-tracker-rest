# Health Tracker

Kotlin and Javalin app to log activities, set goals and follow progress.

## Run locally
Run `ie.setu.App.kt` and open http://localhost:8080. Without `POSTGRESQL_*` variables it uses an in-memory H2 database.

## Features
- Accounts with BCrypt password hashing and session login
- Goals for minutes, calories or sessions
- Progress, required pace, prediction from the last 28 days, charts
- Training load guard: last 7 days against the previous 4 weeks, adjusted by soreness

## Structure
`controllers` (HTTP) call `services` (rules and calculations), which call `domain/repository` (database).

## Tests
`mvn verify` runs unit, mocked, API and architecture tests. The coverage report is in `target/site/jacoco`.

## Delivery
Pull requests run the tests. A merge to `master` deploys to OpenShift and checks the live app.

API: `docs/openapi.yaml`
