# Bookings sit on a fixed 30-minute grid within building hours

A Booking starts and ends on a 30-minute boundary between 08:00 and 20:00, and may span several consecutive half-hours. This makes "see what is free" a day grid of Rooms against half-hour columns that can be read in one glance, and keeps conflict checks exact instead of fuzzy.

Considered options: free start and end to the minute (rejected: the free/held view becomes ragged and full of 13:07–13:52 bookings that cannot be compared at a glance); one Booking per fixed slot (rejected: a two-hour session becomes four Bookings, which breaks "who has this room" and turns cancellation into four actions). The grid is a hard-to-reverse decision because the day view, the validation rules and every existing Booking depend on it.
