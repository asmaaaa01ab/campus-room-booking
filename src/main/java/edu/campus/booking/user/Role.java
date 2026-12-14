package edu.campus.booking.user;

public enum Role {

	STUDENT("Student"), STAFF("Staff");

	private final String label;

	Role(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
