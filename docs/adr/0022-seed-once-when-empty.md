# Seed data fills Users and Rooms only when their tables are empty

On startup, if the User table is empty the app inserts a small fixed cast covering both Roles, and if the Room table is empty it inserts a small fixed list including at least one Restricted Room. A restart never duplicates or overwrites anything, and there is no screen for maintaining either. This supersedes ADR-0009.

Considered options: `data.sql` on every startup (rejected: with H2 in file mode the script runs on every boot, so plain inserts either duplicate rows or fail on the Room name's unique constraint — a failure that appears only on the second start); hard-coding both lists in Java (rejected: Bookings reference persisted Rooms and Users); seeding Users in code and Rooms in `data.sql` (rejected: two mechanisms, one of them carrying the restart trap).

Consequences: the seed is authoritative only for a fresh database. Editing it later does not update an existing install; changing the cast of Users or the set of Rooms means resetting the database, which loses Bookings. That is documented rather than hidden.
