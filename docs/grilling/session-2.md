# Change request decisions and glossary

**Session ID:** ses_d8427ff6cffeK2STeMZK9u2xY8
**Created:** 15/12/2026, 22:34:43
**Updated:** 15/12/2026, 22:51:00

---

## User

@grill-with-docs Grill me about the change request in docs/change-request.md.
Ask one question at a time and recommend an answer each time.
Update GLOSSARY.md and write an ADR for every decision.
If an existing ADR is replaced, mark it superseded, do not delete it.
Do not write any application code and do not create issues. 

---

## Assistant

_Thinking:_

The user wants me to use the grilling skill to grill them about a change request in docs/change-request.md. Let me load the grilling skill and read the change request, glossary, and ADRs.

**Tool: skill**

**Input:**
```json
{
  "id": "grilling"
}
```

<skill_content name="grilling">
# Skill: grilling

Interview the user relentlessly until you reach a shared understanding. Map this as a **design tree**: every decision branches into the decisions that hang off it.

Work the tree in **rounds**. The **frontier** is every decision whose prerequisites are already settled: the questions you can ask _now_ without guessing at answers you haven't heard yet. Ask the whole frontier in one round: number each question and give your recommended answer. Then wait for the user's answers before the next round.

Format a round like so:

```
❓ **Q1** - **<question title>**: <question body, might be multiple paragraphs, including multiple choices>

➡️ <your recommended answer>

---

❓ **Q2** - **<question title>**: <question body, might be multiple paragraphs, including multiple choices>

➡️ <your recommended answer>
```

Word each question so "yes" accepts your recommended answer.

Each round the user answers reshapes the tree: settled decisions push the frontier outward and unblock questions that depended on them. Recompute the frontier and ask the next round. A question whose answer depends on another question still open in this round belongs to a _later_ round, not this one.

Finding _facts_ is your job, never the user's. When a frontier question needs a fact from the environment (filesystem, tools, etc.), dispatch a sub-agent with a fresh context window to find it; don't ask the user for anything you could look up yourself. The _decisions_ are the user's: put each to them and wait.

The session is done when the frontier is empty: every branch of the design tree visited, every fact looked up, nothing left silently assumed. Do not act on it until the user confirms you have reached a shared understanding.

Base directory for this skill: C:\Users\Said\campus-room-booking\.agents\skills\grilling
Relative paths in this skill (e.g., scripts/, reference/) are relative to this base directory.
Note: file list is sampled.

<skill_files>
<file>C:\Users\Said\campus-room-booking\.agents\skills\grilling\agents\openai.yaml</file>
</skill_files>
</skill_content>

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\change-request.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\change-request.md, lines 1-7
1: # Change request
2: 
3: Date: 2026-12-15
4: 
5: Some people book many rooms in advance and keep them, so others cannot
6: get a room. We would like to limit how many bookings one person can hold
7: at the same time.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\GLOSSARY.md"
}
```

Read file C:\Users\Said\campus-room-booking\GLOSSARY.md, lines 1-73
1: # Campus room booking
2: 
3: Students and staff need one trustworthy view of which campus rooms are free, so rooms stop being double-booked and everyone can see who holds a room.
4: 
5: ## Language
6: 
7: **User**:
8: A seeded person who can act in the app, identified by a display name and one **Role**. Every **Booking** belongs to exactly one **User**.
9: _Avoid_: Account, member, profile, login
10: 
11: **Role**:
12: The single capacity a **User** acts in: Student or Staff. A **Student** may book any **Room** except a **Restricted Room**; a **Staff** may book any **Room**. A **User**'s **Role** is fixed by the seed.
13: _Avoid_: group, permission level, user type
14: 
15: **Current User**:
16: The **User** the app acts as, chosen in the switcher and remembered for the session.
17: _Avoid_: logged-in user, session user, actor
18: 
19: **Switcher**:
20: The control that sets the **Current User**.
21: _Avoid_: login, sign-in, impersonation
22: 
23: **Room**:
24: A bookable space on campus, defined by the seed and never edited or deleted in the app.
25: _Avoid_: space, resource, venue
26: 
27: **Capacity**:
28: The number of people a **Room** can seat. It informs the choice of **Room**; no **Booking** is checked against it.
29: _Avoid_: size, seats, max occupancy
30: 
31: **Restricted Room**:
32: A **Room** that only **Staff** may book.
33: _Avoid_: special room, locked room, premium room
34: 
35: **Slot**:
36: A 30-minute unit of the day, the smallest unit a **Booking** can occupy.
37: _Avoid_: time slot, timeslot, interval
38: 
39: **Building hours**:
40: 08:00 to 20:00 on every date, the period of the day in which a **Booking** must fall.
41: _Avoid_: opening hours, availability window
42: 
43: **Booking horizon**:
44: The 14 days ahead of today within which a **Booking** must fall.
45: _Avoid_: advance window, lead time
46: 
47: **Booking**:
48: One **User**'s claim on one **Room** for one continuous range of **Slots** inside **Building hours**, starting and ending on **Slot** boundaries.
49: _Avoid_: reservation, event
50: 
51: **Active Booking**:
52: A **Booking** that has not been cancelled. Only an **Active Booking** holds its **Slots**.
53: _Avoid_: live booking, current booking
54: 
55: **Cancellation**:
56: The act by which the owning **User** withdraws a **Booking** before its first **Slot**. A cancelled **Booking** keeps its record but no longer holds its **Room**.
57: _Avoid_: deletion, removal, revocation
58: 
59: **Held Slot**:
60: A **Slot** in a **Room** that an active **Booking** covers.
61: _Avoid_: taken slot, occupied slot
62: 
63: **Free Slot**:
64: A **Slot** in a **Room** that no active **Booking** covers.
65: _Avoid_: empty slot, available slot
66: 
67: **Day grid**:
68: The view of one date's **Slots** across every **Room**, showing each **Slot** as held or free.
69: _Avoid_: timetable, schedule, calendar
70: 
71: **Conflict**:
72: Two active **Bookings** on the same **Room** that cover at least one common **Slot**. A **Conflict** is what turns into a double-booking if it is allowed.
73: _Avoid_: clash, overlap

**Tool: glob**

**Input:**
```json
{
  "pattern": "docs/adr/**/*"
}
```

C:\Users\Said\campus-room-booking\docs\adr\0024-owner-only-cancellation.md
C:\Users\Said\campus-room-booking\docs\adr\0023-restricted-rooms-staff-only.md
C:\Users\Said\campus-room-booking\docs\adr\0022-seed-once-when-empty.md
C:\Users\Said\campus-room-booking\docs\adr\0021-seeded-users-with-a-switcher.md
C:\Users\Said\campus-room-booking\docs\adr\0020-building-hours-every-day.md
C:\Users\Said\campus-room-booking\docs\adr\0019-out-of-scope-extras.md
C:\Users\Said\campus-room-booking\docs\adr\0018-english-only-ui.md
C:\Users\Said\campus-room-booking\docs\adr\0017-grid-first-booking-flow.md
C:\Users\Said\campus-room-booking\docs\adr\0016-past-dates-read-only.md
C:\Users\Said\campus-room-booking\docs\adr\0015-capacity-is-information.md
C:\Users\Said\campus-room-booking\docs\adr\0014-password-management.md
C:\Users\Said\campus-room-booking\docs\adr\0013-first-admin-from-config.md
C:\Users\Said\campus-room-booking\docs\adr\0012-bookings-are-immutable.md
C:\Users\Said\campus-room-booking\docs\adr\0011-h2-file-mode.md
C:\Users\Said\campus-room-booking\docs\adr\0010-materialised-slots.md
C:\Users\Said\campus-room-booking\docs\adr\0009-admin-maintained-rooms.md
C:\Users\Said\campus-room-booking\docs\adr\0008-self-registration-student-default.md
C:\Users\Said\campus-room-booking\docs\adr\0007-conflict-is-room-overlap.md
C:\Users\Said\campus-room-booking\docs\adr\0006-public-day-grid-with-names.md
C:\Users\Said\campus-room-booking\docs\adr\0005-cancellation-keeps-record.md
C:\Users\Said\campus-room-booking\docs\adr\0004-booking-limits.md
C:\Users\Said\campus-room-booking\docs\adr\0003-restricted-rooms-staff-and-admin.md
C:\Users\Said\campus-room-booking\docs\adr\0002-fixed-30-minute-grid.md
C:\Users\Said\campus-room-booking\docs\adr\0001-local-accounts-with-roles.md

---

## Assistant

_Thinking:_

Let me read the relevant ADRs and explore the app. Need to understand terminology and existing ADRs. Key ones: 0004-booking-limits (probably superseded?), 0007-conflict-is-room-overlap, 0005-cancellation-keeps-record, 0012-bookings-are-immutable, 0021-seeded-users-with-a-switcher, 0024-owner-only-cancellation, 0019-out-of-scope-extras, 0002-fixed-30-minute-grid. Also check whether some are marked superseded. Let me read all ADRs maybe grep for superseded. Also explore code to know facts.

Let me read files in parallel.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0004-booking-limits.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0004-booking-limits.md, lines 1-7
1: # Bookings are capped at 3 hours and 14 days ahead, and cannot start in the past
2: 
3: > Terminology: written before ADR-0021; it now reads User rather than Account. The decision is unchanged.
4: 
5: Every Booking is at least one Slot, at most three hours, starts no earlier than the current moment and no later than 14 days ahead. The rules hold for every Role.
6: 
7: Considered options: no limits at all (rejected: one User can hold a Room for all of Building hours, which is the double-booking problem wearing a different hat, and the grid fills with speculative bookings); allowing a start in the past if the end is still in the future (rejected: two people can race for a Slot while it is in progress, and the day grid shows Bookings that claim to have started earlier); Role-dependent limits (rejected: a second permission axis with no stated need). Three hours is long enough for a lab or a meeting and short enough that Rooms keep circulating; 14 days is a horizon a student can plan within. The exact numbers are easy to tune later, but the existence of limits is not: removing them would undermine the free-room view.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0007-conflict-is-room-overlap.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0007-conflict-is-room-overlap.md, lines 1-7
1: # A conflict is an overlap on the same Room, and the database must enforce it
2: 
3: > Terminology: written before ADR-0021; it now reads User rather than Account. The decision is unchanged.
4: 
5: Two active Bookings on the same Room that share at least one Slot are a conflict and the second one is refused; back-to-back Bookings (09:00–10:00 then 10:00–11:00) are not a conflict. The refusal is enforced atomically by the database, not only by a check-then-insert in the service. One User may hold two different Rooms in the same Slot.
6: 
7: Considered options: relying on the service-level overlap query alone (rejected: two simultaneous requests both pass the check and both are saved, so the app would advertise precisely the guarantee it breaks); also forbidding one User from holding two Rooms at once (rejected: legitimate cases such as booking for two groups, and a rule the brief never states); allowing overlaps with a warning (rejected: the same "display it but don't enforce it" mistake as unchecked capacity). The enforcement mechanism is chosen separately, but the invariant is that a race can never produce a double-booked Room.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0005-cancellation-keeps-record.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0005-cancellation-keeps-record.md, lines 1-7
1: # Cancelling keeps the Booking, and only the owner or an Admin may do it before it starts
2: 
3: > **Superseded by ADR-0024 (only the owning User may cancel).** Kept for history; do not follow.
4: 
5: Cancelling withdraws a Booking without deleting it: the record stays, marked cancelled, out of the free/held grid and out of conflict checks, and visible in the owner's own list. The owning Account or an Admin may cancel, up to the start of the Booking's first Slot.
6: 
7: Considered options: owner-only cancellation (rejected: nobody can release a Room when a Student disappears); deleting the row (rejected: it destroys the answer to "who had this Room on Tuesday", the question the brief opens with); allowing cancellation after the start (rejected: the grid would then lie about the current moment, and two people could race for a Slot already underway); letting Staff cancel anyone's Booking (rejected: a power over other Accounts' Bookings that the brief never asks for). Keeping a cancelled record costs one status column and one predicate in every availability query.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0012-bookings-are-immutable.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0012-bookings-are-immutable.md, lines 1-7
1: # Bookings are immutable: changing plans means cancel and re-book
2: 
3: > Terminology: written before ADR-0021; it now reads User rather than Account and Staff rather than Admin. The decision is unchanged.
4: 
5: There is no edit or move path. A Booking's Room, date and Slots are fixed once it is made; changing plans means cancelling it and making a new Booking.
6: 
7: Considered options: moving a Booking in place (rejected for now: an update must atomically hold the new Slots and release the old ones, or a failed move leaves the user holding neither, and it doubles the number of write paths that must preserve the conflict guarantee); time-only moves (rejected: still the same second write with less flexibility); Staff-only edits (rejected: a power over other Users' Bookings that the brief never asks for). On a day grid, cancel plus click is two actions and one rule. If moving Bookings turns out to be the real pain, that is a new decision with evidence behind it, not a guess now.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0021-seeded-users-with-a-switcher.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0021-seeded-users-with-a-switcher.md, lines 1-7
1: # Seeded Users chosen from a switcher replace accounts, passwords and registration
2: 
3: People act in the app by choosing a seeded User from a dropdown; the choice is held in the session as the Current User, and the Day grid is only usable once one is chosen. A User has a display name and exactly one Role, Student or Staff. There is no password, no registration, no sign-in, no password reset and no Admin Role. This supersedes ADR-0001, ADR-0008, ADR-0013 and ADR-0014.
4: 
5: Considered options: local accounts with passwords (superseded: the course scope puts real credentials out of scope, and it dragged in registration, password recovery and a first-Admin bootstrap); campus SSO (superseded with ADR-0001: an integration outside the scope); anonymous free-text names (rejected: no stable owner for cancellation and no reliable answer to "who has this Room"); keeping Admin as a third Role (rejected: every Admin power belonged to role management, room maintenance or password reset, all of which are gone, leaving only a cross-user cancellation power nobody asked for).
6: 
7: Consequences: the switcher is not a security boundary — anyone can select any User and act as them, which is accepted for the course scope. "Owning User" remains a model property, used for cancellation and for the name shown on a held Slot. Changing the cast of Users means editing the seed and starting from a fresh database (ADR-0022).

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0024-owner-only-cancellation.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0024-owner-only-cancellation.md, lines 1-5
1: # Only the owning User may cancel
2: 
3: A Booking may be cancelled only by the User it belongs to, before its first Slot. The cancelled record is kept, leaves the Day grid and conflict checks, and remains in that User's list. This supersedes ADR-0005, which also allowed an Admin.
4: 
5: Considered options: any User may cancel any Booking (rejected: it makes ownership meaningless); deleting the record (rejected: it destroys the answer to "who had this Room on Tuesday"); allowing cancellation after the start (rejected: the grid would then lie about the current moment); a fixed cut-off before the start (rejected: an invented rule). The switcher means ownership is a model property rather than a security boundary — anyone can select another User and cancel as them — and that is accepted for the course scope, as recorded in ADR-0021.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0019-out-of-scope-extras.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0019-out-of-scope-extras.md, lines 1-5
1: # Recurring bookings, notifications, waitlists and timetable import are out of scope
2: 
3: This version does see, book and cancel, with Role-based Restricted Rooms and named holders. Recurring Bookings, email reminders or confirmations, waitlists for held Slots and import of the existing campus timetable are explicitly not built.
4: 
5: Recurrence brings rules and exceptions; notifications bring an SMTP dependency; a waitlist brings a queue plus a way to tell people a Slot freed up; import brings an integration whose source system and format nobody has named. Each deserves its own decision and, ideally, evidence that it is the actual pain. A class that needs Tuesday 10:00 every week can book it 14 times; if that becomes common, that is the evidence for the follow-up.

**Tool: grep**

**Input:**
```json
{
  "pattern": "superseded|Superseded|Status",
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr"
}
```

Found 8 matches
C:\Users\Said\campus-room-booking\docs\adr\0005-cancellation-keeps-record.md:
  Line 3: > **Superseded by ADR-0024 (only the owning User may cancel).** Kept for history; do not follow.


C:\Users\Said\campus-room-booking\docs\adr\0003-restricted-rooms-staff-and-admin.md:
  Line 3: > **Superseded by ADR-0023 (Restricted Rooms are Staff-only).** Kept for history; do not follow.


C:\Users\Said\campus-room-booking\docs\adr\0001-local-accounts-with-roles.md:
  Line 3: > **Superseded by ADR-0021 (seeded Users chosen from a switcher).** Kept for history; do not follow.


C:\Users\Said\campus-room-booking\docs\adr\0021-seeded-users-with-a-switcher.md:
  Line 5: Considered options: local accounts with passwords (superseded: the course scope puts real credentials out of scope, and it dragged in registration, password recovery and a first-Admin bootstrap); campus SSO (superseded with ADR-0001: an integration outside the scope); anonymous free-text names (rejected: no stable owner for cancellation and no reliable answer to "who has this Room"); keeping Admin as a third Role (rejected: every Admin power belonged to role management, room maintenance or password reset, all of which are gone, leaving only a cross-user cancellation power nobody asked for).


C:\Users\Said\campus-room-booking\docs\adr\0014-password-management.md:
  Line 3: > **Superseded by ADR-0021 (seeded Users chosen from a switcher).** Kept for history; do not follow.


C:\Users\Said\campus-room-booking\docs\adr\0013-first-admin-from-config.md:
  Line 3: > **Superseded by ADR-0021 (seeded Users chosen from a switcher).** Kept for history; do not follow.


C:\Users\Said\campus-room-booking\docs\adr\0008-self-registration-student-default.md:
  Line 3: > **Superseded by ADR-0021 (seeded Users chosen from a switcher).** Kept for history; do not follow.


C:\Users\Said\campus-room-booking\docs\adr\0009-admin-maintained-rooms.md:
  Line 3: > **Superseded by ADR-0022 (Users and Rooms are seeded once, when empty).** Kept for history; do not follow.


---

## Assistant

_Thinking:_

Let me look at the codebase to understand existing implementation, and read other ADRs that might bear on the change (e.g., 0017 grid-first flow, 0022 seed once, 0023 restricted rooms, 0015 capacity). Need facts for grilling: how booking limit currently enforced, time representation, etc. Let me explore quickly.

**Tool: glob**

**Input:**
```json
{
  "pattern": "src/**/*"
}
```

C:\Users\Said\campus-room-booking\src\test\resources\application.properties
C:\Users\Said\campus-room-booking\src\main\resources\templates\daygrid\index.html
C:\Users\Said\campus-room-booking\src\main\resources\templates\booking\my-bookings.html
C:\Users\Said\campus-room-booking\src\main\resources\templates\booking\form.html
C:\Users\Said\campus-room-booking\src\main\resources\templates\booking\confirmation.html
C:\Users\Said\campus-room-booking\src\main\resources\application.properties
C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\seed\SeedDataTest.java
C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\FixedClockConfiguration.java
C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\daygrid\DayGridControllerTest.java
C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\BookingApplicationTests.java
C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\BookingApplicationSmokeTest.java
C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\booking\SlotRepositoryTest.java
C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\booking\MyBookingsControllerTest.java
C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\booking\BookingServiceTest.java
C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\booking\BookingControllerTest.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\user\UserRepository.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\user\User.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\user\Role.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\seed\SeedData.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\room\RoomRepository.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\room\Room.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\daygrid\DayGridController.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\BookingApplication.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\BookingRefusedException.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\BookingController.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\Booking.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\BookingService.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\BookingRules.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\BookingRepository.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\ConflictException.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\CancellationRefusedException.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\NotOwningUserException.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\MyBookingsController.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\RestrictedRoomRefusedException.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\SlotRepository.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\Slot.java
C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\RestrictedRoomRule.java

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0022-seed-once-when-empty.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0022-seed-once-when-empty.md, lines 1-7
1: # Seed data fills Users and Rooms only when their tables are empty
2: 
3: On startup, if the User table is empty the app inserts a small fixed cast covering both Roles, and if the Room table is empty it inserts a small fixed list including at least one Restricted Room. A restart never duplicates or overwrites anything, and there is no screen for maintaining either. This supersedes ADR-0009.
4: 
5: Considered options: `data.sql` on every startup (rejected: with H2 in file mode the script runs on every boot, so plain inserts either duplicate rows or fail on the Room name's unique constraint — a failure that appears only on the second start); hard-coding both lists in Java (rejected: Bookings reference persisted Rooms and Users); seeding Users in code and Rooms in `data.sql` (rejected: two mechanisms, one of them carrying the restart trap).
6: 
7: Consequences: the seed is authoritative only for a fresh database. Editing it later does not update an existing install; changing the cast of Users or the set of Rooms means resetting the database, which loses Bookings. That is documented rather than hidden.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0023-restricted-rooms-staff-only.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0023-restricted-rooms-staff-only.md, lines 1-5
1: # Restricted Rooms are Staff-only
2: 
3: A Room is either open to every User or Restricted, and only a User with the Staff Role may book a Restricted Room. Students see a Restricted Room on the Day grid but cannot book it. This supersedes ADR-0003, which allowed Staff and Admin.
4: 
5: The restriction is still a property of the Room and the only thing that makes it special. Considered options: a per-Room set of allowed Roles (still rejected: flexibility nothing asks for, with no screen to maintain it); Student requests with Staff approval (still rejected: a second workflow with pending states, and a queue nobody owns); a rule shown but not enforced (still rejected: the app would advertise a restriction it does not keep). With only two Roles, the permission check remains one predicate.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0017-grid-first-booking-flow.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0017-grid-first-booking-flow.md, lines 1-5
1: # The day grid is the home page, and booking starts from a free Slot
2: 
3: The home page is today's Day grid. Arrows move one day at a time, a free Slot links to a booking form prefilled with that Room, date and start, and the end is chosen from the Slots that remain free consecutively. The flow needs no JavaScript.
4: 
5: Considered options: drag-to-select on the grid (rejected: better with a mouse and worse with a keyboard or a phone, and it hides the booking rules in drag mechanics); the booking form as home with the grid elsewhere (rejected: it is what the warm-up did, and it is why nothing showed what was free); a week timetable with booking modals (rejected: more surface to build, and a modal hides the confirmation step). Prefilling also removes the "end before start" error instead of merely reporting it. The cost is a round trip to the form, which is the confirmation step a Booking should have anyway.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0020-building-hours-every-day.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\adr\0020-building-hours-every-day.md, lines 1-7
1: # Building hours apply on every day
2: 
3: > Terminology: written before ADR-0021; the rejected option now reads "a maintained closure calendar" rather than an Admin surface. The decision is unchanged.
4: 
5: A date is bookable from 08:00 to 20:00 whether it is a Monday, a Saturday or a public holiday. There is no closure calendar and no per-day variation.
6: 
7: Considered options: weekdays only (rejected: it makes two days out of seven unbookable for no stated reason, and weekends are when students want rooms); a maintained closure calendar (rejected: another maintenance surface and a second answer to "why can't I book?", for a requirement the brief does not state); per-day Building hours (rejected: same problem, more configuration). A reader who wonders why Christmas is bookable should read this as a deliberate scope limit: closures are a future feature, not an oversight.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\agents\\domain.md"
}
```

