package edu.campus.booking.booking;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import edu.campus.booking.FixedClockConfiguration;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfiguration.class)
class MyBookingsControllerTest {

	private static final String UPCOMING = "//section[h2[normalize-space(.)='Upcoming']]";

	private static final String PAST = "//section[h2[normalize-space(.)='Past']]";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository users;

	@Autowired
	private RoomRepository rooms;

	@Autowired
	private BookingRepository bookings;

	@Autowired
	private SlotRepository slots;

	@AfterEach
	void cleanBookings() {
		slots.deleteAll();
		bookings.deleteAll();
	}

	@Test
	void myBookingsPageListsOnlyTheCurrentUsersBookingsAndFollowsTheSwitcher() throws Exception {
		Booking upcoming = hold(room("Ada Lovelace 101"), LocalDate.parse("2026-12-15"),
				LocalTime.parse("08:00"), LocalTime.parse("09:00"), user("Amina El Idrissi"));
		Booking past = hold(room("Turing 201"), LocalDate.parse("2026-12-10"),
				LocalTime.parse("14:00"), LocalTime.parse("15:30"), user("Amina El Idrissi"));
		hold(room("Hopper 303"), LocalDate.parse("2026-12-16"), LocalTime.parse("09:00"),
				LocalTime.parse("10:00"), user("Youssef Benali"));

		mockMvc.perform(get("/bookings").session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("My Bookings")))
				.andExpect(xpath(UPCOMING + "//a[contains(@href, '/bookings/" + upcoming.getId() + "')"
						+ " and contains(., 'Ada Lovelace 101')"
						+ " and contains(., 'Tuesday, 15 December 2026')"
						+ " and contains(., '08:00–09:00')]").exists())
				.andExpect(xpath(PAST + "//a[contains(@href, '/bookings/" + past.getId() + "')"
						+ " and contains(., 'Turing 201')"
						+ " and contains(., 'Thursday, 10 December 2026')"
						+ " and contains(., '14:00–15:30')]").exists())
				.andExpect(content().string(not(containsString("Hopper 303"))));

		mockMvc.perform(get("/bookings").session(sessionAs("Youssef Benali")))
				.andExpect(status().isOk())
				.andExpect(xpath(UPCOMING + "//a[contains(., 'Hopper 303')"
						+ " and contains(., 'Wednesday, 16 December 2026')]").exists())
				.andExpect(content().string(not(containsString("Ada Lovelace 101"))))
				.andExpect(content().string(not(containsString("Turing 201"))));
	}

	@Test
	void upcomingBookingsAreSoonestFirstAndPastBookingsMostRecentFirst() throws Exception {
		User amina = user("Amina El Idrissi");
		hold(room("Ada Lovelace 101"), LocalDate.parse("2026-12-17"), LocalTime.parse("08:00"),
				LocalTime.parse("09:00"), amina);
		hold(room("Turing 201"), LocalDate.parse("2026-12-15"), LocalTime.parse("08:00"),
				LocalTime.parse("09:00"), amina);
		hold(room("Ada Lovelace 101"), LocalDate.parse("2026-12-12"), LocalTime.parse("08:00"),
				LocalTime.parse("09:00"), amina);
		hold(room("Turing 201"), LocalDate.parse("2026-12-10"), LocalTime.parse("08:00"),
				LocalTime.parse("09:00"), amina);

		mockMvc.perform(get("/bookings").session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(xpath("(" + UPCOMING + "//a)[1][contains(., 'Tuesday, 15 December 2026')]").exists())
				.andExpect(xpath("(" + UPCOMING + "//a)[2][contains(., 'Thursday, 17 December 2026')]").exists())
				.andExpect(xpath("(" + PAST + "//a)[1][contains(., 'Saturday, 12 December 2026')]").exists())
				.andExpect(xpath("(" + PAST + "//a)[2][contains(., 'Thursday, 10 December 2026')]").exists());
	}

	@Test
	void aCancelledBookingStaysInTheListAndIsMarkedCancelled() throws Exception {
		Room ada = room("Ada Lovelace 101");
		MockHttpSession session = sessionAs("Amina El Idrissi");

		MvcResult saved = mockMvc.perform(post("/bookings")
						.param("roomId", ada.getId().toString())
						.param("date", "2026-12-16")
						.param("start", "08:00")
						.param("end", "09:00")
						.session(session))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		String confirmationUrl = saved.getResponse().getRedirectedUrl();

		mockMvc.perform(post(confirmationUrl + "/cancellation").session(session))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/bookings").session(session))
				.andExpect(status().isOk())
				.andExpect(xpath(UPCOMING + "//li[.//a[contains(@href, '" + confirmationUrl + "')]"
						+ " and .//span[normalize-space(.)='Cancelled']]").exists())
				.andExpect(xpath(UPCOMING + "//a[contains(@href, '" + confirmationUrl + "')"
						+ " and contains(., 'Ada Lovelace 101')]").exists());
	}

	@Test
	void theDayGridAndABookingConfirmationLinkToMyBookings() throws Exception {
		Booking booking = hold(room("Ada Lovelace 101"), LocalDate.parse("2026-12-15"),
				LocalTime.parse("08:00"), LocalTime.parse("09:00"), user("Amina El Idrissi"));
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(get("/").session(session))
				.andExpect(status().isOk())
				.andExpect(xpath("//a[@href='/bookings' and normalize-space(.)='My Bookings']").exists());

		mockMvc.perform(get("/bookings/" + booking.getId()).session(session))
				.andExpect(status().isOk())
				.andExpect(xpath("//a[@href='/bookings' and normalize-space(.)='My Bookings']").exists());
	}

	@Test
	void myBookingsWithoutACurrentUserRedirectsToTheDayGrid() throws Exception {
		mockMvc.perform(get("/bookings"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/"));
	}

	private Booking hold(Room room, LocalDate date, LocalTime start, LocalTime end, User holder) {
		Booking booking = bookings.save(new Booking(holder, room, date, start, end));
		for (LocalTime slot = start; slot.isBefore(end); slot = slot.plusMinutes(30)) {
			slots.save(new Slot(booking, room, date, slot));
		}
		return booking;
	}

	private Room room(String name) {
		return rooms.findAll().stream()
				.filter(room -> room.getName().equals(name))
				.findFirst()
				.orElseThrow();
	}

	private User user(String displayName) {
		return users.findAll().stream()
				.filter(user -> user.getDisplayName().equals(displayName))
				.findFirst()
				.orElseThrow();
	}

	private MockHttpSession sessionAs(String displayName) throws Exception {
		Long userId = user(displayName).getId();
		MockHttpSession session = new MockHttpSession();
		mockMvc.perform(post("/switcher").param("userId", userId.toString()).session(session))
				.andExpect(status().is3xxRedirection());
		return session;
	}

}
