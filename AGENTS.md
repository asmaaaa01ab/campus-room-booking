# Campus room booking
A small Spring Boot web app to view, book and cancel campus rooms.

## Commands
- ./mvnw verify (compile and run all tests)
- ./mvnw spring-boot:run (start the app on http://localhost:8080)

## Rules
- Java 21, Spring Boot, Thymeleaf, Spring Data JPA, H2. Use jakarta.* imports, not javax.*.
- Organise code by feature (room, booking, user), not by layer.
- Use the terms defined in GLOSSARY.md, exactly, in class and method names too.
- Follow only the current ADRs in docs/adr/; ignore the ones marked superseded.
- Write a failing test before any code.
- Run ./mvnw verify before every commit.
- Never delete or weaken an existing test without asking.
- Work on one ticket per session; do not start another ticket.
- Never commit the H2 database file.

## Agent skills

### Issue tracker

Issues live in GitHub Issues on `asmaaaa01ab/campus-room-booking` (use the `gh` CLI). See `docs/agents/issue-tracker.md`.

### Triage labels

Default vocabulary: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: `GLOSSARY.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.

## Course constraints
- No real authentication, passwords, registration or SSO: Users are seeded and chosen in the Switcher (ADR-0021).
- H2 in file mode, single application instance. English UI only.
- The out-of-scope list in ADR-0019 stays out of scope.
- When the brief is ambiguous, ask before choosing a default, and record the assumption.
