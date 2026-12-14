# Only the owning User may cancel

A Booking may be cancelled only by the User it belongs to, before its first Slot. The cancelled record is kept, leaves the Day grid and conflict checks, and remains in that User's list. This supersedes ADR-0005, which also allowed an Admin.

Considered options: any User may cancel any Booking (rejected: it makes ownership meaningless); deleting the record (rejected: it destroys the answer to "who had this Room on Tuesday"); allowing cancellation after the start (rejected: the grid would then lie about the current moment); a fixed cut-off before the start (rejected: an invented rule). The switcher means ownership is a model property rather than a security boundary — anyone can select another User and cancel as them — and that is accepted for the course scope, as recorded in ADR-0021.
