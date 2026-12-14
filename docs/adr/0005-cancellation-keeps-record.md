# Cancelling keeps the Booking, and only the owner or an Admin may do it before it starts

> **Superseded by ADR-0024 (only the owning User may cancel).** Kept for history; do not follow.

Cancelling withdraws a Booking without deleting it: the record stays, marked cancelled, out of the free/held grid and out of conflict checks, and visible in the owner's own list. The owning Account or an Admin may cancel, up to the start of the Booking's first Slot.

Considered options: owner-only cancellation (rejected: nobody can release a Room when a Student disappears); deleting the row (rejected: it destroys the answer to "who had this Room on Tuesday", the question the brief opens with); allowing cancellation after the start (rejected: the grid would then lie about the current moment, and two people could race for a Slot already underway); letting Staff cancel anyone's Booking (rejected: a power over other Accounts' Bookings that the brief never asks for). Keeping a cancelled record costs one status column and one predicate in every availability query.
