package edu.campus.booking.booking;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.booking.room.Room;
import edu.campus.booking.user.User;

@Service
public class BookingService {

	static final String CONFLICT_MESSAGE =
			"That Room is no longer free for one of those Slots. Choose another end.";
	static final String NOT_OWNING_USER_MESSAGE = "You can cancel only your own Booking.";
	static final String ALREADY_STARTED_MESSAGE =
			"A Booking cannot be cancelled once its first Slot has started.";
	static final String ALREADY_CANCELLED_MESSAGE = "This Booking is already cancelled.";

	private final BookingRepository bookings;
	private final SlotRepository slots;
	private final BookingRules rules;

	public BookingService(BookingRepository bookings, SlotRepository slots, BookingRules rules) {
		this.bookings = bookings;
		this.slots = slots;
		this.rules = rules;
	}

	@Transactional
	public Booking book(User user, Room room, LocalDate date, LocalTime start, LocalTime end) {
		rules.checkRange(date, start, end);
		try {
			Booking booking = bookings.save(new Booking(user, room, date, start, end));
			for (LocalTime slot = start; slot.isBefore(end); slot = slot.plusMinutes(30)) {
				slots.save(new Slot(booking, room, date, slot));
			}
			slots.flush();
			return booking;
		}
		catch (DataIntegrityViolationException ex) {
			throw new ConflictException(CONFLICT_MESSAGE);
		}
	}

	@Transactional
	public void cancel(Booking booking, User user) {
		if (!booking.getUser().getId().equals(user.getId())) {
			throw new NotOwningUserException(NOT_OWNING_USER_MESSAGE);
		}
		if (booking.isCancelled()) {
			throw new CancellationRefusedException(ALREADY_CANCELLED_MESSAGE);
		}
		if (rules.hasStarted(booking.getDate(), booking.getStart())) {
			throw new CancellationRefusedException(ALREADY_STARTED_MESSAGE);
		}
		booking.cancel();
		bookings.save(booking);
		slots.deleteByBooking(booking);
	}

}
