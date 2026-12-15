# Campus room booking

Students and staff need one trustworthy view of which campus rooms are free, so rooms stop being double-booked and everyone can see who holds a room.

## Language

**User**:
A seeded person who can act in the app, identified by a display name and one **Role**. Every **Booking** belongs to exactly one **User**.
_Avoid_: Account, member, profile, login

**Role**:
The single capacity a **User** acts in: Student or Staff. A **Student** may book any **Room** except a **Restricted Room**; a **Staff** may book any **Room**. A **User**'s **Role** is fixed by the seed.
_Avoid_: group, permission level, user type

**Current User**:
The **User** the app acts as, chosen in the switcher and remembered for the session.
_Avoid_: logged-in user, session user, actor

**Switcher**:
The control that sets the **Current User**.
_Avoid_: login, sign-in, impersonation

**Room**:
A bookable space on campus, defined by the seed and never edited or deleted in the app.
_Avoid_: space, resource, venue

**Capacity**:
The number of people a **Room** can seat. It informs the choice of **Room**; no **Booking** is checked against it.
_Avoid_: size, seats, max occupancy

**Restricted Room**:
A **Room** that only **Staff** may book.
_Avoid_: special room, locked room, premium room

**Slot**:
A 30-minute unit of the day, the smallest unit a **Booking** can occupy.
_Avoid_: time slot, timeslot, interval

**Building hours**:
08:00 to 20:00 on every date, the period of the day in which a **Booking** must fall.
_Avoid_: opening hours, availability window

**Booking horizon**:
The 14 days ahead of today within which a **Booking** must fall.
_Avoid_: advance window, lead time

**Booking**:
One **User**'s claim on one **Room** for one continuous range of **Slots** inside **Building hours**, starting and ending on **Slot** boundaries.
_Avoid_: reservation, event

**Active Booking**:
A **Booking** that has not been cancelled. Only an **Active Booking** holds its **Slots**.
_Avoid_: live booking, current booking

**Upcoming Booking**:
A **Booking** whose first **Slot** has not started yet, whether or not it is cancelled. This is the boundary of the Upcoming section on My Bookings. Only an **Upcoming Booking** that is also an **Active Booking** counts toward the **Booking Limit**.
Example: a cancelled **Upcoming Booking** is listed under Upcoming on My Bookings but does not count toward the **Booking Limit**.
_Avoid_: future booking, current booking

**Booking Limit**:
The rule that one **User** may hold at most 3 **Upcoming Bookings** that are also **Active Bookings** at once. Each **Booking** counts once regardless of length; cancelled **Bookings** do not count. The same limit applies to every **Role**.
_Avoid_: cap, quota, allowance

**Cancellation**:
The act by which the owning **User** withdraws a **Booking** before its first **Slot**. A cancelled **Booking** keeps its record but no longer holds its **Room**.
_Avoid_: deletion, removal, revocation

**Held Slot**:
A **Slot** in a **Room** that an active **Booking** covers.
_Avoid_: taken slot, occupied slot

**Free Slot**:
A **Slot** in a **Room** that no active **Booking** covers.
_Avoid_: empty slot, available slot

**Day grid**:
The view of one date's **Slots** across every **Room**, showing each **Slot** as held or free.
_Avoid_: timetable, schedule, calendar

**Conflict**:
Two active **Bookings** on the same **Room** that cover at least one common **Slot**. A **Conflict** is what turns into a double-booking if it is allowed.
_Avoid_: clash, overlap
