# Restricted Rooms are Staff and Admin only

> **Superseded by ADR-0023 (Restricted Rooms are Staff-only).** Kept for history; do not follow.

A Room is either open to every Account or restricted to Staff and Admin; the restriction is a property of the Room and the only thing that makes it special. Students cannot book a restricted Room at all.

Considered options: a per-Room set of allowed Roles (rejected: flexibility nobody asked for, plus an admin surface to maintain it); student requests with Staff/Admin approval (rejected: a second workflow with pending states, an approval queue and ambiguous occupancy in the day grid, far beyond a small app); a free-text rule shown but not enforced (rejected: the same mistake as capacity being displayed but never checked). Two levels are enough to make "not everyone should be able to book them" true while keeping the permission check to one predicate.
