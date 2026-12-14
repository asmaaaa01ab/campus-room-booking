# Password change for the owner, password reset by an Admin

> **Superseded by ADR-0021 (seeded Users chosen from a switcher).** Kept for history; do not follow.

A signed-in Account can change its own password. An Account that has forgotten its password asks an Admin, who can reset it. There is no emailed reset link and no password-recovery token.

Considered options: emailed reset (rejected: adds an SMTP dependency and a token flow to an app the brief calls small, for a feature nothing in the brief mentions); no management at all (rejected: a forgotten password would need a developer or a manual database edit); self-service change only (rejected: it strands every Account that forgets). The accepted cost is that recovery depends on an Admin being reachable; the accepted risk is that an Admin can reset anyone's password, which is inherent to local accounts and is recorded in ADR-0001 as the price of not using campus SSO.
