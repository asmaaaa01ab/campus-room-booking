package edu.campus.booking.booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import edu.campus.booking.user.User;

public interface BookingRepository extends JpaRepository<Booking, Long> {

	List<Booking> findByUser(User user);

	@Query("""
			select count(b) from Booking b
			where b.user = :user
			and b.cancelled = false
			and (b.date > :today or (b.date = :today and b.start >= :now))
			""")
	long countUpcomingActiveBookings(@Param("user") User user, @Param("today") LocalDate today,
			@Param("now") LocalTime now);

}
