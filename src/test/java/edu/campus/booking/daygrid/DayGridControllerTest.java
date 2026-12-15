package edu.campus.booking.daygrid;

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

import edu.campus.booking.FixedClockConfiguration;
import edu.campus.booking.booking.Booking;
import edu.campus.booking.booking.BookingRepository;
import edu.campus.booking.booking.Slot;
import edu.campus.booking.booking.SlotRepository;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.user.User;
import edu.campus.booking.user.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfiguration.class)
class DayGridControllerTest {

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
	void homeWithoutCurrentUserShowsTheSwitcherAndNoDayGrid() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(xpath("//form/label[@for='userId' and normalize-space(.)='Switcher']").exists())
				.andExpect(content().string(containsString("Choose a User to see today's Day grid.")))
				.andExpect(content().string(containsString("Amina El Idrissi (Student)")))
				.andExpect(content().string(containsString("Youssef Benali (Student)")))
				.andExpect(content().string(containsString("Claire Martin (Staff)")))
				.andExpect(content().string(not(containsString("Hopper 303"))));
	}

	@Test
	void choosingAUserMakesThemTheCurrentUserForTheSession() throws Exception {
		Long aminaId = users.findAll().stream()
				.filter(user -> user.getDisplayName().equals("Amina El Idrissi"))
				.findFirst()
				.orElseThrow()
				.getId();
		MockHttpSession session = new MockHttpSession();

		mockMvc.perform(post("/switcher").param("userId", aminaId.toString()).session(session))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/"));

		mockMvc.perform(get("/").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Current User: Amina El Idrissi (Student)")))
				.andExpect(content().string(not(containsString("Choose a User to see today's Day grid."))));
	}

	@Test
	void arrowsMoveTheDayGridOneDateAtATimeAndShowTheDate() throws Exception {
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(get("/").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Day grid — Monday, 14 December 2026")))
				.andExpect(xpath("//a[contains(normalize-space(.), 'Next day') and contains(@href, 'date=2026-12-15')]").exists())
				.andExpect(xpath("//a[contains(normalize-space(.), 'Previous day') and contains(@href, 'date=2026-12-13')]").exists());

		mockMvc.perform(get("/").param("date", "2026-12-15").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Day grid — Tuesday, 15 December 2026")))
				.andExpect(xpath("//a[contains(normalize-space(.), 'Previous day') and contains(@href, 'date=2026-12-14')]").exists())
				.andExpect(xpath("//a[contains(normalize-space(.), 'Next day') and contains(@href, 'date=2026-12-16')]").exists());

		mockMvc.perform(get("/").param("date", "2026-12-28").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Day grid — Monday, 28 December 2026")))
				.andExpect(xpath("//a[contains(normalize-space(.), 'Next day')]").doesNotExist())
				.andExpect(xpath("//a[contains(normalize-space(.), 'Previous day') and contains(@href, 'date=2026-12-27')]").exists());
	}

	@Test
	void aPastDateShowsItsHeldSlotsReadOnlyAndSaysBookingIsClosed() throws Exception {
		Room ada = room("Ada Lovelace 101");
		hold(ada, LocalDate.parse("2026-12-10"), LocalTime.parse("08:00"), LocalTime.parse("09:00"),
				user("Youssef Benali"));

		mockMvc.perform(get("/").param("date", "2026-12-10").session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Day grid — Thursday, 10 December 2026")))
				.andExpect(content().string(containsString("This date is in the past. Booking is closed.")))
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[1][normalize-space(.)='Youssef Benali (Student)']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[2][normalize-space(.)='Youssef Benali (Student)']").exists())
				.andExpect(xpath("//table/tbody/tr/td[normalize-space(.)='Past']").nodeCount(70))
				.andExpect(xpath("//table//a").doesNotExist())
				.andExpect(xpath("//a[contains(normalize-space(.), 'Previous day') and contains(@href, 'date=2026-12-09')]").exists())
				.andExpect(xpath("//a[contains(normalize-space(.), 'Next day') and contains(@href, 'date=2026-12-11')]").exists());
	}

	@Test
	void aFutureDateBeyondTheHorizonIsRefusedOnTheGrid() throws Exception {
		MockHttpSession session = sessionAs("Amina El Idrissi");

		mockMvc.perform(get("/").param("date", "2026-12-29").session(session))
				.andExpect(status().isBadRequest())
				.andExpect(content().string(containsString("That date is outside the Booking horizon.")))
				.andExpect(content().string(not(containsString("Day grid —"))));
	}

	@Test
	void aFreeSlotEarlierTodayIsPast() throws Exception {
		mockMvc.perform(get("/").session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[1][normalize-space(.)='Past']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[1]/a").doesNotExist())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[5]/a[normalize-space(.)='Free' and contains(@href, 'start=10:00')]").exists());
	}

	@Test
	void aHeldSlotEarlierTodayStillShowsTheHolderNameAndRole() throws Exception {
		Room ada = room("Ada Lovelace 101");
		hold(ada, LocalDate.parse("2026-12-14"), LocalTime.parse("08:00"), LocalTime.parse("09:00"),
				user("Youssef Benali"));

		mockMvc.perform(get("/").session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[1][normalize-space(.)='Youssef Benali (Student)']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[2][normalize-space(.)='Youssef Benali (Student)']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[1][normalize-space(.)='Past']").doesNotExist());
	}

	@Test
	void todayDayGridShowsPastSlotsAsPastAndFutureSlotsAsFree() throws Exception {
		mockMvc.perform(get("/").session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Day grid")))
				.andExpect(content().string(containsString("Monday, 14 December 2026")))
				.andExpect(content().string(containsString("Ada Lovelace 101")))
				.andExpect(content().string(containsString("Turing 201")))
				.andExpect(content().string(containsString("Hopper 303")))
				.andExpect(xpath("//table/tbody/tr").nodeCount(3))
				.andExpect(xpath("//table/thead/tr/th").nodeCount(25))
				.andExpect(xpath("//table/thead/tr/th[normalize-space(.)='08:00']").exists())
				.andExpect(xpath("//table/thead/tr/th[normalize-space(.)='19:30']").exists())
				.andExpect(xpath("//table/tbody/tr/td[normalize-space(.)='Free']").nodeCount(40))
				.andExpect(xpath("//table/tbody/tr/td[normalize-space(.)='Past']").nodeCount(12))
				.andExpect(xpath("//table/tbody/tr/td[normalize-space(.)='Restricted']").nodeCount(20))
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[1][normalize-space(.)='Past']").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[5][normalize-space(.)='Free']").exists());
	}

	@Test
	void aStudentSeesTheRestrictedRoomButCannotStartABookingOnIt() throws Exception {
		mockMvc.perform(get("/").param("date", "2026-12-15").session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Hopper 303']]").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Hopper 303']]"
						+ "/td[normalize-space(.)='Restricted']").nodeCount(24))
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Hopper 303']]/td/a").doesNotExist())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]"
						+ "/td[1]/a[normalize-space(.)='Free']").exists());
	}

	@Test
	void aStaffCanStartABookingOnTheRestrictedRoom() throws Exception {
		Long hopperId = roomId("Hopper 303");

		mockMvc.perform(get("/").param("date", "2026-12-15").session(sessionAs("Claire Martin")))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Hopper 303']]"
						+ "/td[1]/a[normalize-space(.)='Free' and contains(@href, 'roomId=" + hopperId + "')]").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Hopper 303']]"
						+ "/td[normalize-space(.)='Restricted']").doesNotExist());
	}

	@Test
	void freeSlotsOnTheDayGridLinkToTheBookingForm() throws Exception {
		Long roomId = rooms.findAll().stream()
				.filter(room -> room.getName().equals("Ada Lovelace 101"))
				.findFirst()
				.orElseThrow()
				.getId();

		mockMvc.perform(get("/").session(sessionAs("Amina El Idrissi")))
				.andExpect(status().isOk())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]/td[5]/a"
						+ "[normalize-space(.)='Free'"
						+ " and contains(@href, 'roomId=" + roomId + "')"
						+ " and contains(@href, 'date=2026-12-14')"
						+ " and contains(@href, 'start=10:00')]").exists())
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]/td[1]"
						+ "[normalize-space(.)='Past']/a").doesNotExist());
	}

	private void hold(Room room, LocalDate date, LocalTime start, LocalTime end, User holder) {
		Booking booking = bookings.save(new Booking(holder, room, date, start, end));
		for (LocalTime slot = start; slot.isBefore(end); slot = slot.plusMinutes(30)) {
			slots.save(new Slot(booking, room, date, slot));
		}
	}

	private Room room(String name) {
		return rooms.findAll().stream()
				.filter(room -> room.getName().equals(name))
				.findFirst()
				.orElseThrow();
	}

	private Long roomId(String name) {
		return room(name).getId();
	}

	private User user(String displayName) {
		return users.findAll().stream()
				.filter(user -> user.getDisplayName().equals(displayName))
				.findFirst()
				.orElseThrow();
	}

	private MockHttpSession sessionAs(String displayName) throws Exception {
		Long userId = users.findAll().stream()
				.filter(user -> user.getDisplayName().equals(displayName))
				.findFirst()
				.orElseThrow()
				.getId();
		MockHttpSession session = new MockHttpSession();
		mockMvc.perform(post("/switcher").param("userId", userId.toString()).session(session))
				.andExpect(status().is3xxRedirection());
		return session;
	}

}
