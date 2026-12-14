package edu.campus.booking.daygrid;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import edu.campus.booking.FixedClockConfiguration;
import edu.campus.booking.room.RoomRepository;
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
	void todayDayGridHasEveryRoomAndEverySlotAsAFreeSlot() throws Exception {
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
				.andExpect(xpath("//table/tbody/tr/td[normalize-space(.)='Free']").nodeCount(72));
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
				.andExpect(xpath("//table/tbody/tr[th[normalize-space(.)='Ada Lovelace 101']]/td[1]/a"
						+ "[normalize-space(.)='Free'"
						+ " and contains(@href, 'roomId=" + roomId + "')"
						+ " and contains(@href, 'date=2026-12-14')"
						+ " and contains(@href, 'start=08')]").exists());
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
