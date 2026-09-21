package com.klef.sdb.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.sdb.client.EventClient;
import com.klef.sdb.dto.EventResponse;
import com.klef.sdb.dto.LoginRequest;
import com.klef.sdb.dto.UserRequest;
import com.klef.sdb.dto.UserResponse;
import com.klef.sdb.entity.User;
import com.klef.sdb.exception.ResourceNotFoundException;
import com.klef.sdb.repository.UserRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	@Autowired
	private UserRepository repository;
	private final EventClient eventClient;

	@Override
	public UserResponse saveUser(UserRequest request) {
		User user = User.builder()
				.name(request.getName())
				.email(request.getEmail())
				.password(request.getPassword())
				.contact(request.getContact())
				.role(request.getRole())
				.build();

		User savedUser = repository.save(user);
		return mapToResponse(savedUser);
	}

	@Override
	public List<UserResponse> getAllUsers() {
		return repository.findAll()
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public UserResponse getUserById(Long id) {
		User user = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id : " + id));
		return mapToResponse(user);
	}

	@Override
	public UserResponse updateUser(Long id, UserRequest request) {
		User user = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id : " + id));

		user.setName(request.getName());
		user.setEmail(request.getEmail());
		user.setPassword(request.getPassword());
		user.setContact(request.getContact());
		user.setRole(request.getRole());

		User updatedUser = repository.save(user);
		return mapToResponse(updatedUser);
	}

	@Override
	public void deleteUser(Long id) {
		User user = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id : " + id));
		repository.delete(user);
	}

	@Override
	public UserResponse userLogin(LoginRequest request) {
		User user = repository.findByEmailAndPassword(request.getEmail(), request.getPassword()).orElse(null);
		if (user == null) {
			return null;
		}
		return mapToResponse(user);
	}

	private UserResponse mapToResponse(User user) {
		return UserResponse.builder()
				.id(user.getId())
				.name(user.getName())
				.email(user.getEmail())
				.contact(user.getContact())
				.role(user.getRole())
				.build();
	}

	@Override
	@CircuitBreaker(name = "EventService", fallbackMethod = "EventServiceFallback")
	public List<EventResponse> displayAllEvents() {
		List<EventResponse> events = eventClient.getAllEvents();
		System.out.println(events);
		return events;
	}

	public List<EventResponse> EventServiceFallback(Throwable throwable) {
		System.out.println("=====================");
		System.out.println("Event Service is unavailable");
		System.out.println("Circuit Breaker Fallback executed");
		System.out.println("=====================");
		return Collections.emptyList();
	}
}
