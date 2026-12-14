# An Admin maintains the Room list, and Rooms are never deleted

> **Superseded by ADR-0022 (Users and Rooms are seeded once, when empty).** Kept for history; do not follow.

A seeded starter set of Rooms ships with the app; from then on an Admin can add Rooms and edit a Room's name, capacity and Restricted Room flag. There is no delete.

Considered options: a fixed seed only (rejected: making a Room special, renaming it or correcting its capacity then requires a redeploy, which puts a developer in the loop for normal campus changes, and leaves the restriction from ADR-0003 unconfigurable); a CSV import maintained outside the app (rejected: a new file contract for little gain); letting any Account add Rooms (rejected: the room list would fill with duplicates such as "Hopper 303", "Hopper 303a", "hopper 303"). No deletion is deliberate: Bookings reference Rooms, so removing one would either orphan history or force cascades; an unused Room can simply stop being booked.
