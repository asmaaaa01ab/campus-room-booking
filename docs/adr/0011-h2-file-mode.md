# H2 in file mode is the database

Bookings live in an embedded H2 database backed by a file on disk, on a single application instance. Data survives restarts and the unique constraint that prevents conflicts holds; backups are a file copy.

Considered options: leaving the current in-memory database (rejected: it is not a booking system if the day's bookings vanish when the process restarts); PostgreSQL via Docker or the campus server (rejected for now: the right answer once there are several instances or an operations team, neither of which this small app has, and it introduces a second service to run); H2 for development plus PostgreSQL for production (rejected: two configurations and two test paths for a deployment nobody has described). This is easy to revisit: the JPA model and the conflict constraint are portable, so moving to PostgreSQL later is a dependency and configuration change, not a redesign.
