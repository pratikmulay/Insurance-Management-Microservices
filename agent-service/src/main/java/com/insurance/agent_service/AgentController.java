package com.insurance.agent_service;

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
@RequestMapping("/agents")
public class AgentController {
	private final AgentService agentService;

	public AgentController(AgentService agentService) {
		this.agentService = agentService;
	}

	@GetMapping
	public List<Agent> getAgents() {
		return agentService.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Agent> getAgent(@PathVariable Long id) {
		return agentService.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public Agent createAgent(@RequestBody AgentRequest request) {
		return agentService.create(request);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Agent> updateAgent(@PathVariable Long id, @RequestBody AgentRequest request) {
		return agentService.update(id, request)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteAgent(@PathVariable Long id) {
		return agentService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}
}

@Service
class AgentService {
	private final AtomicLong idGenerator = new AtomicLong(5000);
	private final Map<Long, Agent> agents = new ConcurrentHashMap<>();

	List<Agent> findAll() {
		return new ArrayList<>(agents.values());
	}

	Optional<Agent> findById(Long id) {
		return Optional.ofNullable(agents.get(id));
	}

	Agent create(AgentRequest request) {
		long id = idGenerator.incrementAndGet();
		Agent agent = toAgent(id, request);
		agents.put(id, agent);
		return agent;
	}

	Optional<Agent> update(Long id, AgentRequest request) {
		if (!agents.containsKey(id)) {
			return Optional.empty();
		}
		Agent agent = toAgent(id, request);
		agents.put(id, agent);
		return Optional.of(agent);
	}

	boolean delete(Long id) {
		return agents.remove(id) != null;
	}

	private Agent toAgent(Long id, AgentRequest request) {
		BigDecimal salesAmount = request.salesAmount() == null ? BigDecimal.ZERO : request.salesAmount();
		BigDecimal commission = salesAmount.multiply(new BigDecimal("0.10"));
		return new Agent(id, request.name(), request.email(), request.phone(), salesAmount, commission);
	}
}

record Agent(Long id, String name, String email, String phone, BigDecimal salesAmount, BigDecimal commission) {
}

record AgentRequest(String name, String email, String phone, BigDecimal salesAmount) {
}