Read file C:\Users\Said\campus-room-booking\docs\agents\domain.md, lines 1-51
1: # Domain Docs
2: 
3: How the engineering skills should consume this repo's domain documentation when exploring the codebase.
4: 
5: ## Before exploring, read these
6: 
7: - **`GLOSSARY.md`** at the repo root, or
8: - **`GLOSSARY-MAP.md`** at the repo root if it exists: it points at one `GLOSSARY.md` per context. Read each one relevant to the topic.
9: - **`docs/adr/`**: read ADRs that touch the area you're about to work in. In multi-context repos, also check `src/<context>/docs/adr/` for context-scoped decisions.
10: 
11: If any of these files don't exist, **proceed silently**. Don't flag their absence; don't suggest creating them upfront. The `/domain-modeling` skill (reached via `/grill-with-docs` and `/improve-codebase-architecture`) creates them lazily when terms or decisions actually get resolved.
12: 
13: ## File structure
14: 
15: Single-context repo (most repos):
16: 
17: ```
18: /
19: ├── GLOSSARY.md
20: ├── docs/adr/
21: │   ├── 0001-event-sourced-orders.md
22: │   └── 0002-postgres-for-write-model.md
23: └── src/
24: ```
25: 
26: Multi-context repo (presence of `GLOSSARY-MAP.md` at the root):
27: 
28: ```
29: /
30: ├── GLOSSARY-MAP.md
31: ├── docs/adr/                          ← system-wide decisions
32: └── src/
33:     ├── ordering/
34:     │   ├── GLOSSARY.md
35:     │   └── docs/adr/                  ← context-specific decisions
36:     └── billing/
37:         ├── GLOSSARY.md
38:         └── docs/adr/
39: ```
40: 
41: ## Use the glossary's vocabulary
42: 
43: When your output names a domain concept (in an issue title, a refactor proposal, a hypothesis, a test name), use the term as defined in `GLOSSARY.md`. Don't drift to synonyms the glossary explicitly avoids.
44: 
45: If the concept you need isn't in the glossary yet, that's a signal: either you're inventing language the project doesn't use (reconsider) or there's a real gap (note it for `/domain-modeling`).
46: 
47: ## Flag ADR conflicts
48: 
49: If your output contradicts an existing ADR, surface it explicitly rather than silently overriding:
50: 
51: > _Contradicts ADR-0007 (event-sourced orders), but worth reopening because…_

---

## Assistant

_Thinking:_

The grilling skill says work in rounds, ask the whole frontier in one round. But user specifically says "Ask one question at a time and recommend an answer each time." User instruction overrides skill's round format. So ask one question at a time, with recommended answer, wait for user. Also update GLOSSARY.md and write ADR for every decision (as decisions get settled). Don't write app code, don't create issues.

Need to formulate the first frontier question. Change request: "Some people book many rooms in advance and keep them, so others cannot get a room. We would like to limit how many bookings one person can hold at the same time."

Key design decisions/design tree:
- What counts toward the limit? Active Bookings only (not cancelled). Does a Booking count while ongoing/completed? "at the same time" ambiguous: cap total concurrent active bookings? Cap total active bookings overall? Cap overlapping simultaneous bookings? Cap bookings per horizon? The wording "hold at the same time" likely means concurrent Active Bookings (i.e., how many Active Bookings one User holds at once), not overlapping in time (because ADR-0007 explicitly allows one User to hold two different Rooms in the same Slot!). Important tension: ADR-0007 says "One User may hold two different Rooms in the same Slot" with rationale legitimate cases such as booking for two groups. The change request wants to limit how many bookings one person can hold at the same time — likely a count cap on Active Bookings (in the future?), not overlap. Need grill on meaning.

- What is the limit number? Could be a fixed cap, per-Role (Student/Staff), derived from hours? Maybe 5? Consider max booking 3h each, building hours 12h/day, horizon 14 days? Could be "3 active bookings"? Need recommendation.

- Scope of "hold": Active Bookings whose slots are in the future vs any active booking not yet started vs all including past? Past bookings are active but already ended—should not count toward "hold". Cancellation removes from count. Do bookings in progress count? Hmm.

- Count by Booking count or total Slot-hours? Request says "how many bookings", so count Bookings.

- Enforcement point/race condition: must be enforced atomically? Like ADR-0007, database must enforce conflict; should limit also be atomic? With H2 and JPA maybe row lock/pessimistic lock on user. Need decision and ADR.

- Error/UX: when at limit, what does user see? Booking form blocked, message? Should the day grid still show free slots? Probably refuse booking with clear message. Existing patterns.

- Does limit apply equally to all Roles? Recommendation: yes, one rule for every User (consistent with ADR-0004 "rules hold for every Role"). Or Staff higher? Need decision.

- Interaction with ADR-0007: one User may hold two different Rooms in same Slot — does the new cap keep that allowance (just capped total count), or does it change to no overlapping bookings? This is a fundamental one. Change request says "limit how many bookings one person can hold at the same time", not "cannot hold overlapping bookings." Recommendation: keep ADR-0007's allowance, add a cap on Active Bookings; no overlap ban. But "at the same time" could be interpreted as concurrent in time. Let me carefully think: "Some people book many rooms in advance and keep them, so others cannot get a room. We would like to limit how many bookings one person can hold at the same time." "hold at the same time" in plain English likely means "currently hold" (simultaneously have), not necessarily overlapping time slots. The problem is hoarding many rooms in advance; limiting total number of active future bookings addresses it. Overlap cap wouldn't address hoarding across different days. So recommendation: cap the number of Active Bookings a User holds (each Booking counts once regardless of length), keeping overlap allowance from ADR-0007.

- What about existing data with users over limit? Seed data fresh. If limit introduced, existing active bookings could exceed limit; recommendation: grandfather existing bookings; only new bookings refused, no automatic cancellation. Could be relevant.

- Is limit configurable? Maybe constant in code vs config. ADR-0004 exact numbers easy to tune; probably fixed constant, no admin screen (out of scope). Could mention in ADR.

- Glossary terms: new term "Booking Limit" or "Booking Cap"? Need to decide naming. Domain docs say use glossary vocabulary. Maybe "Booking Limit": maximum number of Active Bookings one User may hold. And maybe "Held Booking" or something. We can propose glossary update once terminology decision reached.

First question should be most fundamental: what does the limit count? I think the first question is the core definition: whether limit applies to count of Active Bookings a User holds (not overlapping time). But maybe even more fundamental is exact cap number? Design tree root could be "What does 'how many bookings one person can hold at the same time' mean?" This determines semantics. Recommendation: count of Active Bookings that have not ended (upcoming/in-progress), one per Booking regardless of duration; keep ADR-0007 allowance for overlapping different Rooms.

Need to make it one question, yes/no accepts recommendation. Format from grilling:
❓ **Q1** - **<question title>**: body
➡️ recommendation

