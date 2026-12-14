# Building hours apply on every day

> Terminology: written before ADR-0021; the rejected option now reads "a maintained closure calendar" rather than an Admin surface. The decision is unchanged.

A date is bookable from 08:00 to 20:00 whether it is a Monday, a Saturday or a public holiday. There is no closure calendar and no per-day variation.

Considered options: weekdays only (rejected: it makes two days out of seven unbookable for no stated reason, and weekends are when students want rooms); a maintained closure calendar (rejected: another maintenance surface and a second answer to "why can't I book?", for a requirement the brief does not state); per-day Building hours (rejected: same problem, more configuration). A reader who wonders why Christmas is bookable should read this as a deliberate scope limit: closures are a future feature, not an oversight.
