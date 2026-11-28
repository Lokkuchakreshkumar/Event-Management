package com.klef.sdp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.klef.sdp.client.BookingClient;
import com.klef.sdp.client.UserClient;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.dto.PaymentRequest;
import com.klef.sdp.dto.PaymentResponse;
import com.klef.sdp.entity.Payment;
import com.klef.sdp.exception.ResourceNotFoundException;
import com.klef.sdp.repository.PaymentRepository;

@Service
public class PaymentServiceImpl implements PaymentService {

	@Autowired
	private PaymentRepository repository;

	@Autowired
	private BookingClient bookingClient;

	@Autowired
	private UserClient userClient;

	@Override
	@Transactional
	public PaymentResponse processPayment(PaymentRequest request) {
		userClient.authorizeUser();

		// check if already paid
		Optional<Payment> existing = repository.findByBookingId(request.getBookingId());
		if (existing.isPresent() && "SUCCESS".equalsIgnoreCase(existing.get().getStatus())) {
			throw new IllegalStateException("Payment has already been completed for booking ID: " + request.getBookingId());
		}

		// fetch booking details
		BookingResponse booking = bookingClient.getBookingById(request.getBookingId());
		if (booking == null) {
			throw new IllegalArgumentException("Booking not found with ID: " + request.getBookingId());
		}

		// verify hold status
		if (!"HELD".equalsIgnoreCase(booking.getStatus())) {
			throw new IllegalStateException("Cannot pay for booking with status '" + booking.getStatus() + "'. Only 'HELD' bookings can be paid.");
		}

		// check if hold expired
		if (booking.getHoldExpiresAt() != null && LocalDateTime.now().isAfter(booking.getHoldExpiresAt())) {
			throw new IllegalStateException("Booking hold has expired. The tickets were released. Please select tickets again.");
		}

		// generate transaction id
		String txnId = "TXN_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

		// confirm booking
		bookingClient.confirmBooking(booking.getId());

		// save payment record
		Payment payment = Payment.builder()
				.bookingId(booking.getId())
				.userId(booking.getUserId())
				.amount(booking.getTotalAmount())
				.paymentMethod(request.getPaymentMethod().toUpperCase())
				.transactionId(txnId)
				.status("SUCCESS")
				.build();

		Payment saved = repository.save(payment);
		return mapToResponse(saved);
	}

	@Override
	public PaymentResponse getPaymentById(Long id) {
		userClient.authorizeUser();
		Payment payment = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
		return mapToResponse(payment);
	}

	@Override
	public PaymentResponse getPaymentByBookingId(Long bookingId) {
		userClient.authorizeUser();
		Payment payment = repository.findByBookingId(bookingId)
				.orElseThrow(() -> new ResourceNotFoundException("Payment not found for booking id: " + bookingId));
		return mapToResponse(payment);
	}

	@Override
	public List<PaymentResponse> getPaymentsByUserId(Long userId) {
		userClient.authorizeUser();
		return repository.findByUserId(userId)
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public List<PaymentResponse> getAllPayments() {
		userClient.authorizeAdmin();
		return repository.findAll()
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	private PaymentResponse mapToResponse(Payment payment) {
		return PaymentResponse.builder()
				.id(payment.getId())
				.bookingId(payment.getBookingId())
				.userId(payment.getUserId())
				.amount(payment.getAmount())
				.paymentMethod(payment.getPaymentMethod())
				.transactionId(payment.getTransactionId())
				.status(payment.getStatus())
				.createdAt(payment.getCreatedAt())
				.build();
	}
}