Need maybe first inspect BookingService etc. Facts are my job. Let's read BookingService, BookingRules, Booking, Slot, maybe BookingController to understand current rules and error UI. This informs recommendation.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\java\\edu\\campus\\booking\\booking\\BookingService.java"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\BookingService.java, lines 1-65
1: package edu.campus.booking.booking;
2: 
3: import java.time.LocalDate;
4: import java.time.LocalTime;
5: 
6: import org.springframework.dao.DataIntegrityViolationException;
7: import org.springframework.stereotype.Service;
8: import org.springframework.transaction.annotation.Transactional;
9: 
10: import edu.campus.booking.room.Room;
11: import edu.campus.booking.user.User;
12: 
13: @Service
14: public class BookingService {
15: 
16: 	static final String CONFLICT_MESSAGE =
17: 			"That Room is no longer free for one of those Slots. Choose another end.";
18: 	static final String NOT_OWNING_USER_MESSAGE = "You can cancel only your own Booking.";
19: 	static final String ALREADY_STARTED_MESSAGE =
20: 			"A Booking cannot be cancelled once its first Slot has started.";
21: 	static final String ALREADY_CANCELLED_MESSAGE = "This Booking is already cancelled.";
22: 
23: 	private final BookingRepository bookings;
24: 	private final SlotRepository slots;
25: 	private final BookingRules rules;
26: 
27: 	public BookingService(BookingRepository bookings, SlotRepository slots, BookingRules rules) {
28: 		this.bookings = bookings;
29: 		this.slots = slots;
30: 		this.rules = rules;
31: 	}
32: 
33: 	@Transactional
34: 	public Booking book(User user, Room room, LocalDate date, LocalTime start, LocalTime end) {
35: 		rules.checkRange(date, start, end);
36: 		try {
37: 			Booking booking = bookings.save(new Booking(user, room, date, start, end));
38: 			for (LocalTime slot = start; slot.isBefore(end); slot = slot.plusMinutes(30)) {
39: 				slots.save(new Slot(booking, room, date, slot));
40: 			}
41: 			slots.flush();
42: 			return booking;
43: 		}
44: 		catch (DataIntegrityViolationException ex) {
45: 			throw new ConflictException(CONFLICT_MESSAGE);
46: 		}
47: 	}
48: 
49: 	@Transactional
50: 	public void cancel(Booking booking, User user) {
51: 		if (!booking.getUser().getId().equals(user.getId())) {
52: 			throw new NotOwningUserException(NOT_OWNING_USER_MESSAGE);
53: 		}
54: 		if (booking.isCancelled()) {
55: 			throw new CancellationRefusedException(ALREADY_CANCELLED_MESSAGE);
56: 		}
57: 		if (rules.hasStarted(booking.getDate(), booking.getStart())) {
58: 			throw new CancellationRefusedException(ALREADY_STARTED_MESSAGE);
59: 		}
60: 		booking.cancel();
61: 		bookings.save(booking);
62: 		slots.deleteByBooking(booking);
63: 	}
64: 
65: }

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\java\\edu\\campus\\booking\\booking\\BookingRules.java"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\BookingRules.java, lines 1-88
1: package edu.campus.booking.booking;
2: 
3: import java.time.Clock;
4: import java.time.Duration;
5: import java.time.LocalDate;
6: import java.time.LocalDateTime;
7: import java.time.LocalTime;
8: 
9: import org.springframework.stereotype.Component;
10: 
11: @Component
12: public class BookingRules {
13: 
14: 	public static final int BOOKING_HORIZON_DAYS = 14;
15: 	public static final int MAX_BOOKING_MINUTES = 180;
16: 	public static final LocalTime BUILDING_HOURS_START = LocalTime.of(8, 0);
17: 	public static final LocalTime BUILDING_HOURS_END = LocalTime.of(20, 0);
18: 	static final String DATE_OUTSIDE_HORIZON =
19: 			"Choose a date inside the Booking horizon, from today to 14 days ahead.";
20: 	static final String START_BEFORE_NOW = "Choose a start that is not before the current moment.";
21: 	static final String OUTSIDE_BUILDING_HOURS =
22: 			"Choose a start and end inside Building hours, 08:00 to 20:00.";
23: 	static final String TOO_LONG = "A Booking may cover at most three hours.";
24: 	static final String NOT_ON_SLOT_BOUNDARY = "Choose a start and end on a Slot boundary.";
25: 	static final String END_NOT_AFTER_START = "Choose an end after the start.";
26: 
27: 	private final Clock clock;
28: 
29: 	public BookingRules(Clock clock) {
30: 		this.clock = clock;
31: 	}
32: 
33: 	public LocalDate today() {
34: 		return LocalDate.now(clock);
35: 	}
36: 
37: 	public LocalDate horizonEnd() {
38: 		return today().plusDays(BOOKING_HORIZON_DAYS);
39: 	}
40: 
41: 	public boolean isInsideHorizon(LocalDate date) {
42: 		return !date.isBefore(today()) && !date.isAfter(horizonEnd());
43: 	}
44: 
45: 	public void checkDate(LocalDate date) {
46: 		if (!isInsideHorizon(date)) {
47: 			throw new BookingRefusedException(DATE_OUTSIDE_HORIZON);
48: 		}
49: 	}
50: 
51: 	public void checkStart(LocalDate date, LocalTime start) {
52: 		checkDate(date);
53: 		if (hasStarted(date, start)) {
54: 			throw new BookingRefusedException(START_BEFORE_NOW);
55: 		}
56: 		if (!isOnSlotBoundary(start)) {
57: 			throw new BookingRefusedException(NOT_ON_SLOT_BOUNDARY);
58: 		}
59: 		if (start.isBefore(BUILDING_HOURS_START) || !start.isBefore(BUILDING_HOURS_END)) {
60: 			throw new BookingRefusedException(OUTSIDE_BUILDING_HOURS);
61: 		}
62: 	}
63: 
64: 	public void checkRange(LocalDate date, LocalTime start, LocalTime end) {
65: 		checkStart(date, start);
66: 		if (!isOnSlotBoundary(end)) {
67: 			throw new BookingRefusedException(NOT_ON_SLOT_BOUNDARY);
68: 		}
69: 		if (!end.isAfter(start)) {
70: 			throw new BookingRefusedException(END_NOT_AFTER_START);
71: 		}
72: 		if (end.isAfter(BUILDING_HOURS_END)) {
73: 			throw new BookingRefusedException(OUTSIDE_BUILDING_HOURS);
74: 		}
75: 		if (Duration.between(start, end).toMinutes() > MAX_BOOKING_MINUTES) {
76: 			throw new BookingRefusedException(TOO_LONG);
77: 		}
78: 	}
79: 
80: 	private boolean isOnSlotBoundary(LocalTime time) {
81: 		return time.getMinute() % 30 == 0 && time.getSecond() == 0 && time.getNano() == 0;
82: 	}
83: 
84: 	public boolean hasStarted(LocalDate date, LocalTime slot) {
85: 		return LocalDateTime.of(date, slot).isBefore(LocalDateTime.now(clock));
86: 	}
87: 
88: }

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\java\\edu\\campus\\booking\\booking\\Booking.java"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\Booking.java, lines 1-86
1: package edu.campus.booking.booking;
2: 
3: import java.time.LocalDate;
4: import java.time.LocalTime;
5: 
6: import edu.campus.booking.room.Room;
7: import edu.campus.booking.user.User;
8: import jakarta.persistence.Column;
9: import jakarta.persistence.Entity;
10: import jakarta.persistence.GeneratedValue;
11: import jakarta.persistence.GenerationType;
12: import jakarta.persistence.Id;
13: import jakarta.persistence.JoinColumn;
14: import jakarta.persistence.ManyToOne;
15: 
16: @Entity
17: public class Booking {
18: 
19: 	@Id
20: 	@GeneratedValue(strategy = GenerationType.IDENTITY)
21: 	private Long id;
22: 
23: 	@ManyToOne(optional = false)
24: 	@JoinColumn(name = "user_id", nullable = false)
25: 	private User user;
26: 
27: 	@ManyToOne(optional = false)
28: 	@JoinColumn(name = "room_id", nullable = false)
29: 	private Room room;
30: 
31: 	@Column(nullable = false)
32: 	private LocalDate date;
33: 
34: 	@Column(name = "start_time", nullable = false)
35: 	private LocalTime start;
36: 
37: 	@Column(name = "end_time", nullable = false)
38: 	private LocalTime end;
39: 
40: 	@Column(nullable = false, columnDefinition = "boolean default false")
41: 	private boolean cancelled;
42: 
43: 	protected Booking() {
44: 	}
45: 
46: 	public Booking(User user, Room room, LocalDate date, LocalTime start, LocalTime end) {
47: 		this.user = user;
48: 		this.room = room;
49: 		this.date = date;
50: 		this.start = start;
51: 		this.end = end;
52: 	}
53: 
54: 	public Long getId() {
55: 		return id;
56: 	}
57: 
58: 	public User getUser() {
59: 		return user;
60: 	}
61: 
62: 	public Room getRoom() {
63: 		return room;
64: 	}
65: 
66: 	public LocalDate getDate() {
67: 		return date;
68: 	}
69: 
70: 	public LocalTime getStart() {
71: 		return start;
72: 	}
73: 
74: 	public LocalTime getEnd() {
75: 		return end;
76: 	}
77: 
78: 	public boolean isCancelled() {
79: 		return cancelled;
80: 	}
81: 
82: 	public void cancel() {
83: 		this.cancelled = true;
84: 	}
85: 
86: }

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\java\\edu\\campus\\booking\\booking\\BookingController.java"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\BookingController.java, lines 1-237
1: package edu.campus.booking.booking;
2: 
3: import java.time.Duration;
4: import java.time.LocalDate;
5: import java.time.LocalTime;
6: import java.time.format.DateTimeFormatter;
7: import java.util.ArrayList;
8: import java.util.List;
9: import java.util.Locale;
10: import java.util.Set;
11: import java.util.stream.Collectors;
12: 
13: import org.springframework.data.domain.Sort;
14: import org.springframework.http.HttpStatus;
15: import org.springframework.stereotype.Controller;
16: import org.springframework.ui.Model;
17: import org.springframework.web.bind.annotation.GetMapping;
18: import org.springframework.web.bind.annotation.PathVariable;
19: import org.springframework.web.bind.annotation.PostMapping;
20: import org.springframework.web.bind.annotation.RequestParam;
21: import org.springframework.web.server.ResponseStatusException;
22: 
23: import edu.campus.booking.room.Room;
24: import edu.campus.booking.room.RoomRepository;
25: import edu.campus.booking.user.User;
26: import edu.campus.booking.user.UserRepository;
27: import jakarta.servlet.http.HttpServletResponse;
28: import jakarta.servlet.http.HttpSession;
29: 
30: @Controller
31: public class BookingController {
32: 
33: 	private static final String CURRENT_USER_ID = "currentUserId";
34: 	private static final DateTimeFormatter DATE_LABEL = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",
35: 			Locale.ENGLISH);
36: 
37: 	private final UserRepository users;
38: 	private final RoomRepository rooms;
39: 	private final BookingRepository bookings;
40: 	private final SlotRepository slots;
41: 	private final BookingService bookingService;
42: 	private final BookingRules bookingRules;
43: 	private final RestrictedRoomRule restrictedRoomRule;
44: 
45: 	public BookingController(UserRepository users, RoomRepository rooms, BookingRepository bookings,
46: 			SlotRepository slots, BookingService bookingService, BookingRules bookingRules,
47: 			RestrictedRoomRule restrictedRoomRule) {
48: 		this.users = users;
49: 		this.rooms = rooms;
50: 		this.bookings = bookings;
51: 		this.slots = slots;
52: 		this.bookingService = bookingService;
53: 		this.bookingRules = bookingRules;
54: 		this.restrictedRoomRule = restrictedRoomRule;
55: 	}
56: 
57: 	@GetMapping("/bookings/new")
58: 	public String form(@RequestParam Long roomId, @RequestParam LocalDate date, @RequestParam LocalTime start,
59: 			Model model, HttpSession session, HttpServletResponse response) {
60: 		User currentUser = currentUser(session);
61: 		if (currentUser == null) {
62: 			return "redirect:/";
63: 		}
64: 		Room room = rooms.findById(roomId)
65: 				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
66: 
67: 		try {
68: 			restrictedRoomRule.check(currentUser, room);
69: 		}
70: 		catch (RestrictedRoomRefusedException ex) {
71: 			response.setStatus(HttpStatus.FORBIDDEN.value());
72: 			return formView(room, date, start, ex.getMessage(), false, currentUser, model);
73: 		}
74: 
75: 		String error = null;
76: 		boolean canBook = true;
77: 		try {
78: 			bookingRules.checkStart(date, start);
79: 		}
80: 		catch (BookingRefusedException ex) {
81: 			response.setStatus(HttpStatus.BAD_REQUEST.value());
82: 			error = ex.getMessage();
83: 			canBook = false;
84: 		}
85: 
86: 		return formView(room, date, start, error, canBook, currentUser, model);
87: 	}
88: 
89: 	@GetMapping("/bookings/{id}")
90: 	public String confirmation(@PathVariable Long id, Model model, HttpSession session) {
91: 		User currentUser = currentUser(session);
92: 		if (currentUser == null) {
93: 			return "redirect:/";
94: 		}
95: 		Booking booking = bookings.findById(id)
96: 				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
97: 		return confirmationView(booking, currentUser, null, model);
98: 	}
99: 
100: 	@PostMapping("/bookings/{id}/cancellation")
101: 	public String cancel(@PathVariable Long id, HttpSession session, Model model, HttpServletResponse response) {
102: 		User currentUser = currentUser(session);
103: 		if (currentUser == null) {
104: 			return "redirect:/";
105: 		}
106: 		Booking booking = bookings.findById(id)
107: 				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
108: 		try {
109: 			bookingService.cancel(booking, currentUser);
110: 		}
111: 		catch (NotOwningUserException ex) {
112: 			response.setStatus(HttpStatus.FORBIDDEN.value());
113: 			return confirmationView(booking, currentUser, ex.getMessage(), model);
114: 		}
115: 		catch (CancellationRefusedException ex) {
116: 			response.setStatus(HttpStatus.CONFLICT.value());
117: 			return confirmationView(booking, currentUser, ex.getMessage(), model);
118: 		}
119: 		return "redirect:/bookings/" + booking.getId();
120: 	}
121: 
122: 	@PostMapping("/bookings")
123: 	public String book(@RequestParam Long roomId, @RequestParam LocalDate date, @RequestParam LocalTime start,
124: 			@RequestParam LocalTime end, HttpSession session, Model model, HttpServletResponse response) {
125: 		User currentUser = currentUser(session);
126: 		if (currentUser == null) {
127: 			return "redirect:/";
128: 		}
129: 		Room room = rooms.findById(roomId)
130: 				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
131: 
132: 		try {
133: 			restrictedRoomRule.check(currentUser, room);
134: 		}
135: 		catch (RestrictedRoomRefusedException ex) {
136: 			response.setStatus(HttpStatus.FORBIDDEN.value());
137: 			return formView(room, date, start, ex.getMessage(), false, currentUser, model);
138: 		}
139: 
140: 		try {
141: 			bookingRules.checkRange(date, start, end);
142: 		}
143: 		catch (BookingRefusedException ex) {
144: 			response.setStatus(HttpStatus.BAD_REQUEST.value());
145: 			return formView(room, date, start, ex.getMessage(), canStart(date, start), currentUser, model);
146: 		}
147: 
148: 		if (!endOptions(room, date, start).contains(end)) {
149: 			response.setStatus(HttpStatus.BAD_REQUEST.value());
150: 			return formView(room, date, start,
151: 					"Choose an end from the Free Slots that follow the start Slot.", true, currentUser, model);
152: 		}
153: 
154: 		try {
155: 			Booking booking = bookingService.book(currentUser, room, date, start, end);
156: 			return "redirect:/bookings/" + booking.getId();
157: 		}
158: 		catch (ConflictException ex) {
159: 			response.setStatus(HttpStatus.CONFLICT.value());
160: 			return formView(room, date, start, ex.getMessage(), true, currentUser, model);
161: 		}
162: 	}
163: 
164: 	private User currentUser(HttpSession session) {
165: 		Long currentUserId = (Long) session.getAttribute(CURRENT_USER_ID);
166: 		return currentUserId == null ? null : users.findById(currentUserId).orElse(null);
167: 	}
168: 
169: 	private boolean canCancel(Booking booking, User currentUser) {
170: 		return booking.getUser().getId().equals(currentUser.getId())
171: 				&& !booking.isCancelled()
172: 				&& !bookingRules.hasStarted(booking.getDate(), booking.getStart());
173: 	}
174: 
175: 	private String confirmationView(Booking booking, User currentUser, String error, Model model) {
176: 		addCommonAttributes(model, currentUser);
177: 		model.addAttribute("booking", booking);
178: 		model.addAttribute("dateLabel", booking.getDate().format(DATE_LABEL));
179: 		model.addAttribute("canCancel", canCancel(booking, currentUser));
180: 		model.addAttribute("error", error);
181: 		return "booking/confirmation";
182: 	}
183: 
184: 	private String formView(Room room, LocalDate date, LocalTime start, String error, boolean canBook,
185: 			User currentUser, Model model) {
186: 		addCommonAttributes(model, currentUser);
187: 		model.addAttribute("room", room);
188: 		model.addAttribute("date", date);
189: 		model.addAttribute("dateLabel", date.format(DATE_LABEL));
190: 		model.addAttribute("start", start);
191: 		model.addAttribute("endOptions", endOptions(room, date, start));
192: 		model.addAttribute("error", error);
193: 		model.addAttribute("canBook", canBook);
194: 		return "booking/form";
195: 	}
196: 
197: 	private boolean canStart(LocalDate date, LocalTime start) {
198: 		try {
199: 			bookingRules.checkStart(date, start);
200: 			return true;
201: 		}
202: 		catch (BookingRefusedException ex) {
203: 			return false;
204: 		}
205: 	}
206: 
207: 	private void addCommonAttributes(Model model, User currentUser) {
208: 		model.addAttribute("users", users.findAll(Sort.by("displayName")));
209: 		model.addAttribute("currentUser", currentUser);
210: 	}
211: 
212: 	private List<LocalTime> endOptions(Room room, LocalDate date, LocalTime start) {
213: 		Set<LocalTime> held = slots.findByRoomAndDate(room, date).stream()
214: 				.map(Slot::getStart)
215: 				.collect(Collectors.toSet());
216: 		List<LocalTime> ends = new ArrayList<>();
217: 		if (!isSlotStart(start)) {
218: 			return ends;
219: 		}
220: 		for (LocalTime slot = start; slot.isBefore(BookingRules.BUILDING_HOURS_END) && !held.contains(slot);
221: 				slot = slot.plusMinutes(30)) {
222: 			LocalTime end = slot.plusMinutes(30);
223: 			if (Duration.between(start, end).toMinutes() > BookingRules.MAX_BOOKING_MINUTES) {
224: 				break;
225: 			}
226: 			ends.add(end);
227: 		}
228: 		return ends;
229: 	}
230: 
231: 	private boolean isSlotStart(LocalTime time) {
232: 		return !time.isBefore(BookingRules.BUILDING_HOURS_START)
233: 				&& time.isBefore(BookingRules.BUILDING_HOURS_END)
234: 				&& time.getMinute() % 30 == 0 && time.getSecond() == 0 && time.getNano() == 0;
235: 	}
236: 
237: }

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\java\\edu\\campus\\booking\\booking\\BookingRepository.java"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\BookingRepository.java, lines 1-13
1: package edu.campus.booking.booking;
2: 
3: import java.util.List;
4: 
5: import org.springframework.data.jpa.repository.JpaRepository;
6: 
7: import edu.campus.booking.user.User;
8: 
9: public interface BookingRepository extends JpaRepository<Booking, Long> {
10: 
11: 	List<Booking> findByUser(User user);
12: 
13: }

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\java\\edu\\campus\\booking\\seed\\SeedData.java"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\seed\SeedData.java, lines 1-49
1: package edu.campus.booking.seed;
2: 
3: import java.util.List;
4: 
5: import org.springframework.boot.ApplicationArguments;
6: import org.springframework.boot.ApplicationRunner;
7: import org.springframework.stereotype.Component;
8: import org.springframework.transaction.annotation.Transactional;
9: 
10: import edu.campus.booking.room.Room;
11: import edu.campus.booking.room.RoomRepository;
12: import edu.campus.booking.user.Role;
13: import edu.campus.booking.user.User;
14: import edu.campus.booking.user.UserRepository;
15: 
16: @Component
17: public class SeedData implements ApplicationRunner {
18: 
19: 	private final UserRepository users;
20: 	private final RoomRepository rooms;
21: 
22: 	public SeedData(UserRepository users, RoomRepository rooms) {
23: 		this.users = users;
24: 		this.rooms = rooms;
25: 	}
26: 
27: 	@Override
28: 	@Transactional
29: 	public void run(ApplicationArguments args) {
30: 		seed();
31: 	}
32: 
33: 	@Transactional
34: 	public void seed() {
35: 		if (users.count() == 0) {
36: 			users.saveAll(List.of(
37: 					new User("Amina El Idrissi", Role.STUDENT),
38: 					new User("Youssef Benali", Role.STUDENT),
39: 					new User("Claire Martin", Role.STAFF)));
40: 		}
41: 		if (rooms.count() == 0) {
42: 			rooms.saveAll(List.of(
43: 					new Room("Ada Lovelace 101", 30, false),
44: 					new Room("Turing 201", 24, false),
45: 					new Room("Hopper 303", 12, true)));
46: 		}
47: 	}
48: 
49: }

---

## Assistant

_Thinking:_

Now formulate Q1. One question at a time. Need recommendations. First fundamental decision: what does "how many bookings one person can hold at the same time" count? I'll frame options:
- Cap total number of un-cancelled, not-yet-ended Bookings the User holds (regardless of whether they overlap in time).
- Cap only overlapping Bookings (would contradict ADR-0007 and not stop scatter across days).
- Cap total bookings including past/cancelled (bad).
Recommendation: Count Active Bookings whose last Slot has not ended; each Booking counts once regardless of length; cancelled bookings don't count. Keeps ADR-0007's allowance for two different Rooms in same Slot; only fixes hoarding volume.

Wait, should "in progress" bookings count? If a booking is ongoing, user can't cancel it; it's still held. Need define. Maybe "Active Booking whose last Slot is still in the future" (upcoming or in progress). At what point does it stop counting? Probably when its last Slot ends (or first Slot starts?). If a user has a booking from 09:00-11:00, at 10:00 it's in progress; does it count? They hold the room. For hoarding, only future slots matter. Simpler: count active bookings whose end is after now. We can ask more granular later or include in Q1 definition. Keep Q1 about the core semantics, mention counting active not-yet-ended bookings. The user could answer yes or adjust.

Let's ask Q1.

❓ **Q1** - **What does the limit count?**: Should the new rule cap the *total number of Active Bookings a User holds that have not yet ended* — each Booking counting once no matter how many Slots it covers — rather than only Bookings that overlap in time? This would keep ADR-0007's allowance for one User to hold two different Rooms in the same Slot, and stop the actual hoarding pattern: many Bookings scattered across days.

➡️ Yes — count every Active Booking whose last Slot has not ended, one per Booking, regardless of length. Cancelled Bookings and Bookings that have already ended do not count.

---

## User

Yes, count per Booking, one each, regardless of length. Cancelled Bookings do not count. Keep ADR-0007. One change: count only Active Bookings whose first Slot has not started, the same boundary as Upcoming on My Bookings and as Cancellation, so a Booking in Past never counts.

---

## Assistant

_Thinking:_

User settled Q1 with modification: count only Active Bookings whose first Slot has not started (same boundary as Upcoming on My Bookings and Cancellation). So a Booking in Past never counts. Need update glossary? We're supposed to update GLOSSARY.md and write an ADR for every decision. But should we wait until all decisions settled to write? The user said "Update GLOSSARY.md and write an ADR for every decision." Likely write as we go or at end. Skill says don't act on it until user confirms shared understanding. But requirement to update docs/ADRs as decisions settle. We can record the decision now perhaps, or wait until end. Better to accumulate and write docs at end after shared understanding? User explicitly asks update GLOSSARY and write ADR for every decision, and "Do not act on it until the user confirms you have reached a shared understanding." So don't write yet? Hmm the session is done when frontier empty; "Do not act on it until the user confirms you have reached a shared understanding." That means at end ask confirmation then update docs. But perhaps they expect incremental docs. We'll hold until confirmation at end to avoid premature edits. Though we could note decisions and eventually write. Continue grilling.

