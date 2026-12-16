# Campus room booking

A small Spring Boot web app to view, book and cancel campus Rooms.

## Run

    ./mvnw spring-boot:run

Then open http://localhost:8080. Choose a User in the Switcher to see the Day grid.

## Test

    ./mvnw verify

## Seed data and database

Users and Rooms are created on first startup, only when their tables are empty (ADR-0022).
The database is an H2 file in `./data/`. To start again from a fresh database
(for example after changing the seeded Users or Rooms), stop the app and delete the
`data/` folder. This loses all Bookings.

## Users

There are no passwords: pick a User in the Switcher (ADR-0021). Seeded Users:
Amina El Idrissi (Student), Youssef Benali (Student), Claire Martin (Staff).
