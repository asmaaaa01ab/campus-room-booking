package edu.campus.booking.booking;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.campus.booking.room.Room;

public interface SlotRepository extends JpaRepository<Slot, Long> {

	List<Slot> findByRoomAndDate(Room room, LocalDate date);

	List<Slot> findByDate(LocalDate date);

	void deleteByBooking(Booking booking);

}
