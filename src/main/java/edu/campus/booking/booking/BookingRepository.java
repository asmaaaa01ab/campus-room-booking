package edu.campus.booking.booking;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.campus.booking.user.User;

public interface BookingRepository extends JpaRepository<Booking, Long> {

	List<Booking> findByUser(User user);

}
