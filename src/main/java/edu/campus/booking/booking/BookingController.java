package edu.campus.booking.booking;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class BookingController {

	private static final String CURRENT_USER_ID = "currentUserId";
	private static final DateTimeFormatter DATE_LABEL = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",
			Locale.ENGLISH);

	private final UserRepository users;
	private final RoomRepository rooms;
	private final BookingRepository bookings;
	private final SlotRepository slots;
	private final BookingService bookingService;
	private final BookingRules bookingRules;
	private final RestrictedRoomRule restrictedRoomRule;

	public BookingController(UserRepository users, RoomRepository rooms, BookingRepository bookings,
			SlotRepository slots, BookingService bookingService, BookingRules bookingRules,
			RestrictedRoomRule restrictedRoomRule) {
		this.users = users;
		this.rooms = rooms;
		this.bookings = bookings;
		this.slots = slots;
		this.bookingService = bookingService;
		this.bookingRules = bookingRules;
		this.restrictedRoomRule = restrictedRoomRule;
	}

	@GetMapping("/bookings/new")
	public String form(@RequestParam Long roomId, @RequestParam LocalDate date, @RequestParam LocalTime start,
			Model model, HttpSession session, HttpServletResponse response) {
		User currentUser = currentUser(session);
		if (currentUser == null) {
			return "redirect:/";
		}
		Room room = rooms.findById(roomId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

		try {
			restrictedRoomRule.check(currentUser, room);
		}
		catch (RestrictedRoomRefusedException ex) {
			response.setStatus(HttpStatus.FORBIDDEN.value());
			return formView(room, date, start, ex.getMessage(), false, currentUser, model);
		}

		String error = null;
		boolean canBook = true;
		try {
			bookingRules.checkStart(date, start);
			bookingService.checkBookingLimit(currentUser);
		}
		catch (BookingRefusedException ex) {
			response.setStatus(HttpStatus.BAD_REQUEST.value());
			error = ex.getMessage();
			canBook = false;
		}
		catch (BookingLimitException ex) {
			response.setStatus(HttpStatus.CONFLICT.value());
			error = ex.getMessage();
			canBook = false;
		}

		return formView(room, date, start, error, canBook, currentUser, model);
	}

	@GetMapping("/bookings/{id}")
	public String confirmation(@PathVariable Long id, Model model, HttpSession session) {
		User currentUser = currentUser(session);
		if (currentUser == null) {
			return "redirect:/";
		}
		Booking booking = bookings.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		return confirmationView(booking, currentUser, null, model);
	}

	@PostMapping("/bookings/{id}/cancellation")
	public String cancel(@PathVariable Long id, HttpSession session, Model model, HttpServletResponse response) {
		User currentUser = currentUser(session);
		if (currentUser == null) {
			return "redirect:/";
		}
		Booking booking = bookings.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		try {
			bookingService.cancel(booking, currentUser);
		}
		catch (NotOwningUserException ex) {
			response.setStatus(HttpStatus.FORBIDDEN.value());
			return confirmationView(booking, currentUser, ex.getMessage(), model);
		}
		catch (CancellationRefusedException ex) {
			response.setStatus(HttpStatus.CONFLICT.value());
			return confirmationView(booking, currentUser, ex.getMessage(), model);
		}
		return "redirect:/bookings/" + booking.getId();
	}

	@PostMapping("/bookings")
	public String book(@RequestParam Long roomId, @RequestParam LocalDate date, @RequestParam LocalTime start,
			@RequestParam LocalTime end, HttpSession session, Model model, HttpServletResponse response) {
		User currentUser = currentUser(session);
		if (currentUser == null) {
			return "redirect:/";
		}
		Room room = rooms.findById(roomId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

		try {
			restrictedRoomRule.check(currentUser, room);
		}
		catch (RestrictedRoomRefusedException ex) {
			response.setStatus(HttpStatus.FORBIDDEN.value());
			return formView(room, date, start, ex.getMessage(), false, currentUser, model);
		}

		try {
			bookingRules.checkRange(date, start, end);
		}
		catch (BookingRefusedException ex) {
			response.setStatus(HttpStatus.BAD_REQUEST.value());
			return formView(room, date, start, ex.getMessage(), canStart(date, start), currentUser, model);
		}

		if (!endOptions(room, date, start).contains(end)) {
			response.setStatus(HttpStatus.BAD_REQUEST.value());
			return formView(room, date, start,
					"Choose an end from the Free Slots that follow the start Slot.", true, currentUser, model);
		}

		try {
			Booking booking = bookingService.book(currentUser, room, date, start, end);
			return "redirect:/bookings/" + booking.getId();
		}
		catch (BookingLimitException ex) {
			response.setStatus(HttpStatus.CONFLICT.value());
			return formView(room, date, start, ex.getMessage(), false, currentUser, model);
		}
		catch (ConflictException ex) {
			response.setStatus(HttpStatus.CONFLICT.value());
			return formView(room, date, start, ex.getMessage(), true, currentUser, model);
		}
	}

	private User currentUser(HttpSession session) {
		Long currentUserId = (Long) session.getAttribute(CURRENT_USER_ID);
		return currentUserId == null ? null : users.findById(currentUserId).orElse(null);
	}

	private boolean canCancel(Booking booking, User currentUser) {
		return booking.getUser().getId().equals(currentUser.getId())
				&& !booking.isCancelled()
				&& !bookingRules.hasStarted(booking.getDate(), booking.getStart());
	}

	private String confirmationView(Booking booking, User currentUser, String error, Model model) {
		addCommonAttributes(model, currentUser);
		model.addAttribute("booking", booking);
		model.addAttribute("dateLabel", booking.getDate().format(DATE_LABEL));
		model.addAttribute("canCancel", canCancel(booking, currentUser));
		model.addAttribute("error", error);
		return "booking/confirmation";
	}

	private String formView(Room room, LocalDate date, LocalTime start, String error, boolean canBook,
			User currentUser, Model model) {
		addCommonAttributes(model, currentUser);
		model.addAttribute("room", room);
		model.addAttribute("date", date);
		model.addAttribute("dateLabel", date.format(DATE_LABEL));
		model.addAttribute("start", start);
		model.addAttribute("endOptions", endOptions(room, date, start));
		model.addAttribute("error", error);
		model.addAttribute("canBook", canBook);
		return "booking/form";
	}

	private boolean canStart(LocalDate date, LocalTime start) {
		try {
			bookingRules.checkStart(date, start);
			return true;
		}
		catch (BookingRefusedException ex) {
			return false;
		}
	}

	private void addCommonAttributes(Model model, User currentUser) {
		model.addAttribute("users", users.findAll(Sort.by("displayName")));
		model.addAttribute("currentUser", currentUser);
	}

	private List<LocalTime> endOptions(Room room, LocalDate date, LocalTime start) {
		Set<LocalTime> held = slots.findByRoomAndDate(room, date).stream()
				.map(Slot::getStart)
				.collect(Collectors.toSet());
		List<LocalTime> ends = new ArrayList<>();
		if (!isSlotStart(start)) {
			return ends;
		}
		for (LocalTime slot = start; slot.isBefore(BookingRules.BUILDING_HOURS_END) && !held.contains(slot);
				slot = slot.plusMinutes(30)) {
			LocalTime end = slot.plusMinutes(30);
			if (Duration.between(start, end).toMinutes() > BookingRules.MAX_BOOKING_MINUTES) {
				break;
			}
			ends.add(end);
		}
		return ends;
	}

	private boolean isSlotStart(LocalTime time) {
		return !time.isBefore(BookingRules.BUILDING_HOURS_START)
				&& time.isBefore(BookingRules.BUILDING_HOURS_END)
				&& time.getMinute() % 30 == 0 && time.getSecond() == 0 && time.getNano() == 0;
	}

}
