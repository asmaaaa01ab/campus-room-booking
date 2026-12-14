# Capacity is information, not a rule

A Room's capacity is shown so people can pick a Room big enough for their group. Bookings record no attendee count and are never refused on capacity.

Considered options: recording an expected attendee count and refusing oversized Bookings (rejected: a self-reported number the system cannot verify, and a field the brief never mentions); recording only a count to warn (rejected: same invented field, plus a warning nobody can act on); removing capacity altogether (rejected: it is genuinely useful when choosing between Rooms). This is deliberately different from the unenforced rules rejected in ADR-0003 and ADR-0007: there, the app would claim a restriction it does not keep; here it only states a property of the Room. A reader who sees capacity unused should not "fix" it by enforcing it without a new decision.
