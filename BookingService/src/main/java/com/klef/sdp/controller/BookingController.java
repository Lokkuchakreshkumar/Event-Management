package com.klef.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.service.BookingService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/booking")
public class BookingController {

	@Autowired
	private BookingService service;

	@GetMapping("/")
	public String home() {
		return "Booking Service Project";
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@PostMapping("/hold")
	public ResponseEntity<BookingResponse> holdTickets(@Valid @RequestBody BookingRequest request) {
		return new ResponseEntity<>(service.holdTickets(request), HttpStatus.CREATED);
	}

	// Confirm booking
	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@PutMapping("/confirm/{id}")
	public ResponseEntity<BookingResponse> confirmBooking(@PathVariable Long id) {
		return ResponseEntity.ok(service.confirmBooking(id));
	}
	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@PutMapping("/cancel/{id}")
	public ResponseEntity<String> cancelHold(@PathVariable Long id) {
		service.cancelHold(id);
		return ResponseEntity.ok("Booking hold cancelled and seats released successfully.");
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")

	@PostMapping("/add")
	public ResponseEntity<BookingResponse> saveBooking(@Valid @RequestBody BookingRequest request) {
		return new ResponseEntity<>(service.saveBooking(request), HttpStatus.CREATED);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("displayall")
	public ResponseEntity<List<BookingResponse>> getAllBookings() {
		return ResponseEntity.ok(service.getAllBookings());
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@GetMapping("display/{id}")
	public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getBookingById(id));
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER')")
	@PutMapping("update/{id}")
	public ResponseEntity<BookingResponse> updateBooking(@PathVariable Long id, @Valid @RequestBody BookingRequest request) {
		return ResponseEntity.ok(service.updateBooking(id, request));
	}

	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("delete/{id}")
	public ResponseEntity<String> deleteBooking(@PathVariable Long id) {
		service.deleteBooking(id);
		return ResponseEntity.ok("Booking deleted successfully.");
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@GetMapping("/displaybyuser")
	public ResponseEntity<List<BookingResponse>> displayBookingsByUserId(@RequestParam Long userId) {
		return ResponseEntity.ok(service.getBookingsByUserId(userId));
	}
}
