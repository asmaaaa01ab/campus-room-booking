# Local accounts with roles instead of campus SSO

> **Superseded by ADR-0021 (seeded Users chosen from a switcher).** Kept for history; do not follow.

The brief requires that some rooms are restricted and that everyone can see who holds a room, so the system must know who is acting. We will use local accounts (email and password, hashed by Spring Security) with exactly one role each — Student, Staff or Admin — rather than anonymous names, per-booking secret codes, or campus SSO.

Considered options: anonymous free-text names (rejected: makes restrictions unenforceable and ownership unverifiable); per-booking secret codes (rejected: still cannot authorise anyone for a restricted room); campus SSO/LDAP (rejected for now: real institutional identity is the better end state, but it is an integration the brief does not ask for and that we cannot test in this repo). Local accounts are deliberately behind an identity boundary, so SSO can replace the credential store later without changing the domain.
