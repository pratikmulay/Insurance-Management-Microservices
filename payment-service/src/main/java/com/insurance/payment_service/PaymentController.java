package com.insurance.payment_service;

import java.math.BigDecimal;
import java.time.LocalDate;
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
@RequestMapping("/payments")
public class PaymentController {
	private final PaymentService paymentService;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@GetMapping
	public List<Payment> getPayments() {
		return paymentService.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Payment> getPayment(@PathVariable Long id) {
		return paymentService.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public Payment createPayment(@RequestBody PaymentRequest request) {
		return paymentService.create(request);
	}

	@PatchMapping("/{id}/pay")
	public ResponseEntity<Payment> markPaid(@PathVariable Long id) {
		return paymentService.markPaid(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}
}

@Service
class PaymentService {
	private final AtomicLong idGenerator = new AtomicLong(4000);
	private final Map<Long, Payment> payments = new ConcurrentHashMap<>();

	List<Payment> findAll() {
		return new ArrayList<>(payments.values());
	}

	Optional<Payment> findById(Long id) {
		return Optional.ofNullable(payments.get(id));
	}

	Payment create(PaymentRequest request) {
		long id = idGenerator.incrementAndGet();
		Payment payment = new Payment(id, request.policyId(), request.customerId(), request.amount(), LocalDate.now(), "PENDING");
		payments.put(id, payment);
		return payment;
	}

	Optional<Payment> markPaid(Long id) {
		Payment existing = payments.get(id);
		if (existing == null) {
			return Optional.empty();
		}
		Payment paid = new Payment(existing.id(), existing.policyId(), existing.customerId(), existing.amount(), existing.paymentDate(), "PAID");
		payments.put(id, paid);
		return Optional.of(paid);
	}
}

record Payment(Long id, Long policyId, Long customerId, BigDecimal amount, LocalDate paymentDate, String status) {
}

record PaymentRequest(Long policyId, Long customerId, BigDecimal amount) {
}
