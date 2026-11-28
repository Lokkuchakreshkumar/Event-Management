package com.klef.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.sdp.dto.PaymentRequest;
import com.klef.sdp.dto.PaymentResponse;
import com.klef.sdp.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/payment")
public class PaymentController {

	@Autowired
	private PaymentService service;

	@GetMapping("/")
	public String home() {
		return "Payment Service Project";
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@PostMapping("/process")
	public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request) {
		return new ResponseEntity<>(service.processPayment(request), HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@GetMapping("display/{id}")
	public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long id) {
		return ResponseEntity.ok(service.getPaymentById(id));
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@GetMapping("displaybybooking/{bookingId}")
	public ResponseEntity<PaymentResponse> getPaymentByBookingId(@PathVariable Long bookingId) {
		return ResponseEntity.ok(service.getPaymentByBookingId(bookingId));
	}

	@PreAuthorize("hasAnyRole('ADMIN','USER','EVENT_MANAGER','MANAGER')")
	@GetMapping("displaybyuser/{userId}")
	public ResponseEntity<List<PaymentResponse>> getPaymentsByUserId(@PathVariable Long userId) {
		return ResponseEntity.ok(service.getPaymentsByUserId(userId));
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("displayall")
	public ResponseEntity<List<PaymentResponse>> getAllPayments() {
		return ResponseEntity.ok(service.getAllPayments());
	}
}
