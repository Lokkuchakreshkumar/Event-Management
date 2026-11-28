package com.klef.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.dto.EventRequest;
import com.klef.sdp.dto.EventResponse;
import com.klef.sdp.dto.LoginRequest;
import com.klef.sdp.dto.UserRequest;
import com.klef.sdp.dto.UserResponse;
import com.klef.sdp.service.UserService;

import jakarta.validation.Valid;

@CrossOrigin("*")
@RestController
@Validated
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserService service;

	@GetMapping("/")
	public String home() {
		return "User Service Project";
	}

	@PostMapping("/add")
	public ResponseEntity<UserResponse> saveUser(@Valid @RequestBody UserRequest request) {
		return new ResponseEntity<>(service.saveUser(request), HttpStatus.CREATED);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("displayall")
	public ResponseEntity<List<UserResponse>> getAllUsers() {
		return ResponseEntity.ok(service.getAllUsers());
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@GetMapping("display/{id}")
	public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getUserById(id));
	}

	@PreAuthorize("hasAnyRole('ADMIN','EVENT_MANAGER','MANAGER','USER')")
	@PutMapping("update/{id}")
	public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
		return ResponseEntity.ok(service.updateUser(id, request));
	}

	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("delete/{id}")
	public ResponseEntity<String> deleteUser(@PathVariable Long id) {
		service.deleteUser(id);
		return ResponseEntity.ok("User deleted successfully.");
	}

	@PostMapping("/login")
	public ResponseEntity<UserResponse> userLogin(@Valid @RequestBody LoginRequest request) {
		UserResponse response = service.userLogin(request);
		return ResponseEntity.ok(response);
	}

	// Central authorization endpoints invoked by sibling services via Feign RequestInterceptor

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@GetMapping("/authorize/user")
	public ResponseEntity<UserResponse> authorizeUser() {
		return ResponseEntity.ok(service.getCurrentUser());
	}

	@PreAuthorize("hasAnyRole('ADMIN','EVENT_MANAGER')")
	@GetMapping("/authorize/event-manager")
	public ResponseEntity<UserResponse> authorizeEventManager() {
		return ResponseEntity.ok(service.getCurrentUser());
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/authorize/admin")
	public ResponseEntity<UserResponse> authorizeAdmin() {
		return ResponseEntity.ok(service.getCurrentUser());
	}

	// Event endpoints (Public browsing for visitors)

	@GetMapping("/allevents")
	public ResponseEntity<List<EventResponse>> displayAllEvents() {
		List<EventResponse> events = service.displayAllEvents();
		return ResponseEntity.ok(events);
	}

	@GetMapping("/event/{id}")
	public ResponseEntity<EventResponse> getEventById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getEventById(id));
	}

	@GetMapping("/event/category/{category}")
	public ResponseEntity<List<EventResponse>> getEventsByCategory(@PathVariable String category) {
		return ResponseEntity.ok(service.getEventsByCategory(category));
	}

	@PreAuthorize("hasAnyRole('ADMIN','EVENT_MANAGER')")
	@PostMapping("/addevent")
	public ResponseEntity<EventResponse> saveEvent(@Valid @RequestBody EventRequest request) {
		return new ResponseEntity<>(service.saveEvent(request), HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN','EVENT_MANAGER')")
	@PutMapping("/updateevent/{id}")
	public ResponseEntity<EventResponse> updateEvent(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
		return ResponseEntity.ok(service.updateEvent(id, request));
	}

	@PreAuthorize("hasAnyRole('ADMIN','EVENT_MANAGER')")
	@DeleteMapping("/deleteevent/{id}")
	public ResponseEntity<String> deleteEvent(@PathVariable Long id) {
		return ResponseEntity.ok(service.deleteEvent(id));
	}

	// Booking endpoints

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@GetMapping("/mybookings/{userId}")
	public ResponseEntity<List<BookingResponse>> getBookingsByUserId(@PathVariable Long userId) {
		return ResponseEntity.ok(service.getBookingsByUserId(userId));
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@GetMapping("/booking/{id}")
	public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getBookingById(id));
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/allbookings")
	public ResponseEntity<List<BookingResponse>> getAllBookings() {
		return ResponseEntity.ok(service.getAllBookings());
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@PutMapping("/updatebooking/{id}")
	public ResponseEntity<BookingResponse> updateBooking(@PathVariable Long id, @Valid @RequestBody BookingRequest request) {
		return ResponseEntity.ok(service.updateBooking(id, request));
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@PutMapping("/cancelbooking/{id}")
	public ResponseEntity<String> cancelBooking(@PathVariable Long id) {
		return ResponseEntity.ok(service.cancelBooking(id));
	}
}