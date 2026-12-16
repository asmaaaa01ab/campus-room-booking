# A User may hold at most 3 upcoming Active Bookings (the Booking Limit)

A **User** may hold at most 3 **Upcoming Bookings** that are also **Active Bookings** at once. Each **Booking** counts once regardless of length. Cancelled **Bookings** do not count, and a **Booking** whose first **Slot** has started does not count. The **Booking Limit** is 3 for every **Role**.

This adds to ADR-0004, which sets the 3-hour and 14-day limits, and keeps ADR-0007 in force: one **User** may still hold two different **Rooms** in the same **Slot** within the **Booking Limit**. No existing ADR is superseded.

The **Booking Limit** is a fixed domain rule with a named constant alongside the 3-hour and 14-day limits. There is no configuration screen. The rule refuses when the count is at least 3, never only when it is exactly 3.

Existing **Bookings** are grandfathered: a **User** who already holds more than 3 **Upcoming Bookings** that are **Active Bookings** keeps all of them, is refused new **Bookings** while the count is at least 3, and can book again once the count drops below 3. There is no automatic **Cancellation** and no data migration.

Enforcement is atomic in one transaction: lock the **User** row, count that **User**'s **Upcoming Bookings** that are **Active Bookings**, and insert the new **Booking** only if the count is below 3. This mirrors ADR-0007's requirement that a race cannot break the rule.

When the count is at least 3, the booking form GET and POST both return 409 Conflict with the exact message "You can hold at most 3 upcoming Bookings. Cancel one before booking another." The Book button is not shown, and nothing is saved on refusal. The **Day grid** is unchanged, and My Bookings gets no new counter.

Test list for the ticket:

- Full cycle: 3 **Bookings** accepted, a 4th refused, one cancelled, the 4th accepted.
- Grandfathered **User** with 4 **Upcoming Bookings**: refused a new **Booking**, keeps all 4, and can book again once the count drops below 3.
- Service-seam lock test, written first, proving the **User**-row lock prevents two simultaneous requests from both taking the last place. If H2 in file mode cannot demonstrate the lock deterministically, stop and report that limit before implementation, and record it in this ADR.

Considered options:

- Counting only **Bookings** that share a **Slot** (rejected: hoarding spreads across days, so this would not stop it, and it would forbid the two different **Rooms** in the same **Slot** that ADR-0007 allows).
- Counting **Slots** or hours instead of **Bookings** (rejected: the request is how many **Bookings** one **User** holds, and each **Booking** counts once regardless of length).
- Counting cancelled or started **Bookings** (rejected: a cancelled **Booking** no longer holds its **Slots**, and a **Booking** whose first **Slot** has started is no longer upcoming; this matches the Upcoming boundary and **Cancellation**).
- A higher **Booking Limit** such as 5 (rejected: 3 is easier to demonstrate and test).
- Per-**Role** Booking Limits (rejected: a second permission axis with no stated need, and the ADR-0004 limits already hold for every **Role**).
- A configurable **Booking Limit** or configuration screen (rejected: a fixed domain rule with a named constant, like the 3-hour and 14-day limits, needs no maintenance surface).
- Plain count-then-insert without a lock (rejected: two simultaneous requests both pass the count and exceed 3, the same race ADR-0007 rejected).
- A database constraint (rejected: the count depends on status and time and cannot express this per-**User** rule as a simple uniqueness constraint).
- Refusing only on POST (rejected: the form should show the refusal on GET before the **User** chooses an end, while POST remains the authoritative check).
- 400 Bad Request for the refusal (rejected: reaching the **Booking Limit** is a state-based refusal, so 409 Conflict is consistent with the other state-based refusals).
- Hiding **Free Slots** or links on the **Day grid** (rejected: the **Day grid** shows **Room** availability shared by all **Users**, while the **Booking Limit** is per **User**).
- A remaining-**Booking** counter on My Bookings (rejected: the Upcoming list already shows the **Bookings** to cancel, and no new counter was asked for).
- Automatic **Cancellation** of excess **Bookings** (rejected: contradicts ADR-0024, where only the owning **User** may cancel).
- A data migration cancelling or deleting excess **Bookings** (rejected: it would destroy records and contradict ADR-0024; existing **Bookings** are grandfathered).
- Refusing only when the count is exactly 3 (rejected: a grandfathered **User** with 4 could book a 5th; the rule refuses when the count is at least 3).

Outcome: the service-seam lock test (BookingLimitLockTest) runs on H2 in file mode. It keeps the first request's transaction open after it took the third place, checks that a second request from the same User blocks (no result within 500 ms), then commits the first and checks that the second is refused with the Booking Limit message and that only 3 Bookings exist. According to the implementation session, it fails without the pessimistic write lock on the User row and passes with it. It proves the lock at the service seam, on H2 in file mode, on a single application instance (ADR-0011). It does not prove the behaviour through HTTP, on another database, or across several application instances. The "blocked" check is a 500 ms wait, so it is a timing-based assertion.
