package com.insurance.policy_service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/policies")
public class PolicyController {
	private final PolicyService policyService;

	public PolicyController(PolicyService policyService) {
		this.policyService = policyService;
	}

	@GetMapping
	public List<Policy> getPolicies() {
		return policyService.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Policy> getPolicy(@PathVariable Long id) {
		return policyService.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public Policy createPolicy(@RequestBody PolicyRequest request) {
		return policyService.create(request);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Policy> updatePolicy(@PathVariable Long id, @RequestBody PolicyRequest request) {
		return policyService.update(id, request)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePolicy(@PathVariable Long id) {
		return policyService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}
}

@Service
class PolicyService {
	private final AtomicLong idGenerator = new AtomicLong(2000);
	private final Map<Long, Policy> policies = new ConcurrentHashMap<>();

	List<Policy> findAll() {
		return new ArrayList<>(policies.values());
	}

	Optional<Policy> findById(Long id) {
		return Optional.ofNullable(policies.get(id));
	}

	Policy create(PolicyRequest request) {
		long id = idGenerator.incrementAndGet();
		Policy policy = toPolicy(id, request);
		policies.put(id, policy);
		return policy;
	}

	Optional<Policy> update(Long id, PolicyRequest request) {
		if (!policies.containsKey(id)) {
			return Optional.empty();
		}
		Policy policy = toPolicy(id, request);
		policies.put(id, policy);
		return Optional.of(policy);
	}

	boolean delete(Long id) {
		return policies.remove(id) != null;
	}

	private Policy toPolicy(Long id, PolicyRequest request) {
		BigDecimal coverageAmount = defaultAmount(request.coverageAmount());
		BigDecimal premium = coverageAmount.multiply(new BigDecimal("0.05"));
		return new Policy(id, request.customerId(), request.type(), coverageAmount, premium, "ACTIVE");
	}

	private BigDecimal defaultAmount(BigDecimal amount) {
		return amount == null ? BigDecimal.ZERO : amount;
	}
}

record Policy(Long id, Long customerId, String type, BigDecimal coverageAmount, BigDecimal premium, String status) {
}

record PolicyRequest(Long customerId, String type, BigDecimal coverageAmount) {
}
