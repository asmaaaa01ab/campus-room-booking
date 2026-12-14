# Past dates stay visible in the same grid

> Terminology: written before ADR-0021; it now reads User rather than Account and Staff rather than Admin. The decision is unchanged.

The day grid can be paged backwards into past dates in read-only mode, and each User's own booking list shows past Bookings alongside upcoming ones. Any User can look.

Considered options: upcoming only (rejected: it makes the cancelled and past records kept in ADR-0005 pointless and leaves "who had this Room on Tuesday" unanswered); a separate read-only history page (rejected: a second view of the same data to build and navigate); making history Staff-only (rejected: it hides from Students exactly the information the brief says is missing). Reusing the grid with a read-only flag is the smallest change that answers the question.
