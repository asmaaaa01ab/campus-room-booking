# The day grid is the home page, and booking starts from a free Slot

The home page is today's Day grid. Arrows move one day at a time, a free Slot links to a booking form prefilled with that Room, date and start, and the end is chosen from the Slots that remain free consecutively. The flow needs no JavaScript.

Considered options: drag-to-select on the grid (rejected: better with a mouse and worse with a keyboard or a phone, and it hides the booking rules in drag mechanics); the booking form as home with the grid elsewhere (rejected: it is what the warm-up did, and it is why nothing showed what was free); a week timetable with booking modals (rejected: more surface to build, and a modal hides the confirmation step). Prefilling also removes the "end before start" error instead of merely reporting it. The cost is a round trip to the form, which is the confirmation step a Booking should have anyway.
