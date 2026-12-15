package edu.campus.booking.daygrid;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.campus.booking.booking.BookingRules;
import edu.campus.booking.booking.RestrictedRoomRule;
import edu.campus.booking.booking.Slot;
import edu.campus.booking.booking.SlotRepository;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class DayGridController {

	static final String CURRENT_USER_ID = "currentUserId";
	static final String DATE_OUTSIDE_HORIZON_MESSAGE = "That date is outside the Booking horizon.";

	private static final DateTimeFormatter DATE_LABEL = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",
			Locale.ENGLISH);

	private final UserRepository users;
	private final RoomRepository rooms;
	private final SlotRepository slots;
	private final BookingRules bookingRules;
	private final RestrictedRoomRule restrictedRoomRule;

	public DayGridController(UserRepository users, RoomRepository rooms, SlotRepository slots,
			BookingRules bookingRules, RestrictedRoomRule restrictedRoomRule) {
		this.users = users;
		this.rooms = rooms;
		this.slots = slots;
		this.bookingRules = bookingRules;
		this.restrictedRoomRule = restrictedRoomRule;
	}

	@GetMapping("/")
	public String home(@RequestParam(required = false) LocalDate date, Model model, HttpSession session,
			HttpServletResponse response) {
		model.addAttribute("users", users.findAll(Sort.by("displayName")));
		Long currentUserId = (Long) session.getAttribute(CURRENT_USER_ID);
		User currentUser = currentUserId == null ? null : users.findById(currentUserId).orElse(null);
		model.addAttribute("currentUser", currentUser);
		if (currentUser != null) {
			LocalDate today = bookingRules.today();
			LocalDate horizonEnd = bookingRules.horizonEnd();
			LocalDate shownDate = date == null ? today : date;
			if (shownDate.isAfter(horizonEnd)) {
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				model.addAttribute("error", DATE_OUTSIDE_HORIZON_MESSAGE);
				return "daygrid/index";
			}
			model.addAttribute("date", shownDate);
			model.addAttribute("dateLabel", shownDate.format(DATE_LABEL));
			model.addAttribute("readOnly", shownDate.isBefore(today));
			model.addAttribute("previousDate", shownDate.minusDays(1));
			model.addAttribute("nextDate", shownDate.isBefore(horizonEnd) ? shownDate.plusDays(1) : null);
			List<Room> allRooms = rooms.findAll(Sort.by("name"));
			model.addAttribute("rooms", allRooms);
			model.addAttribute("bookableRoomIds", allRooms.stream()
					.filter(room -> restrictedRoomRule.canBook(currentUser, room))
					.map(Room::getId)
					.collect(Collectors.toSet()));
			model.addAttribute("slots", slots());
			model.addAttribute("pastSlots", pastSlots(shownDate));
			model.addAttribute("heldSlots", heldSlots(shownDate));
		}
		return "daygrid/index";
	}

	@PostMapping("/switcher")
	public String switchUser(@RequestParam Long userId, HttpSession session) {
		if (users.existsById(userId)) {
			session.setAttribute(CURRENT_USER_ID, userId);
		}
		return "redirect:/";
	}

	private Map<Long, Map<LocalTime, String>> heldSlots(LocalDate date) {
		return slots.findByDate(date).stream()
				.collect(Collectors.groupingBy(slot -> slot.getRoom().getId(),
						Collectors.toMap(Slot::getStart, slot -> holderLabel(slot.getBooking().getUser()))));
	}

	private Set<LocalTime> pastSlots(LocalDate date) {
		return slots().stream()
				.filter(slot -> bookingRules.hasStarted(date, slot))
				.collect(Collectors.toSet());
	}

	private String holderLabel(User user) {
		return user.getDisplayName() + " (" + user.getRole().getLabel() + ")";
	}

	private List<LocalTime> slots() {
		List<LocalTime> slots = new ArrayList<>();
		for (LocalTime start = BookingRules.BUILDING_HOURS_START;
				start.isBefore(BookingRules.BUILDING_HOURS_END); start = start.plusMinutes(30)) {
			slots.add(start);
		}
		return slots;
	}

}