Now next frontier question: the exact limit number. Need recommend a number. Consider Building hours 12h/day, max 3h per booking, horizon 14 days. Existing problem "some people book many rooms in advance and keep them". A cap perhaps 5 upcoming Active Bookings? Or 3? Need reason. Maybe per-user cap of 5 upcoming Active Bookings. Let's think of fairness: small cast 3 users, 3 rooms, 14 days. A student might legitimately book a few sessions per week. A fixed cap of 5 active upcoming bookings seems reasonable. Maybe 4? The change request says "limit how many bookings one person can hold at the same time." Could derive from "how many" and existing limits. We can ask exact number and whether per Role. Recommendation maybe 5 for every User regardless of Role, fixed constant. Could split Role question into separate question if dependent? Exact number and same for all Roles can be one question, but better one question at a time. The number is the next decision. Whether same for both roles is separate but may be part. The skill says ask frontier decisions; user wants one question at a time. So ask limit number, recommend 5 upfront Active Bookings per User. Include whether same for every Role in recommendation, if they disagree they'll say.

Is there an argument for value? Max booking 3h; building hours 12h; horizon 14 days. 5 bookings is enough for a few classes/meetings, prevents someone monopolizing 3 rooms across many slots. Could say easy to tune later like ADR-0004. Maybe 3? Let's think: the current app has 3 users, 3 rooms. Limit 5 per user means all users could hold 15 across 14*24=336 slots; not too restrictive. Change request likely expects a concrete small number. ADR-0004 caps booking length at 3h and horizon 14 days. A cap on number of bookings could be 5. I'll recommend 5 for all Users, including Staff.

Also potential alternative: limit by total hours instead of count, but request says how many bookings. Already decided count per Booking.

Ask Q2.

❓ **Q2** - **What is the limit?**: How many upcoming Active Bookings may one User hold at once? Should it be **5**, the same for every User regardless of Role, as a fixed rule alongside the existing 3-hour and 14-day limits?

➡️ Yes — cap at **5 upcoming Active Bookings per User**, applying equally to Students and Staff, as a fixed domain rule with no per-Role variation or configuration screen.

---

## User

Yes to the equal rule: same cap for every User regardless of Role, a fixed domain rule with no configuration screen, a named constant like the 3-hour and 14-day limits. But set the cap at 3, not 5, so it is easy to demonstrate and to test. Record in the ADR that per-Role caps and a configurable cap were rejected. 

---

## Assistant

_Thinking:_

Settled: cap 3, same for every User regardless of Role, fixed domain rule, named constant, no config screen. ADR record rejected per-Role caps and configurable cap.

Next frontier question. What decisions remain?

Let's map design tree.

Root semantics settled:
- Count upcoming Active Bookings (first Slot not started), active = not cancelled, one per booking, cancelled don't count, past don't count, keep ADR-0007.
- Limit 3, same all Roles, fixed constant.

Next decisions:
1. Enforcement & concurrency: Should the cap be enforced atomically so two simultaneous requests cannot both pass and create 4th? How? ADR-0007 says conflict enforced atomically by database. For per-user count cap, typical approach is lock the user row (pessimistic write lock) when booking / check count within transaction. Or database constraint? Could use optimistic locking on user with @Version? H2/JPA. Need decide architectural mechanism and record ADR. Recommendation: enforce inside booking transaction with a pessimistic lock on the owning User row, count upcoming active bookings then insert; service check alone would race. Should we ask user? Yes decision. But perhaps before mechanism, ask UX/refusal behavior and boundary checks. Also whether Booking creation via service is only path. The design tree frontier includes multiple independent questions: 
   - What happens when at limit: refuse new Booking with clear message; does booking form pre-check/disable or only on submit? How does Day grid behave? Should grid still show Free Slots and link to form? Recommendation: refuse at booking form/submit with clear message; grid unchanged (still shows free slots; the limit is per user not room availability). Maybe show remaining allowance on My Bookings or form? Need ask.
   - Where is the limit checked (GET form vs POST book) and what status code/message? Existing pattern checks rules in controller and service. Need recommend: check in BookingRules or new UserBookingLimit rule in service? Could ask UX-level: When at cap, the form should show clear refusal and not allow submission; maybe check on GET /bookings/new and POST /bookings both, with 400 or 403/409. Existing BookingRefusedException -> 400 BAD_REQUEST. A capped booking is a domain rule refusal. Recommend 400 with message "You can hold at most 3 upcoming Bookings. Cancel one before booking another." And block form? We can discuss.

   - Does limit apply to booking creation only, no retroactive action on existing bookings? If existing data already over cap, new bookings refused, existing kept; no auto-cancel. Recommendation yes grandfather. Could ask.
   - Glossary term naming: "Upcoming Booking" perhaps already used on My Bookings. The user mentioned "same boundary as Upcoming on My Bookings and as Cancellation, so a Booking in Past never counts." Let me inspect MyBookingsController and templates for existing glossary/terms "Upcoming" and "Past". Glossary doesn't define Upcoming/Past. Maybe need add terms for Upcoming Booking / Past Booking? Let's check code. Also what term for limit: "Booking Limit"? Need decide glossary additions. We should ask user about naming, maybe later.
   - What about switching users? Since switcher isn't security boundary, limit per User model property; current user chosen. Not much decision.
   - Cancellation frees a slot in the cap: after cancelling, can book again. Implied by cancelled don't count. No need ask? Could mention.
   - Does a new Booking count immediately? Yes it becomes Active upcoming. Atomic check ensures max 3.
   - Should My Bookings show count/limit? Might be nice but scope? Need ask whether any UI beyond refusal. Recommendation minimal: show refusal message on booking form; no new dashboard counter. Could ask.
   - Should the limit be exposed in glossary as "Booking Limit" / "Upcoming Booking"? Need ask naming.
   - Is the change request a new ADR number 0025? Supersede anything? ADR-0004 booking limits might be extended but not replaced; ADR-0007 stays unchanged. User says "If an existing ADR is replaced, mark it superseded, do not delete it." Our new ADR may amend ADR-0004? Not replace it, just add a cap. Could note in new ADR it builds on ADR-0004/0007. Maybe update ADR-0004? Better write new ADR 0025-booking-cap-per-user.md that adds cap. It doesn't supersede any existing ADR since 0004 still applies and 0007 kept. Maybe mention "does not supersede ADR-0004 or ADR-0007." Fine.

Let's inspect MyBookingsController for Upcoming/Past terminology and template.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\java\\edu\\campus\\booking\\booking\\MyBookingsController.java"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\java\edu\campus\booking\booking\MyBookingsController.java, lines 1-89
1: package edu.campus.booking.booking;
2: 
3: import java.time.format.DateTimeFormatter;
4: import java.util.Comparator;
5: import java.util.List;
6: import java.util.Locale;
7: 
8: import org.springframework.data.domain.Sort;
9: import org.springframework.stereotype.Controller;
10: import org.springframework.ui.Model;
11: import org.springframework.web.bind.annotation.GetMapping;
12: 
13: import edu.campus.booking.user.User;
14: import edu.campus.booking.user.UserRepository;
15: import jakarta.servlet.http.HttpSession;
16: 
17: @Controller
18: public class MyBookingsController {
19: 
20: 	static final String CURRENT_USER_ID = "currentUserId";
21: 
22: 	private static final DateTimeFormatter DATE_LABEL = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",
23: 			Locale.ENGLISH);
24: 
25: 	private static final Comparator<Booking> CHRONOLOGICAL = Comparator.comparing(Booking::getDate)
26: 			.thenComparing(Booking::getStart);
27: 
28: 	private final UserRepository users;
29: 	private final BookingRepository bookings;
30: 	private final BookingRules bookingRules;
31: 
32: 	public MyBookingsController(UserRepository users, BookingRepository bookings, BookingRules bookingRules) {
33: 		this.users = users;
34: 		this.bookings = bookings;
35: 		this.bookingRules = bookingRules;
36: 	}
37: 
38: 	@GetMapping("/bookings")
39: 	public String myBookings(Model model, HttpSession session) {
40: 		Long currentUserId = (Long) session.getAttribute(CURRENT_USER_ID);
41: 		User currentUser = currentUserId == null ? null : users.findById(currentUserId).orElse(null);
42: 		if (currentUser == null) {
43: 			return "redirect:/";
44: 		}
45: 		List<Booking> mine = bookings.findByUser(currentUser);
46: 		model.addAttribute("users", users.findAll(Sort.by("displayName")));
47: 		model.addAttribute("currentUser", currentUser);
48: 		model.addAttribute("upcomingBookings", mine.stream()
49: 				.filter(booking -> !bookingRules.hasStarted(booking.getDate(), booking.getStart()))
50: 				.sorted(CHRONOLOGICAL)
51: 				.map(BookingEntry::new)
52: 				.toList());
53: 		model.addAttribute("pastBookings", mine.stream()
54: 				.filter(booking -> bookingRules.hasStarted(booking.getDate(), booking.getStart()))
55: 				.sorted(CHRONOLOGICAL.reversed())
56: 				.map(BookingEntry::new)
57: 				.toList());
58: 		return "booking/my-bookings";
59: 	}
60: 
61: 	static class BookingEntry {
62: 
63: 		private final Booking booking;
64: 
65: 		private final String dateLabel;
66: 
67: 		private final String slotLabel;
68: 
69: 		BookingEntry(Booking booking) {
70: 			this.booking = booking;
71: 			this.dateLabel = booking.getDate().format(DATE_LABEL);
72: 			this.slotLabel = booking.getStart() + "–" + booking.getEnd();
73: 		}
74: 
75: 		public Booking getBooking() {
76: 			return booking;
77: 		}
78: 
79: 		public String getDateLabel() {
80: 			return dateLabel;
81: 		}
82: 
83: 		public String getSlotLabel() {
84: 			return slotLabel;
85: 		}
86: 
87: 	}
88: 
89: }

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\resources\\templates\\booking\\my-bookings.html"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\resources\templates\booking\my-bookings.html, lines 1-46
1: <!DOCTYPE html>
2: <html lang="en" xmlns:th="http://www.thymeleaf.org">
3: <head>
4: 	<meta charset="UTF-8" />
5: 	<title>My Bookings</title>
6: </head>
7: <body>
8: 	<h1>My Bookings</h1>
9: 
10: 	<form method="post" action="/switcher">
11: 		<label for="userId">Switcher</label>
12: 		<select id="userId" name="userId">
13: 			<option th:each="user : ${users}" th:value="${user.id}"
14: 					th:selected="${user.id == currentUser.id}"
15: 					th:text="${user.displayName + ' (' + user.role.label + ')'}">Amina El Idrissi (Student)</option>
16: 		</select>
17: 		<button type="submit">Switch</button>
18: 	</form>
19: 
20: 	<p th:text="|Current User: ${currentUser.displayName} (${currentUser.role.label})|">Current User: Amina El Idrissi (Student)</p>
21: 
22: 	<section th:if="${!upcomingBookings.isEmpty()}">
23: 		<h2>Upcoming</h2>
24: 		<ul>
25: 			<li th:each="entry : ${upcomingBookings}">
26: 				<a th:href="@{/bookings/{id}(id=${entry.booking.id})}"
27: 						th:text="|${entry.booking.room.name} — ${entry.dateLabel} — ${entry.slotLabel}|">Ada Lovelace 101 — Tuesday, 15 December 2026 — 08:00–09:00</a>
28: 				<span th:if="${entry.booking.cancelled}">Cancelled</span>
29: 			</li>
30: 		</ul>
31: 	</section>
32: 
33: 	<section th:if="${!pastBookings.isEmpty()}">
34: 		<h2>Past</h2>
35: 		<ul>
36: 			<li th:each="entry : ${pastBookings}">
37: 				<a th:href="@{/bookings/{id}(id=${entry.booking.id})}"
38: 						th:text="|${entry.booking.room.name} — ${entry.dateLabel} — ${entry.slotLabel}|">Turing 201 — Thursday, 10 December 2026 — 14:00–15:30</a>
39: 				<span th:if="${entry.booking.cancelled}">Cancelled</span>
40: 			</li>
41: 		</ul>
42: 	</section>
43: 
44: 	<a href="/">Back to Day grid</a>
45: </body>
46: </html>

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\resources\\templates\\booking\\form.html"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\resources\templates\booking\form.html, lines 1-42
1: <!DOCTYPE html>
2: <html lang="en" xmlns:th="http://www.thymeleaf.org">
3: <head>
4: 	<meta charset="UTF-8" />
5: 	<title>Book a Room</title>
6: </head>
7: <body>
8: 	<h1>Book a Room</h1>
9: 
10: 	<form method="post" action="/switcher">
11: 		<label for="userId">Switcher</label>
12: 		<select id="userId" name="userId">
13: 			<option th:each="user : ${users}" th:value="${user.id}"
14: 					th:selected="${currentUser != null and user.id == currentUser.id}"
15: 					th:text="${user.displayName + ' (' + user.role.label + ')'}">Amina El Idrissi (Student)</option>
16: 		</select>
17: 		<button type="submit">Switch</button>
18: 	</form>
19: 
20: 	<p th:text="|Current User: ${currentUser.displayName} (${currentUser.role.label})|">Current User: Amina El Idrissi (Student)</p>
21: 
22: 	<h2 th:text="${room.name}">Ada Lovelace 101</h2>
23: 	<p th:text="|Capacity: ${room.capacity}|">Capacity: 30</p>
24: 	<p th:text="|Date: ${dateLabel}|">Date: Monday, 14 December 2026</p>
25: 	<p th:text="|Start: ${start}|">Start: 08:00</p>
26: 
27: 	<p th:if="${error != null}" th:text="${error}">Choose an end from the Free Slots that follow the start Slot.</p>
28: 
29: 	<form method="post" th:action="@{/bookings}" th:if="${canBook}">
30: 		<input type="hidden" name="roomId" th:value="${room.id}" />
31: 		<input type="hidden" name="date" th:value="${date}" />
32: 		<input type="hidden" name="start" th:value="${start}" />
33: 		<label for="end">End</label>
34: 		<select id="end" name="end">
35: 			<option th:each="end : ${endOptions}" th:value="${end}" th:text="${end}">09:00</option>
36: 		</select>
37: 		<button type="submit">Book</button>
38: 	</form>
39: 
40: 	<a href="/">Back to Day grid</a>
41: </body>
42: </html>

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\resources\\templates\\booking\\confirmation.html"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\resources\templates\booking\confirmation.html, lines 1-37
1: <!DOCTYPE html>
2: <html lang="en" xmlns:th="http://www.thymeleaf.org">
3: <head>
4: 	<meta charset="UTF-8" />
5: 	<title th:text="${booking.cancelled} ? 'Booking cancelled' : 'Booking confirmed'">Booking confirmed</title>
6: </head>
7: <body>
8: 	<h1 th:text="${booking.cancelled} ? 'Booking cancelled' : 'Booking confirmed'">Booking confirmed</h1>
9: 
10: 	<form method="post" action="/switcher">
11: 		<label for="userId">Switcher</label>
12: 		<select id="userId" name="userId">
13: 			<option th:each="user : ${users}" th:value="${user.id}"
14: 					th:selected="${currentUser != null and user.id == currentUser.id}"
15: 					th:text="${user.displayName + ' (' + user.role.label + ')'}">Amina El Idrissi (Student)</option>
16: 		</select>
17: 		<button type="submit">Switch</button>
18: 	</form>
19: 
20: 	<p th:text="|Current User: ${currentUser.displayName} (${currentUser.role.label})|">Current User: Amina El Idrissi (Student)</p>
21: 
22: 	<p th:text="|Room: ${booking.room.name}|">Room: Ada Lovelace 101</p>
23: 	<p th:text="|Date: ${dateLabel}|">Date: Monday, 14 December 2026</p>
24: 	<p th:text="|Start: ${booking.start}|">Start: 08:00</p>
25: 	<p th:text="|End: ${booking.end}|">End: 09:00</p>
26: 
27: 	<p th:if="${error != null}" th:text="${error}">You can cancel only your own Booking.</p>
28: 
29: 	<form th:if="${canCancel}" method="post"
30: 			th:action="@{/bookings/{id}/cancellation(id=${booking.id})}">
31: 		<button type="submit">Cancel Booking</button>
32: 	</form>
33: 
34: 	<a href="/bookings">My Bookings</a>
35: 	<a href="/">Back to Day grid</a>
36: </body>
37: </html>

---

## Assistant

_Thinking:_

Interesting: cancelled bookings appear in Upcoming/Past lists because filter doesn't exclude cancelled, showing "Cancelled". So "Upcoming" includes cancelled. User said "count only Active Bookings whose first Slot has not started, the same boundary as Upcoming on My Bookings and as Cancellation, so a Booking in Past never counts." Fine.

Next question: enforcement/concurrency. Since ADR-0007 requires database-level atomic conflict enforcement and question of race for cap. We need ask: should the cap be enforced atomically so concurrent requests cannot exceed 3? How to achieve? Recommend: check-and-insert in one transaction while holding a lock on the User row (pessimistic write lock), refusing the 4th with domain refusal; not a database constraint (hard to express per-user count with time condition). Or maybe a database unique trick? Better row lock. User might not care mechanism but ADR needs decision. Word question so yes accepts recommendation. Q3: "Must the Booking Limit be race-proof?" Recommend yes — transaction locks User row before counting upcoming active bookings and inserting; so two simultaneous requests cannot both take last place. Keep ADR-0007 conflict enforcement unchanged. Should mention alternatives: service count alone rejected (race); DB constraint rejected (count depends on time/status; not expressible as simple unique constraint). That can be recorded in ADR. Ask Q3.

❓ **Q3** - **Must the cap be race-proof, and how?**: Should the Booking Limit be enforced atomically so two simultaneous booking requests from the same User cannot both take the third remaining place and end with four upcoming Active Bookings? I recommend checking the count and inserting the new Booking in one transaction while holding a write lock on that User's row; relying only on a count-then-insert in the service is the same race ADR-0007 rejected for Conflicts, and a database unique constraint cannot express a time-dependent count.

➡️ Yes — enforce the cap atomically by locking the User row for the booking transaction, counting that User's upcoming Active Bookings, and refusing if the count is already 3.

---

## User

Yes, enforce it atomically, but keep it as small as possible: one transaction that locks the User row, counts upcoming Active Bookings, and inserts only if the count is below 3. This mirrors ADR-0007. Write the test first at the service seam and show me what it proves about the lock. If H2 in file mode cannot demonstrate it deterministically, tell me before implementing, and record that limit in the ADR. Reject in the ADR: a plain count-then-insert without a lock, and a database constraint. 

