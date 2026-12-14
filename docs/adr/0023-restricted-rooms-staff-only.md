# Restricted Rooms are Staff-only

A Room is either open to every User or Restricted, and only a User with the Staff Role may book a Restricted Room. Students see a Restricted Room on the Day grid but cannot book it. This supersedes ADR-0003, which allowed Staff and Admin.

The restriction is still a property of the Room and the only thing that makes it special. Considered options: a per-Room set of allowed Roles (still rejected: flexibility nothing asks for, with no screen to maintain it); Student requests with Staff approval (still rejected: a second workflow with pending states, and a queue nobody owns); a rule shown but not enforced (still rejected: the app would advertise a restriction it does not keep). With only two Roles, the permission check remains one predicate.
