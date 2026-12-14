package edu.campus.booking.room;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Room {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String name;

	@Column(nullable = false)
	private int capacity;

	@Column(nullable = false)
	private boolean restricted;

	protected Room() {
	}

	public Room(String name, int capacity, boolean restricted) {
		this.name = name;
		this.capacity = capacity;
		this.restricted = restricted;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public int getCapacity() {
		return capacity;
	}

	public boolean isRestricted() {
		return restricted;
	}

}