---

## Assistant

_Thinking:_

Note user asks for implementation steps later (test first, show what it proves, H2 limitation). But current task is grilling only, no app code. We need record this decision in ADR eventually. Next frontier questions.

Remaining decisions:
- UX / refusal presentation: When at cap, what happens on booking form and message? Also whether the Day grid or My Bookings shows remaining count/limit. Need ask one question at a time.

Let's think of remaining design decisions:
1. Refusal UX and message/status.
2. Where check happens: on GET form (preemptively block with message) and POST (authoritative). Existing pattern for rules: GET checks checkStart and shows error/canBook false; POST checks checkRange and end options. For cap: check on GET /bookings/new should show message and canBook=false maybe status 400? Or allow form and refuse on POST? For rule UX consistency, likely check on both GET and POST: GET refuses with message and hides Book button; POST also refuses. But there is subtlety: the cap can be reached between GET and POST; final check in service atomic. Also booking form's refusal message. Ask: "Should a User at the cap be stopped at the booking form with a clear message, rather than only after submitting?" Recommend yes: on GET /bookings/new if already at cap, show message and hide Book button with 400 or maybe 409? Existing rule errors use 400. Then POST also refuses (400). What about Day grid links? Do free Slots still link to form? If user at cap, clicking free Slot leads to refusal message. Or hide links? Grid is shared and does not depend on current user's cap? Actually current user known. Could disable booking links if at cap? That adds complexity. Existing grid links all free slots; restricted rooms still link maybe form shows forbidden. Let's check daygrid template maybe. The simpler recommendation: keep Day grid unchanged; the limit is checked on the booking form and on submit; show clear message at form. Status code? Existing patterns: BookingRefusedException -> 400 Bad Request. Could use 409 Conflict? Limit is a state conflict maybe 409? Existing RestrictedRoom -> 403, Conflict -> 409, BookingRefused -> 400. A capped user refusal probably "BookingRefusedException" -> 400, similar domain rule. But could be 409 because current state at cap. Need ask perhaps. We can recommend 400 consistent with BookingRules domain refusals. However "already at cap" is state dependent; 409 might be more accurate. The ADR doesn't need status code maybe, but tests will. Ask about UX behavior and maybe status. Let's separate minimal message vs count display.

Question 4 could be: "What should a User see when refused?" Recommend:
- Booking form shows message: "You can hold at most 3 upcoming Bookings. Cancel one to book another." (uses glossary terms? "Bookings" capitalized? Existing UI messages use capitalized Booking/Room/Slot). Hide End/Book form.
- Day grid stays unchanged; free Slots still link to form.
- My Bookings gets no new counter/banner; existing Upcoming list is where they cancel one.
- HTTP 400 for GET form and POST refusal? Maybe 409 for POST? Let's simplify: refuse with domain refusal (400), same as other booking-rule refusals. Could ask if they want a counter on My Bookings; recommend no extra UI beyond refusal message.

Actually the skill says one question at a time. Could ask specifically about UX placement (pre-check form vs only on submit, plus message). Let's do Q4 on refusal UX and whether to show count. One question though might include subpoints; user said one question at a time. We can phrase one coherent question about user-facing refusal. Recommend minimal: message on booking form (GET and POST), hide Book form, Day grid unchanged, no new counter on My Bookings. If user wants details we can adjust.

Potential later questions:
- Existing over-cap data / grandfathering: If a database already has User with >3 upcoming Active Bookings when rule arrives, should those be kept and only new refused? Recommend yes, no retroactive cancellation (consistent with ADR-0005/0024 cancellation ownership) — existing only count, new refused until they drop below cap. Ask as later.
- Glossary terminology: what term to add? "Booking Limit" maybe "Upcoming Booking"? Existing glossary defines Active Booking and Cancellation. "upcoming" is not in glossary. The new cap concept needs a term, e.g. **Booking Limit**: The maximum number of upcoming Active Bookings one User may hold at once; currently 3. Or **Booking Cap**? Avoid "quota". Need ask user for name preference? It's a decision. Recommend **Booking Limit**. Also maybe add **Upcoming Booking** term? Actually glossary currently says Active Booking includes future and past because not cancelled. The cap refers to "upcoming Active Booking" which parallels My Bookings' "Upcoming". Maybe define "Upcoming Booking" in glossary: An Active Booking whose first Slot has not started. That would anchor boundary. Could ask.

- ADR numbering/title and supersession: Existing ADR-0004 covers booking limits (3h, 14d). New ADR 0025 maybe "upcoming-booking-limit-per-user.md". Does it supersede ADR-0004? No, augments; ADR-0004 remains current. We should mention in ADR that ADR-0007 allowance kept and ADR-0004 rules remain. Do we need ask? Probably not a user decision? Maybe can state at final docs. But perhaps ask about whether to update ADR-0004 vs new ADR? User said write an ADR for every decision. We'll write new ADR 0025. No need grill? Might be good to confirm docs approach at end, but maybe not necessary.

- Limit check also when? Does the cap count the booking being created? Obviously yes. Any exemption for Staff? already settled no.
- What about simultaneous overlapping bookings allowed within cap? settled keep ADR-0007.
- What happens if time passes so a booking moves from Upcoming to Past, freeing capacity? Implied by boundary; yes automatically count drops. Could mention in ADR consequence, not ask.
- What about cancellation boundary: only owner before start. Cancelling upcoming active booking drops count. Fine.
- Should error check be in BookingRules or service? That's implementation structure. Since no app code now, ADR could record service seam and atomic lock. The user already specified at service seam test. Could record that the lock/count/insert lives in BookingService transaction; domain constant in BookingRules? Might be implementation detail not needing grilling. But maybe glossary/domain terminology.

Let's ask Q4 now.

❓ **Q4** - **How should a refused User see the cap?**: When a User already holds 3 upcoming Active Bookings, should the booking form show a clear refusal message and hide the Book form (on both opening the form and submitting it), while the Day grid stays unchanged and My Bookings gets no new counter — the User cancels one from their existing Upcoming list? For example: "You can hold at most 3 upcoming Bookings. Cancel one before booking another."

➡️ Yes — refuse at the booking form with that message and no Book button, refuse a direct submit the same way, leave the Day grid alone (free Slots still link to the form), and add no new counter to My Bookings.

---

## User

Yes to all of it: refuse at the form GET and at the POST with the message "You can hold at most 3 upcoming Bookings. Cancel one before booking another.", no Book button, Day grid unchanged, no counter on My Bookings. Use 409 Conflict for both the GET and the POST, consistent with the other state-based refusals. Nothing is saved on refusal. Add a test for the full cycle: 3 Bookings, a 4th refused, cancel one, the 4th accepted. 

---

## Assistant

_Thinking:_

Settled Q4. Nice.

Next frontier question: existing data over cap? Might be a decision. Also glossary/ADR naming. Let's think what real decisions remain important.

- Existing bookings over cap on upgrade: grandfathered. Does the count include existing upcoming active bookings? Yes by definition. If a user already has 4, they're over cap; 5th refused, still 4 until they cancel or time passes. Should app auto-cancel excess? Clearly no (cancellation owner only). Recommendation: grandfather existing bookkeeping, no migration or auto-cancel. Ask Q5.

- Terminology for glossary: "Booking Limit" as term, and "Upcoming Booking" maybe. This is a decision that affects docs. User explicitly asks update GLOSSARY. Should grill on terminology: Should we add **Booking Limit** = rule that a User may hold at most 3 upcoming Active Bookings; and **Upcoming Booking** = an Active Booking whose first Slot has not started? Wait Upcoming on My Bookings currently includes cancelled? In code upcoming list filter only by hasStarted, including cancelled ones displayed as Cancelled. So defining "Upcoming Booking" as Active Booking would conflict with My Bookings UI which shows cancelled under Upcoming. Actually the cancelled ones are shown in Upcoming section with "Cancelled" label. Hmm so "Upcoming" on My Bookings isn't exactly Active; it's any booking whose first Slot hasn't started, cancelled or not. User said "count only Active Bookings whose first Slot has not started, the same boundary as Upcoming on My Bookings and as Cancellation, so a Booking in Past never counts." They referred to the boundary, not the set. So glossary term could be "Upcoming Booking: A Booking whose first Slot has not started" (includes cancelled), while "Past Booking" first Slot has started. But maybe don't need add Upcoming if already UI label. Yet user wants words used exactly. Defining **Upcoming Booking** and **Past Booking** might be helpful but changes scope? The glossary defines Active Booking, Cancellation. The rule can be phrased "Active Booking whose first Slot has not started." We can define **Booking Limit** only. Need ask user about naming and whether to add Upcoming/Past terms. Recommend add **Booking Limit** and **Upcoming Booking** maybe? Let's think.

GLOSSARY.md current terms don't include "Upcoming" or "Past" despite UI using them. The change introduces a concept referring to the boundary "first Slot has not started". We could add a term:
**Booking Limit**:
The maximum number of upcoming **Active Bookings** one **User** may hold at once: 3. Cancelled **Bookings** and **Bookings** whose first **Slot** has started do not count. The same limit applies to every **Role**.
_Avoid_: quota, cap, rate limit
Maybe include "upcoming" without defining? Better define **Upcoming Booking**:
An **Active Booking**? Wait UI includes cancelled under Upcoming heading. Hmm.

Actually the wording "same boundary as Upcoming on My Bookings" might suggest user treats "Upcoming" as booking not started. Could define:
**Upcoming Booking**:
A **Booking** whose first **Slot** has not started yet. A cancelled **Booking** can still be upcoming. _Avoid_: future booking, active booking (Active Booking is different)
Then **Booking Limit** counts upcoming Active Bookings. That's precise. But do we want to add extra term not asked? Glossary update expected. Could ask user in a question: "What should the new terms be?" with recommendation to add Booking Limit and Upcoming Booking/Past Booking? One question at a time. Maybe combine? "Glossary wording: add **Booking Limit** ... and **Upcoming Booking** ...?" That's arguably one question about terminology. We'll do after grandfathering.

- Also maybe ask whether limit applies to only creation; existing data. Let's ask Q5 now.

❓ **Q5** - **What about Users who already exceed the cap?**: If an existing database has a User with more than 3 upcoming Active Bookings when the rule arrives, should those Bookings be left untouched — no automatic cancellation or data migration — with only new Bookings refused until the User's count drops below 3? Auto-cancelling would contradict ADR-0024's owner-only Cancellation.

➡️ Yes — grandfather existing Bookings. The cap counts them, refuses new ones while the count is at or above 3, and lets the User get back under it by cancelling or by time passing.

---

## User

Yes, grandfather existing Bookings. No automatic cancellation and no data migration. The cap rule is "count >= 3 refuses", never "== 3". Add a test: a User with 4 upcoming Bookings is refused, keeps all 4, and can book again once the count drops below 3. Record in the ADR that auto-cancellation and a migration were rejected. 

---

## Assistant

_Thinking:_

Settled Q5. Need "count >= 3 refuses" recorded.

Next: glossary terminology. Ask Q6. Recommend adding **Booking Limit** and maybe **Upcoming Booking**. Let's inspect current GLOSSARY style. It defines Role, Current User, etc. We should use exact domains. Let's craft:

Add after Active Booking maybe:
**Upcoming Booking**:
A **Booking** whose first **Slot** has not started yet; a **Booking** belongs to Past once its first **Slot** starts. Includes cancelled **Bookings**; only the upcoming **Active Bookings** count toward the **Booking Limit**.
_Avoid_: future booking, current booking (and active booking for this)

**Booking Limit**:
The rule that one **User** may hold at most 3 upcoming **Active Bookings** at once. Cancelled **Bookings**, **Past Bookings**, and each **Booking** counted once regardless of length. Same for every **Role**.
_Avoid_: quota, cap, allowance

Maybe question asks: "Should glossary gain terms 'Booking Limit' and 'Upcoming Booking' with these definitions?" Recommendation yes. Need be concise. Note "upcoming” boundary existing UI. Let's ask.

❓ **Q6** - **What should the glossary call the new rule and its boundary?**: Should `GLOSSARY.md` add a **Booking Limit** term (at most 3 upcoming **Active Bookings** per **User**, one per **Booking** regardless of length, same for every **Role**) and an **Upcoming Booking** term (a **Booking** whose first **Slot** has not started yet, whether or not it is cancelled) so the threshold and boundary are named once and used consistently in the ADR and tests?

➡️ Yes — add **Booking Limit** and **Upcoming Booking**, and keep the existing **Active Booking** term for "not cancelled" so the rule reads "upcoming Active Bookings". Avoid "cap", "quota" and "allowance" for the rule.

---

## User

Yes, add Booking Limit and Upcoming Booking, keep Active Booking, and add "cap", "quota" and "allowance" to the Avoid list for this rule. One clarification in the definitions: Upcoming Booking follows the My Bookings boundary (first Slot not started), cancelled or not; the Booking Limit counts only Upcoming Bookings that are also Active Bookings. Add a one-line example showing a cancelled upcoming Booking is listed under Upcoming on My Bookings but does not count toward the Booking Limit. Use these exact terms in the ADR, the ticket, class names and tests. 

---

## Assistant

_Thinking:_

Settled Q6. User mentioned "ticket" though instructed don't create issues. We won't.

Any remaining frontier decisions? Let's enumerate the design tree to ensure nothing silently assumed:

- Rule semantics: settled.
- Limit value/role/config: settled.
- Concurrency/locking: settled. User requested test at service seam and show what proves about lock; if H2 file mode cannot demonstrate deterministically tell before implementing and record limit in ADR. Since we're not implementing code, we can record this constraint in ADR. Maybe should verify H2 capability now? Fact-finding is my job; but no code to write. The ADR should record that H2 file mode limitation if known. User said "If H2 in file mode cannot demonstrate it deterministically, tell me before implementing, and record that limit in the ADR." Since we're not implementing, we can note as consequence in ADR: the lock is verified by concurrency test? We might need determine fact about H2 MVStore locking? Let's think. Existing tests maybe test conflict database enforcement. Let's inspect tests for SlotRepository? Might inform ADR wording. But not necessarily question. The ADR could record "A deterministic test must synchronise two transactions at the service seam; H2 file mode may serialise writes such that a race cannot be shown deterministically..." Let's look at test setup and H2 config to know if fact. But maybe not required for grilling. However the ADR must record the limit if cannot demonstrate. We should investigate whether H2 file mode can demonstrate lock deterministically. This is a fact I can look up or reason. Let's inspect test config and SlotRepositoryTest.

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\main\\resources\\application.properties"
}
```

Read file C:\Users\Said\campus-room-booking\src\main\resources\application.properties, lines 1-5
1: spring.application.name=booking
2: spring.datasource.url=jdbc:h2:file:./data/campus-room-booking
3: spring.datasource.username=sa
4: spring.datasource.password=
5: spring.jpa.hibernate.ddl-auto=update

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\test\\resources\\application.properties"
}
```

Read file C:\Users\Said\campus-room-booking\src\test\resources\application.properties, lines 1-2
1: spring.datasource.generate-unique-name=true
2: spring.jpa.hibernate.ddl-auto=create-drop

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\test\\java\\edu\\campus\\booking\\booking\\SlotRepositoryTest.java"
}
```

Read file C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\booking\SlotRepositoryTest.java, lines 1-88
1: package edu.campus.booking.booking;
2: 
3: import static org.junit.jupiter.api.Assertions.assertEquals;
4: import static org.junit.jupiter.api.Assertions.assertThrows;
5: 
6: import java.time.LocalDate;
7: import java.time.LocalTime;
8: 
9: import org.junit.jupiter.api.AfterEach;
10: import org.junit.jupiter.api.Test;
11: import org.springframework.beans.factory.annotation.Autowired;
12: import org.springframework.boot.test.context.SpringBootTest;
13: import org.springframework.dao.DataIntegrityViolationException;
14: 
15: import edu.campus.booking.room.Room;
16: import edu.campus.booking.room.RoomRepository;
17: import edu.campus.booking.user.User;
18: import edu.campus.booking.user.UserRepository;
19: 
20: @SpringBootTest
21: class SlotRepositoryTest {
22: 
23: 	@Autowired
24: 	private UserRepository users;
25: 
26: 	@Autowired
27: 	private RoomRepository rooms;
28: 
29: 	@Autowired
30: 	private BookingRepository bookings;
31: 
32: 	@Autowired
33: 	private SlotRepository slots;
34: 
35: 	@AfterEach
36: 	void cleanBookings() {
37: 		slots.deleteAll();
38: 		bookings.deleteAll();
39: 	}
40: 
41: 	@Test
42: 	void theSameRoomDateAndSlotStartCannotBeStoredTwice() {
43: 		Room ada = room("Ada Lovelace 101");
44: 		LocalDate date = LocalDate.parse("2026-12-14");
45: 		Booking first = bookings.save(new Booking(user("Amina El Idrissi"), ada, date,
46: 				LocalTime.parse("09:00"), LocalTime.parse("09:30")));
47: 		slots.saveAndFlush(new Slot(first, ada, date, LocalTime.parse("09:00")));
48: 		Booking second = bookings.save(new Booking(user("Youssef Benali"), ada, date,
49: 				LocalTime.parse("09:00"), LocalTime.parse("09:30")));
50: 
51: 		assertThrows(DataIntegrityViolationException.class,
52: 				() -> slots.saveAndFlush(new Slot(second, ada, date, LocalTime.parse("09:00"))));
53: 
54: 		assertEquals(1, slots.findByRoomAndDate(ada, date).size());
55: 	}
56: 
57: 	@Test
58: 	void theSameSlotInTwoDifferentRoomsCanBeStored() {
59: 		Room ada = room("Ada Lovelace 101");
60: 		Room turing = room("Turing 201");
61: 		LocalDate date = LocalDate.parse("2026-12-14");
62: 		User amina = user("Amina El Idrissi");
63: 
64: 		Booking first = bookings.save(new Booking(amina, ada, date,
65: 				LocalTime.parse("09:00"), LocalTime.parse("09:30")));
66: 		slots.saveAndFlush(new Slot(first, ada, date, LocalTime.parse("09:00")));
67: 		Booking second = bookings.save(new Booking(amina, turing, date,
68: 				LocalTime.parse("09:00"), LocalTime.parse("09:30")));
69: 		slots.saveAndFlush(new Slot(second, turing, date, LocalTime.parse("09:00")));
70: 
71: 		assertEquals(2, slots.findByDate(date).size());
72: 	}
73: 
74: 	private Room room(String name) {
75: 		return rooms.findAll().stream()
76: 				.filter(room -> room.getName().equals(name))
77: 				.findFirst()
78: 				.orElseThrow();
79: 	}
80: 
81: 	private User user(String displayName) {
82: 		return users.findAll().stream()
83: 				.filter(user -> user.getDisplayName().equals(displayName))
84: 				.findFirst()
85: 				.orElseThrow();
86: 	}
87: 
88: }

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\src\\test\\java\\edu\\campus\\booking\\booking\\BookingServiceTest.java"
}
```

