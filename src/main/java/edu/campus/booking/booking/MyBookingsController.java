package edu.campus.booking.booking;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;
import jakarta.servlet.http.HttpSession;

@Controller
public class MyBookingsController {

	static final String CURRENT_USER_ID = "currentUserId";

	private static final DateTimeFormatter DATE_LABEL = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",
			Locale.ENGLISH);

	private static final Comparator<Booking> CHRONOLOGICAL = Comparator.comparing(Booking::getDate)
			.thenComparing(Booking::getStart);

	private final UserRepository users;
	private final BookingRepository bookings;
	private final BookingRules bookingRules;

	public MyBookingsController(UserRepository users, BookingRepository bookings, BookingRules bookingRules) {
		this.users = users;
		this.bookings = bookings;
		this.bookingRules = bookingRules;
	}

	@GetMapping("/bookings")
	public String myBookings(Model model, HttpSession session) {
		Long currentUserId = (Long) session.getAttribute(CURRENT_USER_ID);
		User currentUser = currentUserId == null ? null : users.findById(currentUserId).orElse(null);
		if (currentUser == null) {
			return "redirect:/";
		}
		List<Booking> mine = bookings.findByUser(currentUser);
		model.addAttribute("users", users.findAll(Sort.by("displayName")));
		model.addAttribute("currentUser", currentUser);
		model.addAttribute("upcomingBookings", mine.stream()
				.filter(booking -> !bookingRules.hasStarted(booking.getDate(), booking.getStart()))
				.sorted(CHRONOLOGICAL)
				.map(BookingEntry::new)
				.toList());
		model.addAttribute("pastBookings", mine.stream()
				.filter(booking -> bookingRules.hasStarted(booking.getDate(), booking.getStart()))
				.sorted(CHRONOLOGICAL.reversed())
				.map(BookingEntry::new)
				.toList());
		return "booking/my-bookings";
	}

	static class BookingEntry {

		private final Booking booking;

		private final String dateLabel;

		private final String slotLabel;

		BookingEntry(Booking booking) {
			this.booking = booking;
			this.dateLabel = booking.getDate().format(DATE_LABEL);
			this.slotLabel = booking.getStart() + "–" + booking.getEnd();
		}

		public Booking getBooking() {
			return booking;
		}

		public String getDateLabel() {
			return dateLabel;
		}

		public String getSlotLabel() {
			return slotLabel;
		}

	}

}
