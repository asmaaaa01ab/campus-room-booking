# Bookings are immutable: changing plans means cancel and re-book

> Terminology: written before ADR-0021; it now reads User rather than Account and Staff rather than Admin. The decision is unchanged.

There is no edit or move path. A Booking's Room, date and Slots are fixed once it is made; changing plans means cancelling it and making a new Booking.

Considered options: moving a Booking in place (rejected for now: an update must atomically hold the new Slots and release the old ones, or a failed move leaves the user holding neither, and it doubles the number of write paths that must preserve the conflict guarantee); time-only moves (rejected: still the same second write with less flexibility); Staff-only edits (rejected: a power over other Users' Bookings that the brief never asks for). On a day grid, cancel plus click is two actions and one rule. If moving Bookings turns out to be the real pain, that is a new decision with evidence behind it, not a guess now.