Read file C:\Users\Said\campus-room-booking\src\test\java\edu\campus\booking\booking\BookingServiceTest.java, lines 1-289
1: package edu.campus.booking.booking;
2: 
3: import static org.junit.jupiter.api.Assertions.assertEquals;
4: import static org.junit.jupiter.api.Assertions.assertFalse;
5: import static org.junit.jupiter.api.Assertions.assertThrows;
6: import static org.junit.jupiter.api.Assertions.assertTrue;
7: 
8: import java.time.LocalDate;
9: import java.time.LocalTime;
10: import java.util.List;
11: 
12: import org.junit.jupiter.api.AfterEach;
13: import org.junit.jupiter.api.Test;
14: import org.springframework.beans.factory.annotation.Autowired;
15: import org.springframework.boot.test.context.SpringBootTest;
16: import org.springframework.context.annotation.Import;
17: 
18: import edu.campus.booking.FixedClockConfiguration;
19: import edu.campus.booking.room.Room;
20: import edu.campus.booking.room.RoomRepository;
21: import edu.campus.booking.user.User;
22: import edu.campus.booking.user.UserRepository;
23: 
24: @SpringBootTest
25: @Import(FixedClockConfiguration.class)
26: class BookingServiceTest {
27: 
28: 	@Autowired
29: 	private BookingService bookingService;
30: 
31: 	@Autowired
32: 	private UserRepository users;
33: 
34: 	@Autowired
35: 	private RoomRepository rooms;
36: 
37: 	@Autowired
38: 	private BookingRepository bookings;
39: 
40: 	@Autowired
41: 	private SlotRepository slots;
42: 
43: 	@AfterEach
44: 	void cleanBookings() {
45: 		slots.deleteAll();
46: 		bookings.deleteAll();
47: 	}
48: 
49: 	@Test
50: 	void aCollidingSlotRefusesTheWholeRangeAndLeavesNoSlotRows() {
51: 		Room ada = room("Ada Lovelace 101");
52: 		LocalDate date = LocalDate.parse("2026-12-15");
53: 		hold(ada, date, LocalTime.parse("09:30"), user("Youssef Benali"));
54: 
55: 		ConflictException refusal = assertThrows(ConflictException.class,
56: 				() -> bookingService.book(user("Amina El Idrissi"), ada, date,
57: 						LocalTime.parse("09:00"), LocalTime.parse("10:00")));
58: 
59: 		assertEquals("That Room is no longer free for one of those Slots. Choose another end.",
60: 				refusal.getMessage());
61: 		assertEquals(1, bookings.count());
62: 		List<LocalTime> held = slots.findByRoomAndDate(ada, date).stream()
63: 				.map(Slot::getStart)
64: 				.toList();
65: 		assertEquals(List.of(LocalTime.parse("09:30")), held);
66: 	}
67: 
68: 	@Test
69: 	void theBookingHorizonAcceptsTodayAndTheFourteenthDayAhead() {
70: 		Room ada = room("Ada Lovelace 101");
71: 		User amina = user("Amina El Idrissi");
72: 
73: 		Booking today = bookingService.book(amina, ada, LocalDate.parse("2026-12-14"),
74: 				LocalTime.parse("10:00"), LocalTime.parse("11:00"));
75: 		Booking lastDay = bookingService.book(amina, ada, LocalDate.parse("2026-12-28"),
76: 				LocalTime.parse("10:00"), LocalTime.parse("11:00"));
77: 
78: 		assertEquals(LocalDate.parse("2026-12-14"), today.getDate());
79: 		assertEquals(LocalDate.parse("2026-12-28"), lastDay.getDate());
80: 		assertEquals(2, bookings.count());
81: 		assertEquals(2, slots.findByDate(LocalDate.parse("2026-12-14")).size());
82: 		assertEquals(2, slots.findByDate(LocalDate.parse("2026-12-28")).size());
83: 	}
84: 
85: 	@Test
86: 	void aDateOutsideTheBookingHorizonIsRefusedAndNothingIsSaved() {
87: 		Room ada = room("Ada Lovelace 101");
88: 
89: 		for (String date : List.of("2026-12-13", "2026-12-29")) {
90: 			BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
91: 					() -> bookingService.book(user("Amina El Idrissi"), ada, LocalDate.parse(date),
92: 							LocalTime.parse("10:00"), LocalTime.parse("11:00")));
93: 			assertEquals("Choose a date inside the Booking horizon, from today to 14 days ahead.",
94: 					refusal.getMessage());
95: 		}
96: 
97: 		assertEquals(0, bookings.count());
98: 		assertEquals(0, slots.count());
99: 	}
100: 
101: 	@Test
102: 	void aStartBeforeTheCurrentMomentIsRefusedAndNothingIsSaved() {
103: 		Room ada = room("Ada Lovelace 101");
104: 
105: 		BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
106: 				() -> bookingService.book(user("Amina El Idrissi"), ada, LocalDate.parse("2026-12-14"),
107: 						LocalTime.parse("09:30"), LocalTime.parse("10:30")));
108: 
109: 		assertEquals("Choose a start that is not before the current moment.", refusal.getMessage());
110: 		assertEquals(0, bookings.count());
111: 		assertEquals(0, slots.count());
112: 	}
113: 
114: 	@Test
115: 	void buildingHoursApplyOnSaturdayToo() {
116: 		Room ada = room("Ada Lovelace 101");
117: 		Room turing = room("Turing 201");
118: 		User amina = user("Amina El Idrissi");
119: 		LocalDate saturday = LocalDate.parse("2026-12-19");
120: 
121: 		Booking opening = bookingService.book(amina, ada, saturday,
122: 				LocalTime.parse("08:00"), LocalTime.parse("09:00"));
123: 		Booking closing = bookingService.book(amina, ada, saturday,
124: 				LocalTime.parse("17:00"), LocalTime.parse("20:00"));
125: 
126: 		assertEquals(saturday, opening.getDate());
127: 		assertEquals(LocalTime.parse("08:00"), opening.getStart());
128: 		assertEquals(LocalTime.parse("20:00"), closing.getEnd());
129: 		assertEquals(2, bookings.count());
130: 		assertEquals(8, slots.findByRoomAndDate(ada, saturday).size());
131: 
132: 		for (String[] range : List.of(new String[] { "07:30", "08:30" }, new String[] { "19:00", "21:00" })) {
133: 			BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
134: 					() -> bookingService.book(user("Youssef Benali"), turing, saturday,
135: 							LocalTime.parse(range[0]), LocalTime.parse(range[1])));
136: 			assertEquals("Choose a start and end inside Building hours, 08:00 to 20:00.",
137: 					refusal.getMessage());
138: 		}
139: 
140: 		assertEquals(2, bookings.count());
141: 		assertEquals(8, slots.findByRoomAndDate(ada, saturday).size());
142: 		assertEquals(0, slots.findByRoomAndDate(turing, saturday).size());
143: 	}
144: 
145: 	@Test
146: 	void aBookingMayCoverAtMostThreeHours() {
147: 		Room ada = room("Ada Lovelace 101");
148: 		Room turing = room("Turing 201");
149: 		User amina = user("Amina El Idrissi");
150: 		LocalDate date = LocalDate.parse("2026-12-15");
151: 
152: 		Booking exactlyThreeHours = bookingService.book(amina, ada, date,
153: 				LocalTime.parse("09:00"), LocalTime.parse("12:00"));
154: 
155: 		assertEquals(LocalTime.parse("09:00"), exactlyThreeHours.getStart());
156: 		assertEquals(LocalTime.parse("12:00"), exactlyThreeHours.getEnd());
157: 		assertEquals(6, slots.findByRoomAndDate(ada, date).size());
158: 
159: 		BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
160: 				() -> bookingService.book(amina, turing, date,
161: 						LocalTime.parse("09:00"), LocalTime.parse("12:30")));
162: 
163: 		assertEquals("A Booking may cover at most three hours.", refusal.getMessage());
164: 		assertEquals(1, bookings.count());
165: 		assertEquals(0, slots.findByRoomAndDate(turing, date).size());
166: 	}
167: 
168: 	@Test
169: 	void aStartOrEndThatIsNotOnASlotBoundaryIsRefusedAndNothingIsSaved() {
170: 		Room ada = room("Ada Lovelace 101");
171: 		LocalDate date = LocalDate.parse("2026-12-15");
172: 
173: 		for (LocalTime[] range : List.of(
174: 				new LocalTime[] { LocalTime.parse("10:15"), LocalTime.parse("11:15") },
175: 				new LocalTime[] { LocalTime.parse("10:00"), LocalTime.parse("11:15") },
176: 				new LocalTime[] { LocalTime.of(10, 0, 30), LocalTime.parse("11:00") })) {
177: 			BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
178: 					() -> bookingService.book(user("Amina El Idrissi"), ada, date, range[0], range[1]));
179: 			assertEquals("Choose a start and end on a Slot boundary.", refusal.getMessage());
180: 		}
181: 
182: 		assertEquals(0, bookings.count());
183: 		assertEquals(0, slots.count());
184: 	}
185: 
186: 	@Test
187: 	void anEndThatIsNotAfterTheStartIsRefusedAndNothingIsSaved() {
188: 		Room ada = room("Ada Lovelace 101");
189: 		LocalDate date = LocalDate.parse("2026-12-15");
190: 
191: 		for (LocalTime[] range : List.of(
192: 				new LocalTime[] { LocalTime.parse("10:00"), LocalTime.parse("09:30") },
193: 				new LocalTime[] { LocalTime.parse("10:00"), LocalTime.parse("10:00") })) {
194: 			BookingRefusedException refusal = assertThrows(BookingRefusedException.class,
195: 					() -> bookingService.book(user("Amina El Idrissi"), ada, date, range[0], range[1]));
196: 			assertEquals("Choose an end after the start.", refusal.getMessage());
197: 		}
198: 
199: 		assertEquals(0, bookings.count());
200: 		assertEquals(0, slots.count());
201: 	}
202: 
203: 	@Test
204: 	void theOwningUserCancelsABookingBeforeItStartsAndTheRecordStays() {
205: 		Room ada = room("Ada Lovelace 101");
206: 		LocalDate date = LocalDate.parse("2026-12-15");
207: 		User amina = user("Amina El Idrissi");
208: 		Booking booking = bookingService.book(amina, ada, date,
209: 				LocalTime.parse("10:00"), LocalTime.parse("11:00"));
210: 
211: 		bookingService.cancel(booking, amina);
212: 
213: 		Booking stored = bookings.findById(booking.getId()).orElseThrow();
214: 		assertTrue(stored.isCancelled());
215: 		assertEquals(1, bookings.count());
216: 		assertEquals(0, slots.findByRoomAndDate(ada, date).size());
217: 	}
218: 
219: 	@Test
220: 	void anotherUserCannotCancelTheBookingAndNothingChanges() {
221: 		Room ada = room("Ada Lovelace 101");
222: 		LocalDate date = LocalDate.parse("2026-12-15");
223: 		User amina = user("Amina El Idrissi");
224: 		Booking booking = bookingService.book(amina, ada, date,
225: 				LocalTime.parse("10:00"), LocalTime.parse("11:00"));
226: 
227: 		NotOwningUserException refusal = assertThrows(NotOwningUserException.class,
228: 				() -> bookingService.cancel(booking, user("Youssef Benali")));
229: 
230: 		assertEquals("You can cancel only your own Booking.", refusal.getMessage());
231: 		Booking stored = bookings.findById(booking.getId()).orElseThrow();
232: 		assertFalse(stored.isCancelled());
233: 		assertEquals(2, slots.findByRoomAndDate(ada, date).size());
234: 	}
235: 
236: 	@Test
237: 	void aBookingCannotBeCancelledOnceItsFirstSlotHasStarted() {
238: 		Room ada = room("Ada Lovelace 101");
239: 		LocalDate date = LocalDate.parse("2026-12-14");
240: 		User amina = user("Amina El Idrissi");
241: 		hold(ada, date, LocalTime.parse("09:00"), amina);
242: 		Booking started = bookings.findAll().get(0);
243: 
244: 		CancellationRefusedException refusal = assertThrows(CancellationRefusedException.class,
245: 				() -> bookingService.cancel(started, amina));
246: 
247: 		assertEquals("A Booking cannot be cancelled once its first Slot has started.",
248: 				refusal.getMessage());
249: 		assertFalse(bookings.findById(started.getId()).orElseThrow().isCancelled());
250: 		assertEquals(1, slots.findByRoomAndDate(ada, date).size());
251: 	}
252: 
253: 	@Test
254: 	void anAlreadyCancelledBookingCannotBeCancelledAgain() {
255: 		Room ada = room("Ada Lovelace 101");
256: 		LocalDate date = LocalDate.parse("2026-12-15");
257: 		User amina = user("Amina El Idrissi");
258: 		Booking booking = bookingService.book(amina, ada, date,
259: 				LocalTime.parse("10:00"), LocalTime.parse("11:00"));
260: 		bookingService.cancel(booking, amina);
261: 
262: 		CancellationRefusedException refusal = assertThrows(CancellationRefusedException.class,
263: 				() -> bookingService.cancel(booking, amina));
264: 
265: 		assertEquals("This Booking is already cancelled.", refusal.getMessage());
266: 		assertEquals(1, bookings.count());
267: 		assertEquals(0, slots.findByRoomAndDate(ada, date).size());
268: 	}
269: 
270: 	private void hold(Room room, LocalDate date, LocalTime start, User holder) {
271: 		Booking booking = bookings.save(new Booking(holder, room, date, start, start.plusMinutes(30)));
272: 		slots.saveAndFlush(new Slot(booking, room, date, start));
273: 	}
274: 
275: 	private Room room(String name) {
276: 		return rooms.findAll().stream()
277: 				.filter(room -> room.getName().equals(name))
278: 				.findFirst()
279: 				.orElseThrow();
280: 	}
281: 
282: 	private User user(String displayName) {
283: 		return users.findAll().stream()
284: 				.filter(user -> user.getDisplayName().equals(displayName))
285: 				.findFirst()
286: 				.orElseThrow();
287: 	}
288: 
289: }

