# A Booking materialises one row per Slot it covers

Each Active Booking owns one row per Slot it covers, holding the Room, date and Slot start, with a unique constraint on those three columns. Making a Booking is a set of inserts that either succeeds or fails on that constraint; cancelling deletes the Slot rows while the Booking record survives. The Day grid is read from these rows: a Slot with no row is a Free Slot.

Considered options: a pessimistic write lock on the Room followed by the overlap query (rejected: correctness depends on every future write path remembering to take the lock, and the failure is silent); an optimistic version on Room with retry (rejected: same remembered-discipline problem, plus a retry loop); serialisable isolation with transaction retry (rejected: the conflict becomes a retry cost that is invisible until load). Making the invariant a property of the data means a race can only fail, never double-book, and it removes the overlap query entirely.

Consequences: a Booking is up to six extra rows for a three-hour cap, the two representations of its time range must stay in step, and the Slot rows — not the Booking's start and end — are the source of truth for availability.
