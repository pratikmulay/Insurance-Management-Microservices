package com.insurance.customer_service;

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
@RequestMapping("/customers")
public class CustomerController {
	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	@GetMapping
	public List<Customer> getCustomers() {
		return customerService.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Customer> getCustomer(@PathVariable Long id) {
		return customerService.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public Customer createCustomer(@RequestBody CustomerRequest request) {
		return customerService.create(request);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody CustomerRequest request) {
		return customerService.update(id, request)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
		return customerService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}
}

@Service
class CustomerService {
	private final AtomicLong idGenerator = new AtomicLong(1000);
	private final Map<Long, Customer> customers = new ConcurrentHashMap<>();

	List<Customer> findAll() {
		return new ArrayList<>(customers.values());
	}

	Optional<Customer> findById(Long id) {
		return Optional.ofNullable(customers.get(id));
	}

	Customer create(CustomerRequest request) {
		long id = idGenerator.incrementAndGet();
		Customer customer = new Customer(id, request.name(), request.email(), request.phone(), request.address());
		customers.put(id, customer);
		return customer;
	}

	Optional<Customer> update(Long id, CustomerRequest request) {
		if (!customers.containsKey(id)) {
			return Optional.empty();
		}
		Customer customer = new Customer(id, request.name(), request.email(), request.phone(), request.address());
		customers.put(id, customer);
		return Optional.of(customer);
	}

	boolean delete(Long id) {
		return customers.remove(id) != null;
	}
}

record Customer(Long id, String name, String email, String phone, String address) {
}

record CustomerRequest(String name, String email, String phone, String address) {
}
