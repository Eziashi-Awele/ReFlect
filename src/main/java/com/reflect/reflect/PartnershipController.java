package com.reflect.reflect;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PartnershipController {

	private final PartnershipService partnershipService;

	public PartnershipController(PartnershipService partnershipService) {
		this.partnershipService = partnershipService;
	}

	@GetMapping("/partners/search")
	public List<PartnerResponse> search(@AuthenticationPrincipal Jwt jwt,
			@RequestParam(required = false) String q) {
		return partnershipService.search(jwt, q);
	}

	@PostMapping("/partnership-requests")
	@ResponseStatus(HttpStatus.CREATED)
	public PartnershipRequestResponse sendRequest(@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody PartnershipRequestCreate request) {
		return partnershipService.sendRequest(jwt, request.recipientId());
	}

	@GetMapping("/partnership-requests/incoming")
	public List<PartnershipRequestResponse> getIncomingRequests(@AuthenticationPrincipal Jwt jwt) {
		return partnershipService.getIncomingRequests(jwt);
	}

	@PatchMapping("/partnership-requests/{id}/accept")
	public PartnershipRequestResponse accept(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return partnershipService.respondToRequest(jwt, id, true);
	}

	@PatchMapping("/partnership-requests/{id}/reject")
	public PartnershipRequestResponse reject(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return partnershipService.respondToRequest(jwt, id, false);
	}

	@GetMapping("/partners")
	public List<PartnerResponse> getPartners(@AuthenticationPrincipal Jwt jwt) {
		return partnershipService.getPartners(jwt);
	}

	@GetMapping("/partners/{id}/progress")
	public PartnerProgressResponse getPartnerProgress(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return partnershipService.getPartnerProgress(jwt, id);
	}
}