**Tool: read**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\pom.xml"
}
```

Read file C:\Users\Said\campus-room-booking\pom.xml, lines 1-90
1: <?xml version="1.0" encoding="UTF-8"?>
2: <project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
3: 	xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
4: 	<modelVersion>4.0.0</modelVersion>
5: 	<parent>
6: 		<groupId>org.springframework.boot</groupId>
7: 		<artifactId>spring-boot-starter-parent</artifactId>
8: 		<version>4.2.0</version>
9: 		<relativePath/> <!-- lookup parent from repository -->
10: 	</parent>
11: 	<groupId>edu.campus</groupId>
12: 	<artifactId>booking</artifactId>
13: 	<version>0.0.1-SNAPSHOT</version>
14: 	<name/>
15: 	<description/>
16: 	<url/>
17: 	<licenses>
18: 		<license/>
19: 	</licenses>
20: 	<developers>
21: 		<developer/>
22: 	</developers>
23: 	<scm>
24: 		<connection/>
25: 		<developerConnection/>
26: 		<tag/>
27: 		<url/>
28: 	</scm>
29: 	<properties>
30: 		<java.version>21</java.version>
31: 	</properties>
32: 	<dependencies>
33: 		<dependency>
34: 			<groupId>org.springframework.boot</groupId>
35: 			<artifactId>spring-boot-h2console</artifactId>
36: 		</dependency>
37: 		<dependency>
38: 			<groupId>org.springframework.boot</groupId>
39: 			<artifactId>spring-boot-starter-data-jpa</artifactId>
40: 		</dependency>
41: 		<dependency>
42: 			<groupId>org.springframework.boot</groupId>
43: 			<artifactId>spring-boot-starter-thymeleaf</artifactId>
44: 		</dependency>
45: 		<dependency>
46: 			<groupId>org.springframework.boot</groupId>
47: 			<artifactId>spring-boot-starter-validation</artifactId>
48: 		</dependency>
49: 		<dependency>
50: 			<groupId>org.springframework.boot</groupId>
51: 			<artifactId>spring-boot-starter-webmvc</artifactId>
52: 		</dependency>
53: 
54: 		<dependency>
55: 			<groupId>com.h2database</groupId>
56: 			<artifactId>h2</artifactId>
57: 			<scope>runtime</scope>
58: 		</dependency>
59: 		<dependency>
60: 			<groupId>org.springframework.boot</groupId>
61: 			<artifactId>spring-boot-starter-data-jpa-test</artifactId>
62: 			<scope>test</scope>
63: 		</dependency>
64: 		<dependency>
65: 			<groupId>org.springframework.boot</groupId>
66: 			<artifactId>spring-boot-starter-thymeleaf-test</artifactId>
67: 			<scope>test</scope>
68: 		</dependency>
69: 		<dependency>
70: 			<groupId>org.springframework.boot</groupId>
71: 			<artifactId>spring-boot-starter-validation-test</artifactId>
72: 			<scope>test</scope>
73: 		</dependency>
74: 		<dependency>
75: 			<groupId>org.springframework.boot</groupId>
76: 			<artifactId>spring-boot-starter-webmvc-test</artifactId>
77: 			<scope>test</scope>
78: 		</dependency>
79: 	</dependencies>
80: 
81: 	<build>
82: 		<plugins>
83: 			<plugin>
84: 				<groupId>org.springframework.boot</groupId>
85: 				<artifactId>spring-boot-maven-plugin</artifactId>
86: 			</plugin>
87: 		</plugins>
88: 	</build>
89: 
90: </project>

---

## Assistant

_Thinking:_

Need maybe not deep dive. The user asked "if H2 in file mode cannot demonstrate it deterministically, tell me before implementing, and record that limit in the ADR." Since we won't implement, ADR can note this as a constraint to verify at implementation: the concurrency proof must synchronize two transactions at service seam; if H2 file mode serializes/doesn't demonstrate deterministically, tell user before implementing and record as consequence. But an ADR shouldn't promise future; can record "Testing limit: H2 file mode may not allow deterministic demonstration... must be confirmed; record in ADR." Hmm maybe should research H2 locking behavior now as fact. H2 MVStore uses row-level locks? H2 2.x has MVStore concurrency, SELECT FOR UPDATE works; can deterministically hold lock in one transaction and have second block, using latches in threads. Pessimistic write lock on User row with `@Lock(LockModeType.PESSIMISTIC_WRITE)` on repository findById or findWithLockingById. In H2 file mode with default settings, row locking works; second transaction blocks until first commits. So deterministic test possible by holding lock in transaction and launching second thread. But actual race can be orchestrated with two threads and a latch after lock acquired? To "show what it proves about the lock", we might in implementation add a concurrency test where transaction A locks user row and pauses before count/insert, transaction B tries to book; B blocks on lock; A commits 3rd booking; B proceeds sees count 3 and refuses. Deterministic with latches at service seam? Harder without hooks in service. Could test repository lock directly or use TransactionTemplate. That's for later implementation, not now. But user said if H2 file mode cannot demonstrate deterministically tell before implementing. Since no implementation now, we can note in ADR the test constraint. But maybe we should verify quickly whether it's possible? Could write no application code, but could explore. Not necessary for grilling. However a fact-finding task might be relevant if deciding whether to include a claim in ADR. We can phrase ADR accurately: "Concurrency test must be deterministic; if H2 in file mode cannot demonstrate it, that limit must be recorded before implementation." That's what user asked: "record that limit in the ADR" conditional on cannot demonstrate. Maybe we can ask user another question: Should the ADR explicitly record the test seam and lock proof expectations? But that's not a new decision; user already said. Just include it.

Remaining decision candidates:
- Is the cap checked at service seam only, or also on GET form via rules? User said test at service seam. For form GET, need pre-check. This is implementation detail, but design decision might be where refusal type lives: a BookingLimitExceededException or reuse BookingRefusedException? Existing BookingRefusedException maps to 400 in controller catches; now 409 needed. Could create new exception or update handling. Not necessarily a user decision? Domain terms matter. Could ask about exception/name? Hmm grilling about design, might ask if new refusal should be own exception type vs existing. But user might not care; recommend new exception `BookingLimitExceededException` mapping to 409 at controller. However "Do not write application code" but ADR could record endpoint behavior. Maybe we should ask if the refusal is a domain rule exception distinct from `BookingRefusedException` so it carries 409 and message. The design tree frontier may include naming of classes and tests (user said "Use these exact terms in the ADR, the ticket, class names and tests"). Need names like `BookingLimitRule`? Could decide in implementation, not ADR? In ADR, maybe mention constant `MAX_UPCOMING_ACTIVE_BOOKINGS_PER_USER = 3`? Existing constants `BOOKING_HORIZON_DAYS`, `MAX_BOOKING_MINUTES` in BookingRules. Where does constant live? Could ask: "Should the limit constant live in BookingRules alongside the 3-hour and 14-day limits?" Recommendation yes, e.g., `MAX_UPCOMING_ACTIVE_BOOKINGS_PER_USER = 3` in BookingRules. And service locks User row and counts. Actually user said "a fixed domain rule with a named constant like the 3-hour and 14-day limits." That implies in BookingRules. Could record without asking. Class names/tests using terms "Booking Limit". Maybe not need ask.

Other decision: ADR number/title and whether ADR-0004 is updated or superseded. We should decide how to document. The new decision adds a Booking Limit, doesn't replace existing ADR-0004 (3h/14d) or ADR-0007 (same-slot different rooms allowed). So new ADR 0025 with title "Each User may hold at most 3 upcoming Active Bookings (Booking Limit)" or "Booking Limit: at most 3 upcoming Active Bookings per User". Does not supersede any ADR. Could also add note in ADR-0004 referencing ADR-0025? That would modify existing ADR without superseding. Existing older ADRs have terminology notes; latest has none. Does user want existing ADR replaced? None replaced. Maybe not ask; mention at final.

Do we need ask whether to update ADR-0007? User said keep ADR-0007. So no supersede.

Question about H2/test: maybe ask whether to record in ADR now or wait? We can just record.

Question about "does the Booking Limit include the Booking being attempted?" implied. "count >= 3 refuses". settled.

Question about simultaneous cancellations/bookings? Lock user row handles.

Question about service seam: Both `BookingService.book` and `BookingService.cancel`? Cancel doesn't lock? If cancel and book race: if user has 3 bookings and cancels one concurrently while booking new. Without locking on cancel, could book refuse while cancel commits (temporary false refusal) or book counts old? Because book locks user row, cancel updates booking row without locking user. If booking count query uses MVCC, concurrent cancel might not be visible; user sees refusal despite cancel maybe acceptable? But full cycle test sequential. Is there a race guarantee needed for cancellation freeing capacity? Not necessarily. Atomic guarantee is never exceed cap. A concurrent cancel causing conservative refusal is safe. Not need decision.

Question about My Bookings showing cancelled upcoming bookings? Already existing UI. No change.

Question about read-only H2 test vs app. Already settled ADR note.

Maybe frontier empty after Q6? Let's list decisions not yet explicitly asked:
- Grandfathering: done.
- UX: done.
- Terms: done.
- Concurrency: done.
- Limit & roles: done.
- Counting semantics: done.
- Documentation: We need "Update GLOSSARY.md and write an ADR for every decision." Should we ask user to confirm shared understanding before writing? Skill says don't act until user confirms shared understanding. We should present summary of settled decisions and ask for confirmation? The user instruction says ask one question at a time. We can ask one final confirmation question: "Is this design settled? Have we missed anything before I update GLOSSARY.md and write ADR-0025?" But skill instructions: "The session is done when frontier is empty... Do not act on it until the user confirms you have reached a shared understanding." So yes need ask confirmation. That is the next question. However maybe there are more design decisions to grill:
  - How refusal message uses terms: given exactly.
  - Should docs update GLOSSARY "Booking Limit" + "Upcoming Booking", done.
  - Should ADR record H2 concurrency test limitation. We can include.
  - What about "one ADR for every decision": Could mean one ADR per decision, not one ADR total? User initial: "Update GLOSSARY.md and write an ADR for every decision." This likely means each settled decision should be captured in ADR(s). Could be multiple ADRs? Existing convention ADRs are one decision each. But our whole session is a change with several decisions; likely one new ADR "Booking Limit..." covering decisions, or maybe separate ADRs? Hmm need consider. User said "write an ADR for every decision." Could interpret literally every decision gets an ADR. We have decisions: cap count semantics, cap value 3 all roles, atomic enforcement, refusal UX (409 message), grandfathering, glossary terms. Should there be multiple ADRs 0025..0030? Or one ADR per change? Existing ADRs cover multiple related sub-decisions with considered options (e.g. ADR-0004 covers 3h, 14d, no past start). So one ADR could cover the whole Booking Limit change while recording every decision and rejected options. But phrase "an ADR for every decision" might mean each distinct decision should be documented (not necessarily separate file). To avoid silently assuming, ask as a decision: Should this be one new ADR (e.g., ADR-0025 Booking Limit) that records all the settled choices and rejected alternatives, or separate ADRs per choice? Recommendation: one ADR-0025 with all decisions, matching existing style (ADR-0004 bundles related limits), and no existing ADR superseded. This is a real documentation decision. Let's ask Q7.

Also perhaps glossary file update should be done after confirmation. Ask Q7 about ADR filing, then Q8 final confirmation. Good.

Phrase Q7 with recommendation. Ensure one question.

❓ **Q7** - **How should the ADR be filed?**: Should all of this go into one new `docs/adr/0025-booking-limit.md` (following the existing pattern where ADR-0004 bundles the related booking limits), recording the count semantics, the fixed limit of 3 for every Role, atomic enforcement with the User-row lock, the 409 refusal behaviour, grandfathering, rejected alternatives, and the H2 concurrency-test caveat — with no existing ADR superseded since ADR-0004 and ADR-0007 remain in force?

➡️ Yes — one new ADR-0025, no superseded ADRs, and a note in it that it adds to ADR-0004 and keeps ADR-0007's allowance for one User to hold two different Rooms in the same Slot.

---

## User

Yes, one new ADR-0025, no superseded ADRs, with a note that it adds to ADR-0004 and keeps ADR-0007. Make sure it lists every rejected alternative from Q1 to Q5, states the 409 message verbatim, and uses only glossary terms. 

---

## Assistant

_Thinking:_

Need ensure ADR lists every rejected alternative from Q1-Q5. Let's enumerate rejected alternatives explicitly in our discussion/questions:

Q1: semantics
- Only capping Bookings that overlap in time (rejected: doesn't stop scatter across days; contradicts ADR-0007 if it banned overlap). Also counting by total hours rather than per Booking? I mentioned alternative in Q1 maybe not explicitly in question? Q1 said cap total number Active Bookings not yet ended rather than only Bookings overlapping in time; mention "one per Booking regardless of length". Rejected alternative: counting by total hours or Slots instead of per-Booking count? Could be listed as rejected? User says every rejected alternative from Q1 to Q5. Let's carefully list what was in Q1-Q5 and user answers.

Q1 question:
- count every Active Booking whose last Slot has not ended (recommended) vs only Bookings overlapping in time.
User modified boundary to first Slot not started and said keep ADR-0007.
Rejected alternatives from Q1:
  - capping only overlapping Bookings / forbidding one User holding two rooms in same Slot (already rejected in ADR-0007; keep ADR-0007).
  - counting bookings whose first Slot has started? Not exactly rejected alternative; boundary decision. Could mention "Booking in Past never counts" rationale.
  - counting cancelled Bookings? Rejected: cancelled no longer holds Room.
  - counting per Slot-hour / length? In user answer "one each, regardless of length." Could mention rejected: weighting by length/hours. Wasn't explicitly considered in Q1 text but Q1 recommended one per booking regardless length. ADR should maybe list "counting Hours/Slots rather than Bookings (rejected: change request asks how many bookings, and a short booking takes a place the same as a long one)" — but user said from Q1 to Q5, could include only ones actually discussed. Better include.

Let's review each round alternatives:
Q1 body: "cap total number of Active Bookings a User holds that have not yet ended — each Booking counting once no matter how many Slots it covers — rather than only Bookings that overlap in time? ... keep ADR-0007's allowance... stop hoarding pattern". Alternatives: only overlapping bookings; counting by Slots/Hours maybe implied by "regardless of length". Cancelled not count mentioned user. Could phrase rejected:
  - "only Bookings that overlap in time (rejected: hoarding spans days, and it would forbid same-Slot different Rooms allowed by ADR-0007)"
  - "counting total Slots or hours instead of Bookings (rejected: the request limits how many Bookings, and it would make a 30-minute Booking count differently from a 3-hour one)"
  - "counting Cancelled Bookings or Past Bookings (rejected: cancelled no longer holds Slots; past Bookings are not held; also boundary matches Upcoming/Cancellation)."

Q2 body: limit 5 vs 3, same for every User regardless Role, fixed rule; no per-Role variation/config screen. User: set cap 3; record per-Role caps and configurable cap rejected. Rejected:
  - limit of 5 (chosen 3 easy to demonstrate/test; maybe 5 was recommendation not "rejected"? It's an alternative, list "a higher cap such as 5 (rejected: 3 is easier to demonstrate and test)").
  - per-Role caps (rejected: second permission axis/not stated; ADR-0004 all Roles).
  - configurable cap / configuration screen (rejected: no maintenance surface asked for, fixed domain rule like other limits).

Q3 body: lock User row vs plain count-then-insert; database unique constraint. User: reject plain count-then-insert without lock, and database constraint. Also maybe "optimistic locking" not mentioned, don't invent. Rejected:
  - plain count-then-insert without lock (race allows 4th)
  - DB constraint (cannot express time-dependent count; maybe rejected because per-user count over upcoming active booking isn't expressible as simple constraint). Keep wording.

Q4 body: refuse at form GET and POST, message, hide Book button, Day grid unchanged, no counter My Bookings; maybe "show counter" alternative. User specified 409 both GET/POST, nothing saved. Rejected:
  - letting user submit and refuse only after submit? Hmm Q4 recommended both GET and POST refusal; alternative: refusing only on submit / only POST (rejected: wastes a confirmation step and fails at form; user sees error before choosing end). Also: changing Day grid to hide free slots or disable links (rejected: grid shows Room availability independent of one User's limit; also shared view). Adding remaining-count counter/banner on My Bookings (rejected: not asked, Upcoming list shows Bookings and cancellation). Different status codes (400 as other rule refusals vs 409 Conflict; user chose 409 consistent with state-based refusals). Mention rejected 400? Maybe yes: "400 Bad Request as with range-rule refusals (rejected: reaching the limit is a state-based refusal, so 409 Conflict is consistent with other state-based refusals)." Also auto? no.

Q5 body: existing >3 Bookings left untouched no auto-cancel/migration; count >= 3 refuses never == 3. Rejected:
  - automatic cancellation of excess Bookings (rejected: contradicts ADR-0024 owner-only Cancellation)
  - data migration truncating/cancelling existing Bookings (rejected: destroys records/data and same ownership problem)
  - checking only == 3 instead of >= 3 (rejected: a grandfathered User with 4 could book a 5th; >=3 refuses) — this was user's explicit direction. Also maybe "refusing only when count == 3". List.

Also user asked "states the 409 message verbatim": "You can hold at most 3 upcoming Bookings. Cancel one before booking another." Use exact. And "uses only glossary terms." Need careful capitalization of glossary terms in ADR. Even ordinary words okay, but concept terms capitalized as in glossary: User, Role, Student, Staff, Room, Slot, Booking, Active Booking, Cancellation, Held Slot, Free Slot, Day grid, Conflict, Restricted Room, Current User, Upcoming Booking, Booking Limit. Avoid avoided terms: "account", "cap", etc. Wait user asked add "cap", "quota", "allowance" to Avoid list for this rule. In ADR do not use "cap" or "quota"/"allowance" as nouns for the rule. But user himself used cap; when writing ADR, avoid "cap" entirely? The glossary avoid list for this rule includes cap, quota, allowance. "uses only glossary terms" maybe we should title "Booking Limit". Avoid word "cap", "limit" maybe "limit" is in Booking Limit. Use "Booking Limit" consistently. Could say "the Booking Limit" not "cap". Avoid "cancelled" maybe Cancellation/Cancelled? Glossary uses "cancelled" plain; fine. Avoid "reservation", "account", "admin" etc. Could mention ADR-0012/0024. For rejected alternatives using avoided words? We can say "per-Role Booking Limits (rejected...)" avoid "cap". For "configurable Booking Limit". Good.

Also "ADR for every decision" now one ADR-0025 with all decisions. Need write file `docs/adr/0025-booking-limit.md` and update GLOSSARY.md. Also skill says don't act until user confirms shared understanding. User just answered Q7, not explicit confirmation? Q7 yes but frontier now maybe empty; should ask final confirmation before editing. The user's last message answered Q7; per skill, need ask "confirm shared understanding" before acting. But maybe they expect us to proceed once frontier empty? Skill explicitly: "Do not act on it until the user confirms you have reached a shared understanding." We need one final check question. Could summarize all decisions and ask confirmation. That's another single question, recommended yes. Let's do that. Also mention we haven't found any remaining questions; when they confirm I will update GLOSSARY.md and write ADR-0025. Maybe include full summary so confirmation meaningful.

Need be careful "one question at a time". Ask Q8 final: "Is this shared understanding complete and should I now update GLOSSARY.md and write ADR-0025?" with concise recap. Recommendation yes. No tool calls yet (we already read). Then after user confirms we edit docs. Let's formulate recap including all key decisions and rejected alternatives? Could be somewhat detailed but good to confirm.

Also mention we'll preserve no app code/issues. Let's ask Q8.

❓ **Q8** - **Shared understanding — ready to write the docs?**: Here is the complete design as I understand it:

- **Counting:** The **Booking Limit** counts each **Upcoming Booking** that is also an **Active Booking**, one per **Booking** regardless of length. Cancelled **Bookings** and **Past Bookings** (first **Slot** already started) do not count. **ADR-0007** stays in force, so two different **Rooms** in the same **Slot** remain allowed.
- **Limit:** 3, as a named constant alongside the 3-hour and 14-day limits. Same for every **Role**, with no configuration screen. `count >= 3` refuses, never `== 3`.
- **Enforcement:** One transaction locks the **User** row, counts the **User**'s **Upcoming Bookings** that are **Active Bookings**, and inserts only if the count is below 3. Service-seam test first. If H2 in file mode cannot deterministically prove the lock, I stop and tell you before any implementation, and ADR-0025 records that testing limit.
- **Refusal:** Booking form GET and POST both return **409 Conflict** with the exact message `You can hold at most 3 upcoming Bookings. Cancel one before booking another.`No Book button; nothing saved. **Day grid** unchanged; no counter on My Bookings. Full-cycle test: 3 accepted, 4th refused, one cancelled, 4th accepted.
- **Existing data:** Grandfathered. A **User** with 4 **Upcoming Bookings** keeps all 4, is refused new ones, and can book again once the count drops below 3. No automatic **Cancellation**, no migration.
- **Glossary:** Add **Booking Limit** and **Upcoming Booking**, keep **Active Booking**, and add "cap", "quota" and "allowance" to the Avoid list for **Booking Limit**.
- **Docs:** One new ADR-0025 adding to ADR-0004 and keeping ADR-0007; no ADR superseded; every rejected alternative from Q1–Q5 listed; glossary terms only; no application code and no GitHub issues created.

Have we reached shared understanding — shall I now update `GLOSSARY.md` and write `docs/adr/0025-booking-limit.md`?

➡️ Yes — the tree is complete; proceed with those two documentation changes only.

---

## User

Yes, proceed with those two documentation changes only. Two additions: (1) in GLOSSARY.md, include the one-line example showing a cancelled Upcoming Booking is listed under Upcoming on My Bookings but does not count toward the Booking Limit. (2) In ADR-0025, record the test list for the ticket: the full cycle (3 accepted, 4th refused, one cancelled, 4th accepted), the grandfathered User with 4 Upcoming Bookings, and the service-seam lock test. Do not write any application code and do not create any issues. 

---

## Assistant

_Thinking:_

Now update GLOSSARY.md and write docs/adr/0025-booking-limit.md. Need carefully use glossary terms, include one-line example in glossary, test list in ADR, rejected alternatives from Q1-Q5, 409 message verbatim, notes adds to ADR-0004 keeps ADR-0007, H2 caveat, count >=3, glossary avoid list.

Let's draft GLOSSARY additions. Where place? After Active Booking perhaps, before Cancellation? Add Upcoming Booking and Booking Limit after Active Booking maybe. Need current terms ordering logical. Let's insert:

**Upcoming Booking**:
A **Booking** whose first **Slot** has not started yet, whether cancelled or not; a **Booking** whose first **Slot** has started is a **Past Booking**. This is the boundary used by the Upcoming section on My Bookings and by **Cancellation**.
_Avoid_: future booking, current booking

Hmm glossary terms should maybe avoid adding Past Booking unless defined. We can define Past Booking? The user only asked add Upcoming Booking. Could mention "past" lowercase. Existing My Bookings has Past heading. To use glossary terms only in ADR, maybe define Past Booking too? But user explicitly approved add Booking Limit and Upcoming Booking, keep Active Booking. Adding Past Booking wasn't approved. Avoid new term Past Booking; phrase "a **Booking** whose first **Slot** has started does not count." Don't capitalize past. In ADR say "**Bookings** whose first **Slot** has started". Good.

**Upcoming Booking**:
A **Booking** whose first **Slot** has not started yet, whether or not it is cancelled. This follows the Upcoming section on My Bookings. Only **Upcoming Bookings** that are also **Active Bookings** count toward the **Booking Limit**.
Example: a cancelled **Upcoming Booking** is listed under Upcoming on My Bookings but does not count toward the **Booking Limit**.
_Avoid_: future booking, current booking

Need "Cancelled" maybe lowercase as existing. "Cancellation" defined as act; cancelled booking term okay.

**Booking Limit**:
The rule that one **User** may hold at most 3 **Upcoming Bookings** that are also **Active Bookings** at once. Each **Booking** counts once regardless of length; cancelled **Bookings** do not count. The same limit applies to every **Role**.
_Avoid_: cap, quota, allowance

Maybe include "My Bookings" is a screen not glossary term. Existing glossary uses app terms; fine.

Ordering maybe after Active Booking before Cancellation. Cancellation refers first Slot; Upcoming aligns. Fine.

Now ADR-0025. Need consistent style matching existing ADRs: `# Title`, possibly status note if superseded (none). Para/paragraphs style. Include:
- Decision: Booking Limit: one User may hold at most 3 Upcoming Bookings that are also Active Bookings at once. Count one per Booking regardless length. Cancelled don't count. Bookings whose first Slot has started don't count. Applies every Role. Adds to ADR-0004 and keeps ADR-0007 (one User may hold two different Rooms in same Slot).
- Fixed constant: named constant beside 3h/14d e.g. MAX_UPCOMING_ACTIVE_BOOKINGS_PER_USER = 3; no config screen. `count >= 3` refuses, never `== 3`. Existing grandfather.
- Enforcement: in one transaction lock User row, count upcoming active bookings, insert if <3. Mirrors ADR-0007 atomic guarantee. Reject plain count-then-insert and DB constraint.
- Refusal: booking form GET and POST 409 Conflict with exact message, no Book button, nothing saved; Day grid unchanged; My Bookings no counter. Full-cycle etc.
- Rejected alternatives from Q1-Q5 list. Need list all. Could structure "Considered options:" sentence(s) as existing ADRs do. Let's enumerate carefully based on Q1-Q5 answers:
  Q1: 
   - restricting only overlapping Bookings/forbidding one User holding two Rooms in same Slot: rejected: change request about hoarding many Bookings in advance across days; ADR-0007 already decided legitimate two-Room same-Slot cases; a time-overlap rule wouldn't stop scatter.
   - counting total Slots/hours rather than Bookings: Was not explicitly "Q1 to Q5" maybe Q1 says one each regardless of length. Include: "counting Slots or hours rather than Bookings (rejected: the request is about how many Bookings a User holds, and one Booking counts once regardless of length)". Good.
   - counting cancelled or started Bookings: rejected: cancelled no longer holds Slots (ADR-0024? Glossary says cancelled no longer holds Room), started is in past / same boundary as Cancellation and Upcoming; "a Booking in Past never counts".
  Q2:
   - limit of 5 (or higher): rejected: 3 easy to demonstrate and test. Note the initial recommendation was 5, user chose 3. Should record "a higher Booking Limit such as 5 (rejected: 3 is easier to demonstrate and test)".
   - per-Role Booking Limits: rejected: second permission axis with no stated need; same rule for every Role like ADR-0004.
   - configurable Booking Limit / configuration screen: rejected: no screen asked for, fixed domain rule like existing 3-hour and 14-day limits.
  Q3:
   - plain count-then-insert without a lock: rejected: two simultaneous requests both pass count and exceed 3, same race ADR-0007 rejected.
   - database constraint: rejected: count depends on status and time, not a simple uniqueness invariant; row lock keeps atomic guarantee small. Maybe "a database unique constraint cannot express a time-dependent per-User count." Good.
  Q4:
   - refusing only on POST after form submission / only on submit: rejected: form should show refusal before choosing end/Bok; both GET and POST refused.
   - 400 Bad Request like other rule refusals: rejected: reaching the limit is state-based, 409 Conflict consistent with other state-based refusals.
   - changing Day grid to hide Free Slots/links: rejected: Day grid shows Room availability shared across Users; the Booking Limit is per User, so Day grid unchanged.
   - counter/banner on My Bookings: rejected: no new counter requested; Upcoming list already shows what to cancel. (Could say "adding a remaining-Booking counter on My Bookings (rejected: Upcoming list already shows the Bookings to cancel; no new counter needed)").
   - showing Book button then refusing after submit maybe same as only POST.
  Q5:
   - auto-cancelling excess Bookings: rejected: contradicts ADR-0024 owner-only Cancellation.
   - data migration to cancel/delete existing Bookings: rejected: would destroy records / same Cancellation ownership violation; existing Bookings grandfathered. User said "auto-cancellation and a migration were rejected." List both.
   - refusing only when count == 3: rejected: a grandfathered User with 4 could book another; `count >= 3` refuses.
