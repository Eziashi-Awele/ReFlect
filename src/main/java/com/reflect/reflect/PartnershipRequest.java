package com.reflect.reflect;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "partnership_requests")
public class PartnershipRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "requester_id", nullable = false)
	private Profile requester;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "recipient_id", nullable = false)
	private Profile recipient;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private PartnershipStatus status;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	@Column(name = "responded_at")
	private Instant respondedAt;

	protected PartnershipRequest() {
	}

	public PartnershipRequest(Profile requester, Profile recipient) {
		this.requester = requester;
		this.recipient = recipient;
		this.status = PartnershipStatus.PENDING;
	}

	public void respond(PartnershipStatus response) {
		if (response != PartnershipStatus.ACCEPTED && response != PartnershipStatus.REJECTED) {
			throw new IllegalArgumentException("Invalid partnership response");
		}
		status = response;
		respondedAt = Instant.now();
	}

	@PrePersist
	void setCreatedAt() {
		createdAt = Instant.now();
		updatedAt = createdAt;
	}

	@PreUpdate
	void setUpdatedAt() {
		updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public Profile getRequester() {
		return requester;
	}

	public Profile getRecipient() {
		return recipient;
	}

	public PartnershipStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getRespondedAt() {
		return respondedAt;
	}
}
