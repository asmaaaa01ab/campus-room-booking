# Bookings are capped at 3 hours and 14 days ahead, and cannot start in the past

> Terminology: written before ADR-0021; it now reads User rather than Account. The decision is unchanged.

Every Booking is at least one Slot, at most three hours, starts no earlier than the current moment and no later than 14 days ahead. The rules hold for every Role.

Considered options: no limits at all (rejected: one User can hold a Room for all of Building hours, which is the double-booking problem wearing a different hat, and the grid fills with speculative bookings); allowing a start in the past if the end is still in the future (rejected: two people can race for a Slot while it is in progress, and the day grid shows Bookings that claim to have started earlier); Role-dependent limits (rejected: a second permission axis with no stated need). Three hours is long enough for a lab or a meeting and short enough that Rooms keep circulating; 14 days is a horizon a student can plan within. The exact numbers are easy to tune later, but the existence of limits is not: removing them would undermine the free-room view.