- Grandfathering explicit.
- Test limit for ticket: record test list:
  - full cycle: 3 accepted, 4th refused, one cancelled, 4th accepted.
  - grandfathered User with 4 Upcoming Bookings is refused, keeps all 4, can book again once count drops below 3.
  - service-seam lock test: first at service seam; probes/ demonstrates lock atomicity. Also form/controller tests for 409? The user said record test list "the full cycle..., the grandfathered..., and the service-seam lock test." Could include controller refusal? They specified those three. Should include at least those. Maybe mention form GET/POST 409 tests? "test list for the ticket" maybe exactly those three, but ADR could include behavior tests for 409. However user said record the test list: the three. Better keep exactly those three to avoid overpromise? Yet refusal behavior needs tests too; but "ticket" will have acceptance tests. I'd list those three plus maybe controller/form tests? Hmm user specifically says "record the test list for the ticket: the full cycle (...), the grandfathered User with 4 Upcoming Bookings, and the service-seam lock test." Use those three items. Maybe mention 409 GET/POST covered by tests? Don't add beyond? Could say "Test list for the ticket: ..." with three bullets. Good.
- H2 caveat: "The service-seam concurrency test must be deterministic. If H2 in file mode cannot demonstrate the User-row lock deterministically, stop and report that limit before implementation, and record it here." User said "If H2 in file mode cannot demonstrate it deterministically, tell me before implementing, and record that limit in the ADR." We should phrase as consequence/constraint: "Testing limit: ... must first be verified with a deterministic service-seam lock test; if H2 in file mode cannot demonstrate the lock deterministically, implementation must pause and this ADR must record that limitation." I think good.
- Use only glossary terms. Avoid "cap"/"quota"/"allowance" because Avoid list for Booking Limit. Avoid "account", member, profile, login, reservation, event, timeslot, interval, clash, overlap? Overlap not forbidden? Conflict avoid: clash, overlap? Glossary Conflict says two active bookings... common Slot. Avoid "clash, overlap". So in ADR describe "share a **Slot**" or "Hold overlapping"? Better avoid word overlap to honor only glossary terms. Use "two different **Rooms** in the same **Slot**". Good.
- Avoid "Admin" etc. Avoid "student/staff lowercase"; capitalize Role names.
- Avoid "canceled" single-l vs "cancelled" existing uses cancelled (double l). Use "cancelled".
- Use "Booking Limit" capitalized when term; "Upcoming Booking", "Active Booking", "Booking", "User", "Role", "Slot", "Room", "Day grid". "My Bookings" UI page name not glossary term but fine. "Current User" not needed. "Building hours", "Booking horizon", "Restricted Room" not relevant. "Schedule" avoid.
- "cancelled" in glossary Integrity? Fine.
- "holds" use "hold" as in change request and glossary "holds its Slots"; okay.
- "test" plain.

Let's write with edit for GLOSSARY and write ADR file. Then maybe verify content with read? Good. No application code, no issues. Also maybe run git status to confirm only docs? Not necessary but can check. Let's edit.

**Tool: edit**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\GLOSSARY.md",
  "oldString": "**Active Booking**:\nA **Booking** that has not been cancelled. Only an **Active Booking** holds its **Slots**.\n_Avoid_: live booking, current booking\n\n**Cancellation**:",
  "newString": "**Active Booking**:\nA **Booking** that has not been cancelled. Only an **Active Booking** holds its **Slots**.\n_Avoid_: live booking, current booking\n\n**Upcoming Booking**:\nA **Booking** whose first **Slot** has not started yet, whether or not it is cancelled. This is the boundary of the Upcoming section on My Bookings. Only an **Upcoming Booking** that is also an **Active Booking** counts toward the **Booking Limit**.\nExample: a cancelled **Upcoming Booking** is listed under Upcoming on My Bookings but does not count toward the **Booking Limit**.\n_Avoid_: future booking, current booking\n\n**Booking Limit**:\nThe rule that one **User** may hold at most 3 **Upcoming Bookings** that are also **Active Bookings** at once. Each **Booking** counts once regardless of length; cancelled **Bookings** do not count. The same limit applies to every **Role**.\n_Avoid_: cap, quota, allowance\n\n**Cancellation**:"
}
```

Edited GLOSSARY.md (1 replacement)

**Tool: write**

**Input:**
```json
{
  "path": "C:\\Users\\Said\\campus-room-booking\\docs\\adr\\0025-booking-limit.md",
  "content": "# A User may hold at most 3 upcoming Active Bookings (the Booking Limit)\n\nA **User** may hold at most 3 **Upcoming Bookings** that are also **Active Bookings** at once. Each **Booking** counts once regardless of length. Cancelled **Bookings** do not count, and a **Booking** whose first **Slot** has started does not count. The **Booking Limit** is 3 for every **Role**.\n\nThis adds to ADR-0004, which sets the 3-hour and 14-day limits, and keeps ADR-0007 in force: one **User** may still hold two different **Rooms** in the same **Slot** within the **Booking Limit**. No existing ADR is superseded.\n\nThe **Booking Limit** is a fixed domain rule with a named constant alongside the 3-hour and 14-day limits. There is no configuration screen. The rule refuses when the count is at least 3, never only when it is exactly 3.\n\nExisting **Bookings** are grandfathered: a **User** who already holds more than 3 **Upcoming Bookings** that are **Active Bookings** keeps all of them, is refused new **Bookings** while the count is at least 3, and can book again once the count drops below 3. There is no automatic **Cancellation** and no data migration.\n\nEnforcement is atomic in one transaction: lock the **User** row, count that **User**'s **Upcoming Bookings** that are **Active Bookings**, and insert the new **Booking** only if the count is below 3. This mirrors ADR-0007's requirement that a race cannot break the rule.\n\nWhen the count is at least 3, the booking form GET and POST both return 409 Conflict with the exact message \"You can hold at most 3 upcoming Bookings. Cancel one before booking another.\" The Book button is not shown, and nothing is saved on refusal. The **Day grid** is unchanged, and My Bookings gets no new counter.\n\nTest list for the ticket:\n\n- Full cycle: 3 **Bookings** accepted, a 4th refused, one cancelled, the 4th accepted.\n- Grandfathered **User** with 4 **Upcoming Bookings**: refused a new **Booking**, keeps all 4, and can book again once the count drops below 3.\n- Service-seam lock test, written first, proving the **User**-row lock prevents two simultaneous requests from both taking the last place. If H2 in file mode cannot demonstrate the lock deterministically, stop and report that limit before implementation, and record it in this ADR.\n\nConsidered options:\n\n- Counting only **Bookings** that share a **Slot** (rejected: hoarding spreads across days, so this would not stop it, and it would forbid the two different **Rooms** in the same **Slot** that ADR-0007 allows).\n- Counting **Slots** or hours instead of **Bookings** (rejected: the request is how many **Bookings** one **User** holds, and each **Booking** counts once regardless of length).\n- Counting cancelled or started **Bookings** (rejected: a cancelled **Booking** no longer holds its **Slots**, and a **Booking** whose first **Slot** has started is not held; this matches the Upcoming boundary and **Cancellation**).\n- A higher **Booking Limit** such as 5 (rejected: 3 is easier to demonstrate and test).\n- Per-**Role** Booking Limits (rejected: a second permission axis with no stated need, and the ADR-0004 limits already hold for every **Role**).\n- A configurable **Booking Limit** or configuration screen (rejected: a fixed domain rule with a named constant, like the 3-hour and 14-day limits, needs no maintenance surface).\n- Plain count-then-insert without a lock (rejected: two simultaneous requests both pass the count and exceed 3, the same race ADR-0007 rejected).\n- A database constraint (rejected: the count depends on status and time and cannot express this per-**User** rule as a simple uniqueness constraint).\n- Refusing only on POST (rejected: the form should show the refusal on GET before the **User** chooses an end, while POST remains the authoritative check).\n- 400 Bad Request for the refusal (rejected: reaching the **Booking Limit** is a state-based refusal, so 409 Conflict is consistent with the other state-based refusals).\n- Hiding **Free Slots** or links on the **Day grid** (rejected: the **Day grid** shows **Room** availability shared by all **Users**, while the **Booking Limit** is per **User**).\n- A remaining-**Booking** counter on My Bookings (rejected: the Upcoming list already shows the **Bookings** to cancel, and no new counter was asked for).\n- Automatic **Cancellation** of excess **Bookings** (rejected: contradicts ADR-0024, where only the owning **User** may cancel).\n- A data migration cancelling or deleting excess **Bookings** (rejected: it would destroy records and contradict ADR-0024; existing **Bookings** are grandfathered).\n- Refusing only when the count is exactly 3 (rejected: a grandfathered **User** with 4 could book a 5th; the rule refuses when the count is at least 3).\n"
}
```

Created file successfully: docs/adr/0025-booking-limit.md

---

## Assistant

_Thinking:_

Need verify wording "uses only glossary terms". I see "configuration screen" fine; "maintenance surface" not avoided term. "Current" no. "clash/overlap" none. "cap" not present? Check "configuration" contains "cap" substring but not word. "Cancel" terms fine. "Booking Limit" uses "limit" defined. "Upcoming list" fine. "ADR-0004" etc. "Admin" none. "account" none. Maybe "per-Role Booking Limits" plural fine. Good.

Need maybe "Bookings whose first Slot has started" is not a glossary term; fine.

Check GLOSSARY example user asked one-line example; we have exactly one line. Good.

Maybe verify git diff/status.

**Tool: shell**

**Input:**
```json
{
  "command": "git status --short && git diff -- GLOSSARY.md",
  "workdir": "C:\\Users\\Said\\campus-room-booking"
}
```

 M GLOSSARY.md
 M docs/change-request.md
?? docs/adr/0025-booking-limit.md
warning: in the working copy of 'GLOSSARY.md', LF will be replaced by CRLF the next time Git touches it
diff --git a/GLOSSARY.md b/GLOSSARY.md
index 000acfb..550bac2 100644
--- a/GLOSSARY.md
+++ b/GLOSSARY.md
@@ -52,6 +52,15 @@ _Avoid_: reservation, event
 A **Booking** that has not been cancelled. Only an **Active Booking** holds its **Slots**.
 _Avoid_: live booking, current booking
 
+**Upcoming Booking**:
+A **Booking** whose first **Slot** has not started yet, whether or not it is cancelled. This is the boundary of the Upcoming section on My Bookings. Only an **Upcoming Booking** that is also an **Active Booking** counts toward the **Booking Limit**.
+Example: a cancelled **Upcoming Booking** is listed under Upcoming on My Bookings but does not count toward the **Booking Limit**.
+_Avoid_: future booking, current booking
+
+**Booking Limit**:
+The rule that one **User** may hold at most 3 **Upcoming Bookings** that are also **Active Bookings** at once. Each **Booking** counts once regardless of length; cancelled **Bookings** do not count. The same limit applies to every **Role**.
+_Avoid_: cap, quota, allowance
+
 **Cancellation**:
 The act by which the owning **User** withdraws a **Booking** before its first **Slot**. A cancelled **Booking** keeps its record but no longer holds its **Room**.
 _Avoid_: deletion, removal, revocation


---

## Assistant

_Thinking:_

docs/change-request.md modified before us? We didn't touch it. Pre-existing user work; don't touch. Done. Summarize changes.

Updated the two documentation files only:

- `GLOSSARY.md`: added **Upcoming Booking** (with the one-line My Bookings example) and **Booking Limit**, including the avoided terms “cap”, “quota” and “allowance”.
- `docs/adr/0025-booking-limit.md`: recorded the full decision, atomic User-row lock, verbatim 409 message, grandfathering, H2 testing caveat, ticket test list, and all rejected alternatives from Q1–Q5. It notes that it adds to ADR-0004 and keeps ADR-0007, with no ADR superseded.

No application code was written and no issues were created.
