# A conflict is an overlap on the same Room, and the database must enforce it

> Terminology: written before ADR-0021; it now reads User rather than Account. The decision is unchanged.

Two active Bookings on the same Room that share at least one Slot are a conflict and the second one is refused; back-to-back Bookings (09:00–10:00 then 10:00–11:00) are not a conflict. The refusal is enforced atomically by the database, not only by a check-then-insert in the service. One User may hold two different Rooms in the same Slot.

Considered options: relying on the service-level overlap query alone (rejected: two simultaneous requests both pass the check and both are saved, so the app would advertise precisely the guarantee it breaks); also forbidding one User from holding two Rooms at once (rejected: legitimate cases such as booking for two groups, and a rule the brief never states); allowing overlaps with a warning (rejected: the same "display it but don't enforce it" mistake as unchecked capacity). The enforcement mechanism is chosen separately, but the invariant is that a race can never produce a double-booked Room.
