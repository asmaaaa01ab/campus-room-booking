# Anyone may register as a Student; only an Admin can raise a Role

> **Superseded by ADR-0021 (seeded Users chosen from a switcher).** Kept for history; do not follow.

Accounts are created by self-registration with an email and password, and every new Account is a Student. Only an Admin can change an Account's Role to Staff or Admin, and the app refuses a change that would leave no Admin at all.

Considered options: Admin-provisioned accounts (rejected: an administrator becomes the bottleneck for every student, which works against "easy to use"); letting the registrant choose Student or Staff (rejected: it makes the Restricted Room restriction decorative); invite codes per Role (rejected: it requires distributing and rotating secrets the brief never mentions). The accepted cost is a small Admin surface listing Accounts and changing Roles, and the accepted weakness is that registration is not email-verified — acceptable because the privilege that matters is only granted by an existing Admin.
