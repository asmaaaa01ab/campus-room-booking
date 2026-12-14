# The day grid is public and held Slots show who holds them

> Terminology: written before ADR-0021; it now reads User rather than Account. The decision is unchanged.

"See what is free" is a day grid of Rooms against Slots, readable by any User, and a held Slot shows the holder's display name and Role. Each User also has a page listing its own Bookings.

Considered options: hiding names so held Slots only read "Booked" (rejected: the brief's complaint is precisely that nobody knows who has a room; a printed timetable already answers "is it taken"); a free/busy summary with detail on a second page (rejected: hides the Slot-level answer behind an extra click and works against "easy to use"); a flat public list of Bookings without a grid (rejected: shows the who but not the free/held shape that makes booking one click). The trade-off accepted is that a display name and Role are public to every User, which is normal for a campus room board.
