package com.reflect.reflect;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "profiles")
public class Profile {

	@Id
	private UUID id;

	@Column
	private String firstName;

	@Column
	private String lastName;

	@Column(nullable = false)
	private String email;

	@Column
	private String programme;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected Profile() {
	}

	public Profile(UUID id, String firstName, String lastName, String email, String programme) {
		this.id = id;
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.programme = programme;
	}

	@PrePersist
	void setCreatedAt() {
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}

	public UUID getId() {
		return id;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public String getEmail() {
		return email;
	}

	public String getProgramme() {
		return programme;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
