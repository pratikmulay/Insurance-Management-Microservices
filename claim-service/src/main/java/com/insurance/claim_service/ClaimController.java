package com.insurance.claim_service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/claims")
public class ClaimController {
	private final ClaimService claimService;

	public ClaimController(ClaimService claimService) {
		this.claimService = claimService;
	}

	@GetMapping
	public List<Claim> getClaims() {
		return claimService.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Claim> getClaim(@PathVariable Long id) {
		return claimService.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public Claim createClaim(@RequestBody ClaimRequest request) {
		return claimService.create(request);
	}

	@PatchMapping("/{id}/approve")
	public ResponseEntity<Claim> approveClaim(@PathVariable Long id) {
		return claimService.changeStatus(id, "APPROVED")
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PatchMapping("/{id}/reject")
	public ResponseEntity<Claim> rejectClaim(@PathVariable Long id) {
		return claimService.changeStatus(id, "REJECTED")
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}
}

@Service
class ClaimService {
	private final AtomicLong idGenerator = new AtomicLong(3000);
	private final Map<Long, Claim> claims = new ConcurrentHashMap<>();

	List<Claim> findAll() {
		return new ArrayList<>(claims.values());
	}

	Optional<Claim> findById(Long id) {
		return Optional.ofNullable(claims.get(id));
	}

	Claim create(ClaimRequest request) {
		long id = idGenerator.incrementAndGet();
		Claim claim = new Claim(id, request.policyId(), request.customerId(), request.amount(), request.reason(), "SUBMITTED");
		claims.put(id, claim);
		return claim;
	}

	Optional<Claim> changeStatus(Long id, String status) {
		Claim existing = claims.get(id);
		if (existing == null) {
			return Optional.empty();
		}
		Claim updated = new Claim(existing.id(), existing.policyId(), existing.customerId(), existing.amount(), existing.reason(), status);
		claims.put(id, updated);
		return Optional.of(updated);
	}
}

record Claim(Long id, Long policyId, Long customerId, BigDecimal amount, String reason, String status) {
}

record ClaimRequest(Long policyId, Long customerId, BigDecimal amount, String reason) {
}
