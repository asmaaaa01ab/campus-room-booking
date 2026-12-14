package edu.campus.booking.daygrid;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.campus.booking.booking.Slot;
import edu.campus.booking.booking.SlotRepository;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;
import jakarta.servlet.http.HttpSession;

@Controller
public class DayGridController {

	static final String CURRENT_USER_ID = "currentUserId";

	private static final LocalTime BUILDING_HOURS_START = LocalTime.of(8, 0);
	private static final LocalTime BUILDING_HOURS_END = LocalTime.of(20, 0);
	private static final DateTimeFormatter DATE_LABEL = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",
			Locale.ENGLISH);

	private final UserRepository users;
	private final RoomRepository rooms;
	private final SlotRepository slots;
	private final Clock clock;

	public DayGridController(UserRepository users, RoomRepository rooms, SlotRepository slots, Clock clock) {
		this.users = users;
		this.rooms = rooms;
		this.slots = slots;
		this.clock = clock;
	}

	@GetMapping("/")
	public String home(Model model, HttpSession session) {
		model.addAttribute("users", users.findAll(Sort.by("displayName")));
		Long currentUserId = (Long) session.getAttribute(CURRENT_USER_ID);
		User currentUser = currentUserId == null ? null : users.findById(currentUserId).orElse(null);
		model.addAttribute("currentUser", currentUser);
		if (currentUser != null) {
			LocalDate date = LocalDate.now(clock);
			model.addAttribute("date", date);
			model.addAttribute("dateLabel", date.format(DATE_LABEL));
			model.addAttribute("rooms", rooms.findAll(Sort.by("name")));
			model.addAttribute("slots", slots());
			model.addAttribute("heldSlots", heldSlots(date));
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

	private String holderLabel(User user) {
		return user.getDisplayName() + " (" + user.getRole().getLabel() + ")";
	}

	private List<LocalTime> slots() {
		List<LocalTime> slots = new ArrayList<>();
		for (LocalTime start = BUILDING_HOURS_START; start.isBefore(BUILDING_HOURS_END); start = start.plusMinutes(30)) {
			slots.add(start);
		}
		return slots;
	}

}
