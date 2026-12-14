# Recurring bookings, notifications, waitlists and timetable import are out of scope

This version does see, book and cancel, with Role-based Restricted Rooms and named holders. Recurring Bookings, email reminders or confirmations, waitlists for held Slots and import of the existing campus timetable are explicitly not built.

Recurrence brings rules and exceptions; notifications bring an SMTP dependency; a waitlist brings a queue plus a way to tell people a Slot freed up; import brings an integration whose source system and format nobody has named. Each deserves its own decision and, ideally, evidence that it is the actual pain. A class that needs Tuesday 10:00 every week can book it 14 times; if that becomes common, that is the evidence for the follow-up.
