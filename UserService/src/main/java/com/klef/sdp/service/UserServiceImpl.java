package com.klef.sdp.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.klef.sdp.client.BookingClient;
import com.klef.sdp.client.EventClient;
import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.dto.EventRequest;
import com.klef.sdp.dto.EventResponse;
import com.klef.sdp.dto.LoginRequest;
import com.klef.sdp.dto.UserRequest;
import com.klef.sdp.dto.UserResponse;
import com.klef.sdp.entity.User;
import com.klef.sdp.exception.ResourceNotFoundException;
import com.klef.sdp.exception.UnauthorizedException;
import com.klef.sdp.repository.UserRepository;
import com.klef.sdp.security.JwtUtil;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository repository;

	private final EventClient eventClient;
	private final BookingClient bookingClient;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;

	@Override
	public UserResponse saveUser(UserRequest request) {
		User user = User.builder()
				.name(request.getName())
				.email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword()))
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
		if (request.getPassword() != null && !request.getPassword().isBlank()) {
			user.setPassword(passwordEncoder.encode(request.getPassword()));
		}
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
		User user = repository.findByEmail(request.getEmail())
				.filter(foundUser -> passwordEncoder.matches(request.getPassword(), foundUser.getPassword()))
				.orElseThrow(() -> new UnauthorizedException("Invalid Email or Password"));

		UserDetails userDetails = loadUserByUsername(user.getEmail());
		String token = jwtUtil.generateToken(userDetails);

		return mapToResponseWithToken(user, token);
	}

	@Override
	public UserDetails loadUserByUsername(String username) {
		User user = repository.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

		String roleStr = user.getRole() != null ? user.getRole().trim().toUpperCase() : "USER";
		if (!roleStr.startsWith("ROLE_")) {
			roleStr = "ROLE_" + roleStr;
		}

		return org.springframework.security.core.userdetails.User
				.withUsername(user.getEmail())
				.password(user.getPassword())
				.authorities(new SimpleGrantedAuthority(roleStr))
				.build();
	}

	@Override
	public UserResponse getCurrentUser() {
		String email = org.springframework.security.core.context.SecurityContextHolder
				.getContext().getAuthentication().getName();
		User user = repository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with email : " + email));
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

	private UserResponse mapToResponseWithToken(User user, String token) {
		return UserResponse.builder()
				.id(user.getId())
				.name(user.getName())
				.email(user.getEmail())
				.contact(user.getContact())
				.role(user.getRole())
				.token(token)
				.build();
	}

	// event methods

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

	@Override
	public EventResponse getEventById(Long id) {
		return eventClient.getEventById(id);
	}

	@Override
	public List<EventResponse> getEventsByCategory(String category) {
		return eventClient.getEventsByCategory(category);
	}

	@Override
	public EventResponse saveEvent(EventRequest request) {
		return eventClient.saveEvent(request);
	}

	@Override
	public EventResponse updateEvent(Long id, EventRequest request) {
		return eventClient.updateEvent(id, request);
	}

	@Override
	public String deleteEvent(Long id) {
		return eventClient.deleteEvent(id);
	}

	// booking methods

	@Override
	public List<BookingResponse> getBookingsByUserId(Long userId) {
		return bookingClient.getBookingsByUserId(userId);
	}

	@Override
	public BookingResponse getBookingById(Long id) {
		return bookingClient.getBookingById(id);
	}

	@Override
	public List<BookingResponse> getAllBookings() {
		return bookingClient.getAllBookings();
	}

	@Override
	public BookingResponse updateBooking(Long id, BookingRequest request) {
		return bookingClient.updateBooking(id, request);
	}

	@Override
	public String cancelBooking(Long id) {
		return bookingClient.cancelBooking(id);
	}
}