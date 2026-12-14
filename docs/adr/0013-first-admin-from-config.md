# The first Admin is seeded from configuration

> **Superseded by ADR-0021 (seeded Users chosen from a switcher).** Kept for history; do not follow.

On startup, if no Account has the Admin Role, the application creates one from configured email and password. These can be overridden by environment variables; a documented development default exists so the app still starts locally.

Considered options: the first registrant becomes Admin (rejected: the first person to find the URL — probably a Student — would hold every privilege); a fixed admin login committed in data.sql (rejected: a published password in the repository's history); a one-off promote command (rejected: leaves a fresh deploy with no way in until an operator runs it, and it needs an Account to exist already). The guard is "no Admin exists", so the seed runs once and never overwrites a password that has since been changed.

Consequences: the development default credentials must be overridden before the app is reachable by anyone else. Because this is the only path that creates privilege without an existing Admin, it has to be documented in the README next to how to start the app.
